package com.snakekeeper.service;

import com.snakekeeper.dto.SheddingRecordDTO;
import com.snakekeeper.entity.SheddingRecord;
import com.snakekeeper.repository.SheddingRecordJdbcRepository;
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
public class SheddingRecordService {

    private final SheddingRecordJdbcRepository sheddingRecordRepository;

    @Transactional(readOnly = true)
    public List<SheddingRecordDTO> getBySnakeId(Long snakeId) {
        return sheddingRecordRepository.findBySnakeId(snakeId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public SheddingRecordDTO create(SheddingRecordDTO dto) {
        SheddingRecord record = new SheddingRecord();
        BeanUtils.copyProperties(dto, record);
        Long newId = sheddingRecordRepository.save(record);
        return sheddingRecordRepository.findById(newId).map(this::toDTO).orElseThrow();
    }

    @Transactional
    public SheddingRecordDTO update(Long id, SheddingRecordDTO dto) {
        SheddingRecord record = new SheddingRecord();
        BeanUtils.copyProperties(dto, record);
        record.setId(id);
        int affected = sheddingRecordRepository.update(record);
        if (affected == 0) throw new RuntimeException("記錄不存在或已刪除");
        return sheddingRecordRepository.findById(id).map(this::toDTO).orElseThrow();
    }

    @Transactional
    public void delete(Long id) {
        int affected = sheddingRecordRepository.softDelete(id);
        if (affected == 0) throw new RuntimeException("記錄不存在或已刪除");
    }

    private SheddingRecordDTO toDTO(SheddingRecord record) {
        SheddingRecordDTO dto = new SheddingRecordDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }

}
