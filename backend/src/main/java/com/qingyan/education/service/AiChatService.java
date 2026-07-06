package com.qingyan.education.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingyan.education.entity.KnowledgePoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiChatService {

    @Value("${qwen.api-key}")
    private String apiKey;

    @Value("${qwen.model}")
    private String model;

    @Value("${qwen.base-url}")
    private String baseUrl;

    @Autowired
    private KnowledgePointService knowledgePointService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String chat(String userMessage, Long userId) {
        // 如果API Key还是占位符，返回提示
        if (apiKey == null || apiKey.contains("your-api-key")) {
            return "【系统提示】千问API尚未配置。请联系管理员在 application.yml 中设置 qwen.api-key。";
        }

        try {
            // 1. 从知识库中匹配相关知识点作为上下文
            String knowledgeContext = buildKnowledgeContext(userMessage);

            // 2. 构建system prompt，约束AI基于知识库回答
            String systemPrompt = "你是一位专业的四六级英语辅导老师。你的回答必须严格基于以下知识库内容，如果知识库中没有相关信息，请明确告知学生：\"我暂时没有找到对应的知识点，建议你先学习相关章节的内容。\"\n\n知识库内容：\n" + knowledgeContext;

            // 3. 构建请求体（OpenAI兼容格式）
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", Arrays.asList(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)
            ));
            requestBody.put("temperature", 0.3);
            requestBody.put("max_tokens", 1500);

            // 4. 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // 5. 调用千问API
            ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, entity, String.class);

            // 6. 解析响应
            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    return choices.get(0).path("message").path("content").asText("抱歉，暂时无法回答。");
                }
            }
            return "抱歉，AI服务暂时无法响应，请稍后重试。";

        } catch (Exception e) {
            System.out.println("千问API调用失败: " + e.getMessage());
            e.printStackTrace();
            return "抱歉，AI服务调用失败: " + e.getMessage();
        }
    }

    private String buildKnowledgeContext(String userMessage) {
        try {
            // 获取所有已发布的知识点
            List<KnowledgePoint> allKnowledge = knowledgePointService.getTeacherAllKnowledgePoints();
            if (allKnowledge == null || allKnowledge.isEmpty()) {
                return "（当前知识库为空）";
            }

            StringBuilder context = new StringBuilder();
            int count = 0;

            for (KnowledgePoint kp : allKnowledge) {
                // 简单关键词匹配：如果知识点名称或内容包含用户问题的关键词
                if (isRelevant(kp, userMessage)) {
                    context.append("【").append(kp.getPointName()).append("】\n")
                           .append(kp.getContent()).append("\n\n");
                    count++;
                    if (count >= 5) break; // 最多取5个相关知识点
                }
            }

            // 如果没匹配到，取最新的3个知识点作为通用参考
            if (count == 0) {
                context.append("（未找到直接相关知识点，以下是最新的知识点供参考）\n\n");
                for (int i = 0; i < Math.min(3, allKnowledge.size()); i++) {
                    KnowledgePoint kp = allKnowledge.get(i);
                    context.append("【").append(kp.getPointName()).append("】\n")
                           .append(kp.getContent()).append("\n\n");
                }
            }

            return context.toString();
        } catch (Exception e) {
            return "（知识库加载失败）";
        }
    }

    private boolean isRelevant(KnowledgePoint kp, String message) {
        String lowerMsg = message.toLowerCase();
        String pointName = kp.getPointName() != null ? kp.getPointName().toLowerCase() : "";
        String content = kp.getContent() != null ? kp.getContent().toLowerCase() : "";
        String chapter = kp.getChapter() != null ? kp.getChapter().toLowerCase() : "";

        // 提取用户问题中的关键词（长度>=2的字符）
        List<String> keywords = extractKeywords(lowerMsg);

        for (String kw : keywords) {
            if (pointName.contains(kw) || content.contains(kw) || chapter.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private List<String> extractKeywords(String text) {
        // 简单分词：去掉标点，按空格分割，保留长度>=2的词
        String cleaned = text.replaceAll("[\\p{P}\\s]", " ").trim();
        String[] tokens = cleaned.split("\\s+");
        List<String> keywords = new ArrayList<>();
        for (String token : tokens) {
            if (token.length() >= 2) {
                keywords.add(token);
            }
        }
        return keywords;
    }
}
