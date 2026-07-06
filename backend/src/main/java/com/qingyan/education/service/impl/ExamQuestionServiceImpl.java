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

        // 判断答案是否正确
        boolean isCorrect = checkAnswer(examQuestion, userAnswer);

        // 获取正确答案的展示文本（用于前端显示）
        String correctAnswerDisplay = getCorrectAnswerDisplay(examQuestion);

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
                userWrongQuestionService.recordWrongQuestion(userId, questionId, userAnswer, correctAnswerDisplay);
            }
        }

        result.put("success", true);
        result.put("isCorrect", isCorrect);
        result.put("correctAnswer", correctAnswerDisplay);
        result.put("analysis", examQuestion.getAnalysis());
        return result;
    }

    /**
     * 判断用户答案是否正确
     * 兼容 answer 字段存储为选项标识(A/B/C/D)或选项内容两种情况
     */
    private boolean checkAnswer(ExamQuestion question, String userAnswer) {
        String correctAnswer = question.getAnswer();
        if (correctAnswer == null || userAnswer == null) {
            return false;
        }

        // 判断题：直接比较
        if (question.getQuestionType() != null && question.getQuestionType() == 1) {
            return correctAnswer.equalsIgnoreCase(userAnswer);
        }

        // 选择题
        // 情况1：answer 存的是选项标识 A/B/C/D
        if (correctAnswer.matches("^[ABCDabcd]$")) {
            return correctAnswer.equalsIgnoreCase(userAnswer);
        }

        // 情况2：answer 存的是选项内容，需要根据 userAnswer 找到对应选项内容再比较
        String selectedOptionContent = getOptionContentByLabel(question, userAnswer);
        if (selectedOptionContent != null) {
            return correctAnswer.equals(selectedOptionContent);
        }

        // 兜底：直接比较
        return correctAnswer.equals(userAnswer);
    }

    /**
     * 根据选项标识(A/B/C/D)获取对应选项内容
     */
    private String getOptionContentByLabel(ExamQuestion question, String label) {
        if (label == null) return null;
        switch (label.toUpperCase()) {
            case "A": return question.getOptionA();
            case "B": return question.getOptionB();
            case "C": return question.getOptionC();
            case "D": return question.getOptionD();
            default: return null;
        }
    }

    /**
     * 获取正确答案的展示文本
     * 如果 answer 是选项内容，则返回 "A. 内容" 这样的格式
     */
    private String getCorrectAnswerDisplay(ExamQuestion question) {
        String answer = question.getAnswer();
        if (answer == null) return "";

        // 如果 answer 已经是 A/B/C/D，直接返回
        if (answer.matches("^[ABCDabcd]$")) {
            return answer.toUpperCase();
        }

        // 如果 answer 是选项内容，找出对应的选项标识
        if (answer.equals(question.getOptionA())) return "A";
        if (answer.equals(question.getOptionB())) return "B";
        if (answer.equals(question.getOptionC())) return "C";
        if (answer.equals(question.getOptionD())) return "D";

        // 兜底：直接返回 answer
        return answer;
    }
}