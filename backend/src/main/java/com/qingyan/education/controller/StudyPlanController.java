package com.qingyan.education.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;

import com.qingyan.education.entity.StudyPlan;
import com.qingyan.education.service.StudyPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/plan")
public class StudyPlanController {

    @Autowired
    private StudyPlanService studyPlanService;

    @PostMapping("/apply")
    public Result<Map<String, Object>> applyPlan(
            @RequestParam String subject,
            @RequestParam String currentLevel,
            @RequestParam Integer targetScore,
            @RequestParam Integer dailyHours,
            @RequestParam(required = false) String weakPoints,
            @RequestParam Integer totalDays) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可提交计划申请");
        }

        String userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        boolean success = studyPlanService.applyPlan(subject, Long.parseLong(userId),
                currentLevel, targetScore, dailyHours, weakPoints, totalDays);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "计划申请已提交，AI正在生成学习计划，请等待老师审核");
            return Result.success(result);
        } else {
            return Result.error("计划申请提交失败");
        }
    }

    @GetMapping("/my")
    public Result<Map<String, Object>> getMyPublishedPlans() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        String userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        List<StudyPlan> plans = studyPlanService.getMyPublishedPlans(Long.parseLong(userId));
        Map<String, Object> result = new HashMap<>();
        result.put("list", plans);
        return Result.success(result);
    }

    @GetMapping("/today-task")
    public Result<Map<String, Object>> getTodayTask() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        String userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        Map<String, Object> task = studyPlanService.getTodayTask(Long.parseLong(userId));
        return Result.success(task);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Map<String, Object>> deletePlan(@PathVariable Long id) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可删除");
        }
        String userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        boolean success = studyPlanService.deletePlan(id, Long.parseLong(userId));
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "计划已删除");
            return Result.success(result);
        } else {
            return Result.error("删除失败，计划不存在或无权限");
        }
    }

    @PutMapping("/update/{id}")
    public Result<Map<String, Object>> updatePlan(
            @PathVariable Long id,
            @RequestParam String content) {
        Integer role = UserContext.getRole();
        String userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        boolean success = studyPlanService.updatePlan(id, content, Long.parseLong(userId), role);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "计划已更新");
            return Result.success(result);
        } else {
            return Result.error("更新失败，计划不存在或无权限");
        }
    }

    @GetMapping("/student-plans")
    public Result<List<Map<String, Object>>> getAllStudentPlans() {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可查看");
        }
        List<Map<String, Object>> plans = studyPlanService.getAllStudentPlans();
        return Result.success(plans);
    }

    @GetMapping("/audit/list")
    public Result<Map<String, Object>> getPendingAuditPlans(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可查看");
        }

        IPage<StudyPlan> page = studyPlanService.getPendingAuditPlans(pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    @PutMapping("/audit/{id}")
    public Result<Map<String, Object>> auditPlan(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String auditRemark) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可审核");
        }

        String userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        try {
            boolean success = studyPlanService.auditPlan(id, status, auditRemark, Long.parseLong(userId));
            if (success) {
                Map<String, Object> result = new HashMap<>();
                String message = status == 2 ? "计划审核通过" : "计划已驳回";
                result.put("message", message);
                return Result.success(result);
            } else {
                return Result.error("审核失败，计划不存在");
            }
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        }
    }
}