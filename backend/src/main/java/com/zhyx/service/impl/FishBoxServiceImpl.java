package com.zhyx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhyx.entity.FishBox;
import com.zhyx.mapper.FishBoxMapper;
import com.zhyx.service.FishBoxService;
import org.springframework.stereotype.Service;

@Service
public class FishBoxServiceImpl extends ServiceImpl<FishBoxMapper, FishBox> implements FishBoxService {
}
