package com.example.lr3.dto;

import com.example.lr3.enums.EquipmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class EquipmentRequest {
    @NotBlank
    @Size(max = 255)
    private String name;
    @NotNull
    private EquipmentType type;
    @NotEmpty
    private Map<String,Object> params;
}
