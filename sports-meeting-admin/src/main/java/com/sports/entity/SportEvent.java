package com.sports.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@TableName("sport_event")
public class SportEvent {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String eventType; // TRACK/FIELD
    private String gender; // MALE/FEMALE/MIXED
    private String unit; // 秒/米/厘米
    private Integer maxParticipants;
    private String location;
    private LocalDate eventDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status; // PENDING/RUNNING/FINISHED

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}