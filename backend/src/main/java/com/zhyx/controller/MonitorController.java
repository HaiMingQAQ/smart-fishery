package com.zhyx.controller;

import com.zhyx.common.Result;
import com.zhyx.entity.FishBox;
import com.zhyx.entity.WaterQuality;
import com.zhyx.security.SecurityUtil;
import com.zhyx.service.FishBoxService;
import com.zhyx.service.WaterQualityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/monitor")
public class MonitorController {

    @Autowired
    private FishBoxService fishBoxService;

    @Autowired
    private WaterQualityService waterQualityService;

    @GetMapping("/boxes")
    public Result<List<Map<String, Object>>> getBoxesWithStatus() {
        List<FishBox> boxes;
        // 养殖员只能看到自己负责的网箱
        if (SecurityUtil.isBreeder()) {
            String myBoxId = SecurityUtil.getCurrentUserBoxId();
            if (myBoxId != null && !myBoxId.isEmpty()) {
                boxes = fishBoxService.list().stream()
                        .filter(b -> myBoxId.equals(b.getBoxId()))
                        .collect(Collectors.toList());
            } else {
                boxes = new ArrayList<>();
            }
        } else {
            boxes = fishBoxService.list();
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (FishBox box : boxes) {
            Map<String, Object> map = new HashMap<>();
            map.put("box", box);
            map.put("latestWaterQuality", waterQualityService.getLatestByBoxId(box.getBoxId()));
            resultList.add(map);
        }
        return Result.success(resultList);
    }

    @PostMapping("/boxes")
    public Result<String> createBox(@RequestBody FishBox box) {
        if (box.getBoxId() == null || box.getBoxId().isEmpty()) {
            return Result.error("网箱ID不能为空");
        }
        if (fishBoxService.getById(box.getBoxId()) != null) {
            return Result.error("网箱ID已存在");
        }
        box.setOnline(false);
        box.setCreateTime(LocalDateTime.now());
        fishBoxService.save(box);
        return Result.success("网箱创建成功");
    }

    @PutMapping("/boxes/{boxId}")
    public Result<String> updateBox(@PathVariable String boxId, @RequestBody FishBox box) {
        FishBox existing = fishBoxService.getById(boxId);
        if (existing == null) {
            return Result.error("网箱不存在");
        }
        box.setBoxId(boxId);
        fishBoxService.updateById(box);
        return Result.success("网箱信息已更新");
    }

    @DeleteMapping("/boxes/{boxId}")
    public Result<String> deleteBox(@PathVariable String boxId) {
        if (fishBoxService.getById(boxId) == null) {
            return Result.error("网箱不存在");
        }
        fishBoxService.removeById(boxId);
        return Result.success("网箱已删除");
    }

    @PutMapping("/boxes/{boxId}/online")
    public Result<String> toggleOnline(@PathVariable String boxId, @RequestBody Map<String, Boolean> params) {
        FishBox box = fishBoxService.getById(boxId);
        if (box == null) {
            return Result.error("网箱不存在");
        }
        box.setOnline(params.getOrDefault("online", false));
        fishBoxService.updateById(box);
        return Result.success("状态已更新");
    }

    @PostMapping("/control/oxygen")
    public Result<String> controlOxygenMachine(@RequestBody Map<String, String> params) {
        String boxId = params.get("boxId");
        String action = params.get("action"); // "open" or "close"
        // 模拟下发 MQTT 指令
        return Result.success("增氧机指令已下发：" + action);
    }
}
