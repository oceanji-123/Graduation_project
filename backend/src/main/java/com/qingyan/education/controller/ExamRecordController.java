package com.qingyan.education.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.ExamQuestion;
import com.qingyan.education.entity.ExamRecord;
import com.qingyan.education.service.ExamRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/exam")
public class ExamRecordController {

    @Autowired
    private ExamRecordService examRecordService;

    @GetMapping("/generate")
    public Result<List<ExamQuestion>> generateExam(
            @RequestParam(required = false) String subject,
            @RequestParam(defaultValue = "20") int count) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可参加模拟考试");
        }

        List<ExamQuestion> questions = examRecordService.generateExamPaper(subject, count);
        // 清除正确答案，避免前端泄露
        questions.forEach(q -> q.setAnswer(null));
        return Result.success(questions);
    }

    @PostMapping("/submit")
    public Result<Map<String, Object>> submitExam(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可提交考试");
        }

        Long userId = Long.valueOf(UserContext.getUserId());
        String subject = (String) params.get("subject");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> answers = (List<Map<String, Object>>) params.get("answers");

        if (answers == null || answers.isEmpty()) {
            return Result.error(400, "答题记录不能为空");
        }

        Map<String, Object> result = examRecordService.submitExam(userId, subject, answers);
        return Result.success(result);
    }

    @GetMapping("/history")
    public Result<Map<String, Object>> getExamHistory(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        Long userId = Long.valueOf(UserContext.getUserId());
        IPage<ExamRecord> page = examRecordService.getExamHistory(userId, pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        return Result.success(result);
    }
}
