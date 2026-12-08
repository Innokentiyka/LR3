package com.example.lr3.service;


import com.example.lr3.dto.*;
import com.example.lr3.entity.Protection;
import com.example.lr3.mapper.ProtectionMapper;
import com.example.lr3.exception.CalculationNotFoundException;
import java.time.LocalDateTime;
import com.example.lr3.dto.EquipmentResponse;

import com.example.lr3.exception.EquipmentNotFoundException;
import com.example.lr3.mapper.EquipmentMapper;
import com.example.lr3.repository.EquipmentRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.lr3.entity.Equipment;
import java.util.ArrayList;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EquipmentService {
    private final EquipmentMapper equipmentMapper;
    private final EquipmentRepository equipmentRepository;
    private final ProtectionMapper protectionMapper;

    @Transactional(readOnly = true)
    public List<EquipmentResponse> getAllEquipment(){
        List<Equipment> equipmentList = equipmentRepository.findAll();
        List<EquipmentResponse> responses = new ArrayList<>();

        for (Equipment equipment : equipmentList) {
            responses.add(equipmentMapper.toResponse(equipment));
        }
        return responses;
    }

    @Transactional
    public EquipmentResponse createEquipment(EquipmentRequest request) {
        Equipment equipment = equipmentMapper.toEntity(request);
        Equipment savedEquipment = equipmentRepository.save(equipment);

        return equipmentMapper.toResponse(savedEquipment);
    }

    @Transactional(readOnly = true)
    public EquipmentResponse getEquipmentById(UUID id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(
                        "Оборудование не найдено: " + id
                ));

        return equipmentMapper.toResponse(equipment);
    }

    @Transactional
    public void deleteEquipment(UUID id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(
                        "Оборудование не найдено: " + id
                ));

        equipmentRepository.delete(equipment);
    }

    @Transactional
    public EquipmentResponse updateEquipment(UUID id, EquipmentRequest request) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException("Оборудование не найдено: " + id));

        equipmentMapper.updateEntity(equipment, request);

        Equipment savedEquipment = equipmentRepository.save(equipment);
        return equipmentMapper.toResponse(savedEquipment);
    }



@Transactional
public ProtectionListResponse calculate(UUID id, CalculationRequest request) {
    Equipment equipment = findEquipment(id);
    ProtectionCalculationService.validateNetwork(request.getEquivalentResistance());
    List<Protection> calculated = equipment.selectProtections();

    for (Protection protection : calculated) {
        protection.calculate(equipment, request.getEquivalentResistance());
        protection.setEquipment(equipment);
    }
    equipment.getProtections().clear();
    equipment.getProtections().addAll(calculated);
    equipment.setCalculatedAt(LocalDateTime.now());
    equipment.setEquivalentResistance(request.getEquivalentResistance());
    // Flush нужен, чтобы UUID новых защит уже присутствовали в ответе.
    equipmentRepository.saveAndFlush(equipment);
    return protectionMapper.toListResponse(equipment);
}

@Transactional(readOnly = true)
public ProtectionListResponse getProtections(UUID id) {
    Equipment equipment = findEquipment(id);
    requireCalculation(equipment);
    return protectionMapper.toListResponse(equipment);
}

@Transactional(readOnly = true)
public SensitivityResponse getSensitivity(UUID id) {
    Equipment equipment = findEquipment(id);
    requireCalculation(equipment);
    return protectionMapper.toSensitivityResponse(equipment);
}

private Equipment findEquipment(UUID id) {
    return equipmentRepository.findById(id)
            .orElseThrow(() -> new EquipmentNotFoundException("Оборудование не найдено: " + id));
}

private void requireCalculation(Equipment equipment) {
    if (equipment.getCalculatedAt() == null || equipment.getProtections().isEmpty()) {
        throw new CalculationNotFoundException("Уставки ещё не рассчитаны. Выполните POST /api/equipment/"
                + equipment.getId() + "/calculate");
    }
}

}
