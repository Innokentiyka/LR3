package com.example.lr3.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;
import com.example.lr3.enums.ProtectionType;

@Getter
@Setter
public class ProtectionSensitivityCheck {
    private UUID protectionId;
    private ProtectionType protectionType;
    private String typeDisplayName;
    private Double sensitivityFactor;
    private Double normativeValue;
    private Boolean passed;
    private String comment;
}
