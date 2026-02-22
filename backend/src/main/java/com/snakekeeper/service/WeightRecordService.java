package com.snakekeeper.service;

import com.snakekeeper.dto.WeightRecordDTO;
import com.snakekeeper.entity.WeightRecord;
import com.snakekeeper.repository.WeightRecordJdbcRepository;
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
public class WeightRecordService {

    private final WeightRecordJdbcRepository weightRecordRepository;

    @Transactional(readOnly = true)
    public List<WeightRecordDTO> getBySnakeId(Long snakeId) {
        return weightRecordRepository.findBySnakeId(snakeId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public WeightRecordDTO create(WeightRecordDTO dto) {
        WeightRecord record = new WeightRecord();
        BeanUtils.copyProperties(dto, record);
        Long newId = weightRecordRepository.save(record);
        return weightRecordRepository.findById(newId).map(this::toDTO).orElseThrow();
    }

    @Transactional
    public WeightRecordDTO update(Long id, WeightRecordDTO dto) {
        WeightRecord record = new WeightRecord();
        BeanUtils.copyProperties(dto, record);
        record.setId(id);
        int affected = weightRecordRepository.update(record);
        if (affected == 0) throw new RuntimeException("記錄不存在或已刪除");
        return weightRecordRepository.findById(id).map(this::toDTO).orElseThrow();
    }

    @Transactional
    public void delete(Long id) {
        int affected = weightRecordRepository.softDelete(id);
        if (affected == 0) throw new RuntimeException("記錄不存在或已刪除");
    }

    private WeightRecordDTO toDTO(WeightRecord record) {
        WeightRecordDTO dto = new WeightRecordDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }

}
