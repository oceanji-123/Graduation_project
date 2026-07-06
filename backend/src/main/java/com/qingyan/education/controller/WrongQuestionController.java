package com.qingyan.education.controller;

import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.service.UserWrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wrong-question")
public class WrongQuestionController {

    @Autowired
    private UserWrongQuestionService userWrongQuestionService;

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getWrongQuestions() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        Long userId = Long.valueOf(UserContext.getUserId());
        List<Map<String, Object>> list = userWrongQuestionService.getWrongQuestions(userId);
        return Result.success(list);
    }

    @PostMapping("/review")
    public Result<Map<String, Object>> markAsReviewed(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可操作");
        }

        Long id = ((Number) params.get("id")).longValue();
        boolean success = userWrongQuestionService.markAsReviewed(id);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "标记复习成功");
            return Result.success(result);
        } else {
            return Result.error("标记失败");
        }
    }
}
