package com.zhyx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhyx.common.Result;
import com.zhyx.entity.*;
import com.zhyx.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/trace")
public class TraceController {

    @Autowired
    private FishArchiveService fishArchiveService;

    @Autowired
    private FishBoxService fishBoxService;

    @Autowired
    private RevenueRecordService revenueRecordService;

    @Autowired
    private WaterQualityService waterQualityService;

    @Autowired
    private FeedRecordService feedRecordService;

    @PostMapping("/batch/create")
    public Result<String> createBatch(@RequestBody Map<String, Object> params) {
        String batchId = (String) params.get("batchId");
        String boxId   = (String) params.get("boxId");
        String size    = (String) params.get("size");

        if (batchId == null || batchId.isEmpty()) return Result.error("批次号不能为空");
        if (boxId   == null || boxId.isEmpty())   return Result.error("网箱ID不能为空");

        // 兼容 Jackson 将 JSON 数字反序列化为 Integer 或 Long
        Object countObj = params.get("count");
        int count = 10;
        if (countObj instanceof Number) {
            count = ((Number) countObj).intValue();
        }
        if (count <= 0 || count > 500) return Result.error("数量须在 1~500 之间");

        // 校验网箱是否存在
        if (fishBoxService.getById(boxId) == null) {
            return Result.error("网箱不存在：" + boxId);
        }

        // 校验批次号是否重复
        long existed = fishArchiveService.count(
            new LambdaQueryWrapper<FishArchive>().eq(FishArchive::getBatchId, batchId)
        );
        if (existed > 0) return Result.error("批次号已存在，请更换批次号");

        List<FishArchive> list = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            FishArchive fish = new FishArchive();
            fish.setFishId(batchId + "-" + String.format("%03d", i));
            fish.setBatchId(batchId);
            fish.setBoxId(boxId);
            fish.setInTime(LocalDateTime.now());
            fish.setSize(size);
            fish.setStatus("养殖中");
            list.add(fish);
        }
        fishArchiveService.saveBatch(list);
        return Result.success("批次创建成功，共生成 " + count + " 条鱼档案");
    }

    @GetMapping("/fish/{fishId}")
    public Result<FishArchive> getFishDetails(@PathVariable String fishId) {
        FishArchive fish = fishArchiveService.getById(fishId);
        if (fish != null) return Result.success(fish);
        return Result.error("未找到该鱼档案");
    }

    @GetMapping("/list")
    public Result<List<FishArchive>> listFish(@RequestParam(required = false) String batchId,
                                              @RequestParam(required = false) String fishId,
                                              @RequestParam(required = false) String status) {
        LambdaQueryWrapper<FishArchive> wrapper = new LambdaQueryWrapper<>();
        if (batchId != null && !batchId.isEmpty()) wrapper.eq(FishArchive::getBatchId, batchId);
        if (fishId  != null && !fishId.isEmpty())  wrapper.like(FishArchive::getFishId, fishId);
        if (status  != null && !status.isEmpty())  wrapper.eq(FishArchive::getStatus, status);
        return Result.success(fishArchiveService.list(wrapper));
    }

    @PostMapping("/out")
    public Result<String> outStorage(@RequestBody Map<String, String> params) {
        String fishId = params.get("fishId");
        FishArchive fish = fishArchiveService.getById(fishId);
        if (fish != null) {
            fish.setStatus("已出栏");
            fish.setOutTime(LocalDateTime.now());
            fishArchiveService.updateById(fish);
            return Result.success("出栏登记成功");
        }
        return Result.error("未找到该鱼档案");
    }

    @PostMapping("/batch/out")
    public Result<String> batchOutStorage(@RequestBody Map<String, List<String>> params) {
        List<String> fishIds = params.get("fishIds");
        if (fishIds == null || fishIds.isEmpty()) {
            return Result.error("请选择要出栏的鱼");
        }
        int count = 0;
        for (String fishId : fishIds) {
            FishArchive fish = fishArchiveService.getById(fishId);
            if (fish != null && "养殖中".equals(fish.getStatus())) {
                fish.setStatus("已出栏");
                fish.setOutTime(LocalDateTime.now());
                fishArchiveService.updateById(fish);
                count++;
            }
        }
        return Result.success("批量出栏成功，共处理 " + count + " 条鱼");
    }

    @PostMapping("/sell")
    public Result<String> sellFish(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<String> fishIds = (List<String>) params.get("fishIds");
        if (fishIds == null || fishIds.isEmpty()) return Result.error("请选择要出栏的鱼");

        Object weightObj = params.get("weightKg");
        Object priceObj = params.get("unitPrice");
        Object countObj = params.get("fishCount");
        java.math.BigDecimal weightKg = weightObj instanceof Number
                ? new java.math.BigDecimal(weightObj.toString()) : java.math.BigDecimal.ZERO;
        java.math.BigDecimal unitPrice = priceObj instanceof Number
                ? new java.math.BigDecimal(priceObj.toString()) : java.math.BigDecimal.ZERO;
        int fishCount = countObj instanceof Number ? ((Number) countObj).intValue() : fishIds.size();

        java.math.BigDecimal totalAmount = weightKg.multiply(unitPrice);

        // 1. 更新鱼状态为已出栏
        String boxId = null;
        int updated = 0;
        for (String fishId : fishIds) {
            FishArchive fish = fishArchiveService.getById(fishId);
            if (fish != null && "养殖中".equals(fish.getStatus())) {
                fish.setStatus("已出栏");
                fish.setOutTime(LocalDateTime.now());
                fishArchiveService.updateById(fish);
                if (boxId == null) boxId = fish.getBoxId();
                updated++;
            }
        }

        // 2. 自动创建收入记录
        RevenueRecord revenue = new RevenueRecord();
        revenue.setRevenueId(java.util.UUID.randomUUID().toString());
        revenue.setBoxId(boxId);
        revenue.setFishCount(fishCount);
        revenue.setWeightKg(weightKg);
        revenue.setUnitPrice(unitPrice);
        revenue.setTotalAmount(totalAmount);
        revenue.setRecordDate(java.time.LocalDate.now());
        revenue.setCreateTime(LocalDateTime.now());
        revenueRecordService.save(revenue);

        return Result.success("出栏成功 " + updated + " 条，已自动计入收入 ¥" + totalAmount);
    }

    /**
     * Public trace endpoint — no authentication required.
     * Returns real data from the database only, filtered by the fish's farming period.
     */
    @GetMapping("/public/{fishId}")
    public Result<TracePublicDTO> publicTrace(@PathVariable String fishId) {
        FishArchive fish = fishArchiveService.getById(fishId);
        if (fish == null) {
            return Result.error("未找到该鱼档案");
        }

        TracePublicDTO dto = new TracePublicDTO();
        dto.setFishId(fish.getFishId());
        dto.setBatchId(fish.getBatchId());
        dto.setBoxId(fish.getBoxId());
        dto.setSize(fish.getSize());
        dto.setStatus(fish.getStatus());
        dto.setInTime(fish.getInTime());
        dto.setOutTime(fish.getOutTime());
        dto.setFarmingDays(fish.getInTime() != null
                ? ChronoUnit.DAYS.between(fish.getInTime().toLocalDate(),
                      fish.getOutTime() != null ? fish.getOutTime().toLocalDate() : java.time.LocalDate.now())
                : 0);

        // If inTime is null, return empty records (not all historical data)
        if (fish.getInTime() == null) {
            dto.setWaterQualityRecords(new ArrayList<>());
            dto.setFeedRecords(new ArrayList<>());
            return Result.success(dto);
        }

        java.time.LocalDateTime startTime = fish.getInTime();
        java.time.LocalDateTime endTime = fish.getOutTime() != null ? fish.getOutTime() : java.time.LocalDateTime.now();

        // Water quality records from the same box, within the farming period
        List<WaterQuality> wqList = waterQualityService.list(
            new LambdaQueryWrapper<WaterQuality>()
                .eq(WaterQuality::getBoxId, fish.getBoxId())
                .ge(WaterQuality::getCollectTime, startTime)
                .le(WaterQuality::getCollectTime, endTime)
                .orderByAsc(WaterQuality::getCollectTime)
        );
        dto.setWaterQualityRecords(wqList.stream().map(wq -> {
            TracePublicDTO.WaterQualityEvent e = new TracePublicDTO.WaterQualityEvent();
            e.setTime(wq.getCollectTime());
            e.setOxygen(wq.getOxygen() != null ? wq.getOxygen().doubleValue() : null);
            e.setTemp(wq.getTemp() != null ? wq.getTemp().doubleValue() : null);
            e.setPh(wq.getPh() != null ? wq.getPh().doubleValue() : null);
            return e;
        }).collect(Collectors.toList()));

        // Feed records from the same box, within the farming period
        List<FeedRecord> feedList = feedRecordService.list(
            new LambdaQueryWrapper<FeedRecord>()
                .eq(FeedRecord::getBoxId, fish.getBoxId())
                .ge(FeedRecord::getFeedTime, startTime)
                .le(FeedRecord::getFeedTime, endTime)
                .orderByAsc(FeedRecord::getFeedTime)
        );
        dto.setFeedRecords(feedList.stream().map(fr -> {
            TracePublicDTO.FeedEvent e = new TracePublicDTO.FeedEvent();
            e.setTime(fr.getFeedTime());
            e.setFeedNum(fr.getFeedNum() != null ? fr.getFeedNum().doubleValue() : null);
            e.setSuggestNum(fr.getSuggestNum() != null ? fr.getSuggestNum().doubleValue() : null);
            return e;
        }).collect(Collectors.toList()));

        return Result.success(dto);
    }
}
