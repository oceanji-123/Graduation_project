package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("exam_record")
public class ExamRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("subject")
    private String subject;

    @TableField("total_count")
    private Integer totalCount;

    @TableField("right_count")
    private Integer rightCount;

    @TableField("score")
    private Integer score;

    @TableField("answers")
    private String answers;

    @TableField("create_time")
    private java.util.Date createTime;
}
