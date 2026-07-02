package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_user")
public class SysUser {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("username")
    private String username;

    @TableField("password")
    private String password;

    @TableField("real_name")
    private String realName;

    @TableField("role")
    private Integer role;

    @TableField("phone")
    private String phone;

    @TableField("avatar")
    private String avatar;

    @TableField("base_level")
    private String baseLevel;

    @TableField("target_exam")
    private String targetExam;

    @TableField("status")
    private Integer status;

    @TableField("create_time")
    private java.util.Date createTime;
}
