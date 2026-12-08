package com.example.lr3.mapper;

import com.example.lr3.dto.*;
import com.example.lr3.entity.Equipment;
import com.example.lr3.entity.Protection;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProtectionMapper {
    public ProtectionResponse toResponse(Protection protection) {
        ProtectionResponse response = new ProtectionResponse();
        response.setId(protection.getId());
        response.setType(protection.getType());
        response.setTypeDisplayName(protection.getType().getDisplayName());
        response.setSettingValue(protection.getSettingValue());
        response.setSettingUnit(protection.getSettingUnit());
        response.setTimeDelaySec(protection.getTimeDelay());
        response.setSensitivityFactor(protection.getSensitivityFactor());
        response.setPassed(protection.getIsPassed());
        response.setComment(protection.getCalculationComment());
        return response;
    }

    public ProtectionListResponse toListResponse(Equipment equipment) {
        ProtectionListResponse response = new ProtectionListResponse();
        response.setEquipmentId(equipment.getId());
        response.setEquipmentName(equipment.getName());
        response.setCalculatedAt(equipment.getCalculatedAt());
        response.setEquivalentResistance(equipment.getEquivalentResistance());
        List<ProtectionResponse> protections = new ArrayList<>();
        for (Protection protection : equipment.getProtections()) {
            protections.add(toResponse(protection));
        }
        response.setProtections(protections);
        return response;
    }

    public SensitivityResponse toSensitivityResponse(Equipment equipment) {
        SensitivityResponse response = new SensitivityResponse();
        response.setEquipmentId(equipment.getId());
        response.setEquipmentName(equipment.getName());
        List<ProtectionSensitivityCheck> checks = new ArrayList<>();
        for (Protection protection : equipment.getProtections()) {
            ProtectionSensitivityCheck check = new ProtectionSensitivityCheck();
            check.setProtectionId(protection.getId());
            check.setProtectionType(protection.getType());
            check.setTypeDisplayName(protection.getType().getDisplayName());
            check.setSensitivityFactor(protection.getSensitivityFactor());
            check.setNormativeValue(protection.getNormativeValue());
            check.setPassed(protection.getIsPassed());
            String conclusion = Boolean.TRUE.equals(protection.getIsPassed())
                    ? "Проверка по принятой методике пройдена. " : "Проверка по принятой методике не пройдена. ";
            check.setComment(conclusion + protection.getCalculationComment());
            checks.add(check);
        }
        response.setChecks(checks);
        return response;
    }
}
