package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("daily_sentence")
public class DailySentence {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("sentence_en")
    private String sentenceEn;

    @TableField("sentence_cn")
    private String sentenceCn;

    @TableField("grammar_analysis")
    private String grammarAnalysis;

    @TableField("key_words")
    private String keyWords;

    @TableField("difficulty")
    private Integer difficulty;

    @TableField("source")
    private String source;

    @TableField("show_date")
    private String showDate;

    @TableField("create_time")
    private java.util.Date createTime;
}
