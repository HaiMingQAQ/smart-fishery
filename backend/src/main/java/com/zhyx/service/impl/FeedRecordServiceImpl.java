package com.zhyx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhyx.entity.FeedRecord;
import com.zhyx.mapper.FeedRecordMapper;
import com.zhyx.service.FeedRecordService;
import org.springframework.stereotype.Service;

@Service
public class FeedRecordServiceImpl extends ServiceImpl<FeedRecordMapper, FeedRecord> implements FeedRecordService {
}
