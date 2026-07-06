package com.qingyan.education.service;

import java.util.List;
import java.util.Map;

public interface UserKnowledgeRecordService {

    void updateStudyRecord(Long userId, Long knowledgeId, boolean isCorrect);

    Map<String, Object> getStudyOverview(Long userId);

    List<Map<String, Object>> getSubjectStats(Long userId);

    List<Map<String, Object>> getWeakPoints(Long userId);
}
