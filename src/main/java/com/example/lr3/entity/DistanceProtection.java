package com.example.lr3.entity;

import com.example.lr3.enums.ProtectionType;
import jakarta.persistence.Entity;
import com.example.lr3.service.ProtectionCalculationService;

@Entity
public class DistanceProtection extends Protection {

    public DistanceProtection(){
        setType(ProtectionType.DISTANCE);
    }

    @Override
    public void calculate(Equipment equipment, double equivalentResistance) {
        ProtectionCalculationService.calculateDistance(this, equipment, equivalentResistance);
    }
}
