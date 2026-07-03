package com.qingyan.education.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.entity.ExamQuestion;

import java.util.Map;

public interface ExamQuestionService {

    boolean addQuestion(ExamQuestion examQuestion);

    boolean updateQuestion(ExamQuestion examQuestion);

    boolean deleteQuestion(Long id);

    IPage<ExamQuestion> getTeacherQuestionList(int pageNum, int pageSize);

    boolean auditQuestion(Long id);

    IPage<ExamQuestion> getStudentQuestionList(int pageNum, int pageSize);

    Map<String, Object> submitAnswer(Long questionId, String userAnswer);
}