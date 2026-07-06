package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("study_plan")
public class StudyPlan {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("subject")
    private String subject;

    @TableField("content")
    private String content;

    @TableField("status")
    private Integer status;

    @TableField("audit_teacher_id")
    private Long auditTeacherId;

    @TableField("audit_remark")
    private String auditRemark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private java.util.Date createTime;

    @TableField("audit_time")
    private java.util.Date auditTime;

    @TableField("current_level")
    private String currentLevel;

    @TableField("target_score")
    private Integer targetScore;

    @TableField("daily_hours")
    private Integer dailyHours;

    @TableField("weak_points")
    private String weakPoints;

    @TableField("plan_items")
    private String planItems;

    @TableField("start_date")
    private String startDate;

    @TableField("end_date")
    private String endDate;

    @TableField("total_days")
    private Integer totalDays;
}