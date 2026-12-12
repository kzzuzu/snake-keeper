package com.snakekeeper.service;

import com.snakekeeper.dto.PageResponse;
import com.snakekeeper.dto.SnakeDTO;
import com.snakekeeper.entity.Snake;
import com.snakekeeper.exception.BusinessException;
import com.snakekeeper.exception.DuplicateResourceException;
import com.snakekeeper.exception.ResourceNotFoundException;
import com.snakekeeper.repository.OrderItemJdbcRepository;
import com.snakekeeper.repository.SnakeJdbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 蛇隻管理服務 (JDBC 版本)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SnakeService {

    private final SnakeJdbcRepository snakeRepository;
    private final OrderItemJdbcRepository orderItemRepository;

    /**
     * 分頁查詢蛇隻列表。
     *
     * @param page 頁碼（從 0 開始）
     * @param size 每頁筆數
     * @return 分頁結果，包含蛇隻列表與總筆數
     */
    @Transactional(readOnly = true)
    public PageResponse<SnakeDTO> getAllSnakes(int page, int size) {
        return getAllSnakes(page, size, null);
    }

    /**
     * 分頁查詢蛇隻列表，可依狀態篩選（例如在庫頁面查 IN_STOCK + SICK）。
     *
     * @param statuses 狀態清單，null 或空清單代表不篩選
     */
    @Transactional(readOnly = true)
    public PageResponse<SnakeDTO> getAllSnakes(int page, int size, List<String> statuses) {
        log.info("查詢蛇隻資料，page={}, size={}, statuses={}", page, size, statuses);
        int offset = page * size;
        List<Snake> snakes = snakeRepository.findPage(offset, size, statuses);

        List<Long> snakeIds = snakes.stream().map(Snake::getId).collect(Collectors.toList());
        Map<Long, Snake> lastFeedMap = snakeRepository.findLastFeedBySnakeIds(snakeIds);
        snakes.forEach(s -> {
            Snake lastFeed = lastFeedMap.get(s.getId());
            if (lastFeed != null) {
                s.setLastFedFeederNames(lastFeed.getLastFedFeederNames());
                s.setLastFedFeederSummary(lastFeed.getLastFedFeederSummary());
                s.setLastFedFeederProductId(lastFeed.getLastFedFeederProductId());
            }
        });

        List<SnakeDTO> content = snakes.stream().map(this::convertToDTO).collect(Collectors.toList());
        long total = snakeRepository.count(statuses);
        return new PageResponse<>(content, page, size, total);
    }

    /**
     * 查詢所有蛇隻代號（包含已刪除的）
     */
    @Cacheable(value = "snakes", key = "'codes'")
    @Transactional(readOnly = true)
    public List<String> getAllCodes() {
        log.info("查詢所有蛇隻代號（包含已刪除的）");
        List<String> codes = snakeRepository.findAllCodes();
        log.info("查詢到的代號數量: {}", codes.size());
        return codes;
    }

    /**
     * 依代號查詢蛇隻資料。
     *
     * @param code 蛇隻代號
     * @return 對應的蛇隻 DTO
     * @throws ResourceNotFoundException 找不到對應代號的蛇隻時
     */
    @Cacheable(value = "snakes", key = "'code:' + #code")
    @Transactional(readOnly = true)
    public SnakeDTO getSnakeByCode(String code) {
        Snake snake = snakeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("找不到蛇隻資料，代號: " + code));
        return convertToDTO(snake);
    }

    /**
     * 新增蛇隻。
     *
     * @param snakeDTO 蛇隻資料
     * @return 新增後的蛇隻 DTO（含系統產生的 ID）
     * @throws DuplicateResourceException 蛇隻代號已存在時
     * @throws BusinessException 日期邏輯驗證失敗時
     */
    @Caching(evict = {
        @CacheEvict(value = "snakes",  allEntries = true),
        @CacheEvict(value = "finance", allEntries = true)
    })
    @Transactional
    public SnakeDTO createSnake(SnakeDTO snakeDTO) {
        log.info("新增蛇隻: {}", snakeDTO.getCode());
        if (snakeRepository.existsByCode(snakeDTO.getCode())) {
            throw new DuplicateResourceException("蛇代號已存在: " + snakeDTO.getCode());
        }
        validateDates(snakeDTO);
        snakeDTO.setStudioId(1); // 暫時寫死，目前只有一間工作室
        Snake snake = convertToEntity(snakeDTO);
        Snake saved = snakeRepository.save(snake);
        Snake reloaded = snakeRepository.findById(saved.getId()).orElse(saved);
        normalizeCustomFeedInterval(reloaded);
        return convertToDTO(reloaded);
    }

    /**
     * 更新蛇隻資料。
     *
     * @param id 蛇隻 ID
     * @param snakeDTO 更新後的蛇隻資料
     * @return 更新後的蛇隻 DTO
     * @throws ResourceNotFoundException 找不到對應 ID 的蛇隻時
     * @throws DuplicateResourceException 新代號與其他蛇隻衝突時
     * @throws BusinessException 有效訂單存在而試圖變更狀態，或日期邏輯驗證失敗時
     */
    @Caching(evict = {
        @CacheEvict(value = "snakes",  allEntries = true),
        @CacheEvict(value = "finance", allEntries = true)
    })
    @Transactional
    public SnakeDTO updateSnake(Long id, SnakeDTO snakeDTO) {
        log.info("更新蛇隻，ID: {}", id);
        Snake existing = snakeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("找不到蛇隻資料，ID: " + id));
        if (!existing.getCode().equals(snakeDTO.getCode()) && snakeRepository.existsByCode(snakeDTO.getCode())) {
            throw new DuplicateResourceException("蛇代號已存在: " + snakeDTO.getCode());
        }
        if ("SOLD".equals(existing.getStatus()) && !"SOLD".equals(snakeDTO.getStatus())) {
            orderItemRepository.findSaleBySnakeId(id).ifPresent(sale ->  {
                throw new BusinessException(
                    "此蛇隻目前有有效訂單（訂單 #" + sale.orderId + "），請透過退貨流程處理，不可直接修改狀態");
            });
        }
        validateDates(snakeDTO);
        Integer oldInterval = existing.getFeedIntervalDays();
        LocalDate oldNextFeedDate = existing.getNextFeedDate();

        BeanUtils.copyProperties(snakeDTO, existing, "id", "speciesName", "createdAt", "updatedAt", "deletedAt");
        Snake updated = snakeRepository.save(existing);
        Snake reloaded = snakeRepository.findById(updated.getId()).orElse(updated);
        normalizeCustomFeedInterval(reloaded);

        // 生效週期改變（修改自訂週期，或品種／階段／性別改變導致品種預設改變）時，
        // 下次餵食日期重算為「上次進食日期＋新週期」；同一次存檔有手動修改下次餵食日期時，以手動值為準
        Integer newInterval = reloaded.getFeedIntervalDays();
        boolean intervalChanged = !Objects.equals(oldInterval, newInterval);
        boolean nextFeedDateEdited = !Objects.equals(oldNextFeedDate, snakeDTO.getNextFeedDate());
        if (intervalChanged && !nextFeedDateEdited && newInterval != null && reloaded.getLastFedDate() != null) {
            LocalDate recalculated = reloaded.getLastFedDate().plusDays(newInterval);
            snakeRepository.updateNextFeedDate(reloaded.getId(), recalculated);
            reloaded.setNextFeedDate(recalculated);
            log.info("餵食週期由 {} 改為 {}，下次餵食日期重算為 {}", oldInterval, newInterval, recalculated);
        }
        return convertToDTO(reloaded);
    }

    /**
     * 自訂週期等於品種預設時改存空白（視為用品種預設），之後換階段才會自動跟著變。
     * 生效週期不變，所以不影響下次餵食日期。
     */
    private void normalizeCustomFeedInterval(Snake snake) {
        Integer custom = snake.getCustomFeedIntervalDays();
        if (custom != null && custom.equals(snake.getDefaultFeedIntervalDays())) {
            snakeRepository.updateCustomFeedInterval(snake.getId(), null);
            snake.setCustomFeedIntervalDays(null);
            log.info("蛇隻 ID={} 自訂週期 {} 天等於品種預設，改為沿用品種預設", snake.getId(), custom);
        }
    }

    /**
     * 驗證蛇隻相關日期邏輯：
     * 1. 離場日期不得早於到場日期
     * 2. 父代出生日期必須早於當前蛇隻出生日期
     * 3. 母代出生日期必須早於當前蛇隻出生日期
     * 4. 同時填寫出生日期與出生年時，兩者的年份須一致
     *
     * @param dto 蛇隻資料
     * @throws BusinessException 任一日期驗證失敗時
     */
    private void validateDates(SnakeDTO dto) {
        // 4. 出生日期與出生年一致性
        if (dto.getBirthDate() != null && dto.getBirthYear() != null && !dto.getBirthYear().isBlank()) {
            String yearFromDate = String.format("%02d", dto.getBirthDate().getYear() % 100);
            if (!yearFromDate.equals(dto.getBirthYear())) {
                throw new BusinessException(
                        "出生年（" + dto.getBirthYear() + "）與出生日期中的年份（" + yearFromDate + "）不一致，請確認");
            }
        }

        // 1. 離場日期 >= 到場日期
        if (dto.getDepartureDate() != null && dto.getArrivalDate() != null) {
            if (dto.getDepartureDate().isBefore(dto.getArrivalDate())) {
                throw new BusinessException("離場日期（" + dto.getDepartureDate() + "）不能早於到場日期（" + dto.getArrivalDate() + "）");
            }
        }

        // 2. 父代出生日期必須早於當前蛇隻出生日期
        if (dto.getFatherId() != null && dto.getBirthDate() != null) {
            Snake father = snakeRepository.findById(dto.getFatherId())
                    .orElseThrow(() -> new ResourceNotFoundException("找不到父代蛇隻，ID: " + dto.getFatherId()));
            if (father.getBirthDate() != null && !father.getBirthDate().isBefore(dto.getBirthDate())) {
                throw new BusinessException(
                        "父代（" + father.getCode() + "）出生日期（" + father.getBirthDate() +
                                "）必須早於當前蛇隻出生日期（" + dto.getBirthDate() + "）");
            }
        }

        // 3. 母代出生日期必須早於當前蛇隻出生日期
        if (dto.getMotherId() != null && dto.getBirthDate() != null) {
            Snake mother = snakeRepository.findById(dto.getMotherId())
                    .orElseThrow(() -> new ResourceNotFoundException("找不到母代蛇隻，ID: " + dto.getMotherId()));
            if (mother.getBirthDate() != null && !mother.getBirthDate().isBefore(dto.getBirthDate())) {
                throw new BusinessException(
                        "母代（" + mother.getCode() + "）出生日期（" + mother.getBirthDate() +
                                "）必須早於當前蛇隻出生日期（" + dto.getBirthDate() + "）");
            }
        }
    }

    /**
     * 軟刪除蛇隻。
     *
     * @param id 蛇隻 ID
     * @throws ResourceNotFoundException 找不到對應 ID 的蛇隻時
     */
    @Caching(evict = {
        @CacheEvict(value = "snakes",  allEntries = true),
        @CacheEvict(value = "finance", allEntries = true)
    })
    @Transactional
    public void deleteSnake(Long id) {
        log.info("刪除蛇隻，ID: {}", id);
        snakeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("找不到蛇隻資料，ID: " + id));
        snakeRepository.deleteById(id);
    }

    private SnakeDTO convertToDTO(Snake snake) {
        SnakeDTO dto = new SnakeDTO();
        BeanUtils.copyProperties(snake, dto);

        // 轉換中文標籤
        dto.setGenderLabel(convertGenderLabel(snake.getGender()));
        dto.setGrowthStageLabel(convertGrowthStageLabel(snake.getGrowthStage()));
        dto.setSourceLabel(convertSourceLabel(snake.getSource()));
        dto.setStatusLabel(convertStatusLabel(snake.getStatus()));

        return dto;
    }

    /**
     * 性別轉換
     */
    private String convertGenderLabel(String gender) {
        if (gender == null) return "";
        return switch (gender) {
            case "M" -> "公";
            case "F" -> "母";
            default -> gender;
        };
    }

    private String convertGrowthStageLabel(String growthStage) {
        if (growthStage == null) return "";
        return switch (growthStage) {
            case "JUVENILE"  -> "幼體";
            case "SUB_ADULT" -> "亞成";
            case "ADULT"     -> "成體";
            case "BREEDER"   -> "繁殖";
            default          -> growthStage;
        };
    }

    private String convertSourceLabel(String source) {
        if (source == null) return "";
        return switch (source) {
            case "SELF_BRED" -> "自繁";
            case "VENDOR"    -> "廠商";
            case "EXCHANGE"  -> "交換";
            default          -> source;
        };
    }

    private String convertStatusLabel(String status) {
        if (status == null) return "";
        return switch (status) {
            case "IN_STOCK" -> "在庫";
            case "DEAD"     -> "死亡";
            case "SICK"     -> "生病";
            case "SOLD"     -> "售出";
            default         -> status;
        };
    }

    private Snake convertToEntity(SnakeDTO dto) {
        Snake snake = new Snake();
        BeanUtils.copyProperties(dto, snake);
        return snake;
    }
}
