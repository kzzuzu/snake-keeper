package com.snakekeeper.service;

import com.snakekeeper.dto.SpeciesDTO;
import com.snakekeeper.entity.Species;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.SpeciesJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 品種服務
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SpeciesService {

    private final SpeciesJdbcRepository speciesRepository;

    /**
     * 查詢所有品種
     */
    @Cacheable(value = "species", key = "'all'")
    @Transactional(readOnly = true)
    public List<SpeciesDTO> getAllSpecies() {
        log.info("查詢所有品種");
        return speciesRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根據 ID 查詢品種
     */
    @Cacheable(value = "species", key = "'id:' + #id")
    @Transactional(readOnly = true)
    public SpeciesDTO getSpeciesById(Integer id) {
        log.info("查詢品種 ID={}", id);
        return speciesRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("找不到品種，ID: " + id));
    }

    /**
     * Entity 轉 DTO
     */
    private SpeciesDTO toDTO(Species species) {
        SpeciesDTO dto = new SpeciesDTO();
        dto.setId(species.getId());
        dto.setCode(species.getCode());
        dto.setNameZh(species.getNameZh());
        dto.setNameEn(species.getNameEn());
        return dto;
    }

}

