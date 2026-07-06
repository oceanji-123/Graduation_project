package com.qingyan.education.controller;

import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.service.UserKnowledgeRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/study-record")
public class StudyRecordController {

    @Autowired
    private UserKnowledgeRecordService userKnowledgeRecordService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        Long userId = Long.valueOf(UserContext.getUserId());
        Map<String, Object> overview = userKnowledgeRecordService.getStudyOverview(userId);
        return Result.success(overview);
    }

    @GetMapping("/subject-stats")
    public Result<List<Map<String, Object>>> getSubjectStats() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        Long userId = Long.valueOf(UserContext.getUserId());
        List<Map<String, Object>> stats = userKnowledgeRecordService.getSubjectStats(userId);
        return Result.success(stats);
    }

    @GetMapping("/weak-points")
    public Result<List<Map<String, Object>>> getWeakPoints() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        Long userId = Long.valueOf(UserContext.getUserId());
        List<Map<String, Object>> weakPoints = userKnowledgeRecordService.getWeakPoints(userId);
        return Result.success(weakPoints);
    }
}
