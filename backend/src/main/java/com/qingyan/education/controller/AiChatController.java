package com.qingyan.education.controller;

import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.service.AiChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@RequestBody Map<String, String> params) {
        Integer role = UserContext.getRole();
        if (role == null) {
            return Result.error(403, "请先登录");
        }

        String message = params.get("message");
        if (message == null || message.trim().isEmpty()) {
            return Result.error(400, "消息内容不能为空");
        }

        Long userId = null;
        try {
            userId = Long.valueOf(UserContext.getUserId());
        } catch (Exception ignored) {}

        String reply = aiChatService.chat(message.trim(), userId);

        Map<String, Object> result = new HashMap<>();
        result.put("reply", reply);
        return Result.success(result);
    }
}
