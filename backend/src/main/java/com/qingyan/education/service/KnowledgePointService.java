package com.qingyan.education.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qingyan.education.entity.KnowledgePoint;

import java.util.List;
import java.util.Map;

public interface KnowledgePointService {

    boolean addKnowledgePoint(KnowledgePoint knowledgePoint);

    boolean updateKnowledgePoint(KnowledgePoint knowledgePoint);

    boolean deleteKnowledgePoint(Long id);

    IPage<KnowledgePoint> getTeacherKnowledgePointList(int pageNum, int pageSize);

    boolean auditKnowledgePoint(Long id);

    List<KnowledgePoint> getTeacherAllKnowledgePoints();

    IPage<KnowledgePoint> getStudentKnowledgePointList(int pageNum, int pageSize, String subject);

    Map<String, Object> getKnowledgePointDetail(Long id);
}
