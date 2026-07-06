package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.qingyan.education.entity.UserWrongQuestion;
import com.qingyan.education.mapper.UserWrongQuestionMapper;
import com.qingyan.education.service.UserWrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

import java.util.List;
import java.util.Map;

@Service
public class UserWrongQuestionServiceImpl implements UserWrongQuestionService {

    @Autowired
    private UserWrongQuestionMapper userWrongQuestionMapper;

    @Override
    public void recordWrongQuestion(Long userId, Long questionId, String userAnswer, String correctAnswer) {
        if (userId == null || questionId == null) {
            return;
        }

        // 检查是否已存在
        LambdaQueryWrapper<UserWrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserWrongQuestion::getUserId, userId);
        wrapper.eq(UserWrongQuestion::getQuestionId, questionId);
        UserWrongQuestion exist = userWrongQuestionMapper.selectOne(wrapper);

        if (exist != null) {
            // 更新为未复习状态，更新答案
            exist.setUserAnswer(userAnswer);
            exist.setCorrectAnswer(correctAnswer);
            exist.setIsReviewed(0);
            userWrongQuestionMapper.updateById(exist);
        } else {
            UserWrongQuestion record = new UserWrongQuestion();
            record.setUserId(userId);
            record.setQuestionId(questionId);
            record.setUserAnswer(userAnswer);
            record.setCorrectAnswer(correctAnswer);
            record.setIsReviewed(0);
            record.setCreateTime(new Date());
            userWrongQuestionMapper.insert(record);
        }
    }

    @Override
    public boolean markAsReviewed(Long id) {
        LambdaUpdateWrapper<UserWrongQuestion> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserWrongQuestion::getId, id);
        wrapper.set(UserWrongQuestion::getIsReviewed, 1);
        return userWrongQuestionMapper.update(null, wrapper) > 0;
    }

    @Override
    public List<Map<String, Object>> getWrongQuestions(Long userId) {
        return userWrongQuestionMapper.selectWrongQuestions(userId);
    }
}
