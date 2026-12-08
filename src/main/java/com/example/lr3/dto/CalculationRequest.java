package com.example.lr3.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CalculationRequest {
    @NotNull(message = "Укажите equivalentResistance")
    @Positive(message = "equivalentResistance должно быть больше нуля")
    private Double equivalentResistance;
}
