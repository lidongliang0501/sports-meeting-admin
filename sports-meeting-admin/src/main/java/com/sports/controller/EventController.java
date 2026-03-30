package com.sports.controller;

import com.sports.dto.PageDTO;
import com.sports.dto.Result;
import com.sports.entity.Score;
import com.sports.entity.SportEvent;
import com.sports.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/event")
public class EventController {

    @Autowired
    private EventService eventService;

    @GetMapping("/list")
    public Result<?> getEventList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String keyword) {
        return Result.success(eventService.getEventList(page, pageSize, eventType, gender, keyword));
    }

    @GetMapping("/{id}")
    public Result<?> getEventDetail(@PathVariable Long id) {
        return Result.success(eventService.getEventDetail(id));
    }

    @PostMapping
    public Result<?> addEvent(@RequestBody SportEvent event) {
        eventService.addEvent(event);
        return Result.success();
    }

    @PutMapping
    public Result<?> updateEvent(@RequestBody SportEvent event) {
        eventService.updateEvent(event);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return Result.success();
    }

    @GetMapping("/types")
    public Result<?> getEventTypes() {
        return Result.success(java.util.List.of(
            java.util.Map.of("text", "径赛", "value", "TRACK"),
            java.util.Map.of("text", "田赛", "value", "FIELD")
        ));
    }

    @GetMapping("/ranking/{id}")
    public Result<?> getEventRanking(@PathVariable Long id) {
        return Result.success(eventService.getEventRanking(id));
    }
}