package com.example.lr3.entity;

import com.example.lr3.enums.ProtectionType;
import jakarta.persistence.Entity;
import com.example.lr3.service.ProtectionCalculationService;

@Entity
public class OvercurrentProtection extends Protection {

    public OvercurrentProtection(){
        setType(ProtectionType.OVERCURRENT);
    }

    @Override
    public void calculate(Equipment equipment, double equivalentResistance) {
        ProtectionCalculationService.calculateOvercurrent(this, equipment, equivalentResistance);
    }
}
