package com.snakekeeper.service;

import com.snakekeeper.dto.HealthRecordDTO;
import com.snakekeeper.entity.HealthRecord;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.HealthRecordJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthRecordService {

    private final HealthRecordJdbcRepository healthRecordRepository;

    @Transactional(readOnly = true)
    public List<HealthRecordDTO> getBySnakeId(Long snakeId) {
        return healthRecordRepository.findBySnakeId(snakeId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public HealthRecordDTO create(HealthRecordDTO dto) {
        HealthRecord record = new HealthRecord();
        BeanUtils.copyProperties(dto, record);
        Long newId = healthRecordRepository.save(record);
        return healthRecordRepository.findById(newId)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("健康記錄新增後查無資料，ID: " + newId));
    }

    @Transactional
    public HealthRecordDTO update(Long id, HealthRecordDTO dto) {
        HealthRecord record = new HealthRecord();
        BeanUtils.copyProperties(dto, record);
        record.setId(id);
        int affected = healthRecordRepository.update(record);
        if (affected == 0) throw new ResourceNotFoundException("找不到健康記錄，ID: " + id);
        return healthRecordRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("找不到健康記錄，ID: " + id));
    }

    @Transactional
    public void delete(Long id) {
        int affected = healthRecordRepository.softDelete(id);
        if (affected == 0) throw new ResourceNotFoundException("找不到健康記錄，ID: " + id);
    }

    private HealthRecordDTO toDTO(HealthRecord record) {
        HealthRecordDTO dto = new HealthRecordDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }

}
