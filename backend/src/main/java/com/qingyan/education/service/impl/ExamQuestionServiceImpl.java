package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.ExamQuestion;
import com.qingyan.education.mapper.ExamQuestionMapper;
import com.qingyan.education.service.ExamQuestionService;
import com.qingyan.education.service.UserKnowledgeRecordService;
import com.qingyan.education.service.UserWrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ExamQuestionServiceImpl implements ExamQuestionService {

    @Autowired
    private ExamQuestionMapper examQuestionMapper;

    @Autowired
    private UserKnowledgeRecordService userKnowledgeRecordService;

    @Autowired
    private UserWrongQuestionService userWrongQuestionService;

    @Override
    public boolean addQuestion(ExamQuestion examQuestion) {
        try {
            examQuestion.setStatus(1);
            int result = examQuestionMapper.insert(examQuestion);
            System.out.println("新增题目结果: " + result + ", 题目ID: " + examQuestion.getId());
            return result > 0;
        } catch (Exception e) {
            System.out.println("新增题目失败: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public boolean updateQuestion(ExamQuestion examQuestion) {
        return examQuestionMapper.updateById(examQuestion) > 0;
    }

    @Override
    public boolean deleteQuestion(Long id) {
        return examQuestionMapper.deleteById(id) > 0;
    }

    @Override
    public IPage<ExamQuestion> getTeacherQuestionList(int pageNum, int pageSize) {
        Page<ExamQuestion> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ExamQuestion::getCreateTime);
        return examQuestionMapper.selectPage(page, wrapper);
    }

    @Override
    public boolean auditQuestion(Long id) {
        ExamQuestion examQuestion = examQuestionMapper.selectById(id);
        if (examQuestion == null) {
            return false;
        }
        examQuestion.setStatus(1);
        return examQuestionMapper.updateById(examQuestion) > 0;
    }

    @Override
    public IPage<ExamQuestion> getStudentQuestionList(int pageNum, int pageSize) {
        Page<ExamQuestion> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamQuestion::getStatus, 1);
        wrapper.orderByDesc(ExamQuestion::getCreateTime);
        return examQuestionMapper.selectPage(page, wrapper);
    }

    @Override
    public Map<String, Object> submitAnswer(Long questionId, String userAnswer) {
        Map<String, Object> result = new HashMap<>();
        ExamQuestion examQuestion = examQuestionMapper.selectById(questionId);
        if (examQuestion == null) {
            result.put("success", false);
            result.put("message", "题目不存在");
            return result;
        }

        if (examQuestion.getStatus() != 1) {
            result.put("success", false);
            result.put("message", "题目未发布");
            return result;
        }

        boolean isCorrect = examQuestion.getAnswer().equals(userAnswer);

        // 记录学情数据
        String userIdStr = UserContext.getUserId();
        Long userId = null;
        if (userIdStr != null) {
            userId = Long.valueOf(userIdStr);
            if (examQuestion.getKnowledgeId() != null) {
                userKnowledgeRecordService.updateStudyRecord(userId, examQuestion.getKnowledgeId(), isCorrect);
            }
            // 记录错题
            if (!isCorrect) {
                userWrongQuestionService.recordWrongQuestion(userId, questionId, userAnswer, examQuestion.getAnswer());
            }
        }

        result.put("success", true);
        result.put("isCorrect", isCorrect);
        result.put("correctAnswer", examQuestion.getAnswer());
        result.put("analysis", examQuestion.getAnalysis());

        return result;
    }
}