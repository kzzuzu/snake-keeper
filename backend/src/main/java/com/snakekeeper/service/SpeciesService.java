package com.snakekeeper.service;

import com.snakekeeper.dto.SpeciesDTO;
import com.snakekeeper.entity.Species;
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

