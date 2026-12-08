package com.example.lr3;

import com.example.lr3.dto.*;
import com.example.lr3.enums.EquipmentType;
import com.example.lr3.exception.BadRequestException;
import com.example.lr3.exception.CalculationNotFoundException;
import com.example.lr3.exception.EquipmentNotFoundException;
import com.example.lr3.service.EquipmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EquipmentLifecycleTests {
    @Autowired EquipmentService service;
    @Autowired JdbcTemplate jdbc;

    private EquipmentRequest line() {
        EquipmentRequest request = new EquipmentRequest();
        request.setName("Test line");
        request.setType(EquipmentType.POWER_LINE);
        request.setParams(new HashMap<>(Map.of("lineType", "OVERHEAD", "voltageClassKv", 110,
                "lengthKm", 15.5, "r0OhmPerKm", 0.45, "x0OhmPerKm", 0.35,
                "transmittedPower", 5)));
        return request;
    }

    private CalculationRequest calculation(double resistance) {
        CalculationRequest request = new CalculationRequest();
        request.setEquivalentResistance(resistance);
        return request;
    }

    private int protectionCount(UUID id) {
        return jdbc.queryForObject("select count(*) from protection where equipment_id = ?", Integer.class, id);
    }

    @Test
    void calculationReplacementInvalidationAndCascadeDeletion() {
        EquipmentResponse equipment = service.createEquipment(line());
        UUID id = equipment.getId();
        assertThrows(CalculationNotFoundException.class, () -> service.getProtections(id));
        assertThrows(CalculationNotFoundException.class, () -> service.getSensitivity(id));

        ProtectionListResponse first = service.calculate(id, calculation(0.5));
        assertEquals(4, first.getProtections().size());
        assertNotNull(first.getCalculatedAt());
        for (ProtectionResponse protection : first.getProtections()) {
            assertNotNull(protection.getId());
            assertNotNull(protection.getPassed());
        }
        UUID oldProtectionId = first.getProtections().getFirst().getId();
        ProtectionListResponse second = service.calculate(id, calculation(1));
        assertEquals(4, second.getProtections().size());
        assertEquals(4, protectionCount(id));
        assertNotEquals(oldProtectionId, second.getProtections().getFirst().getId());
        assertEquals(4, service.getSensitivity(id).getChecks().size());

        EquipmentRequest changed = line();
        changed.setName("Changed line");
        assertEquals(id, service.updateEquipment(id, changed).getId());
        assertEquals(0, protectionCount(id));
        assertThrows(CalculationNotFoundException.class, () -> service.getProtections(id));

        service.calculate(id, calculation(0.5));
        service.deleteEquipment(id);
        assertEquals(0, protectionCount(id));
        assertThrows(EquipmentNotFoundException.class, () -> service.getEquipmentById(id));
    }

    @Test
    void failedCalculationKeepsPreviousResult() {
        UUID id = service.createEquipment(line()).getId();
        ProtectionListResponse first = service.calculate(id, calculation(0.5));
        assertThrows(BadRequestException.class, () -> service.calculate(id, calculation(0)));
        ProtectionListResponse saved = service.getProtections(id);
        assertEquals(first.getProtections().getFirst().getId(), saved.getProtections().getFirst().getId());
        assertEquals(0.5, saved.getEquivalentResistance());
        assertEquals(4, protectionCount(id));
        service.deleteEquipment(id);
    }

    @Test
    void invalidUpdateDoesNotDestroySavedEquipmentOrSettings() {
        UUID id = service.createEquipment(line()).getId();
        service.calculate(id, calculation(0.5));
        EquipmentRequest invalid = line();
        invalid.getParams().put("lengthKm", -1);
        assertThrows(BadRequestException.class, () -> service.updateEquipment(id, invalid));
        assertEquals("Test line", service.getEquipmentById(id).getName());
        assertEquals(4, protectionCount(id));
        EquipmentRequest wrongType = line();
        wrongType.setType(EquipmentType.TRANSFORMER);
        wrongType.setParams(Map.of("ratedPowerMva", 250, "highVoltageKv", 110, "lowVoltageKv", 10,
                "shortCircuitVoltagePct", 10.5, "noLoadLossKw", 120));
        assertThrows(BadRequestException.class, () -> service.updateEquipment(id, wrongType));
        assertEquals(4, protectionCount(id));
        service.deleteEquipment(id);
    }
}
