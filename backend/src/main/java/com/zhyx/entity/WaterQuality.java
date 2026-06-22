package com.zhyx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("water_quality")
public class WaterQuality {
    @TableId(type = IdType.INPUT)
    private String dataId;
    private String boxId;
    private BigDecimal oxygen;
    private BigDecimal temp;
    private BigDecimal ph;
    private LocalDateTime collectTime;
}
