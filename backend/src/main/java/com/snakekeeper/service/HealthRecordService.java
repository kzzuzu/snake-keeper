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

    /**
     * 查詢指定蛇隻的所有健康記錄。
     *
     * @param snakeId 蛇隻 ID
     * @return 該蛇隻的健康記錄列表
     */
    @Transactional(readOnly = true)
    public List<HealthRecordDTO> getBySnakeId(Long snakeId) {
        return healthRecordRepository.findBySnakeId(snakeId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * 新增健康記錄。
     *
     * @param dto 健康記錄資料
     * @return 新增後的健康記錄 DTO
     * @throws ResourceNotFoundException 新增後查無資料時
     */
    @Transactional
    public HealthRecordDTO create(HealthRecordDTO dto) {
        HealthRecord record = new HealthRecord();
        BeanUtils.copyProperties(dto, record);
        Long newId = healthRecordRepository.save(record);
        return healthRecordRepository.findById(newId)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("健康記錄新增後查無資料，ID: " + newId));
    }

    /**
     * 更新健康記錄。
     *
     * @param id  健康記錄 ID
     * @param dto 更新後的健康記錄資料
     * @return 更新後的健康記錄 DTO
     * @throws ResourceNotFoundException 找不到對應記錄時
     */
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

    /**
     * 軟刪除健康記錄。
     *
     * @param id 健康記錄 ID
     * @throws ResourceNotFoundException 找不到對應記錄時
     */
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
