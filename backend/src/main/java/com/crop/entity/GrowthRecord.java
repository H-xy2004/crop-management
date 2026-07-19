package com.crop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("growth_record")
public class GrowthRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fieldId;
    private String crop;
    private String stage;
    private BigDecimal height;
    private String leafColor;
    private Integer soilHumidity;
    private String fertilizer;
    private String irrigation;
    private String note;
    private LocalDate recordDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
