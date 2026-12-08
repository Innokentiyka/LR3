package com.example.lr3.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ProtectionListResponse {
    private UUID equipmentId;
    private String equipmentName;
    private LocalDateTime calculatedAt;
    private Double equivalentResistance;
    private List<ProtectionResponse> protections;
}
