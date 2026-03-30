package com.sports.controller;

import com.sports.dto.PageDTO;
import com.sports.dto.Result;
import com.sports.entity.Score;
import com.sports.service.ScoreService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/score")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    @GetMapping("/list")
    public Result<?> getScoreList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long eventId) {
        return Result.success(scoreService.getScoreList(page, pageSize, status, eventId));
    }

    @GetMapping("/ranking/{eventId}")
    public Result<?> getEventRanking(@PathVariable Long eventId) {
        return Result.success(scoreService.getEventRanking(eventId));
    }

    @GetMapping("/my")
    public Result<?> getMyScores(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(scoreService.getMyScores(userId, page, pageSize));
    }

    @PostMapping
    public Result<?> createScore(HttpServletRequest request, @RequestBody Map<String, Object> data) {
        Long judgeId = (Long) request.getAttribute("userId");
        scoreService.createScore(
                ((Number) data.get("registrationId")).longValue(),
                ((Number) data.get("eventId")).longValue(),
                judgeId,
                new BigDecimal(data.get("result").toString()),
                ((Number) data.get("rank")).intValue()
        );
        return Result.success();
    }

    @PutMapping
    public Result<?> updateScore(@RequestBody Score score) {
        scoreService.updateScore(score);
        return Result.success();
    }

    @GetMapping("/medal-rank")
    public Result<?> getMedalRank() {
        return Result.success(scoreService.getMedalRank());
    }

    @GetMapping("/team-rank")
    public Result<?> getTeamScoreRank() {
        return Result.success(scoreService.getTeamScoreRank());
    }
}