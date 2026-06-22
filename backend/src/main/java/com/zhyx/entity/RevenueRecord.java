package com.zhyx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("revenue_record")
public class RevenueRecord {
    @TableId(type = IdType.INPUT)
    private String revenueId;
    private String boxId;
    private Integer fishCount;
    private BigDecimal weightKg;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private LocalDate recordDate;
    private LocalDateTime createTime;
}
