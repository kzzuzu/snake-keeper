package com.snakekeeper.service;

import com.snakekeeper.dto.StudioDTO;
import com.snakekeeper.entity.Studio;
import com.snakekeeper.repository.StudioJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 工作室業務邏輯層
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudioService {

    private final StudioJdbcRepository studioRepository;

    /**
     * 查詢所有工作室
     */
    @Cacheable(value = "studios", key = "'all'")
    @Transactional(readOnly = true)
    public List<StudioDTO> getAllStudios() {
        List<Studio> studios = studioRepository.findAll();
        return studios.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 實體轉 DTO
     */
    private StudioDTO toDTO(Studio studio) {
        StudioDTO dto = new StudioDTO();
        dto.setId(studio.getId());
        dto.setName(studio.getName());
        return dto;
    }

}

