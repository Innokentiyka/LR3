package com.example.lr3.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProtectionType {
    OVERCURRENT("Максимальная токовая защита"),
    CURRENT_CUTOFF("Токовая отсечка"),
    DIFFERENTIAL("Дифференциальная защита"),
    DISTANCE("Дистанционная защита");

    private final String displayName;
}
