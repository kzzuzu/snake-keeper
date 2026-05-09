package com.snakekeeper.service;

import com.snakekeeper.dto.WeightRecordDTO;
import com.snakekeeper.entity.WeightRecord;
import com.snakekeeper.exception.ResourceNotFoundException;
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

    /**
     * 查詢指定蛇隻的所有體重記錄。
     *
     * @param snakeId 蛇隻 ID
     * @return 該蛇隻的體重記錄列表
     */
    @Transactional(readOnly = true)
    public List<WeightRecordDTO> getBySnakeId(Long snakeId) {
        return weightRecordRepository.findBySnakeId(snakeId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * 新增體重記錄。
     *
     * @param dto 體重記錄資料
     * @return 新增後的體重記錄 DTO
     * @throws ResourceNotFoundException 新增後查無資料時
     */
    @Transactional
    public WeightRecordDTO create(WeightRecordDTO dto) {
        WeightRecord record = new WeightRecord();
        BeanUtils.copyProperties(dto, record);
        Long newId = weightRecordRepository.save(record);
        return weightRecordRepository.findById(newId)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("體重記錄新增後查無資料，ID: " + newId));
    }

    /**
     * 更新體重記錄。
     *
     * @param id  體重記錄 ID
     * @param dto 更新後的體重記錄資料
     * @return 更新後的體重記錄 DTO
     * @throws ResourceNotFoundException 找不到對應記錄時
     */
    @Transactional
    public WeightRecordDTO update(Long id, WeightRecordDTO dto) {
        WeightRecord record = new WeightRecord();
        BeanUtils.copyProperties(dto, record);
        record.setId(id);
        int affected = weightRecordRepository.update(record);
        if (affected == 0) throw new ResourceNotFoundException("找不到體重記錄，ID: " + id);
        return weightRecordRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("找不到體重記錄，ID: " + id));
    }

    /**
     * 軟刪除體重記錄。
     *
     * @param id 體重記錄 ID
     * @throws ResourceNotFoundException 找不到對應記錄時
     */
    @Transactional
    public void delete(Long id) {
        int affected = weightRecordRepository.softDelete(id);
        if (affected == 0) throw new ResourceNotFoundException("找不到體重記錄，ID: " + id);
    }

    private WeightRecordDTO toDTO(WeightRecord record) {
        WeightRecordDTO dto = new WeightRecordDTO();
        BeanUtils.copyProperties(record, dto);
        return dto;
    }

}
