package com.zhyx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhyx.entity.RevenueRecord;
import com.zhyx.mapper.RevenueRecordMapper;
import com.zhyx.service.RevenueRecordService;
import org.springframework.stereotype.Service;

@Service
public class RevenueRecordServiceImpl extends ServiceImpl<RevenueRecordMapper, RevenueRecord> implements RevenueRecordService {
}
