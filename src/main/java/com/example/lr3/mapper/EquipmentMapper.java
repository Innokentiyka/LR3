package com.example.lr3.mapper;

import com.example.lr3.dto.EquipmentResponse;
import com.example.lr3.entity.Equipment;
import com.example.lr3.entity.TransmissionLine;
import com.example.lr3.entity.TwoWindingTransformer;
import com.example.lr3.enums.EquipmentType;
import com.example.lr3.enums.LineType;
import com.example.lr3.exception.BadRequestException;
import org.springframework.stereotype.Component;
import com.example.lr3.dto.EquipmentRequest;
import java.util.HashMap;
import java.util.Map;

@Component
public class EquipmentMapper {

    public EquipmentResponse toResponse(Equipment equipment) {
        EquipmentResponse response = new EquipmentResponse();
        response.setId(equipment.getId());
        response.setName(equipment.getName());
        Map<String, Object> params = new HashMap<>();

        if (equipment instanceof TransmissionLine line) {
            params.put("lengthKm", line.getLength());
            response.setType(EquipmentType.POWER_LINE);
            params.put("lineType", line.getLineType() == LineType.CABEL ? "CABLE" : "OVERHEAD");
            params.put("voltageClassKv", line.getVoltageСlasskv());
            params.put("r0OhmPerKm", line.getR0());
            params.put("x0OhmPerKm", line.getX0());
            params.put("transmittedPower", line.getTransmittedPower());
        } else if (equipment instanceof TwoWindingTransformer transformer) {
            response.setType(EquipmentType.TRANSFORMER);
            params.put("ratedPowerMva", transformer.getRatedPowerMva());
            params.put("highVoltageKv", transformer.getHighVoltageKv());
            params.put("lowVoltageKv", transformer.getLowVoltageKv());
            params.put("shortCircuitVoltagePct", transformer.getShortCircuitVoltagePct());
            params.put("noLoadLossKw", transformer.getNoLoadLossKw());
        }
        response.setParams(params);
        return response;
    }

    private double parseDouble(Map<String, Object> params, String key) {

        if (params == null || params.get(key) == null) {
            throw new BadRequestException("Не указан параметр: " + key);
        }
        Object value = params.get(key);

        if (!(value instanceof Number number)) {

            throw new BadRequestException("Параметр должен быть числом " + key);

        }

        double result = number.doubleValue();

        if (!Double.isFinite(result)) {
            throw new BadRequestException("Параметр должен быть конечным числом: " + key);
        }

        return result;
    }

    private LineType parseLineType(Map<String, Object> params, String key) {

        if (params == null || params.get(key) == null) {
            throw new BadRequestException("Не указан параметр: " + key);
        }

        Object value = params.get(key);

        if (!(value instanceof String text)) {
            throw new BadRequestException("Параметр должен быть строкой: " + key);
        }

        try {
            // В старом коде enum CABEL; API принимает корректное CABLE и старый вариант.
            return "CABLE".equals(text) ? LineType.CABEL : LineType.valueOf(text);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Неизвестный тип линии: " + text);
        }


    }

    private TransmissionLine createLine(EquipmentRequest request) {
        Map<String, Object> params = request.getParams();

        LineType lineType = parseLineType(params, "lineType");
        double voltage = parseDouble(params, "voltageClassKv");
        double length = parseDouble(params, "lengthKm");
        double r0 = parseDouble(params, "r0OhmPerKm");
        double x0 = parseDouble(params, "x0OhmPerKm");
        double power = parseDouble(params, "transmittedPower");

        if (voltage <= 0) {
            throw new BadRequestException("Напряжение линии должно быть больше нуля");
        }

        if (length <= 0) {
            throw new BadRequestException("Длина линии должна быть больше нуля");
        }

        if (r0 < 0) {
            throw new BadRequestException("Активное сопротивление не может быть отрицательным");
        }

        if (x0 < 0) {
            throw new BadRequestException("Реактивное сопротивление не может быть отрицательным");
        }

        if (power <= 0) {
            throw new BadRequestException("Передаваемая мощность должна быть больше нуля");
        }

        TransmissionLine line = new TransmissionLine();
        line.setName(request.getName());
        line.setLineType(lineType);
        line.setVoltageСlasskv(voltage);
        line.setLength(length);
        line.setR0(r0);
        line.setX0(x0);
        line.setTransmittedPower(power);

        return line;
    }

