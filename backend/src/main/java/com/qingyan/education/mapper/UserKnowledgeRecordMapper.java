package com.qingyan.education.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qingyan.education.entity.UserKnowledgeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserKnowledgeRecordMapper extends BaseMapper<UserKnowledgeRecord> {

    @Select("SELECT " +
            "  k.subject as subject, " +
            "  COUNT(*) as totalKnowledge, " +
            "  SUM(CASE WHEN r.is_weak = 0 THEN 1 ELSE 0 END) as masteredCount, " +
            "  SUM(CASE WHEN r.is_weak = 1 THEN 1 ELSE 0 END) as weakCount " +
            "FROM user_knowledge_record r " +
            "LEFT JOIN knowledge_point k ON r.knowledge_id = k.id " +
            "WHERE r.user_id = #{userId} " +
            "GROUP BY k.subject")
    List<Map<String, Object>> selectSubjectStats(Long userId);

    @Select("SELECT " +
            "  r.*, " +
            "  k.point_name as pointName, " +
            "  k.chapter as chapter, " +
            "  k.subject as subject " +
            "FROM user_knowledge_record r " +
            "LEFT JOIN knowledge_point k ON r.knowledge_id = k.id " +
            "WHERE r.user_id = #{userId} AND r.is_weak = 1 " +
            "ORDER BY r.master_score ASC " +
            "LIMIT 10")
    List<Map<String, Object>> selectWeakPoints(Long userId);
}
