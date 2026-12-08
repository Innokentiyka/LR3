package com.example.lr3.entity;
import com.example.lr3.enums.ProtectionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public  abstract class Protection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Enumerated(EnumType.STRING)
    private ProtectionType type;
    private Double settingValue;
    private Double timeDelay;
    private Double sensitivityFactor;
    private Boolean isPassed;
    private Double normativeValue;
    private String settingUnit;
    @Column(length = 2000)
    private String calculationComment;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    public abstract void calculate(
            Equipment equipment,
            double equivalentResistance
    );

}
