package com.example.lr3.service;

import com.example.lr3.entity.*;
import com.example.lr3.exception.BadRequestException;

/**
 * Чистые расчёты учебной модели: нет Repository, HTTP и обращений к БД.
 * Статические методы позволяют вызвать расчёт из обязательного Protection.calculate().
 * Все токи — первичные А, напряжения — кВ, сопротивления — Ом.
 * Допущения и источники описаны в README и пособии к защите.
 */
public final class ProtectionCalculationService {
    public static final double RELIABILITY_FACTOR = 1.2;
    public static final double SELF_START_FACTOR = 1.2;
    public static final double RETURN_FACTOR = 0.85;
    public static final double OVERCURRENT_MIN_SENSITIVITY = 1.5;
    public static final double CUTOFF_MIN_SENSITIVITY = 2.0;
    // Следующие коэффициенты — принятые настройки учебной модели, не общие нормы ПУЭ.
    public static final double TRANSFORMER_INRUSH_FACTOR = 10.0;
    public static final double DIFFERENTIAL_PICKUP_FACTOR = 0.3;
    public static final double DIFFERENTIAL_SLOPE = 0.5;
    public static final double DIFFERENTIAL_RESERVE = 2.0;
    public static final double DISTANCE_REACH_FACTOR = 1.2;
    public static final double DISTANCE_MIN_RESERVE = 1.2;
    public static final double TIME_DELAY_SEC = 0.5;

    private ProtectionCalculationService() {
    }

    public static void calculateOvercurrent(Protection protection, Equipment equipment, double networkOhm) {
        validateNetwork(networkOhm);
        double setting = RELIABILITY_FACTOR * SELF_START_FACTOR / RETURN_FACTOR * nominalCurrent(equipment);
        double sensitivity = minimumEndFaultCurrent(equipment, networkOhm) / setting;
        fill(protection, setting, "А", TIME_DELAY_SEC, sensitivity, OVERCURRENT_MIN_SENSITIVITY,
                "МТЗ: kн=1.2, kсам=1.2, kв=0.85; чувствительность по двухфазному КЗ в конце. "
                + "Ток нагрузки принят номинальным, режим сети один. 0.5 с — учебная выдержка, "
                + "селективность со смежными защитами не рассчитывается.");
    }

    public static void calculateCutoff(Protection protection, Equipment equipment, double networkOhm) {
        validateNetwork(networkOhm);
        double setting = RELIABILITY_FACTOR * threePhaseEndFaultCurrent(equipment, networkOhm);
        if (equipment instanceof TwoWindingTransformer) {
            setting = Math.max(setting, TRANSFORMER_INRUSH_FACTOR * nominalCurrent(equipment));
        }
        double sensitivity = minimumStartFaultCurrent(equipment, networkOhm) / setting;
        fill(protection, setting, "А", 0.0, sensitivity, CUTOFF_MIN_SENSITIVITY,
                "ТО: отстройка 1.2 от трёхфазного КЗ за оборудованием; проверка по двухфазному КЗ "
                + "в начале участка. Для трансформатора дополнительно принято 10 Iном от броска тока. "
                + "Максимальный и минимальный режимы сети заменены одним заданным эквивалентом.");
    }

    public static void calculateDifferential(Protection protection, Equipment equipment, double networkOhm) {
        validateNetwork(networkOhm);
        double pickup = DIFFERENTIAL_PICKUP_FACTOR * nominalCurrent(equipment);
        // Внутреннее КЗ, одностороннее питание, идеальные ТТ: Idiff=Ik, Irest=Ik/2.
        double differentialCurrent = minimumEndFaultCurrent(equipment, networkOhm);
        double restraintCurrent = differentialCurrent / 2.0;
        double operatingThreshold = Math.max(pickup, DIFFERENTIAL_SLOPE * restraintCurrent);
        double sensitivity = differentialCurrent / operatingThreshold;
        fill(protection, pickup, "А", 0.0, sensitivity, DIFFERENTIAL_RESERVE,
                "Учебная ДЗ: минимальный порог 0.3 Iном, торможение 0.5 Iторм; "
                + "Idiff=Ik, Iторм=Ik/2 при внутреннем КЗ с односторонним питанием. "
                + "kч=Idiff/max(Iпорог, 0.5 Iторм). Запас 2 принят для модели; "
                + "ТТ и компенсация идеальны, насыщение и гармоническая блокировка не моделируются.");
    }

