package com.sports.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sports.dto.PageDTO;
import com.sports.entity.Registration;
import com.sports.entity.Score;
import com.sports.entity.SportEvent;
import com.sports.entity.User;
import com.sports.mapper.EventMapper;
import com.sports.mapper.RegistrationMapper;
import com.sports.mapper.ScoreMapper;
import com.sports.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScoreService {

    @Autowired
    private ScoreMapper scoreMapper;
    @Autowired
    private RegistrationMapper registrationMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private EventMapper eventMapper;

    public PageDTO<Map<String, Object>> getScoreList(Integer page, Integer pageSize, String status, Long eventId) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getStatus, "CONFIRMED");
        if (eventId != null) {
            wrapper.eq(Score::getEventId, eventId);
        }
        wrapper.orderByAsc(Score::getRank);

        Page<Score> pagination = new Page<>(page, pageSize);
        Page<Score> result = scoreMapper.selectPage(pagination, wrapper);

        return PageDTO.of(result.getRecords(), result.getTotal(), page, pageSize);
    }

    public List<Map<String, Object>> getEventRanking(Long eventId) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getEventId, eventId);
        wrapper.eq(Score::getStatus, "CONFIRMED");
        wrapper.orderByAsc(Score::getRank);

        List<Score> scores = scoreMapper.selectList(wrapper);
        List<Long> registrationIds = scores.stream().map(Score::getRegistrationId).collect(Collectors.toList());
        List<Long> userIds = scores.stream().map(Score::getRegistrationId)
                .flatMap(id -> {
                    Registration r = registrationMapper.selectById(id);
                    return r != null ? java.util.stream.Stream.of(r.getUserId()) : java.util.stream.Stream.empty();
                }).collect(Collectors.toList());

        Map<Long, User> userMap = userMapper.selectBatchIds(new HashSet<>(userIds)).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return scores.stream().map(score -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", score.getId());
            map.put("result", score.getResult());
            map.put("rank", score.getRank());

            Registration reg = registrationMapper.selectById(score.getRegistrationId());
            if (reg != null) {
                User user = userMap.get(reg.getUserId());
                if (user != null) {
                    map.put("name", user.getName());
                    map.put("department", user.getDepartment());
                    map.put("studentId", user.getStudentId());
                }
            }
            return map;
        }).collect(Collectors.toList());
    }

    public PageDTO<Map<String, Object>> getMyScores(Long userId, Integer page, Integer pageSize) {
        // 查找该用户的所有报名
        LambdaQueryWrapper<Registration> rw = new LambdaQueryWrapper<>();
        rw.eq(Registration::getUserId, userId);
        List<Registration> registrations = registrationMapper.selectList(rw);

        if (registrations.isEmpty()) {
            return PageDTO.of(Collections.emptyList(), 0L, page, pageSize);
        }

        List<Long> regIds = registrations.stream().map(Registration::getId).collect(Collectors.toList());
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Score::getRegistrationId, regIds);
        wrapper.eq(Score::getStatus, "CONFIRMED");

        Page<Score> pagination = new Page<>(page, pageSize);
        Page<Score> result = scoreMapper.selectPage(pagination, wrapper);

        Map<Long, Registration> regMap = registrations.stream()
                .collect(Collectors.toMap(Registration::getId, r -> r));
        Map<Long, SportEvent> eventMap = eventMapper.selectBatchIds(
                registrations.stream().map(Registration::getEventId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(SportEvent::getId, e -> e));

        List<Map<String, Object>> list = result.getRecords().stream().map(score -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", score.getId());
            map.put("result", score.getResult());
            map.put("rank", score.getRank());

            Registration reg = regMap.get(score.getRegistrationId());
            if (reg != null) {
                map.put("eventId", reg.getEventId());
                SportEvent event = eventMap.get(reg.getEventId());
                if (event != null) {
                    map.put("eventName", event.getName());
                    map.put("unit", event.getUnit());
                    map.put("eventDate", event.getEventDate());
                }
            }
            return map;
        }).collect(Collectors.toList());

        return PageDTO.of(list, result.getTotal(), page, pageSize);
    }

    public void createScore(Long registrationId, Long eventId, Long judgeId, BigDecimal result, Integer rank) {
        Score score = new Score();
        score.setRegistrationId(registrationId);
        score.setEventId(eventId);
        score.setJudgeId(judgeId);
        score.setResult(result);
        score.setRank(rank);
        score.setRecordTime(LocalDateTime.now());
        score.setStatus("CONFIRMED");
        scoreMapper.insert(score);
    }

    public void updateScore(Score score) {
        scoreMapper.updateById(score);
    }

    public List<Map<String, Object>> getMedalRank() {
        // 统计各院系奖牌数
        List<User> students = userMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getRole, "STUDENT"));
        Map<String, String> deptMap = students.stream().collect(Collectors.toMap(User::getId::toString, User::getDepartment, (a, b) -> a));

        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getStatus, "CONFIRMED");
        List<Score> scores = scoreMapper.selectList(wrapper);

        Map<String, Map<String, Integer>> medalMap = new HashMap<>();

        for (Score score : scores) {
            Registration reg = registrationMapper.selectById(score.getRegistrationId());
            if (reg == null) continue;

            User user = userMapper.selectById(reg.getUserId());
            if (user == null || user.getDepartment() == null) continue;

            String dept = user.getDepartment();
            medalMap.computeIfAbsent(dept, k -> new HashMap<>()).merge("gold", score.getRank() == 1 ? 1 : 0, Integer::sum);
            medalMap.computeIfAbsent(dept, k -> new HashMap<>()).merge("silver", score.getRank() == 2 ? 1 : 0, Integer::sum);
            medalMap.computeIfAbsent(dept, k -> new HashMap<>()).merge("bronze", score.getRank() == 3 ? 1 : 0, Integer::sum);
        }

        return medalMap.entrySet().stream().map(entry -> {
            Map<String, Object> map = new HashMap<>();
            map.put("department", entry.getKey());
            map.put("gold", entry.getValue().getOrDefault("gold", 0));
            map.put("silver", entry.getValue().getOrDefault("silver", 0));
            map.put("bronze", entry.getValue().getOrDefault("bronze", 0));
            int total = (int) map.get("gold") * 5 + (int) map.get("silver") * 3 + (int) map.get("bronze") * 1;
            map.put("total", total);
            return map;
        }).sorted((a, b) -> (int) b.get("total") - (int) a.get("total")).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getTeamScoreRank() {
        return getMedalRank();
    }
}