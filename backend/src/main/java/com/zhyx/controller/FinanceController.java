package com.zhyx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhyx.common.Result;
import com.zhyx.entity.CostRecord;
import com.zhyx.entity.RevenueRecord;
import com.zhyx.service.CostRecordService;
import com.zhyx.service.RevenueRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    @Autowired
    private CostRecordService costRecordService;

    @Autowired
    private RevenueRecordService revenueRecordService;

    // ====== 成本记录 ======

    @GetMapping("/cost/list")
    public Result<List<CostRecord>> listCosts(
            @RequestParam(required = false) String boxId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<CostRecord> wrapper = new LambdaQueryWrapper<>();
        if (boxId != null && !boxId.isEmpty()) wrapper.eq(CostRecord::getBoxId, boxId);
        if (category != null && !category.isEmpty()) wrapper.eq(CostRecord::getCategory, category);
        if (startDate != null && !startDate.isEmpty()) wrapper.ge(CostRecord::getRecordDate, LocalDate.parse(startDate));
        if (endDate != null && !endDate.isEmpty()) wrapper.le(CostRecord::getRecordDate, LocalDate.parse(endDate));
        wrapper.orderByDesc(CostRecord::getRecordDate);
        return Result.success(costRecordService.list(wrapper));
    }

    @PostMapping("/cost/add")
    public Result<String> addCost(@RequestBody CostRecord record) {
        record.setCostId(UUID.randomUUID().toString());
        record.setCreateTime(java.time.LocalDateTime.now());
        costRecordService.save(record);
        return Result.success("成本记录添加成功");
    }

    @DeleteMapping("/cost/{costId}")
    public Result<String> deleteCost(@PathVariable String costId) {
        costRecordService.removeById(costId);
        return Result.success("删除成功");
    }

    // ====== 收入记录 ======

    @GetMapping("/revenue/list")
    public Result<List<RevenueRecord>> listRevenues(
            @RequestParam(required = false) String boxId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<RevenueRecord> wrapper = new LambdaQueryWrapper<>();
        if (boxId != null && !boxId.isEmpty()) wrapper.eq(RevenueRecord::getBoxId, boxId);
        if (startDate != null && !startDate.isEmpty()) wrapper.ge(RevenueRecord::getRecordDate, LocalDate.parse(startDate));
        if (endDate != null && !endDate.isEmpty()) wrapper.le(RevenueRecord::getRecordDate, LocalDate.parse(endDate));
        wrapper.orderByDesc(RevenueRecord::getRecordDate);
        return Result.success(revenueRecordService.list(wrapper));
    }

    @PostMapping("/revenue/add")
    public Result<String> addRevenue(@RequestBody RevenueRecord record) {
        record.setRevenueId(UUID.randomUUID().toString());
        record.setCreateTime(java.time.LocalDateTime.now());
        revenueRecordService.save(record);
        return Result.success("收入记录添加成功");
    }

    @DeleteMapping("/revenue/{revenueId}")
    public Result<String> deleteRevenue(@PathVariable String revenueId) {
        revenueRecordService.removeById(revenueId);
        return Result.success("删除成功");
    }

    // ====== 统计汇总 ======

    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary() {
        List<CostRecord> costs = costRecordService.list();
        List<RevenueRecord> revenues = revenueRecordService.list();

        java.math.BigDecimal totalCost = costs.stream()
                .map(CostRecord::getAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        java.math.BigDecimal totalRevenue = revenues.stream()
                .map(RevenueRecord::getTotalAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        java.math.BigDecimal profit = totalRevenue.subtract(totalCost);
        double profitRate = totalCost.doubleValue() > 0
                ? (profit.doubleValue() / totalCost.doubleValue()) * 100
                : 0;

        // 按类别汇总成本
        Map<String, java.math.BigDecimal> categoryMap = new HashMap<>();
        for (CostRecord c : costs) {
            categoryMap.merge(c.getCategory(), c.getAmount(), java.math.BigDecimal::add);
        }

        // 按月份汇总收支
        Map<String, Map<String, java.math.BigDecimal>> monthlyMap = new HashMap<>();
        for (CostRecord c : costs) {
            String month = c.getRecordDate().toString().substring(0, 7);
            monthlyMap.computeIfAbsent(month, k -> new HashMap<>())
                    .merge("cost", c.getAmount(), java.math.BigDecimal::add);
        }
        for (RevenueRecord r : revenues) {
            String month = r.getRecordDate().toString().substring(0, 7);
            monthlyMap.computeIfAbsent(month, k -> new HashMap<>())
                    .merge("revenue", r.getTotalAmount(), java.math.BigDecimal::add);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalCost", totalCost);
        result.put("totalRevenue", totalRevenue);
        result.put("profit", profit);
        result.put("profitRate", Math.round(profitRate * 10.0) / 10.0);
        result.put("costByCategory", categoryMap);
        result.put("monthlyData", monthlyMap);
        result.put("costCount", costs.size());
        result.put("revenueCount", revenues.size());
        return Result.success(result);
    }
}
