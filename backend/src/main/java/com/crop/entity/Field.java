package com.crop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("field")
public class Field {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String location;
    private BigDecimal area;
    private String soilType;
    private String crop;
    private String stage;
    private String note;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
