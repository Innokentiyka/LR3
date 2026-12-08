package com.example.lr3.entity;

import com.example.lr3.enums.ProtectionType;
import jakarta.persistence.Entity;
import com.example.lr3.service.ProtectionCalculationService;

@Entity
public class DifferentialProtection extends Protection {

    public DifferentialProtection(){
        setType(ProtectionType.DIFFERENTIAL);
    }

    @Override
    public void calculate(Equipment equipment, double equivalentResistance) {
        ProtectionCalculationService.calculateDifferential(this, equipment, equivalentResistance);
    }
}
