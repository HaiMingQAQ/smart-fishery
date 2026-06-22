package com.zhyx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhyx.entity.WaterQuality;

public interface WaterQualityService extends IService<WaterQuality> {
    WaterQuality getLatestByBoxId(String boxId);
}
