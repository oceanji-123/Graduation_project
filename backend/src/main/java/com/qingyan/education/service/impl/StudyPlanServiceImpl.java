package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qingyan.education.entity.StudyPlan;
import com.qingyan.education.mapper.StudyPlanMapper;
import com.qingyan.education.service.StudyPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class StudyPlanServiceImpl implements StudyPlanService {

    @Autowired
    private StudyPlanMapper studyPlanMapper;

    @Override
    public boolean applyPlan(String subject, Long userId) {
        StudyPlan studyPlan = new StudyPlan();
        studyPlan.setUserId(userId);
        studyPlan.setSubject(subject);
        studyPlan.setContent(generateMockPlanContent(subject));
        studyPlan.setStatus(1);
        int result = studyPlanMapper.insert(studyPlan);
        return result > 0;
    }

    private String generateMockPlanContent(String subject) {
        return "【" + subject + "学习计划】\n\n" +
                "一、学习目标\n" +
                "1. 掌握" + subject + "基础知识和核心概念\n" +
                "2. 提高解题能力和应试技巧\n\n" +
                "二、学习安排\n" +
                "1. 每天学习2小时，周末增加到4小时\n" +
                "2. 每周完成至少50道练习题\n" +
                "3. 每月进行一次模拟测试\n\n" +
                "三、重点内容\n" +
                "1. 基础概念复习\n" +
                "2. 典型例题分析\n" +
                "3. 错题整理和复习\n\n" +
                "四、备注\n" +
                "此计划由AI生成，仅供参考，请根据实际情况调整。";
    }

    @Override
    public List<StudyPlan> getMyPublishedPlans(Long userId) {
        LambdaQueryWrapper<StudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPlan::getUserId, userId);
        wrapper.eq(StudyPlan::getStatus, 2);
        wrapper.orderByDesc(StudyPlan::getCreateTime);
        return studyPlanMapper.selectList(wrapper);
    }

    @Override
    public IPage<StudyPlan> getPendingAuditPlans(int pageNum, int pageSize) {
        Page<StudyPlan> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<StudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPlan::getStatus, 1);
        wrapper.orderByDesc(StudyPlan::getCreateTime);
        return studyPlanMapper.selectPage(page, wrapper);
    }

    @Override
    public boolean auditPlan(Long id, Integer status, String auditRemark, Long teacherId) {
        if (status == null || (status != 0 && status != 2)) {
            throw new IllegalArgumentException("审核状态只能为0（驳回）或2（通过）");
        }
        StudyPlan studyPlan = studyPlanMapper.selectById(id);
        if (studyPlan == null) {
            return false;
        }
        studyPlan.setStatus(status);
        studyPlan.setAuditRemark(auditRemark);
        studyPlan.setAuditTeacherId(teacherId);
        studyPlan.setAuditTime(new Date());
        return studyPlanMapper.updateById(studyPlan) > 0;
    }
}