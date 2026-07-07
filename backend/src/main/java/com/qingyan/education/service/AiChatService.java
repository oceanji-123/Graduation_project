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

    @Autowired
    private StudyPlanService studyPlanService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String generateStudyPlan(String subject, String currentLevel, Integer targetScore,
                                     Double dailyHours, String weakPoints, Integer totalDays) {
        if (apiKey == null || apiKey.contains("your-api-key")) {
            return null;
        }

        try {
            String knowledgeContext = buildKnowledgeContext("考研英语" + subject + "学习计划");

            String prompt = "你是一位专业的考研英语辅导老师。请根据以下学生信息，生成一份详细的考研英语学习计划。\n\n" +
                "学生信息：\n" +
                "- 科目：" + subject + "\n" +
                "- 当前水平：" + currentLevel + "\n" +
                "- 目标分数：" + targetScore + "\n" +
                "- 每日学习时长：" + dailyHours + "小时\n" +
                "- 薄弱环节：" + (weakPoints != null ? weakPoints : "未填写") + "\n" +
                "- 备考总天数：" + totalDays + "天\n\n" +
                "要求：\n" +
                "1. 计划要具体到每天的学习任务\n" +
                "2. 包含词汇、阅读、写作、翻译、完型等各模块的分配\n" +
                "3. 针对薄弱环节重点安排\n" +
                "4. 计划要有阶段性目标（基础期、强化期、冲刺期）\n" +
                "5. 每天的任务要量化（如：背单词50个、做阅读2篇等）\n\n" +
                "请按以下JSON格式返回（只返回JSON，不要其他说明文字）：\n" +
                "{\n" +
                "  \"overview\": \"计划总述\",\n" +
                "  \"phases\": [\n" +
                "    {\"name\": \"阶段名称\", \"days\": 天数, \"focus\": \"重点内容\", \"goal\": \"阶段目标\"}\n" +
                "  ],\n" +
                "  \"dailyTasks\": [\n" +
                "    {\"day\": 1, \"date\": \"MM-dd\", \"tasks\": [\"任务1\", \"任务2\"], \"focus\": \"当日重点\", \"estimatedMinutes\": 120}\n" +
                "  ]\n" +
                "}\n\n" +
                "注意：dailyTasks 只需返回前7天的详细任务作为示例，后面用省略号表示即可。";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", Arrays.asList(
                Map.of("role", "system", "content", "你是一位专业的考研英语辅导老师。请严格按JSON格式返回学习计划。"),
                Map.of("role", "user", "content", prompt)
            ));
            requestBody.put("temperature", 0.5);
            requestBody.put("max_tokens", 2000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    return choices.get(0).path("message").path("content").asText(null);
                }
            }
            return null;
        } catch (Exception e) {
            System.out.println("AI生成学习计划失败: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public String chat(String userMessage, Long userId) {
        // 如果API Key还是占位符，返回提示
        if (apiKey == null || apiKey.contains("your-api-key")) {
            return "【系统提示】千问API尚未配置。请联系管理员在 application.yml 中设置 qwen.api-key。";
        }

        try {
            // 1. 从知识库中匹配相关知识点作为上下文
            String knowledgeContext = buildKnowledgeContext(userMessage);

            // 2. 获取学生的学习计划上下文
            String planContext = buildPlanContext(userId);

            // 3. 构建system prompt，约束AI基于知识库回答
            String systemPrompt = "你是一位专业的考研英语辅导老师。你的回答必须严格基于以下知识库内容，如果知识库中没有相关信息，请明确告知学生：\"我暂时没有找到对应的知识点，建议你先学习相关章节的内容。\"\n\n" +
                planContext +
                "\n知识库内容：\n" + knowledgeContext;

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

    private String buildPlanContext(Long userId) {
        try {
            if (userId == null || studyPlanService == null) {
                return "";
            }
            com.qingyan.education.entity.StudyPlan plan = studyPlanService.getMyLatestPlan(userId);
            if (plan == null) {
                return "";
            }
            StringBuilder ctx = new StringBuilder();
            ctx.append("【学生学习计划上下文】\n");
            ctx.append("- 科目：").append(plan.getSubject()).append("\n");
            ctx.append("- 当前水平：").append(plan.getCurrentLevel() != null ? plan.getCurrentLevel() : "未知").append("\n");
            ctx.append("- 目标分数：").append(plan.getTargetScore() != null ? plan.getTargetScore() : "未知").append("\n");
            ctx.append("- 每日学习时长：").append(plan.getDailyHours() != null ? plan.getDailyHours() : "未知").append("小时\n");
            ctx.append("- 薄弱环节：").append(plan.getWeakPoints() != null ? plan.getWeakPoints() : "无").append("\n");
            ctx.append("- 计划总述：").append(plan.getContent() != null ? plan.getContent().replace("\n", " ") : "").append("\n");
            ctx.append("\n在回答学生问题时，请结合他的学习计划和薄弱环节给出个性化建议。\n");
            return ctx.toString();
        } catch (Exception e) {
            return "";
        }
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

    /**
     * AI生成考研英语词汇
     */
    public String generateVocabWords(int difficulty, int count) {
        if (apiKey == null || apiKey.contains("your-api-key")) {
            return null;
        }
        try {
            String diffLabel = difficulty == 1 ? "基础高频" : (difficulty == 2 ? "进阶核心" : "冲刺难词");
            String prompt = "你是一位考研英语词汇专家。请生成" + count + "个考研英语" + diffLabel + "词汇。\n\n" +
                "要求：\n" +
                "1. 必须是考研英语大纲5500词范围内的词汇\n" +
                "2. 每个单词必须包含：word(单词)、phonetic(音标)、meaningCn(中文释义)、frequency(高频/中频/低频)、rootAffix(词根词缀)、exampleSentence(英文例句)、exampleCn(例句中文翻译)、synonyms(近义词，用逗号分隔)、collocation(常用搭配)\n" +
                "3. 释义要准确全面，涵盖考研常考义项\n" +
                "4. 例句要体现考研英语的典型用法\n\n" +
                "请严格按以下JSON数组格式返回（只返回JSON，不要其他说明）：\n" +
                "[{\"word\":\"abandon\",\"phonetic\":\"/əˈbændən/\",\"meaningCn\":\"v. 放弃，抛弃\",\"frequency\":\"高频\",\"rootAffix\":\"a-+ban+don\",\"exampleSentence\":\"He abandoned his plan.\",\"exampleCn\":\"他放弃了计划。\",\"synonyms\":\"give up, desert, forsake\",\"collocation\":\"abandon oneself to\"}]";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            Map<String, String> sysMsg1 = new HashMap<>();
            sysMsg1.put("role", "system");
            sysMsg1.put("content", "你是考研英语词汇专家。严格按JSON数组格式返回词汇数据。");
            Map<String, String> userMsg1 = new HashMap<>();
            userMsg1.put("role", "user");
            userMsg1.put("content", prompt);
            requestBody.put("messages", Arrays.asList(sysMsg1, userMsg1));
            requestBody.put("temperature", 0.3);
            requestBody.put("max_tokens", 4000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    return choices.get(0).path("message").path("content").asText(null);
                }
            }
            return null;
        } catch (Exception e) {
            System.out.println("AI生成词汇失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * AI生成长难句
     */
    public String generateDailySentence(int difficulty) {
        if (apiKey == null || apiKey.contains("your-api-key")) {
            return null;
        }
        try {
            String diffLabel = difficulty == 1 ? "基础" : (difficulty == 2 ? "进阶" : "冲刺");
            String prompt = "你是一位考研英语长难句分析专家。请生成一道适合考研英语" + diffLabel + "阶段的长难句。\n\n" +
                "要求：\n" +
                "1. 句子长度30-60词，包含考研英语常见的语法结构（定语从句、状语从句、非谓语动词、倒装等）\n" +
                "2. 内容可以是科技、社会、经济、教育等考研常见话题\n" +
                "3. 必须包含：sentenceEn(英文原句)、sentenceCn(中文翻译)、grammarAnalysis(详细的语法结构分析，包括主谓宾、从句拆解、关键语法点)、keyWords(关键词和生词，用逗号分隔，格式：word:释义)\n\n" +
                "请严格按以下JSON格式返回（只返回JSON，不要其他说明）：\n" +
                "{\"sentenceEn\":\"英文原句\",\"sentenceCn\":\"中文翻译\",\"grammarAnalysis\":\"语法分析\",\"keyWords\":\"word1:释义1, word2:释义2\"}";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            Map<String, String> sysMsg2 = new HashMap<>();
            sysMsg2.put("role", "system");
            sysMsg2.put("content", "你是考研英语长难句分析专家。严格按JSON格式返回。");
            Map<String, String> userMsg2 = new HashMap<>();
            userMsg2.put("role", "user");
            userMsg2.put("content", prompt);
            requestBody.put("messages", Arrays.asList(sysMsg2, userMsg2));
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    return choices.get(0).path("message").path("content").asText(null);
                }
            }
            return null;
        } catch (Exception e) {
            System.out.println("AI生成长难句失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * AI课程助手 - 基于视频课程内容回答问题
     */
    public String courseAssistant(String userMessage, String courseTitle, String courseDescription) {
        if (apiKey == null || apiKey.contains("your-api-key")) {
            return "AI服务尚未配置，请联系管理员。";
        }
        try {
            String systemPrompt = "你是一位考研英语辅导老师。学生正在观看视频课程《" + courseTitle + "》。\n" +
                "课程简介：" + (courseDescription != null ? courseDescription : "暂无") + "\n\n" +
                "请根据课程主题，耐心解答学生的问题。回答要简洁、准确、有针对性。" +
                "如果学生问的问题和课程无关，也请尽量帮助解答。";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            Map<String, String> sysMsg3 = new HashMap<>();
            sysMsg3.put("role", "system");
            sysMsg3.put("content", systemPrompt);
            Map<String, String> userMsg3 = new HashMap<>();
            userMsg3.put("role", "user");
            userMsg3.put("content", userMessage);
            requestBody.put("messages", Arrays.asList(sysMsg3, userMsg3));
            requestBody.put("temperature", 0.5);
            requestBody.put("max_tokens", 1000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    return choices.get(0).path("message").path("content").asText("抱歉，暂时无法回答。");
                }
            }
            return "抱歉，AI服务暂时无法响应。";
        } catch (Exception e) {
            return "抱歉，AI服务调用失败。";
        }
    }

    /**
     * AI生成考研英语题目
     * @param questionType 0=选择题(语法/词汇), 1=判断题
     * @param difficulty 1=简单, 2=中等, 3=困难
     * @param count 生成数量
     * @return JSON字符串
     */
    public String generateExamQuestions(Integer questionType, Integer difficulty, Integer count) {
        if (apiKey == null || apiKey.contains("your-api-key")) {
            return null;
        }
        try {
            String diffLabel = difficulty == 1 ? "简单" : (difficulty == 2 ? "中等" : "困难");
            String typeLabel = questionType == 0 ? "选择题" : "判断题";
            String contentType = questionType == 0 ? "语法或词汇辨析" : "语法判断";

            String prompt = "你是一位考研英语命题专家。请生成" + count + "道" + diffLabel + "难度的考研英语" + typeLabel + "，内容围绕" + contentType + "。\n\n" +
                "要求：\n" +
                "1. 每道题必须有明确且唯一的正确答案\n" +
                "2. 干扰项必须具有迷惑性，但不能有歧义导致多个正确答案\n" +
                "3. 题干和选项必须使用英文\n" +
                "4. 解析用中文说明为什么选这个答案\n" +
                "5. 难度标准：\n" +
                "   - 简单：基础语法、常见词汇搭配\n" +
                "   - 中等：复合句结构、近义词辨析、时态语态综合运用\n" +
                "   - 困难：长难句分析、虚拟语气、倒装、独立主格等高级语法\n\n" +
                "请严格按以下JSON数组格式返回（只返回JSON，不要其他说明）：\n" +
                "[{\"title\":\"题干英文\",\"optionA\":\"选项A\",\"optionB\":\"选项B\",\"optionC\":\"选项C\",\"optionD\":\"选项D\",\"answer\":\"A\",\"analysis\":\"中文解析\"}]\n\n" +
                "注意：\n" +
                "- answer只能是A/B/C/D中的一个\n" +
                "- 题干必须是完整的英文句子或填空\n" +
                "- 判断题也用同样的4选项格式，但A=正确，B=错误，C和D留空字符串\"\"";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            Map<String, String> sysMsg4 = new HashMap<>();
            sysMsg4.put("role", "system");
            sysMsg4.put("content", "你是考研英语命题专家。严格按JSON数组格式返回题目数据。确保每道题只有一个正确答案。");
            Map<String, String> userMsg4 = new HashMap<>();
            userMsg4.put("role", "user");
            userMsg4.put("content", prompt);
            requestBody.put("messages", Arrays.asList(sysMsg4, userMsg4));
            requestBody.put("temperature", 0.4);
            requestBody.put("max_tokens", 4000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    return choices.get(0).path("message").path("content").asText(null);
                }
            }
            return null;
        } catch (Exception e) {
            System.out.println("AI生成题目失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * AI生成考研英语阅读理解（文章+5道题）
     * @param difficulty 1=简单, 2=中等, 3=困难
     * @return JSON字符串 {passage, questions: [{title, optionA, optionB, optionC, optionD, answer, analysis}]}
     */
    public String generateReadingPassage(Integer difficulty) {
        if (apiKey == null || apiKey.contains("your-api-key")) {
            return null;
        }
        try {
            String diffLabel = difficulty == 1 ? "简单" : (difficulty == 2 ? "中等" : "困难");

            String prompt = "你是一位考研英语阅读理解命题专家。请生成一篇考研英语" + diffLabel + "难度的阅读理解文章和5道配套题目。\n\n" +
                "要求：\n" +
                "1. 文章长度约350-450词，内容可以是科技、社会、经济、教育、环境等考研常见话题\n" +
                "2. 文章要包含考研英语常见的长难句、从句结构、非谓语动词等语法点\n" +
                "3. 5道题的题型分配：\n" +
                "   - 1道主旨题（main idea / best title）\n" +
                "   - 2道细节题（specific detail / fact）\n" +
                "   - 1道推理题（inference / implication）\n" +
                "   - 1道词义猜测题（word meaning / phrase meaning）\n" +
                "4. 每道题必须有明确且唯一的正确答案\n" +
                "5. 干扰项要有迷惑性，但基于文章内容可以排除\n" +
                "6. 题干和选项使用英文，解析用中文\n\n" +
                "难度标准：\n" +
                "- 简单：文章用词基础、句子结构简单、题目信息定位直接\n" +
                "- 中等：文章有适量难词、包含复合句、题目需要简单推理\n" +
                "- 困难：文章有大量学术词汇、包含复杂长难句、题目需要深层推理和综合判断\n\n" +
                "请严格按以下JSON格式返回（只返回JSON，不要其他说明）：\n" +
                "{\"passage\":\"文章内容（英文，350-450词）\",\"questions\":[{\"title\":\"题干英文\",\"optionA\":\"选项A\",\"optionB\":\"选项B\",\"optionC\":\"选项C\",\"optionD\":\"选项D\",\"answer\":\"A\",\"analysis\":\"中文解析\"}]}\n\n" +
                "注意：answer只能是A/B/C/D中的一个";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            Map<String, String> sysMsg5 = new HashMap<>();
            sysMsg5.put("role", "system");
            sysMsg5.put("content", "你是考研英语阅读理解命题专家。严格按JSON格式返回文章和题目。确保每道题只有一个正确答案。");
            Map<String, String> userMsg5 = new HashMap<>();
            userMsg5.put("role", "user");
            userMsg5.put("content", prompt);
            requestBody.put("messages", Arrays.asList(sysMsg5, userMsg5));
            requestBody.put("temperature", 0.5);
            requestBody.put("max_tokens", 4000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode choices = root.path("choices");
                if (choices.isArray() && choices.size() > 0) {
                    return choices.get(0).path("message").path("content").asText(null);
                }
            }
            return null;
        } catch (Exception e) {
            System.out.println("AI生成阅读理解失败: " + e.getMessage());
            return null;
        }
    }
}
