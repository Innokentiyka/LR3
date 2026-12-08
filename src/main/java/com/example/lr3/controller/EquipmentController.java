package com.example.lr3.controller;


import com.example.lr3.dto.*;
import com.example.lr3.dto.EquipmentResponse;
import com.example.lr3.service.EquipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/equipment", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping
    public List<EquipmentResponse> getAllEquipment() {
        return equipmentService.getAllEquipment();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentResponse createEquipment(
            @Valid @RequestBody
            EquipmentRequest request
    ) {
        return equipmentService.createEquipment(request);
    }

    @GetMapping("/{id}")
    public EquipmentResponse getEquipmentById(@PathVariable UUID id) {
        return equipmentService.getEquipmentById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEquipment(@PathVariable UUID id) {
        equipmentService.deleteEquipment(id);
    }

    @PutMapping("/{id}")
    public EquipmentResponse updateEquipment(
            @PathVariable UUID id,
            @Valid @RequestBody EquipmentRequest request
    ) {
        return equipmentService.updateEquipment(id, request);
    }



@PostMapping("/{id}/calculate")
public ProtectionListResponse calculate(@PathVariable UUID id,
        @Valid @RequestBody CalculationRequest request) {
    return equipmentService.calculate(id, request);
}

@GetMapping("/{id}/protections")
public ProtectionListResponse getProtections(@PathVariable UUID id) {
    return equipmentService.getProtections(id);
}

@GetMapping("/{id}/sensitivity")
public SensitivityResponse getSensitivity(@PathVariable UUID id) {
    return equipmentService.getSensitivity(id);
}

}