    private TwoWindingTransformer createTransformer(EquipmentRequest request) {
        Map<String, Object> params = request.getParams();

        double power = parseDouble(params, "ratedPowerMva");
        double highVoltage = parseDouble(params, "highVoltageKv");
        double lowVoltage = parseDouble(params, "lowVoltageKv");
        double shortCircuitVoltage = parseDouble(params, "shortCircuitVoltagePct");
        double noLoadLoss = parseDouble(params, "noLoadLossKw");

        if (power <= 0) {
            throw new BadRequestException("Мощность трансформатора должна быть больше нуля");
        }

        if (highVoltage <= 0) {
            throw new BadRequestException("Напряжение ВН должно быть больше нуля");
        }

        if (lowVoltage <= 0) {
            throw new BadRequestException("Напряжение НН должно быть больше нуля");
        }

        if (highVoltage <= lowVoltage) {
            throw new BadRequestException("Напряжение ВН должно быть больше напряжения НН");
        }

        if (shortCircuitVoltage <= 0) {
            throw new BadRequestException("Напряжение КЗ должно быть больше нуля");
        }

        if (noLoadLoss < 0) {
            throw new BadRequestException("Потери холостого хода не могут быть отрицательными");
        }

        TwoWindingTransformer transformer = new TwoWindingTransformer();
        transformer.setName(request.getName());
        transformer.setRatedPowerMva(power);
        transformer.setHighVoltageKv(highVoltage);
        transformer.setLowVoltageKv(lowVoltage);
        transformer.setShortCircuitVoltagePct(shortCircuitVoltage);
        transformer.setNoLoadLossKw(noLoadLoss);

        return transformer;
    }

    public Equipment toEntity(EquipmentRequest request) {
        if (request != null && (request.getName() == null || request.getName().isBlank()
                || request.getName().length() > 255)) {
            throw new BadRequestException("Название должно содержать от 1 до 255 символов");
        }
        if (request == null || request.getType() == null) {
            throw new BadRequestException("Не указан тип оборудования");
        }

        return switch (request.getType()) {
            case POWER_LINE -> createLine(request);
            case TRANSFORMER -> createTransformer(request);
        };
    }

    public void updateEntity(Equipment equipment, EquipmentRequest request) {
        Equipment updated = toEntity(request);

        if (equipment instanceof TransmissionLine line
                && updated instanceof TransmissionLine newLine) {

            line.setLineType(newLine.getLineType());
            line.setVoltageСlasskv(newLine.getVoltageСlasskv());
            line.setLength(newLine.getLength());
            line.setR0(newLine.getR0());
            line.setX0(newLine.getX0());
            line.setTransmittedPower(newLine.getTransmittedPower());

        } else if (equipment instanceof TwoWindingTransformer transformer
                && updated instanceof TwoWindingTransformer newTransformer) {

            transformer.setRatedPowerMva(newTransformer.getRatedPowerMva());
            transformer.setHighVoltageKv(newTransformer.getHighVoltageKv());
            transformer.setLowVoltageKv(newTransformer.getLowVoltageKv());
            transformer.setShortCircuitVoltagePct(
                    newTransformer.getShortCircuitVoltagePct()
            );
            transformer.setNoLoadLossKw(newTransformer.getNoLoadLossKw());

        } else {
            throw new BadRequestException(
                    "Нельзя изменить тип существующего оборудования"
            );
        }

        equipment.setName(updated.getName());
        equipment.getProtections().clear();
        equipment.setCalculatedAt(null);
        equipment.setEquivalentResistance(null);
    }
}

