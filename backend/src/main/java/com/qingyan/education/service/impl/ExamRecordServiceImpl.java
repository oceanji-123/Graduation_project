package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingyan.education.entity.ExamQuestion;
import com.qingyan.education.entity.ExamRecord;
import com.qingyan.education.mapper.ExamQuestionMapper;
import com.qingyan.education.mapper.ExamRecordMapper;
import com.qingyan.education.service.ExamRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ExamRecordServiceImpl implements ExamRecordService {

    @Autowired
    private ExamQuestionMapper examQuestionMapper;

    @Autowired
    private ExamRecordMapper examRecordMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<ExamQuestion> generateExamPaper(String subject, int count) {
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamQuestion::getStatus, 1);
        if (subject != null && !subject.isEmpty()) {
            wrapper.eq(ExamQuestion::getSubject, subject);
        }
        List<ExamQuestion> allQuestions = examQuestionMapper.selectList(wrapper);

        if (allQuestions.size() <= count) {
            return allQuestions;
        }

        // 随机打乱取前count道
        Collections.shuffle(allQuestions);
        return allQuestions.subList(0, count);
    }

    @Override
    public Map<String, Object> submitExam(Long userId, String subject, List<Map<String, Object>> answers) {
        int rightCount = 0;
        int totalCount = answers.size();

        for (Map<String, Object> answer : answers) {
            Long questionId = ((Number) answer.get("questionId")).longValue();
            String userAnswer = (String) answer.get("userAnswer");

            ExamQuestion question = examQuestionMapper.selectById(questionId);
            if (question != null && question.getAnswer().equalsIgnoreCase(userAnswer)) {
                rightCount++;
                answer.put("isCorrect", true);
            } else {
                answer.put("isCorrect", false);
            }
            if (question != null) {
                answer.put("correctAnswer", question.getAnswer());
                answer.put("analysis", question.getAnalysis());
            }
        }

        int score = totalCount > 0 ? (int) ((rightCount * 100.0) / totalCount) : 0;

        // 保存考试记录
        ExamRecord record = new ExamRecord();
        record.setUserId(userId);
        record.setSubject(subject);
        record.setTotalCount(totalCount);
        record.setRightCount(rightCount);
        record.setScore(score);
        try {
            record.setAnswers(objectMapper.writeValueAsString(answers));
        } catch (Exception e) {
            record.setAnswers("[]");
        }
        examRecordMapper.insert(record);

        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("rightCount", rightCount);
        result.put("score", score);
        result.put("answers", answers);
        return result;
    }

    @Override
    public IPage<ExamRecord> getExamHistory(Long userId, int pageNum, int pageSize) {
        Page<ExamRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamRecord::getUserId, userId);
        wrapper.orderByDesc(ExamRecord::getCreateTime);
        return examRecordMapper.selectPage(page, wrapper);
    }
}
