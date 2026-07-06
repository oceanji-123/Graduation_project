package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qingyan.education.entity.ExamQuestion;
import com.qingyan.education.entity.KnowledgePoint;
import com.qingyan.education.mapper.ExamQuestionMapper;
import com.qingyan.education.mapper.KnowledgePointMapper;
import com.qingyan.education.service.KnowledgePointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KnowledgePointServiceImpl implements KnowledgePointService {

    @Autowired
    private KnowledgePointMapper knowledgePointMapper;

    @Autowired
    private ExamQuestionMapper examQuestionMapper;

    @Override
    public boolean addKnowledgePoint(KnowledgePoint knowledgePoint) {
        try {
            knowledgePoint.setStatus(0);
            int result = knowledgePointMapper.insert(knowledgePoint);
            System.out.println("新增知识点结果: " + result + ", 知识点ID: " + knowledgePoint.getId());
            return result > 0;
        } catch (Exception e) {
            System.out.println("新增知识点失败: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public boolean updateKnowledgePoint(KnowledgePoint knowledgePoint) {
        return knowledgePointMapper.updateById(knowledgePoint) > 0;
    }

    @Override
    public boolean deleteKnowledgePoint(Long id) {
        // 检查是否有题目关联此知识点
        LambdaQueryWrapper<ExamQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamQuestion::getKnowledgeId, id);
        Long count = examQuestionMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RuntimeException("该知识点下有关联题目，无法删除");
        }
        return knowledgePointMapper.deleteById(id) > 0;
    }

    @Override
    public IPage<KnowledgePoint> getTeacherKnowledgePointList(int pageNum, int pageSize) {
        Page<KnowledgePoint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<KnowledgePoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(KnowledgePoint::getCreateTime);
        return knowledgePointMapper.selectPage(page, wrapper);
    }

    @Override
    public boolean auditKnowledgePoint(Long id) {
        KnowledgePoint knowledgePoint = knowledgePointMapper.selectById(id);
        if (knowledgePoint == null) {
            return false;
        }
        knowledgePoint.setStatus(1);
        return knowledgePointMapper.updateById(knowledgePoint) > 0;
    }

    @Override
    public List<KnowledgePoint> getTeacherAllKnowledgePoints() {
        LambdaQueryWrapper<KnowledgePoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgePoint::getStatus, 1);
        wrapper.orderByDesc(KnowledgePoint::getCreateTime);
        return knowledgePointMapper.selectList(wrapper);
    }

    @Override
    public IPage<KnowledgePoint> getStudentKnowledgePointList(int pageNum, int pageSize, String subject) {
        Page<KnowledgePoint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<KnowledgePoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgePoint::getStatus, 1);
        if (subject != null && !subject.isEmpty()) {
            wrapper.eq(KnowledgePoint::getSubject, subject);
        }
        wrapper.orderByDesc(KnowledgePoint::getCreateTime);
        return knowledgePointMapper.selectPage(page, wrapper);
    }

    @Override
    public Map<String, Object> getKnowledgePointDetail(Long id) {
        Map<String, Object> result = new HashMap<>();
        KnowledgePoint knowledgePoint = knowledgePointMapper.selectById(id);
        if (knowledgePoint == null) {
            result.put("success", false);
            result.put("message", "知识点不存在");
            return result;
        }
        result.put("success", true);
        result.put("data", knowledgePoint);
        return result;
    }
}
