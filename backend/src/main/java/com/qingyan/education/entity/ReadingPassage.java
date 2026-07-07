package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("reading_passage")
public class ReadingPassage {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("passage_text")
    private String passageText;

    @TableField("source")
    private String source;

    @TableField("difficulty")
    private Integer difficulty;

    @TableField("create_time")
    private java.util.Date createTime;
}
