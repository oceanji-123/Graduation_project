package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("knowledge_point")
public class KnowledgePoint {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("subject")
    private String subject;

    @TableField("chapter")
    private String chapter;

    @TableField("point_name")
    private String pointName;

    @TableField("content")
    private String content;

    @TableField("difficulty")
    private Integer difficulty;

    @TableField(value = "create_teacher_id", fill = FieldFill.INSERT)
    private Long createTeacherId;

    @TableField("status")
    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private java.util.Date createTime;
}
