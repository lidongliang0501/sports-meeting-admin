package com.sports.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sports.dto.PageDTO;
import com.sports.entity.Registration;
import com.sports.entity.Score;
import com.sports.entity.SportEvent;
import com.sports.mapper.RegistrationMapper;
import com.sports.mapper.ScoreMapper;
import com.sports.mapper.SportEventMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    @Autowired
    private SportEventMapper eventMapper;
    @Autowired
    private RegistrationMapper registrationMapper;
    @Autowired
    private ScoreMapper scoreMapper;

    public PageDTO<SportEvent> getEventList(Integer page, Integer pageSize, String eventType, String gender, String keyword) {
        LambdaQueryWrapper<SportEvent> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(eventType)) {
            wrapper.eq(SportEvent::getEventType, eventType);
        }
        if (StrUtil.isNotBlank(gender)) {
            wrapper.eq(SportEvent::getGender, gender);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(SportEvent::getName, keyword);
        }
        wrapper.orderByAsc(SportEvent::getEventDate, SportEvent::getStartTime);

        Page<SportEvent> pagination = new Page<>(page, pageSize);
        Page<SportEvent> result = eventMapper.selectPage(pagination, wrapper);

        // 填充已报名人数
        result.getRecords().forEach(event -> {
            LambdaQueryWrapper<Registration> rw = new LambdaQueryWrapper<>();
            rw.eq(Registration::getEventId, event.getId());
            event.setMaxParticipants((int) registrationMapper.selectCount(rw));
        });

        return PageDTO.of(result.getRecords(), result.getTotal(), page, pageSize);
    }

    public SportEvent getEventDetail(Long id) {
        SportEvent event = eventMapper.selectById(id);
        if (event != null) {
            LambdaQueryWrapper<Registration> rw = new LambdaQueryWrapper<>();
            rw.eq(Registration::getEventId, id);
            event.setMaxParticipants((int) registrationMapper.selectCount(rw));
        }
        return event;
    }

    public void addEvent(SportEvent event) {
        if (StrUtil.isBlank(event.getStatus())) {
            event.setStatus("PENDING");
        }
        eventMapper.insert(event);
    }

    public void updateEvent(SportEvent event) {
        eventMapper.updateById(event);
    }

    public void deleteEvent(Long id) {
        eventMapper.deleteById(id);
    }

    public List<Score> getEventRanking(Long eventId) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getEventId, eventId);
        wrapper.orderByAsc(Score::getRank);
        return scoreMapper.selectList(wrapper);
    }
}