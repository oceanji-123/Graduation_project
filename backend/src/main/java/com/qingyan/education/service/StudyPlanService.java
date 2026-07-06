package com.qingyan.education.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.entity.StudyPlan;

import java.util.List;

public interface StudyPlanService {

    boolean applyPlan(String subject, Long userId);

    List<StudyPlan> getMyPublishedPlans(Long userId);

    IPage<StudyPlan> getPendingAuditPlans(int pageNum, int pageSize);

    boolean auditPlan(Long id, Integer status, String auditRemark, Long teacherId);
}