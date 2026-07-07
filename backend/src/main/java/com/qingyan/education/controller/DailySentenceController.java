package com.qingyan.education.controller;

import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.DailySentence;
import com.qingyan.education.service.DailySentenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/daily-sentence")
public class DailySentenceController {

    @Autowired
    private DailySentenceService dailySentenceService;

    @GetMapping("/today")
    public Result<Map<String, Object>> getTodaySentence() {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }
        if (role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        Map<String, Object> result = dailySentenceService.getTodaySentence();
        return Result.success(result);
    }

    @GetMapping("/history")
    public Result<List<DailySentence>> getHistory(@RequestParam(defaultValue = "10") int limit) {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }
        if (role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        List<DailySentence> list = dailySentenceService.getHistory(limit);
        return Result.success(list);
    }

    @PostMapping("/generate")
    public Result<Map<String, Object>> generateSentence(@RequestParam(defaultValue = "2") int difficulty) {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }
        if (role != 0) {
            return Result.error(403, "无权限访问，仅学生可操作");
        }

        Map<String, Object> result = dailySentenceService.generateAndSaveSentence(difficulty);
        return Result.success(result);
    }
}
