package com.qingyan.education.controller;

import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.service.AiChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/course-assistant")
public class CourseAssistantController {

    @Autowired
    private AiChatService aiChatService;

    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@RequestBody Map<String, String> params) {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }
        if (role != 0) {
            return Result.error(403, "无权限访问，仅学生可使用");
        }

        String message = params.get("message");
        String courseTitle = params.get("courseTitle");
        String courseDescription = params.get("courseDescription");

        if (message == null || message.trim().isEmpty()) {
            return Result.error(400, "消息内容不能为空");
        }

        String reply = aiChatService.courseAssistant(message.trim(), courseTitle, courseDescription);

        Map<String, Object> result = new HashMap<>();
        result.put("reply", reply);
        return Result.success(result);
    }
}
