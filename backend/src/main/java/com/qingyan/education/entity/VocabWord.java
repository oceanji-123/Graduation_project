package com.qingyan.education.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("vocab_word")
public class VocabWord {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("word")
    private String word;

    @TableField("phonetic")
    private String phonetic;

    @TableField("meaning_cn")
    private String meaningCn;

    @TableField("frequency")
    private String frequency;

    @TableField("difficulty")
    private Integer difficulty;

    @TableField("root_affix")
    private String rootAffix;

    @TableField("example_sentence")
    private String exampleSentence;

    @TableField("example_cn")
    private String exampleCn;

    @TableField("synonyms")
    private String synonyms;

    @TableField("collocation")
    private String collocation;

    @TableField("create_time")
    private java.util.Date createTime;
}
