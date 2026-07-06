package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingyan.education.entity.StudyPlan;
import com.qingyan.education.mapper.StudyPlanMapper;
import com.qingyan.education.service.AiChatService;
import com.qingyan.education.service.StudyPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class StudyPlanServiceImpl implements StudyPlanService {

    @Autowired
    private StudyPlanMapper studyPlanMapper;

    @Autowired
    private AiChatService aiChatService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean applyPlan(String subject, Long userId, String currentLevel, Integer targetScore,
                              Integer dailyHours, String weakPoints, Integer totalDays) {
        // 调用AI生成学习计划
        String aiPlanJson = aiChatService.generateStudyPlan(subject, currentLevel, targetScore,
                dailyHours, weakPoints, totalDays);

        String planContent;
        String planItems = null;

        if (aiPlanJson != null) {
            // 尝试解析AI返回的JSON
            try {
                String cleaned = aiPlanJson.trim();
                if (cleaned.startsWith("```json")) {
                    cleaned = cleaned.substring(7);
                }
                if (cleaned.startsWith("```")) {
                    cleaned = cleaned.substring(3);
                }
                if (cleaned.endsWith("```")) {
                    cleaned = cleaned.substring(0, cleaned.length() - 3);
                }
                cleaned = cleaned.trim();

                JsonNode root = objectMapper.readTree(cleaned);
                String overview = root.path("overview").asText("AI生成的学习计划");
                planContent = overview;

                JsonNode phases = root.path("phases");
                if (phases.isArray() && phases.size() > 0) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(overview).append("\n\n");
                    sb.append("【阶段安排】\n");
                    for (JsonNode phase : phases) {
                        sb.append("• ").append(phase.path("name").asText())
                          .append("（").append(phase.path("days").asInt()).append("天）\n")
                          .append("  重点：").append(phase.path("focus").asText()).append("\n")
                          .append("  目标：").append(phase.path("goal").asText()).append("\n\n");
                    }
                    planContent = sb.toString();
                }
                planItems = cleaned;
            } catch (Exception e) {
                System.out.println("解析AI计划JSON失败，使用原始文本: " + e.getMessage());
                planContent = aiPlanJson.length() > 500 ? aiPlanJson.substring(0, 500) + "..." : aiPlanJson;
            }
        } else {
            planContent = generateMockPlanContent(subject, currentLevel, targetScore, dailyHours, weakPoints, totalDays);
        }

        StudyPlan studyPlan = new StudyPlan();
        studyPlan.setUserId(userId);
        studyPlan.setSubject(subject);
        studyPlan.setContent(planContent);
        studyPlan.setStatus(1);
        studyPlan.setCurrentLevel(currentLevel);
        studyPlan.setTargetScore(targetScore);
        studyPlan.setDailyHours(dailyHours);
        studyPlan.setWeakPoints(weakPoints);
        studyPlan.setTotalDays(totalDays);
        studyPlan.setPlanItems(planItems);

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(totalDays);
        studyPlan.setStartDate(start.toString());
        studyPlan.setEndDate(end.toString());

        int result = studyPlanMapper.insert(studyPlan);
        return result > 0;
    }

    private String generateMockPlanContent(String subject, String currentLevel, Integer targetScore,
                                            Integer dailyHours, String weakPoints, Integer totalDays) {
        return "【" + subject + "学习计划】\n\n" +
                "当前水平：" + currentLevel + "\n" +
                "目标分数：" + targetScore + "\n" +
                "每日学习：" + dailyHours + "小时\n" +
                "薄弱环节：" + (weakPoints != null ? weakPoints : "无") + "\n" +
                "备考天数：" + totalDays + "天\n\n" +
                "一、学习目标\n" +
                "1. 掌握考研英语基础知识和核心概念\n" +
                "2. 提高解题能力和应试技巧\n\n" +
                "二、学习安排\n" +
                "1. 每天学习" + dailyHours + "小时\n" +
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
    public StudyPlan getMyLatestPlan(Long userId) {
        LambdaQueryWrapper<StudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPlan::getUserId, userId);
        wrapper.eq(StudyPlan::getStatus, 2);
        wrapper.orderByDesc(StudyPlan::getCreateTime);
        wrapper.last("LIMIT 1");
        return studyPlanMapper.selectOne(wrapper);
    }

    @Override
    public boolean deletePlan(Long id, Long userId) {
        StudyPlan plan = studyPlanMapper.selectById(id);
        if (plan == null) {
            return false;
        }
        // 学生只能删除自己的计划
        if (!plan.getUserId().equals(userId)) {
            return false;
        }
        return studyPlanMapper.deleteById(id) > 0;
    }

    @Override
    public boolean updatePlan(Long id, String content, Long userId, Integer role) {
        StudyPlan plan = studyPlanMapper.selectById(id);
        if (plan == null) {
            return false;
        }
        // 学生只能修改自己的计划，老师可以修改任何学生的计划
        if (role != null && role == 0 && !plan.getUserId().equals(userId)) {
            return false;
        }
        plan.setContent(content);
        return studyPlanMapper.updateById(plan) > 0;
    }

    @Override
    public List<Map<String, Object>> getAllStudentPlans() {
        List<StudyPlan> plans = studyPlanMapper.selectList(
            new LambdaQueryWrapper<StudyPlan>()
                .eq(StudyPlan::getStatus, 2)
                .orderByDesc(StudyPlan::getCreateTime)
        );
        List<Map<String, Object>> result = new ArrayList<>();
        for (StudyPlan plan : plans) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", plan.getId());
            map.put("userId", plan.getUserId());
            map.put("subject", plan.getSubject());
            map.put("content", plan.getContent());
            map.put("status", plan.getStatus());
            map.put("currentLevel", plan.getCurrentLevel());
            map.put("targetScore", plan.getTargetScore());
            map.put("dailyHours", plan.getDailyHours());
            map.put("weakPoints", plan.getWeakPoints());
            map.put("totalDays", plan.getTotalDays());
            map.put("startDate", plan.getStartDate());
            map.put("endDate", plan.getEndDate());
            map.put("createTime", plan.getCreateTime());
            map.put("planItems", plan.getPlanItems());
            result.add(map);
        }
        return result;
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

    @Override
    public Map<String, Object> getTodayTask(Long userId) {
        Map<String, Object> result = new HashMap<>();
        StudyPlan plan = getMyLatestPlan(userId);
        if (plan == null || plan.getPlanItems() == null) {
            result.put("hasPlan", false);
            return result;
        }

        try {
            JsonNode root = objectMapper.readTree(plan.getPlanItems());
            JsonNode dailyTasks = root.path("dailyTasks");
            if (!dailyTasks.isArray() || dailyTasks.size() == 0) {
                result.put("hasPlan", true);
                result.put("planId", plan.getId());
                result.put("subject", plan.getSubject());
                result.put("overview", root.path("overview").asText(""));
                result.put("todayTasks", Collections.emptyList());
                return result;
            }

            // 计算今天是计划的第几天
            LocalDate startDate = LocalDate.parse(plan.getStartDate());
            long dayOffset = ChronoUnit.DAYS.between(startDate, LocalDate.now());
            if (dayOffset < 0) dayOffset = 0;
            int targetDay = (int) dayOffset + 1;

            // 查找今天的任务
            List<Map<String, Object>> todayTasks = new ArrayList<>();
            for (JsonNode task : dailyTasks) {
                if (task.path("day").asInt() == targetDay) {
                    Map<String, Object> taskMap = new HashMap<>();
                    taskMap.put("day", task.path("day").asInt());
                    taskMap.put("date", task.path("date").asText(""));
                    taskMap.put("focus", task.path("focus").asText(""));
                    taskMap.put("estimatedMinutes", task.path("estimatedMinutes").asInt(120));

                    List<String> tasks = new ArrayList<>();
                    JsonNode tasksNode = task.path("tasks");
                    if (tasksNode.isArray()) {
                        for (JsonNode t : tasksNode) {
                            tasks.add(t.asText());
                        }
                    }
                    taskMap.put("tasks", tasks);
                    todayTasks.add(taskMap);
                    break;
                }
            }

            result.put("hasPlan", true);
            result.put("planId", plan.getId());
            result.put("subject", plan.getSubject());
            result.put("overview", root.path("overview").asText(""));
            result.put("todayDay", targetDay);
            result.put("totalDays", plan.getTotalDays());
            result.put("todayTasks", todayTasks);
            result.put("phases", root.path("phases"));
        } catch (Exception e) {
            result.put("hasPlan", true);
            result.put("planId", plan.getId());
            result.put("subject", plan.getSubject());
            result.put("todayTasks", Collections.emptyList());
        }
        return result;
    }
}