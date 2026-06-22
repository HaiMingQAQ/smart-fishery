package com.zhyx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhyx.entity.WaterQuality;
import com.zhyx.mapper.WaterQualityMapper;
import com.zhyx.service.WaterQualityService;
import org.springframework.stereotype.Service;

@Service
public class WaterQualityServiceImpl extends ServiceImpl<WaterQualityMapper, WaterQuality> implements WaterQualityService {
    @Override
    public WaterQuality getLatestByBoxId(String boxId) {
        LambdaQueryWrapper<WaterQuality> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WaterQuality::getBoxId, boxId)
               .orderByDesc(WaterQuality::getCollectTime)
               .last("LIMIT 1");
        return this.getOne(wrapper);
    }
}
