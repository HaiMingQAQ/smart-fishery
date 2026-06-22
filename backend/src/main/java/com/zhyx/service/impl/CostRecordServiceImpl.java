package com.zhyx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhyx.entity.CostRecord;
import com.zhyx.mapper.CostRecordMapper;
import com.zhyx.service.CostRecordService;
import org.springframework.stereotype.Service;

@Service
public class CostRecordServiceImpl extends ServiceImpl<CostRecordMapper, CostRecord> implements CostRecordService {
}
