package com.snakekeeper.service;

import com.snakekeeper.dto.HealthRecordDTO;
import com.snakekeeper.entity.HealthRecord;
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
        return healthRecordRepository.findById(newId).map(this::toDTO).orElseThrow();
    }

    @Transactional
    public HealthRecordDTO update(Long id, HealthRecordDTO dto) {
        HealthRecord record = new HealthRecord();
        BeanUtils.copyProperties(dto, record);
        record.setId(id);
        int affected = healthRecordRepository.update(record);
        if (affected == 0) throw new RuntimeException("記錄不存在或已刪除");
        return healthRecordRepository.findById(id).map(this::toDTO).orElseThrow();
    }

    @Transactional
    public void delete(Long id) {
        int affected = healthRecordRepository.softDelete(id);
        if (affected == 0) throw new RuntimeException("記錄不存在或已刪除");
    }

    private HealthRecordDTO toDTO(HealthRecord record) {
        HealthRecordDTO dto = new HealthRecordDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }

}
