package com.zhyx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhyx.common.Result;
import com.zhyx.entity.FeedRecord;
import com.zhyx.entity.WaterQuality;
import com.zhyx.security.SecurityUtil;
import com.zhyx.service.FeedRecordService;
import com.zhyx.service.WaterQualityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/feed")
public class FeedController {

    @Autowired
    private FeedRecordService feedRecordService;

    @Autowired
    private WaterQualityService waterQualityService;

    @PostMapping("/record")
    public Result<String> addRecord(@RequestBody FeedRecord record) {
        SecurityUtil.checkBoxAccess(record.getBoxId());
        record.setFeedId(UUID.randomUUID().toString());
        record.setFeedTime(LocalDateTime.now());
        if (record.getSuggestNum() == null) {
            record.setSuggestNum(calcRecommend(record.getBoxId()));
        }
        feedRecordService.save(record);
        return Result.success("投喂记录保存成功");
    }

    @GetMapping("/list/{boxId}")
    public Result<List<FeedRecord>> getRecordsByBox(@PathVariable String boxId) {
        SecurityUtil.checkBoxAccess(boxId);
        LambdaQueryWrapper<FeedRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FeedRecord::getBoxId, boxId).orderByDesc(FeedRecord::getFeedTime);
        return Result.success(feedRecordService.list(wrapper));
    }

    @GetMapping("/recommend/{boxId}")
    public Result<BigDecimal> getRecommend(@PathVariable String boxId) {
        SecurityUtil.checkBoxAccess(boxId);
        return Result.success(calcRecommend(boxId));
    }

    private BigDecimal calcRecommend(String boxId) {
        WaterQuality wq = waterQualityService.getLatestByBoxId(boxId);
        // 基于水温的简单推荐算法：水温每升高1℃，投喂量增加2kg，基准25℃对应50kg
        if (wq != null && wq.getTemp() != null) {
            double temp = wq.getTemp().doubleValue();
            double recommend = 50.0 + (temp - 25.0) * 2.0;
            recommend = Math.max(10.0, Math.min(recommend, 120.0));
            return BigDecimal.valueOf(recommend).setScale(1, RoundingMode.HALF_UP);
        }
        return new BigDecimal("50.0");
    }
}
