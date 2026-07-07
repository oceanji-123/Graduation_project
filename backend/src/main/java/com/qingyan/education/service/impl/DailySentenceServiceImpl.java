package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingyan.education.entity.DailySentence;
import com.qingyan.education.mapper.DailySentenceMapper;
import com.qingyan.education.service.AiChatService;
import com.qingyan.education.service.DailySentenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DailySentenceServiceImpl implements DailySentenceService {

    @Autowired
    private DailySentenceMapper dailySentenceMapper;

    @Autowired
    private AiChatService aiChatService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Map<String, Object> getTodaySentence() {
        Map<String, Object> result = new HashMap<>();

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        LambdaQueryWrapper<DailySentence> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DailySentence::getShowDate, today);
        DailySentence sentence = dailySentenceMapper.selectOne(wrapper);

        if (sentence != null) {
            result.put("sentence", sentence);
            return result;
        }

        // 没有今日句子，自动生成一个
        Map<String, Object> generated = generateAndSaveSentence(2);
        if (generated.containsKey("sentence")) {
            result.put("sentence", generated.get("sentence"));
        } else {
            result.put("message", "暂无今日长难句");
        }
        return result;
    }

    @Override
    public List<DailySentence> getHistory(int limit) {
        LambdaQueryWrapper<DailySentence> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DailySentence::getShowDate);
        wrapper.last("LIMIT " + limit);
        return dailySentenceMapper.selectList(wrapper);
    }

    @Override
    public Map<String, Object> generateAndSaveSentence(int difficulty) {
        Map<String, Object> result = new HashMap<>();

        String jsonStr = aiChatService.generateDailySentence(difficulty);
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            result.put("message", "AI生成长难句失败");
            return result;
        }

        try {
            // 提取JSON内容（去除可能的markdown代码块标记）
            String cleanJson = jsonStr.trim();
            if (cleanJson.startsWith("```json")) {
                cleanJson = cleanJson.substring(7);
            } else if (cleanJson.startsWith("```")) {
                cleanJson = cleanJson.substring(3);
            }
            if (cleanJson.endsWith("```")) {
                cleanJson = cleanJson.substring(0, cleanJson.length() - 3);
            }
            cleanJson = cleanJson.trim();

            JsonNode node = objectMapper.readTree(cleanJson);

            DailySentence sentence = new DailySentence();
            sentence.setSentenceEn(getTextSafely(node, "sentenceEn"));
            sentence.setSentenceCn(getTextSafely(node, "sentenceCn"));
            sentence.setGrammarAnalysis(getTextSafely(node, "grammarAnalysis"));
            sentence.setKeyWords(getTextSafely(node, "keyWords"));
            sentence.setDifficulty(difficulty);
            sentence.setSource("AI生成");
            sentence.setShowDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            sentence.setCreateTime(new Date());
            dailySentenceMapper.insert(sentence);

            result.put("sentence", sentence);
            return result;
        } catch (Exception e) {
            System.out.println("解析AI生成长难句失败: " + e.getMessage());
            e.printStackTrace();
            result.put("message", "解析AI数据失败: " + e.getMessage());
            return result;
        }
    }

    private String getTextSafely(JsonNode node, String field) {
        JsonNode child = node.path(field);
        return child.isTextual() ? child.asText() : null;
    }
}
