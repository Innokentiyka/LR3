package com.example.lr3.entity;

import com.example.lr3.enums.ProtectionType;
import jakarta.persistence.Entity;
import com.example.lr3.service.ProtectionCalculationService;

@Entity
public class CurrentCutoff extends Protection {

    public CurrentCutoff(){
        setType(ProtectionType.CURRENT_CUTOFF);
    }

    @Override
    public void calculate(Equipment equipment, double equivalentResistance) {
        ProtectionCalculationService.calculateCutoff(this, equipment, equivalentResistance);
    }
}
