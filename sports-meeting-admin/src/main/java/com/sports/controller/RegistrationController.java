package com.sports.controller;

import com.sports.dto.PageDTO;
import com.sports.dto.Result;
import com.sports.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/registration")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @GetMapping("/my")
    public Result<?> getMyRegistrations(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(registrationService.getMyRegistrations(userId, page, pageSize, status));
    }

    @GetMapping("/list")
    public Result<?> getRegistrationList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long eventId) {
        return Result.success(registrationService.getRegistrationList(page, pageSize, status, eventId));
    }

    @PostMapping
    public Result<?> createRegistration(HttpServletRequest request, @RequestBody Map<String, Long> data) {
        Long userId = (Long) request.getAttribute("userId");
        registrationService.createRegistration(userId, data.get("eventId"));
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> cancelRegistration(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        registrationService.cancelRegistration(id, userId);
        return Result.success();
    }

    @PutMapping("/{id}/approve")
    public Result<?> approveRegistration(@PathVariable Long id, @RequestBody Map<String, String> data) {
        registrationService.approveRegistration(id, data.get("status"));
        return Result.success();
    }
}