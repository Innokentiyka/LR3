package com.example.lr3.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;
import java.util.List;

@Getter
@Setter
public class SensitivityResponse {
    private UUID equipmentId;
    private String equipmentName;
    private List<ProtectionSensitivityCheck> checks;
}
