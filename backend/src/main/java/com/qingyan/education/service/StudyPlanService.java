package com.qingyan.education.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.entity.StudyPlan;

import java.util.List;
import java.util.Map;

public interface StudyPlanService {

    boolean applyPlan(String subject, Long userId, String currentLevel, Integer targetScore,
                      Integer dailyHours, String weakPoints, Integer totalDays);

    List<StudyPlan> getMyPublishedPlans(Long userId);

    StudyPlan getMyLatestPlan(Long userId);

    boolean deletePlan(Long id, Long userId);

    boolean updatePlan(Long id, String content, Long userId, Integer role);

    IPage<StudyPlan> getPendingAuditPlans(int pageNum, int pageSize);

    boolean auditPlan(Long id, Integer status, String auditRemark, Long teacherId);

    List<Map<String, Object>> getAllStudentPlans();

    Map<String, Object> getTodayTask(Long userId);
}