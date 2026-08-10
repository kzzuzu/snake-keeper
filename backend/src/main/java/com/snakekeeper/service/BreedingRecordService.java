package com.snakekeeper.service;

import com.snakekeeper.dto.BreedingRecordDTO;
import com.snakekeeper.entity.BreedingRecord;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.BreedingRecordJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BreedingRecordService {

    private final BreedingRecordJdbcRepository breedingRecordRepository;

    /**
     * 查詢所有交配記錄。
     *
     * @return 所有交配記錄列表
     */
    @Transactional(readOnly = true)
    public List<BreedingRecordDTO> getAll() {
        return breedingRecordRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * 查詢指定母蛇的所有交配記錄。
     *
     * @param femaleSnakeId 母蛇 ID
     * @return 該母蛇的交配記錄列表
     */
    @Transactional(readOnly = true)
    public List<BreedingRecordDTO> getByFemaleSnakeId(Long femaleSnakeId) {
        return breedingRecordRepository.findByFemaleSnakeId(femaleSnakeId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * 新增交配記錄。
     *
     * @param dto 交配記錄資料
     * @return 新增後的交配記錄 DTO
     * @throws ResourceNotFoundException 新增後查無資料時
     */
    @Transactional
    public BreedingRecordDTO create(BreedingRecordDTO dto) {
        validateEggCounts(dto);
        BreedingRecord record = toEntity(dto);
        Long newId = breedingRecordRepository.save(record);
        return breedingRecordRepository.findById(newId)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("交配紀錄新增後查無資料，ID: " + newId));
    }

    /**
     * 更新交配記錄。
     *
     * @param id  交配記錄 ID
     * @param dto 更新後的交配記錄資料
     * @return 更新後的交配記錄 DTO
     * @throws ResourceNotFoundException 找不到對應記錄時
     */
    @Transactional
    public BreedingRecordDTO update(Long id, BreedingRecordDTO dto) {
        validateEggCounts(dto);
        BreedingRecord record = toEntity(dto);
        record.setId(id);
        int affected = breedingRecordRepository.update(record);
        if (affected == 0) throw new ResourceNotFoundException("找不到交配紀錄，ID: " + id);
        return breedingRecordRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("找不到交配紀錄，ID: " + id));
    }

    /**
     * 軟刪除交配記錄。
     *
     * @param id 交配記錄 ID
     * @throws ResourceNotFoundException 找不到對應記錄時
     */
    @Transactional
    public void delete(Long id) {
        int affected = breedingRecordRepository.softDelete(id);
        if (affected == 0) throw new ResourceNotFoundException("找不到交配紀錄，ID: " + id);
    }

    private void validateEggCounts(BreedingRecordDTO dto) {
        if (dto.getSurvivalCount() != null && dto.getEggCount() != null
                && dto.getSurvivalCount() > dto.getEggCount()) {
            throw new BusinessException("成功存活數不能大於生蛋數");
        }
    }

    private BreedingRecord toEntity(BreedingRecordDTO dto) {
        BreedingRecord r = new BreedingRecord();
        r.setMaleSnakeId(dto.getMaleSnakeId());
        r.setFemaleSnakeId(dto.getFemaleSnakeId());
        r.setBreedingStartDate(dto.getBreedingStartDate());
        r.setBreedingEndDate(dto.getBreedingEndDate());
        r.setBatchCode(dto.getBatchCode());
        r.setEggLayingDate(dto.getEggLayingDate());
        r.setHatchingDate(dto.getHatchingDate());
        r.setEggCount(dto.getEggCount());
        r.setSurvivalCount(dto.getSurvivalCount());
        r.setNotes(dto.getNotes());
        return r;
    }

    private BreedingRecordDTO toDTO(BreedingRecord r) {
        BreedingRecordDTO dto = new BreedingRecordDTO();
        dto.setId(r.getId());
        dto.setMaleSnakeId(r.getMaleSnakeId());
        dto.setFemaleSnakeId(r.getFemaleSnakeId());
        dto.setBreedingStartDate(r.getBreedingStartDate());
        dto.setBreedingEndDate(r.getBreedingEndDate());
        dto.setBatchCode(r.getBatchCode());
        dto.setEggLayingDate(r.getEggLayingDate());
        dto.setHatchingDate(r.getHatchingDate());
        dto.setEggCount(r.getEggCount());
        dto.setSurvivalCount(r.getSurvivalCount());
        dto.setNotes(r.getNotes());
        dto.setMaleSnakeCode(r.getMaleSnakeCode());
        dto.setFemaleSnakeCode(r.getFemaleSnakeCode());
        return dto;
    }

}