    public static void calculateDistance(Protection protection, Equipment equipment, double networkOhm) {
        validateNetwork(networkOhm);
        double impedance = equipmentImpedance(equipment);
        requirePositive(impedance, "Сопротивление оборудования для дистанционной защиты");
        double setting = DISTANCE_REACH_FACTOR * impedance;
        double sensitivity = setting / impedance;
        fill(protection, setting, "Ом", TIME_DELAY_SEC, sensitivity, DISTANCE_MIN_RESERVE,
                "Учебная II ступень: Zуст=1.2 |Zобор|, kч=Zуст/|Zобор|. "
                + "Это коэффициент геометрического охвата идеального металлического КЗ. "
                + "Порог 1.2 и выдержка 0.5 с приняты для модели, не являются полной проверкой "
                + "чувствительности и селективности; соседние участки и переходное сопротивление не заданы.");
    }

    public static double voltageKv(Equipment equipment) {
        if (equipment instanceof TransmissionLine line) {
            return requirePositive(line.getVoltageСlasskv(), "Напряжение линии");
        }
        if (equipment instanceof TwoWindingTransformer transformer) {
            return requirePositive(transformer.getHighVoltageKv(), "Напряжение ВН");
        }
        throw new BadRequestException("Неизвестный тип оборудования");
    }

    public static double nominalCurrent(Equipment equipment) {
        double power;
        if (equipment instanceof TransmissionLine line) {
            power = requirePositive(line.getTransmittedPower(), "Мощность линии");
        } else if (equipment instanceof TwoWindingTransformer transformer) {
            power = requirePositive(transformer.getRatedPowerMva(), "Мощность трансформатора");
        } else {
            throw new BadRequestException("Неизвестный тип оборудования");
        }
        return requirePositive(1000.0 * power / (Math.sqrt(3) * voltageKv(equipment)), "Ток нагрузки");
    }

    public static double equipmentResistance(Equipment equipment) {
        if (equipment instanceof TransmissionLine line) {
            return line.getR0() * line.getLength();
        }
        // Нет потерь КЗ: активным сопротивлением трансформатора пренебрегаем.
        // Потери холостого хода НЕ подставляются вместо потерь короткого замыкания.
        return 0.0;
    }

    public static double equipmentReactance(Equipment equipment) {
        if (equipment instanceof TransmissionLine line) {
            return line.getX0() * line.getLength();
        }
        if (equipment instanceof TwoWindingTransformer transformer) {
            double voltage = voltageKv(equipment);
            return transformer.getShortCircuitVoltagePct() / 100.0 * voltage * voltage
                    / transformer.getRatedPowerMva();
        }
        throw new BadRequestException("Неизвестный тип оборудования");
    }

    public static double equipmentImpedance(Equipment equipment) {
        return Math.hypot(equipmentResistance(equipment), equipmentReactance(equipment));
    }

    public static double threePhaseEndFaultCurrent(Equipment equipment, double networkOhm) {
        validateNetwork(networkOhm);
        // Входной scalar equivalentResistance трактуется как индуктивное Xс.
        double impedance = Math.hypot(equipmentResistance(equipment),
                networkOhm + equipmentReactance(equipment));
        requirePositive(impedance, "Суммарное сопротивление");
        return requirePositive(voltageKv(equipment) * 1000.0 / (Math.sqrt(3) * impedance), "Ток КЗ");
    }

    public static double minimumEndFaultCurrent(Equipment equipment, double networkOhm) {
        // Учебное допущение Z1=Z2, без учёта реальной группы соединения трансформатора.
        return Math.sqrt(3) / 2.0 * threePhaseEndFaultCurrent(equipment, networkOhm);
    }

    public static double minimumStartFaultCurrent(Equipment equipment, double networkOhm) {
        validateNetwork(networkOhm);
        return requirePositive(voltageKv(equipment) * 1000.0 / (2.0 * networkOhm), "Ток КЗ в начале");
    }

    public static void validateNetwork(double resistance) {
        requirePositive(resistance, "equivalentResistance");
    }

    private static double requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new BadRequestException(name + " должно быть конечным числом больше нуля");
        }
        return value;
    }

    private static void fill(Protection protection, double setting, String unit, double delay,
                             double sensitivity, double normative, String comment) {
        requirePositive(setting, "Уставка");
        requirePositive(sensitivity, "Коэффициент чувствительности");
        protection.setSettingValue(setting);
        protection.setSettingUnit(unit);
        protection.setTimeDelay(delay);
        protection.setSensitivityFactor(sensitivity);
        protection.setNormativeValue(normative);
        protection.setIsPassed(sensitivity + 1e-9 >= normative);
        protection.setCalculationComment(comment);
    }
}
