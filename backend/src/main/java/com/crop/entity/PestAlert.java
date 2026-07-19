package com.crop.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pest_alert")
public class PestAlert {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fieldId;
    private String crop;
    private String symptom;
    private String imageUrl;
    private String severity;
    private String status;
    private String reporter;
    private String progress;
    private LocalDate reportDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
