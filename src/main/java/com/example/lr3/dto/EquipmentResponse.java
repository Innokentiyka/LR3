package com.example.lr3.dto;


import com.example.lr3.enums.EquipmentType;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class EquipmentResponse {

    private UUID id;
    private String name;
    private EquipmentType type;
    private Map<String,Object> params;

}
