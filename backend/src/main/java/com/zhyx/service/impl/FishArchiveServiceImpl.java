package com.zhyx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhyx.entity.FishArchive;
import com.zhyx.mapper.FishArchiveMapper;
import com.zhyx.service.FishArchiveService;
import org.springframework.stereotype.Service;

@Service
public class FishArchiveServiceImpl extends ServiceImpl<FishArchiveMapper, FishArchive> implements FishArchiveService {
}
