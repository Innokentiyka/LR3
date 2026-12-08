package com.example.lr3.entity;


import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class TwoWindingTransformer extends Equipment {

    private Double ratedPowerMva;
    private Double highVoltageKv;
    private Double lowVoltageKv;
    private Double shortCircuitVoltagePct;
    private Double noLoadLossKw;

    @Override
    public List<Protection> selectProtections() {
        List<Protection> protections = new ArrayList<>();
        protections.add(new OvercurrentProtection());
        protections.add(new CurrentCutoff());

        if (ratedPowerMva > 160){
            protections.add(new DifferentialProtection());
        }

        if (ratedPowerMva > 25){
            protections.add(new DistanceProtection());
        }

        return protections;
    }
}
