package com.qingyan.education.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qingyan.education.entity.UserWrongQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserWrongQuestionMapper extends BaseMapper<UserWrongQuestion> {

    @Select("SELECT " +
            "  w.id, w.question_id, w.user_answer, w.correct_answer, w.is_reviewed, w.create_time, " +
            "  q.subject, q.title, q.question_type, q.option_a, q.option_b, q.option_c, q.option_d, q.analysis, q.knowledge_id " +
            "FROM user_wrong_question w " +
            "LEFT JOIN exam_question q ON w.question_id = q.id " +
            "WHERE w.user_id = #{userId} AND w.is_reviewed = 0 " +
            "ORDER BY w.create_time DESC")
    List<Map<String, Object>> selectWrongQuestions(Long userId);
}
