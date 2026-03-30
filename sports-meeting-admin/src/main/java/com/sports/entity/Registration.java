package com.sports.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("registration")
public class Registration {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long eventId;
    private LocalDateTime registrationTime;
    private String status; // PENDING/CONFIRMED/CANCELLED
    private String remarks;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}