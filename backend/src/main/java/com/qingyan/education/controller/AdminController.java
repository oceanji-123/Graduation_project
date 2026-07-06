package com.qingyan.education.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.ExamQuestion;
import com.qingyan.education.entity.KnowledgePoint;
import com.qingyan.education.entity.SysUser;
import com.qingyan.education.mapper.ExamQuestionMapper;
import com.qingyan.education.mapper.KnowledgePointMapper;
import com.qingyan.education.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private KnowledgePointMapper knowledgePointMapper;

    @Autowired
    private ExamQuestionMapper examQuestionMapper;

    private void checkAdmin() {
        Integer role = UserContext.getRole();
        if (role == null || role != 2) {
            throw new RuntimeException("无权限访问，仅管理员可操作");
        }
    }

    // ========== 用户管理 ==========
    @GetMapping("/user/list")
    public Result<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            checkAdmin();
            Page<SysUser> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(SysUser::getCreateTime);
            IPage<SysUser> result = sysUserMapper.selectPage(page, wrapper);

            // 清除密码字段
            result.getRecords().forEach(user -> user.setPassword(null));

            Map<String, Object> data = new HashMap<>();
            data.put("list", result.getRecords());
            data.put("total", result.getTotal());
            return Result.success(data);
        } catch (RuntimeException e) {
            return Result.error(403, e.getMessage());
        }
    }

    @PostMapping("/user/update-status")
    public Result<Map<String, Object>> updateUserStatus(@RequestBody Map<String, Object> params) {
        try {
            checkAdmin();
            Long userId = ((Number) params.get("id")).longValue();
            Integer status = ((Number) params.get("status")).intValue();

            SysUser user = sysUserMapper.selectById(userId);
            if (user == null) {
                return Result.error(400, "用户不存在");
            }
            user.setStatus(status);
            sysUserMapper.updateById(user);

            Map<String, Object> result = new HashMap<>();
            result.put("message", "状态更新成功");
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(403, e.getMessage());
        }
    }

    @PostMapping("/user/delete")
    public Result<Map<String, Object>> deleteUser(@RequestBody Map<String, Object> params) {
        try {
            checkAdmin();
            Long userId = ((Number) params.get("id")).longValue();
            sysUserMapper.deleteById(userId);

            Map<String, Object> result = new HashMap<>();
            result.put("message", "删除成功");
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(403, e.getMessage());
        }
    }

    // ========== 知识库管理 ==========
    @GetMapping("/knowledge/list")
    public Result<Map<String, Object>> getAllKnowledgePoints(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            checkAdmin();
            Page<KnowledgePoint> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<KnowledgePoint> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(KnowledgePoint::getCreateTime);
            IPage<KnowledgePoint> result = knowledgePointMapper.selectPage(page, wrapper);

            Map<String, Object> data = new HashMap<>();
            data.put("list", result.getRecords());
            data.put("total", result.getTotal());
            return Result.success(data);
        } catch (RuntimeException e) {
            return Result.error(403, e.getMessage());
        }
    }

    @PostMapping("/knowledge/audit")
    public Result<Map<String, Object>> auditKnowledgePoint(@RequestBody Map<String, Object> params) {
        try {
            checkAdmin();
            Long id = ((Number) params.get("id")).longValue();
            KnowledgePoint kp = knowledgePointMapper.selectById(id);
            if (kp == null) {
                return Result.error(400, "知识点不存在");
            }
            kp.setStatus(1);
            knowledgePointMapper.updateById(kp);

            Map<String, Object> result = new HashMap<>();
            result.put("message", "审核通过");
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(403, e.getMessage());
        }
    }

    @PostMapping("/knowledge/delete")
    public Result<Map<String, Object>> deleteKnowledgePoint(@RequestBody Map<String, Object> params) {
        try {
            checkAdmin();
            Long id = ((Number) params.get("id")).longValue();
            knowledgePointMapper.deleteById(id);

            Map<String, Object> result = new HashMap<>();
            result.put("message", "删除成功");
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(403, e.getMessage());
        }
    }

    // ========== 题库管理 ==========
    @GetMapping("/question/list")
    public Result<Map<String, Object>> getAllQuestions(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            checkAdmin();
            Page<ExamQuestion> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(ExamQuestion::getCreateTime);
            IPage<ExamQuestion> result = examQuestionMapper.selectPage(page, wrapper);

            Map<String, Object> data = new HashMap<>();
            data.put("list", result.getRecords());
            data.put("total", result.getTotal());
            return Result.success(data);
        } catch (RuntimeException e) {
            return Result.error(403, e.getMessage());
        }
    }

    @PostMapping("/question/delete")
    public Result<Map<String, Object>> deleteQuestion(@RequestBody Map<String, Object> params) {
        try {
            checkAdmin();
            Long id = ((Number) params.get("id")).longValue();
            examQuestionMapper.deleteById(id);

            Map<String, Object> result = new HashMap<>();
            result.put("message", "删除成功");
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(403, e.getMessage());
        }
    }

    // ========== 数据统计 ==========
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        try {
            checkAdmin();
            long userCount = sysUserMapper.selectCount(null);
            long studentCount = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, 0));
            long teacherCount = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, 1));
            long knowledgeCount = knowledgePointMapper.selectCount(null);
            long questionCount = examQuestionMapper.selectCount(null);

            Map<String, Object> data = new HashMap<>();
            data.put("userCount", userCount);
            data.put("studentCount", studentCount);
            data.put("teacherCount", teacherCount);
            data.put("knowledgeCount", knowledgeCount);
            data.put("questionCount", questionCount);
            return Result.success(data);
        } catch (RuntimeException e) {
            return Result.error(403, e.getMessage());
        }
    }
}
