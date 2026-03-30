package com.sports.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("score")
public class Score {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long registrationId;
    private Long eventId;
    private Long judgeId;
    private BigDecimal result;
    private Integer rank;
    private LocalDateTime recordTime;
    private String status; // PENDING/CONFIRMED

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}