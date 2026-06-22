package com.zhyx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("fish_box")
public class FishBox {
    @TableId(type = IdType.INPUT)
    private String boxId;
    private String boxName;
    private String area;
    private Boolean online;
    private LocalDateTime createTime;
}
