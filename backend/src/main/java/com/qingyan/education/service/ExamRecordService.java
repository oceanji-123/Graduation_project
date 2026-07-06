package com.qingyan.education.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.entity.ExamQuestion;
import com.qingyan.education.entity.ExamRecord;

import java.util.List;
import java.util.Map;

public interface ExamRecordService {

    List<ExamQuestion> generateExamPaper(String subject, int count);

    Map<String, Object> submitExam(Long userId, String subject, List<Map<String, Object>> answers);

    IPage<ExamRecord> getExamHistory(Long userId, int pageNum, int pageSize);
}
