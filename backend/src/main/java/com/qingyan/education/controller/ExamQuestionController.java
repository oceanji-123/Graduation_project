package com.qingyan.education.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qingyan.education.common.Result;
import com.qingyan.education.common.UserContext;
import com.qingyan.education.entity.ExamQuestion;
import com.qingyan.education.mapper.ExamQuestionMapper;
import com.qingyan.education.service.AiChatService;
import com.qingyan.education.service.ExamQuestionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/question")
public class ExamQuestionController {

    @Autowired
    private ExamQuestionService examQuestionService;

    @Autowired
    private ExamQuestionMapper examQuestionMapper;

    @Autowired
    private AiChatService aiChatService;

    private final ObjectMapper objectMapper = new ObjectMapper();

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

    @GetMapping("/real/list")
    public Result<Map<String, Object>> getRealQuestions(
            @RequestParam(required = false) String year,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        Page<ExamQuestion> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamQuestion::getStatus, 1);
        wrapper.eq(ExamQuestion::getIsReal, 1);
        if (year != null && !year.isEmpty()) {
            wrapper.eq(ExamQuestion::getYear, year);
        }
        wrapper.orderByDesc(ExamQuestion::getYear);
        IPage<ExamQuestion> result = examQuestionMapper.selectPage(page, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @GetMapping("/real/years")
    public Result<List<String>> getRealQuestionYears() {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可查看");
        }

        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamQuestion::getStatus, 1);
        wrapper.eq(ExamQuestion::getIsReal, 1);
        wrapper.isNotNull(ExamQuestion::getYear);
        wrapper.groupBy(ExamQuestion::getYear);
        wrapper.orderByDesc(ExamQuestion::getYear);
        List<ExamQuestion> list = examQuestionMapper.selectList(wrapper);
        List<String> years = list.stream().map(ExamQuestion::getYear).distinct().toList();
        return Result.success(years);
    }

    @PostMapping("/ai-generate")
    public Result<Map<String, Object>> aiGenerateQuestions(
            @RequestParam Integer questionType,
            @RequestParam Integer difficulty,
            @RequestParam(defaultValue = "5") Integer count) {
        Integer role = UserContext.getRole();
        if (role == null || role != 0) {
            return Result.error(403, "无权限访问，仅学生可使用");
        }

        String jsonStr = aiChatService.generateExamQuestions(questionType, difficulty, count);
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            return Result.error("AI生成题目失败，请稍后重试");
        }

        try {
            String cleanJson = jsonStr.trim();
            if (cleanJson.startsWith("```json")) {
                cleanJson = cleanJson.substring(7);
            } else if (cleanJson.startsWith("```")) {
                cleanJson = cleanJson.substring(3);
            }
            if (cleanJson.endsWith("```")) {
                cleanJson = cleanJson.substring(0, cleanJson.length() - 3);
            }
            cleanJson = cleanJson.trim();

            JsonNode arrayNode = objectMapper.readTree(cleanJson);
            if (!arrayNode.isArray()) {
                return Result.error("AI返回数据格式错误");
            }

            List<ExamQuestion> generatedList = new ArrayList<>();
            int added = 0;
            for (JsonNode node : arrayNode) {
                ExamQuestion q = new ExamQuestion();
                q.setSubject("英语");
                q.setQuestionType(questionType);
                q.setTitle(getText(node, "title"));
                q.setOptionA(getText(node, "optionA"));
                q.setOptionB(getText(node, "optionB"));
                q.setOptionC(getText(node, "optionC"));
                q.setOptionD(getText(node, "optionD"));
                q.setAnswer(getText(node, "answer"));
                q.setAnalysis(getText(node, "analysis"));
                q.setDifficulty(difficulty);
                q.setStatus(1);
                q.setIsReal(0);
                q.setCreateTeacherId(-1L);

                if (q.getTitle() != null && !q.getTitle().trim().isEmpty()
                        && q.getAnswer() != null && !q.getAnswer().trim().isEmpty()) {
                    examQuestionMapper.insert(q);
                    generatedList.add(q);
                    added++;
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("count", added);
            result.put("list", generatedList);
            return Result.success(result);
        } catch (Exception e) {
            System.out.println("解析AI题目失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("解析AI题目失败: " + e.getMessage());
        }
    }

    private String getText(JsonNode node, String field) {
        JsonNode child = node.path(field);
        return child.isTextual() ? child.asText() : null;
    }
}