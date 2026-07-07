package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user_vocab_record")
public class UserVocabRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("word_id")
    private Long wordId;

    @TableField("status")
    private Integer status;

    @TableField("review_count")
    private Integer reviewCount;

    @TableField("last_review_time")
    private java.util.Date lastReviewTime;

    @TableField("create_time")
    private java.util.Date createTime;
}
