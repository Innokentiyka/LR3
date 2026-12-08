package com.example.lr3;

import com.example.lr3.entity.*;
import com.example.lr3.enums.LineType;
import com.example.lr3.exception.BadRequestException;
import com.example.lr3.service.ProtectionCalculationService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProtectionCalculationTests {
    private TransmissionLine line(double voltage, double length, LineType type) {
        TransmissionLine line = new TransmissionLine();
        line.setVoltageСlasskv(voltage);
        line.setLength(length);
        line.setLineType(type);
        line.setR0(0.45);
        line.setX0(0.35);
        line.setTransmittedPower(5.0);
        return line;
    }

    @Test
    void selectionUsesStrictBoundaries() {
        assertEquals(2, line(6, 10, LineType.CABEL).selectProtections().size());
        assertEquals(2, line(35, 10, LineType.OVERHEAD).selectProtections().size());
        assertEquals(3, line(35, 11, LineType.OVERHEAD).selectProtections().size());
        assertEquals(4, line(110, 15, LineType.OVERHEAD).selectProtections().size());
        TwoWindingTransformer transformer = new TwoWindingTransformer();
        transformer.setRatedPowerMva(25.0);
        assertEquals(2, transformer.selectProtections().size());
        transformer.setRatedPowerMva(160.0);
        assertEquals(3, transformer.selectProtections().size());
        transformer.setRatedPowerMva(160.01);
        assertEquals(4, transformer.selectProtections().size());
    }

    @Test
    void nominalCurrentUsesMvaKvAndPrimaryAmperes() {
        assertEquals(288.6751346, ProtectionCalculationService.nominalCurrent(
                line(10, 15.5, LineType.OVERHEAD)), 0.0001);
        TwoWindingTransformer transformer = new TwoWindingTransformer();
        transformer.setRatedPowerMva(250.0);
        transformer.setHighVoltageKv(110.0);
        transformer.setShortCircuitVoltagePct(10.5);
        assertEquals(5.082, ProtectionCalculationService.equipmentReactance(transformer), 0.000001);
    }

    @Test
    void cutoffChecksStartAndMayFailWithoutThrowing() {
        TransmissionLine line = line(10, 15.5, LineType.OVERHEAD);
        CurrentCutoff protection = new CurrentCutoff();
        protection.calculate(line, 0.5);
        double expectedStartTwoPhaseCurrent = 10000.0;
        assertEquals(expectedStartTwoPhaseCurrent / protection.getSettingValue(),
                protection.getSensitivityFactor(), 0.000001);
        protection.calculate(line, 100.0);
        assertFalse(protection.getIsPassed());
    }

    @Test
    void weakNetworkIsAResultNotAnException() {
        OvercurrentProtection protection = new OvercurrentProtection();
        protection.calculate(line(10, 15.5, LineType.OVERHEAD), 100.0);
        assertFalse(protection.getIsPassed());
        assertTrue(protection.getSensitivityFactor() < 1.5);
    }

    @Test
    void distanceUsesOhmsAndDoesNotIncludeSourceInProtectedReach() {
        TransmissionLine line = line(10, 15.5, LineType.OVERHEAD);
        DistanceProtection protection = new DistanceProtection();
        protection.calculate(line, 0.5);
        double setting = protection.getSettingValue();
        protection.calculate(line, 10.0);
        assertEquals(setting, protection.getSettingValue());
        assertEquals("Ом", protection.getSettingUnit());
        assertEquals(1.2, protection.getSensitivityFactor(), 1e-9);
        assertTrue(protection.getIsPassed());
    }

    @Test
    void invalidEquivalentIsRejectedEvenOutsideController() {
        for (double value : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(BadRequestException.class,
                    () -> ProtectionCalculationService.validateNetwork(value));
        }
    }
}
