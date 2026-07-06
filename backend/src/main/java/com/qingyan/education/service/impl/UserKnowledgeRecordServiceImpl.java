package com.qingyan.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qingyan.education.entity.UserKnowledgeRecord;
import com.qingyan.education.mapper.UserKnowledgeRecordMapper;
import com.qingyan.education.service.UserKnowledgeRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserKnowledgeRecordServiceImpl implements UserKnowledgeRecordService {

    @Autowired
    private UserKnowledgeRecordMapper userKnowledgeRecordMapper;

    @Override
    public void updateStudyRecord(Long userId, Long knowledgeId, boolean isCorrect) {
        if (userId == null || knowledgeId == null) {
            return;
        }

        LambdaQueryWrapper<UserKnowledgeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserKnowledgeRecord::getUserId, userId);
        wrapper.eq(UserKnowledgeRecord::getKnowledgeId, knowledgeId);
        UserKnowledgeRecord record = userKnowledgeRecordMapper.selectOne(wrapper);

        if (record == null) {
            record = new UserKnowledgeRecord();
            record.setUserId(userId);
            record.setKnowledgeId(knowledgeId);
            record.setTotalCount(1);
            record.setRightCount(isCorrect ? 1 : 0);
            record.setStudyTime(1);
        } else {
            record.setTotalCount(record.getTotalCount() + 1);
            record.setRightCount(record.getRightCount() + (isCorrect ? 1 : 0));
            record.setStudyTime(record.getStudyTime() + 1);
        }

        // 计算掌握分数
        int masterScore = (int) ((record.getRightCount() * 100.0) / record.getTotalCount());
        record.setMasterScore(masterScore);
        record.setIsWeak(masterScore < 60 ? 1 : 0);
        record.setUpdateTime(new Date());

        if (record.getId() == null) {
            userKnowledgeRecordMapper.insert(record);
        } else {
            userKnowledgeRecordMapper.updateById(record);
        }
    }

    @Override
    public Map<String, Object> getStudyOverview(Long userId) {
        Map<String, Object> overview = new HashMap<>();

        LambdaQueryWrapper<UserKnowledgeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserKnowledgeRecord::getUserId, userId);
        List<UserKnowledgeRecord> list = userKnowledgeRecordMapper.selectList(wrapper);

        int totalCount = list.stream().mapToInt(UserKnowledgeRecord::getTotalCount).sum();
        int rightCount = list.stream().mapToInt(UserKnowledgeRecord::getRightCount).sum();
        int weakCount = (int) list.stream().filter(r -> r.getIsWeak() != null && r.getIsWeak() == 1).count();
        int studyTime = list.stream().mapToInt(UserKnowledgeRecord::getStudyTime).sum();

        overview.put("totalQuestions", totalCount);
        overview.put("rightQuestions", rightCount);
        overview.put("accuracy", totalCount > 0 ? (int) ((rightCount * 100.0) / totalCount) : 0);
        overview.put("weakCount", weakCount);
        overview.put("studyTime", studyTime);
        overview.put("knowledgeCount", list.size());

        return overview;
    }

    @Override
    public List<Map<String, Object>> getSubjectStats(Long userId) {
        return userKnowledgeRecordMapper.selectSubjectStats(userId);
    }

    @Override
    public List<Map<String, Object>> getWeakPoints(Long userId) {
        return userKnowledgeRecordMapper.selectWeakPoints(userId);
    }
}
