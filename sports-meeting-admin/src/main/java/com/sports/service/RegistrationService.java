package com.sports.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sports.dto.PageDTO;
import com.sports.entity.Registration;
import com.sports.entity.SportEvent;
import com.sports.entity.User;
import com.sports.mapper.EventMapper;
import com.sports.mapper.RegistrationMapper;
import com.sports.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RegistrationService {

    @Autowired
    private RegistrationMapper registrationMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private EventMapper eventMapper;

    public PageDTO<Map<String, Object>> getMyRegistrations(Long userId, Integer page, Integer pageSize, String status) {
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getUserId, userId);
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(Registration::getStatus, status);
        }
        wrapper.orderByDesc(Registration::getRegistrationTime);

        Page<Registration> pagination = new Page<>(page, pageSize);
        Page<Registration> result = registrationMapper.selectPage(pagination, wrapper);

        // 填充用户和项目信息
        List<Long> userIds = result.getRecords().stream().map(Registration::getUserId).distinct().toList();
        List<Long> eventIds = result.getRecords().stream().map(Registration::getEventId).distinct().toList();

        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        Map<Long, SportEvent> eventMap = eventMapper.selectBatchIds(eventIds).stream()
                .collect(Collectors.toMap(SportEvent::getId, e -> e));

        List<Map<String, Object>> list = result.getRecords().stream().map(reg -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", reg.getId());
            map.put("userId", reg.getUserId());
            map.put("eventId", reg.getEventId());
            map.put("status", reg.getStatus());
            map.put("registrationTime", reg.getRegistrationTime());

            User user = userMap.get(reg.getUserId());
            if (user != null) {
                map.put("userName", user.getName());
                map.put("studentId", user.getStudentId());
                map.put("department", user.getDepartment());
            }

            SportEvent event = eventMap.get(reg.getEventId());
            if (event != null) {
                map.put("eventName", event.getName());
                map.put("eventType", event.getEventType());
                map.put("gender", event.getGender());
                map.put("genderText", getGenderText(event.getGender()));
            }
            return map;
        }).collect(Collectors.toList());

        return PageDTO.of(list, result.getTotal(), page, pageSize);
    }

    public PageDTO<Map<String, Object>> getRegistrationList(Integer page, Integer pageSize, String status, Long eventId) {
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(Registration::getStatus, status);
        }
        if (eventId != null) {
            wrapper.eq(Registration::getEventId, eventId);
        }
        wrapper.orderByDesc(Registration::getRegistrationTime);

        Page<Registration> pagination = new Page<>(page, pageSize);
        Page<Registration> result = registrationMapper.selectPage(pagination, wrapper);

        // 填充信息
        List<Long> userIds = result.getRecords().stream().map(Registration::getUserId).distinct().toList();
        List<Long> eventIds = result.getRecords().stream().map(Registration::getEventId).distinct().toList();

        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        Map<Long, SportEvent> eventMap = eventMapper.selectBatchIds(eventIds).stream()
                .collect(Collectors.toMap(SportEvent::getId, e -> e));

        List<Map<String, Object>> list = result.getRecords().stream().map(reg -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", reg.getId());
            map.put("userId", reg.getUserId());
            map.put("eventId", reg.getEventId());
            map.put("status", reg.getStatus());
            map.put("registrationTime", reg.getRegistrationTime());

            User user = userMap.get(reg.getUserId());
            if (user != null) {
                map.put("userName", user.getName());
                map.put("studentId", user.getStudentId());
                map.put("department", user.getDepartment());
            }

            SportEvent event = eventMap.get(reg.getEventId());
            if (event != null) {
                map.put("eventName", event.getName());
                map.put("eventType", event.getEventType());
                map.put("unit", event.getUnit());
            }
            return map;
        }).collect(Collectors.toList());

        return PageDTO.of(list, result.getTotal(), page, pageSize);
    }

    public void createRegistration(Long userId, Long eventId) {
        // 检查是否已报名
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getUserId, userId);
        wrapper.eq(Registration::getEventId, eventId);
        long count = registrationMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RuntimeException("您已报名该项目");
        }

        Registration registration = new Registration();
        registration.setUserId(userId);
        registration.setEventId(eventId);
        registration.setRegistrationTime(LocalDateTime.now());
        registration.setStatus("PENDING");
        registrationMapper.insert(registration);
    }

    public void cancelRegistration(Long id, Long userId) {
        Registration registration = registrationMapper.selectById(id);
        if (registration == null) {
            throw new RuntimeException("报名记录不存在");
        }
        if (!registration.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作");
        }
        registration.setStatus("CANCELLED");
        registrationMapper.updateById(registration);
    }

    public void approveRegistration(Long id, String status) {
        Registration registration = registrationMapper.selectById(id);
        if (registration != null) {
            registration.setStatus(status);
            registrationMapper.updateById(registration);
        }
    }

    private String getGenderText(String gender) {
        return switch (gender) {
            case "MALE" -> "男子";
            case "FEMALE" -> "女子";
            case "MIXED" -> "混合";
            default -> gender;
        };
    }
}