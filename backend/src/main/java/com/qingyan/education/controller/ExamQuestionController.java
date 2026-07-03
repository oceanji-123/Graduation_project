package com.qingyan.education.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.ExamQuestion;
import com.qingyan.education.service.ExamQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/question")
public class ExamQuestionController {

    @Autowired
    private ExamQuestionService examQuestionService;

    @PostMapping("/add")
    public Result<Map<String, Object>> addQuestion(@RequestBody ExamQuestion examQuestion) {
        System.out.println("=== 收到新增题目请求 ===");
        System.out.println("subject: " + examQuestion.getSubject());
        System.out.println("questionType: " + examQuestion.getQuestionType());
        System.out.println("title: " + examQuestion.getTitle());
        System.out.println("optionA: " + examQuestion.getOptionA());
        System.out.println("optionB: " + examQuestion.getOptionB());
        System.out.println("optionC: " + examQuestion.getOptionC());
        System.out.println("optionD: " + examQuestion.getOptionD());
        System.out.println("answer: " + examQuestion.getAnswer());
        System.out.println("analysis: " + examQuestion.getAnalysis());
        System.out.println("difficulty: " + examQuestion.getDifficulty());
        System.out.println("knowledgeId: " + examQuestion.getKnowledgeId());

        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可新增题目");
        }

        boolean success = examQuestionService.addQuestion(examQuestion);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "题目新增成功");
            return Result.success(result);
        } else {
            return Result.error("题目新增失败");
        }
    }

    @PutMapping("/update")
    public Result<Map<String, Object>> updateQuestion(@RequestBody ExamQuestion examQuestion) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可修改题目");
        }

        boolean success = examQuestionService.updateQuestion(examQuestion);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "题目修改成功");
            return Result.success(result);
        } else {
            return Result.error("题目修改失败");
        }
    }

    @PostMapping("/delete")
    public Result<Map<String, Object>> deleteQuestion(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可删除题目");
        }

        Long id = ((Number) params.get("id")).longValue();
        boolean success = examQuestionService.deleteQuestion(id);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "题目删除成功");
            return Result.success(result);
        } else {
            return Result.error("题目删除失败");
        }
    }

    @GetMapping("/teacher/list")
    public Result<Map<String, Object>> getTeacherQuestionList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可查看");
        }

        IPage<ExamQuestion> page = examQuestionService.getTeacherQuestionList(pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    @PostMapping("/review")
    public Result<Map<String, Object>> auditQuestion(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            return Result.error(403, "无权限访问，仅教师可审核题目");
        }

        Long id = ((Number) params.get("id")).longValue();
        boolean success = examQuestionService.auditQuestion(id);
        if (success) {
            Map<String, Object> result = new HashMap<>();
            result.put("message", "题目审核通过");
            return Result.success(result);
        } else {
            return Result.error("题目审核失败，题目不存在");
        }
    }

    @GetMapping("/student/list")
    public Result<Map<String, Object>> getStudentQuestionList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        IPage<ExamQuestion> page = examQuestionService.getStudentQuestionList(pageNum, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    @PostMapping("/submit")
    public Result<Map<String, Object>> submitAnswer(@RequestBody Map<String, Object> params) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可提交答案");
        }

        Long questionId = ((Number) params.get("questionId")).longValue();
        String userAnswer = (String) params.get("userAnswer");

        Map<String, Object> result = examQuestionService.submitAnswer(questionId, userAnswer);
        boolean success = (Boolean) result.get("success");
        if (success) {
            return Result.success(result);
        } else {
            return Result.error(400, (String) result.get("message"));
        }
    }
}