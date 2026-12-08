package com.example.lr3.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;
import com.example.lr3.enums.ProtectionType;

@Getter
@Setter
public class ProtectionResponse {
    private UUID id;
    private ProtectionType type;
    private String typeDisplayName;
    private Double settingValue;
    private String settingUnit;
    private Double timeDelaySec;
    private Double sensitivityFactor;
    private Boolean passed;
    private String comment;
}
