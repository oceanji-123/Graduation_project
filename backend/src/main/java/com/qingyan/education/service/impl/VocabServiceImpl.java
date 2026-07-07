package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingyan.education.entity.UserVocabRecord;
import com.qingyan.education.entity.VocabWord;
import com.qingyan.education.mapper.UserVocabRecordMapper;
import com.qingyan.education.mapper.VocabWordMapper;
import com.qingyan.education.service.AiChatService;
import com.qingyan.education.service.VocabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class VocabServiceImpl implements VocabService {

    @Autowired
    private VocabWordMapper vocabWordMapper;

    @Autowired
    private UserVocabRecordMapper userVocabRecordMapper;

    @Autowired
    private AiChatService aiChatService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<VocabWord> getWordsByDifficulty(int difficulty) {
        LambdaQueryWrapper<VocabWord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VocabWord::getDifficulty, difficulty);
        return vocabWordMapper.selectList(wrapper);
    }

    @Override
    public Map<String, Object> generateAndSaveWords(int difficulty, int count) {
        Map<String, Object> result = new HashMap<>();

        String jsonStr = aiChatService.generateVocabWords(difficulty, count);
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            result.put("count", 0);
            result.put("total", 0);
            result.put("message", "AI生成失败");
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

            JsonNode arrayNode = objectMapper.readTree(cleanJson);
            if (!arrayNode.isArray()) {
                result.put("count", 0);
                result.put("total", 0);
                result.put("message", "AI返回数据格式错误");
                return result;
            }

            int addedCount = 0;
            for (JsonNode node : arrayNode) {
                VocabWord word = new VocabWord();
                word.setWord(getTextWithAliases(node, "word", "单词", "Word"));
                word.setPhonetic(getTextWithAliases(node, "phonetic", "音标", "Phonetic"));
                word.setMeaningCn(getTextWithAliases(node, "meaningCn", "meaning", "释义", "中文释义", "翻译", "Meaning"));
                word.setFrequency(getTextWithAliases(node, "frequency", "词频", "Frequency"));
                word.setDifficulty(difficulty);
                word.setRootAffix(getTextWithAliases(node, "rootAffix", "root", "词根", "词根词缀", "RootAffix"));
                word.setExampleSentence(getTextWithAliases(node, "exampleSentence", "example", "例句", "Example", "ExampleSentence"));
                word.setExampleCn(getTextWithAliases(node, "exampleCn", "example_cn", "例句翻译", "例句中文", "ExampleCn"));
                word.setSynonyms(getTextWithAliases(node, "synonyms", "近义词", "Synonyms"));
                word.setCollocation(getTextWithAliases(node, "collocation", "搭配", "常用搭配", "Collocation"));
                word.setCreateTime(new Date());
                // 跳过单词为空的记录
                if (word.getWord() != null && !word.getWord().trim().isEmpty()) {
                    vocabWordMapper.insert(word);
                    addedCount++;
                }
            }

            // 查询该难度下的总词汇数
            LambdaQueryWrapper<VocabWord> countWrapper = new LambdaQueryWrapper<>();
            countWrapper.eq(VocabWord::getDifficulty, difficulty);
            Long total = vocabWordMapper.selectCount(countWrapper);

            result.put("count", addedCount);
            result.put("total", total);
            return result;
        } catch (Exception e) {
            System.out.println("解析AI生成词汇失败: " + e.getMessage());
            e.printStackTrace();
            result.put("count", 0);
            result.put("total", 0);
            result.put("message", "解析AI数据失败: " + e.getMessage());
            return result;
        }
    }

    @Override
    public Map<String, Object> markWordStatus(Long userId, Long wordId, Integer status) {
        Map<String, Object> result = new HashMap<>();

        // 查询是否已有记录
        LambdaQueryWrapper<UserVocabRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserVocabRecord::getUserId, userId);
        wrapper.eq(UserVocabRecord::getWordId, wordId);
        UserVocabRecord exist = userVocabRecordMapper.selectOne(wrapper);

        if (exist != null) {
            // 更新已有记录
            exist.setStatus(status);
            exist.setReviewCount(exist.getReviewCount() != null ? exist.getReviewCount() + 1 : 1);
            exist.setLastReviewTime(new Date());
            userVocabRecordMapper.updateById(exist);
            result.put("message", "更新成功");
        } else {
            // 插入新记录
            UserVocabRecord record = new UserVocabRecord();
            record.setUserId(userId);
            record.setWordId(wordId);
            record.setStatus(status);
            record.setReviewCount(1);
            record.setLastReviewTime(new Date());
            record.setCreateTime(new Date());
            userVocabRecordMapper.insert(record);
            result.put("message", "记录成功");
        }

        return result;
    }

    @Override
    public Map<String, Object> getVocabStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // 查询用户所有背诵记录
        LambdaQueryWrapper<UserVocabRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserVocabRecord::getUserId, userId);
        List<UserVocabRecord> records = userVocabRecordMapper.selectList(wrapper);

        // 统计各状态数量
        int mastered = 0;  // 已掌握 status=1
        int fuzzy = 0;     // 模糊 status=2
        int notMastered = 0; // 未掌握 status=3
        for (UserVocabRecord r : records) {
            if (r.getStatus() != null) {
                switch (r.getStatus()) {
                    case 1: mastered++; break;
                    case 2: fuzzy++; break;
                    case 3: notMastered++; break;
                    default: break;
                }
            }
        }

        // 查询词汇库总词数
        Long totalWords = vocabWordMapper.selectCount(null);
        int notLearned = (int) (totalWords - records.size());

        stats.put("total", totalWords);
        stats.put("mastered", mastered);
        stats.put("fuzzy", fuzzy);
        stats.put("notMastered", notMastered);
        stats.put("notLearned", Math.max(notLearned, 0));

        return stats;
    }

    @Override
    public List<VocabWord> getLearningList(Long userId, int difficulty) {
        // 获取指定难度的词汇列表
        LambdaQueryWrapper<VocabWord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VocabWord::getDifficulty, difficulty);
        return vocabWordMapper.selectList(wrapper);
    }

    private String getTextSafely(JsonNode node, String field) {
        JsonNode child = node.path(field);
        return child.isTextual() ? child.asText() : null;
    }

    /**
     * 兼容多种可能的字段名，从JSON节点中提取文本值
     */
    private String getTextWithAliases(JsonNode node, String... aliases) {
        for (String alias : aliases) {
            JsonNode child = node.path(alias);
            if (!child.isMissingNode() && child.isTextual() && !child.asText().trim().isEmpty()) {
                return child.asText();
            }
        }
        return null;
    }
}
