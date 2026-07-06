package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("study_task")
public class StudyTask {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("plan_id")
    private Long planId;

    @TableField("content")
    private String content;

    @TableField("deadline")
    private java.sql.Date deadline;

    @TableField("status")
    private Integer status;

    @TableField("finish_time")
    private java.util.Date finishTime;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private java.util.Date createTime;
}