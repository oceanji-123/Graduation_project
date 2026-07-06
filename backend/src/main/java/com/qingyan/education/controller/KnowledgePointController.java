package com.qingyan.education.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.KnowledgePoint;
import com.qingyan.education.service.KnowledgePointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/knowledge")
public class KnowledgePointController {

    @Autowired
    private KnowledgePointService knowledgePointService;

    @PostMapping("/add")
    public Result<Map<String, Object>> addKnowledgePoint(@RequestBody KnowledgePoint knowledgePoint) {
        System.out.println("=== 收到新增知识点请求 ===");
        System.out.println("subject: " + knowledgePoint.getSubject());
        System.out.println("chapter: " + knowledgePoint.getChapter());
        System.out.println("pointName: " + knowledgePoint.getPointName());

        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可新增知识点");
        }

        boolean success = knowledgePointService.addKnowledgePoint(knowledgePoint);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "知识点新增成功");
            return Result.success(result);
        } else {
            return Result.error("知识点新增失败");
        }
    }

    @PutMapping("/update")
    public Result<Map<String, Object>> updateKnowledgePoint(@RequestBody KnowledgePoint knowledgePoint) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可修改知识点");
        }

        boolean success = knowledgePointService.updateKnowledgePoint(knowledgePoint);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "知识点修改成功");
            return Result.success(result);
        } else {
            return Result.error("知识点修改失败");
        }
    }

    @PostMapping("/delete")
    public Result<Map<String, Object>> deleteKnowledgePoint(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可删除知识点");
        }

        Long id = ((Number) params.get("id")).longValue();
        try {
            boolean success = knowledgePointService.deleteKnowledgePoint(id);
            if (success) {
                Map<String, Object> result = new HashMap<>();
                result.put("message", "知识点删除成功");
                return Result.success(result);
            } else {
                return Result.error("知识点删除失败");
            }
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    @GetMapping("/teacher/list")
    public Result<Map<String, Object>> getTeacherKnowledgePointList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可查看");
        }

        IPage<KnowledgePoint> page = knowledgePointService.getTeacherKnowledgePointList(pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    @GetMapping("/teacher/all")
    public Result<List<KnowledgePoint>> getTeacherAllKnowledgePoints() {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可查看");
        }

        List<KnowledgePoint> list = knowledgePointService.getTeacherAllKnowledgePoints();
        return Result.success(list);
    }

    @PostMapping("/review")
    public Result<Map<String, Object>> auditKnowledgePoint(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可审核知识点");
        }

        Long id = ((Number) params.get("id")).longValue();
        boolean success = knowledgePointService.auditKnowledgePoint(id);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "知识点审核通过");
            return Result.success(result);
        } else {
            return Result.error("知识点审核失败，知识点不存在");
        }
    }

    @GetMapping("/student/list")
    public Result<Map<String, Object>> getStudentKnowledgePointList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String subject) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        IPage<KnowledgePoint> page = knowledgePointService.getStudentKnowledgePointList(pageNum, pageSize, subject);
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getKnowledgePointDetail(@PathVariable Long id) {
        Map<String, Object> detail = knowledgePointService.getKnowledgePointDetail(id);
        boolean success = (Boolean) detail.get("success");
        if (success) {
            return Result.success(detail);
        } else {
            return Result.error(400, (String) detail.get("message"));
        }
    }
}
