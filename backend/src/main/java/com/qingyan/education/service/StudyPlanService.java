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

    IPage<StudyPlan> getPendingAuditPlans(int pageNum, int pageSize);

    boolean auditPlan(Long id, Integer status, String auditRemark, Long teacherId);

    Map<String, Object> getTodayTask(Long userId);
}