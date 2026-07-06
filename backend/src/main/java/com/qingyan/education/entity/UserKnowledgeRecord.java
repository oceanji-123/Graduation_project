package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user_knowledge_record")
public class UserKnowledgeRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("knowledge_id")
    private Long knowledgeId;

    @TableField("master_score")
    private Integer masterScore;

    @TableField("is_weak")
    private Integer isWeak;

    @TableField("right_count")
    private Integer rightCount;

    @TableField("total_count")
    private Integer totalCount;

    @TableField("study_time")
    private Integer studyTime;

    @TableField("update_time")
    private java.util.Date updateTime;
}
