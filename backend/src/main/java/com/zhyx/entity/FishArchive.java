package com.zhyx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("fish_archive")
public class FishArchive {
    @TableId(type = IdType.INPUT)
    private String fishId;
    private String batchId;
    private String boxId;
    private LocalDateTime inTime;
    private String size;
    private LocalDateTime outTime;
    private String status;
}
