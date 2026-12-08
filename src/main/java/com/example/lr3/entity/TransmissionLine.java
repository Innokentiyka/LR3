package com.example.lr3.entity;
import java.util.ArrayList;
import com.example.lr3.enums.LineType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
public class TransmissionLine extends Equipment {

    @Enumerated(EnumType.STRING)
    private LineType lineType;
    private Double voltageСlasskv;
    private Double length;
    private Double r0;
    private Double x0;
    private Double transmittedPower;

    @Override
    public List<Protection> selectProtections() {
        List<Protection> protections = new ArrayList<>();
        protections.add(new OvercurrentProtection());
        protections.add(new CurrentCutoff());

        if (voltageСlasskv > 35 && lineType == LineType.OVERHEAD){
            protections.add(new DifferentialProtection());
        }

        if (voltageСlasskv > 6 && length > 10 ){
            protections.add(new DistanceProtection());
        }

        return protections;
    }
}
