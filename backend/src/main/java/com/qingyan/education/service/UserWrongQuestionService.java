package com.qingyan.education.service;

import java.util.List;
import java.util.Map;

public interface UserWrongQuestionService {

    void recordWrongQuestion(Long userId, Long questionId, String userAnswer, String correctAnswer);

    boolean markAsReviewed(Long id);

    List<Map<String, Object>> getWrongQuestions(Long userId);
}
