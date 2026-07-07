package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("exam_question")
public class ExamQuestion {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("subject")
    private String subject;

    @TableField("question_type")
    private Integer questionType;

    @TableField("title")
    private String title;

    @TableField("option_a")
    private String optionA;

    @TableField("option_b")
    private String optionB;

    @TableField("option_c")
    private String optionC;

    @TableField("option_d")
    private String optionD;

    @TableField("answer")
    private String answer;

    @TableField("analysis")
    private String analysis;

    @TableField("difficulty")
    private Integer difficulty;

    @TableField("knowledge_id")
    private Long knowledgeId;

    @TableField(value = "create_teacher_id", fill = FieldFill.INSERT)
    private Long createTeacherId;

    @TableField("year")
    private String year;

    @TableField("is_real")
    private Integer isReal;

    @TableField("status")
    private Integer status;

    @TableField("passage_id")
    private Long passageId;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private java.util.Date createTime;
}