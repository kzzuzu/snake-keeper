package com.snakekeeper.service;

import com.snakekeeper.dto.SnakeDTO;
import com.snakekeeper.entity.Snake;
import com.snakekeeper.repository.SnakeJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 蛇隻管理服務 (JDBC 版本)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SnakeService {

    private final SnakeJdbcRepository snakeRepository;

    public List<SnakeDTO> getAllSnakes() {
        log.info("查詢所有蛇隻資料");
        List<Snake> snakes = snakeRepository.findAll();
        log.info("查詢到的蛇隻數量: {}", snakes.size());
        return snakes.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * 查詢所有蛇隻代號（包含已刪除的）
     */
    public List<String> getAllCodes() {
        log.info("查詢所有蛇隻代號（包含已刪除的）");
        List<String> codes = snakeRepository.findAllCodes();
        log.info("查詢到的代號數量: {}", codes.size());
        return codes;
    }

    public SnakeDTO getSnakeById(Long id) {
        Snake snake = snakeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到蛇隻資料，ID: " + id));
        return convertToDTO(snake);
    }

    public SnakeDTO getSnakeByCode(String code) {
        Snake snake = snakeRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("找不到蛇隻資料，代號: " + code));
        return convertToDTO(snake);
    }

    public SnakeDTO createSnake(SnakeDTO snakeDTO) {
        log.info("新增蛇隻: {}", snakeDTO.getCode());
        if (snakeRepository.existsByCode(snakeDTO.getCode())) {
            throw new RuntimeException("蛇代號已存在: " + snakeDTO.getCode());
        }
        snakeDTO.setStudioId(1); // 暫時寫死，之後改成從登入使用者取得
        Snake snake = convertToEntity(snakeDTO);
        Snake saved = snakeRepository.save(snake);
        return snakeRepository.findById(saved.getId())
                .map(this::convertToDTO)
                .orElse(convertToDTO(saved));
    }

    public SnakeDTO updateSnake(Long id, SnakeDTO snakeDTO) {
        log.info("更新蛇隻，ID: {}", id);
        Snake existing = snakeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到蛇隻資料，ID: " + id));
        if (!existing.getCode().equals(snakeDTO.getCode()) && snakeRepository.existsByCode(snakeDTO.getCode())) {
            throw new RuntimeException("蛇代號已存在: " + snakeDTO.getCode());
        }
        BeanUtils.copyProperties(snakeDTO, existing, "id", "speciesName", "createdAt", "updatedAt", "deletedAt");
        Snake updated = snakeRepository.save(existing);
        return snakeRepository.findById(updated.getId())
                .map(this::convertToDTO)
                .orElse(convertToDTO(updated));
    }

    public void deleteSnake(Long id) {
        log.info("刪除蛇隻，ID: {}", id);
        snakeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到蛇隻資料，ID: " + id));
        snakeRepository.deleteById(id);
    }

    public List<SnakeDTO> searchSnakes(String keyword) {
        log.info("搜尋蛇隻，關鍵字: {}", keyword);
        String kw = keyword.toLowerCase();
        return snakeRepository.findAll().stream()
                .filter(s ->
                    s.getCode().toLowerCase().contains(kw) ||
                    (s.getSpeciesName() != null && s.getSpeciesName().contains(keyword)) ||
                    (s.getMorphZh() != null && s.getMorphZh().contains(keyword)) ||
                    (s.getMorphEn() != null && s.getMorphEn().toLowerCase().contains(kw))
                )
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private SnakeDTO convertToDTO(Snake snake) {
        SnakeDTO dto = new SnakeDTO();
        BeanUtils.copyProperties(snake, dto);
        return dto;
    }

    private Snake convertToEntity(SnakeDTO dto) {
        Snake snake = new Snake();
        BeanUtils.copyProperties(dto, snake);
        return snake;
    }
}
