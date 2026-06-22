package com.zhyx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("feed_record")
public class FeedRecord {
    @TableId(type = IdType.INPUT)
    private String feedId;
    private String boxId;
    private BigDecimal feedNum;
    private BigDecimal suggestNum;
    private LocalDateTime feedTime;
}
