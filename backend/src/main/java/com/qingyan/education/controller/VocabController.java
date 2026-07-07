package com.qingyan.education.controller;

import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.VocabWord;
import com.qingyan.education.service.VocabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/vocab")
public class VocabController {

    @Autowired
    private VocabService vocabService;

    @GetMapping("/list")
    public Result<List<VocabWord>> getWordsByDifficulty(@RequestParam(defaultValue = "1") int difficulty) {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }
        if (role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        List<VocabWord> list = vocabService.getWordsByDifficulty(difficulty);
        return Result.success(list);
    }

    @PostMapping("/generate")
    public Result<Map<String, Object>> generateWords(
            @RequestParam(defaultValue = "1") int difficulty,
            @RequestParam(defaultValue = "20") int count) {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }
        if (role != 0) {
            return Result.error(403, "无权限访问，仅学生可操作");
        }

        Map<String, Object> result = vocabService.generateAndSaveWords(difficulty, count);
        return Result.success(result);
    }

    @PutMapping("/mark")
    public Result<Map<String, Object>> markWordStatus(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }
        if (role != 0) {
            return Result.error(403, "无权限访问，仅学生可操作");
        }

        Long userId;
        try {
            userId = Long.valueOf(UserContext.getUserId());
        } catch (Exception e) {
            return Result.error(403, "用户信息异常");
        }

        Long wordId = ((Number) params.get("wordId")).longValue();
        Integer status = ((Number) params.get("status")).intValue();

        Map<String, Object> result = vocabService.markWordStatus(userId, wordId, status);
        return Result.success(result);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getVocabStats() {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }
        if (role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        Long userId;
        try {
            userId = Long.valueOf(UserContext.getUserId());
        } catch (Exception e) {
            return Result.error(403, "用户信息异常");
        }

        Map<String, Object> stats = vocabService.getVocabStats(userId);
        return Result.success(stats);
    }

    @GetMapping("/learning")
    public Result<List<VocabWord>> getLearningList(@RequestParam(defaultValue = "1") int difficulty) {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }
        if (role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        Long userId;
        try {
            userId = Long.valueOf(UserContext.getUserId());
        } catch (Exception e) {
            return Result.error(403, "用户信息异常");
        }

        List<VocabWord> list = vocabService.getLearningList(userId, difficulty);
        return Result.success(list);
    }
}
