-- 建库
CREATE DATABASE IF NOT EXISTS qingyan_education DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE qingyan_education;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(20) NOT NULL UNIQUE COMMENT '登录用户名',
    password VARCHAR(100) NOT NULL COMMENT '加密密码',
    real_name VARCHAR(20) COMMENT '真实姓名',
    role TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0学生/1老师/2管理员',
    phone VARCHAR(11) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像地址',
    base_level VARCHAR(50) COMMENT '学生学习基础（仅学生用）',
    target_exam VARCHAR(50) COMMENT '学生目标考试（仅学生用）',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：0禁用/1启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 知识点表
CREATE TABLE IF NOT EXISTS knowledge_point (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    subject VARCHAR(20) NOT NULL COMMENT '所属科目',
    chapter VARCHAR(50) NOT NULL COMMENT '所属章节',
    point_name VARCHAR(100) NOT NULL COMMENT '知识点名称',
    content TEXT NOT NULL COMMENT '知识点内容',
    difficulty TINYINT NOT NULL DEFAULT 1 COMMENT '难度：1-5',
    create_teacher_id BIGINT NOT NULL COMMENT '上传老师ID（关联sys_user.id）',
    year VARCHAR(10) COMMENT '考试年份',
    is_real TINYINT NOT NULL DEFAULT 0 COMMENT '是否真题：0否/1是',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待审核/1已发布',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识点表';

-- 3. 题库题目表
CREATE TABLE IF NOT EXISTS exam_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    subject VARCHAR(20) NOT NULL COMMENT '所属科目',
    question_type TINYINT NOT NULL DEFAULT 0 COMMENT '题型：0选择题/1判断题',
    title TEXT NOT NULL COMMENT '题干',
    option_a VARCHAR(255) COMMENT '选项A',
    option_b VARCHAR(255) COMMENT '选项B',
    option_c VARCHAR(255) COMMENT '选项C',
    option_d VARCHAR(255) COMMENT '选项D',
    answer VARCHAR(10) NOT NULL COMMENT '正确答案',
    analysis TEXT COMMENT '答案解析',
    difficulty TINYINT NOT NULL DEFAULT 1 COMMENT '难度：1-5',
    knowledge_id BIGINT NOT NULL COMMENT '关联知识点ID（knowledge_point.id）',
    create_teacher_id BIGINT NOT NULL COMMENT '上传老师ID（sys_user.id）',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待审核/1已发布',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库题目表';

-- 4. 用户学情记录表
CREATE TABLE IF NOT EXISTS user_knowledge_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '学生ID（sys_user.id）',
    knowledge_id BIGINT NOT NULL COMMENT '知识点ID（knowledge_point.id）',
    master_score INT NOT NULL DEFAULT 0 COMMENT '掌握分数：0-100',
    is_weak TINYINT NOT NULL DEFAULT 0 COMMENT '是否薄弱：0否/1是',
    right_count INT NOT NULL DEFAULT 0 COMMENT '做对题数',
    total_count INT NOT NULL DEFAULT 0 COMMENT '总做题数',
    study_time INT NOT NULL DEFAULT 0 COMMENT '累计学习时长（分钟）',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY idx_user_knowledge (user_id, knowledge_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户学情记录表';

-- 5. 学习计划表
CREATE TABLE IF NOT EXISTS study_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '学生ID（sys_user.id）',
    subject VARCHAR(20) NOT NULL COMMENT '科目',
    content TEXT NOT NULL COMMENT '计划内容',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0AI草稿/1待审核/2已发布',
    audit_teacher_id BIGINT COMMENT '审核老师ID（sys_user.id）',
    audit_remark VARCHAR(255) COMMENT '审核备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    audit_time DATETIME COMMENT '审核时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习计划表';

-- 6. 学习任务表
CREATE TABLE IF NOT EXISTS study_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '学生ID（sys_user.id）',
    plan_id BIGINT COMMENT '关联计划ID（study_plan.id）',
    content VARCHAR(255) NOT NULL COMMENT '任务内容',
    deadline DATE COMMENT '截止日期',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0未完成/1已完成',
    finish_time DATETIME COMMENT '完成时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习任务表';

-- 7. AI会话表
CREATE TABLE IF NOT EXISTS ai_session (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID（sys_user.id）',
    title VARCHAR(100) NOT NULL DEFAULT '新会话' COMMENT '会话标题',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI会话表';

-- 8. AI对话记录表
CREATE TABLE IF NOT EXISTS ai_chat_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    session_id BIGINT NOT NULL COMMENT '会话ID（ai_session.id）',
    user_id BIGINT NOT NULL COMMENT '用户ID（sys_user.id）',
    user_question TEXT NOT NULL COMMENT '用户问题',
    ai_answer TEXT NOT NULL COMMENT 'AI回答',
    ref_question_id BIGINT COMMENT '引用题库题目ID（exam_question.id，可空）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话记录表';

-- 9. 资源商品表
CREATE TABLE IF NOT EXISTS edu_resource (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    type TINYINT NOT NULL COMMENT '资源类型：0真题/1视频/2会员',
    title VARCHAR(100) NOT NULL COMMENT '商品名称',
    price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '价格（元）',
    cover VARCHAR(255) COMMENT '封面图地址',
    file_url VARCHAR(255) COMMENT '文件/视频地址',
    description TEXT COMMENT '商品描述',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0下架/1上架',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源商品表';

-- 10. 订单表
CREATE TABLE IF NOT EXISTS edu_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID（sys_user.id）',
    resource_id BIGINT NOT NULL COMMENT '资源ID（edu_resource.id）',
    amount DECIMAL(10,2) NOT NULL COMMENT '订单金额（元）',
    pay_status TINYINT NOT NULL DEFAULT 0 COMMENT '支付状态：0未支付/1已支付',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    pay_time DATETIME COMMENT '支付时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 11. 用户错题表
CREATE TABLE IF NOT EXISTS user_wrong_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '学生ID（sys_user.id）',
    question_id BIGINT NOT NULL COMMENT '题目ID（exam_question.id）',
    user_answer VARCHAR(10) COMMENT '学生提交的答案',
    correct_answer VARCHAR(10) NOT NULL COMMENT '正确答案',
    is_reviewed TINYINT NOT NULL DEFAULT 0 COMMENT '是否已复习：0否/1是',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY idx_user_question (user_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户错题表';

-- 12. 考试记录表
CREATE TABLE IF NOT EXISTS exam_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '学生ID（sys_user.id）',
    subject VARCHAR(20) COMMENT '科目',
    total_count INT DEFAULT 0 COMMENT '总题数',
    right_count INT DEFAULT 0 COMMENT '答对题数',
    score INT DEFAULT 0 COMMENT '得分（百分制）',
    answers TEXT COMMENT 'JSON格式答题记录',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '考试时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- 13. 阅读理解文章表
CREATE TABLE IF NOT EXISTS reading_passage (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    passage_text TEXT NOT NULL COMMENT '文章内容',
    source VARCHAR(100) COMMENT '来源',
    difficulty TINYINT NOT NULL DEFAULT 2 COMMENT '难度：1简单/2中等/3困难',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='阅读理解文章表';

-- 14. 系统配置表
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    config_key VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    description VARCHAR(255) COMMENT '配置说明',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 14. 单词本表
CREATE TABLE IF NOT EXISTS vocab_word (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    word VARCHAR(50) NOT NULL COMMENT '英文单词',
    phonetic VARCHAR(100) COMMENT '音标',
    meaning_cn VARCHAR(500) NOT NULL COMMENT '中文释义',
    frequency VARCHAR(20) COMMENT '词频等级：高频/中频/低频',
    difficulty TINYINT NOT NULL DEFAULT 1 COMMENT '难度：1基础/2进阶/3冲刺',
    root_affix VARCHAR(255) COMMENT '词根词缀',
    example_sentence TEXT COMMENT '英文例句',
    example_cn TEXT COMMENT '例句中文翻译',
    synonyms VARCHAR(500) COMMENT '近义词',
    collocation VARCHAR(500) COMMENT '常用搭配',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='单词本表';

-- 15. 用户单词背诵记录表
CREATE TABLE IF NOT EXISTS user_vocab_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '学生ID',
    word_id BIGINT NOT NULL COMMENT '单词ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '掌握状态：0未学习/1已掌握/2模糊/3未掌握',
    review_count INT NOT NULL DEFAULT 0 COMMENT '复习次数',
    last_review_time DATETIME COMMENT '最后复习时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY idx_user_word (user_id, word_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户单词背诵记录表';

-- 16. 每日长难句表
CREATE TABLE IF NOT EXISTS daily_sentence (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    sentence_en TEXT NOT NULL COMMENT '英文长难句',
    sentence_cn TEXT NOT NULL COMMENT '中文翻译',
    grammar_analysis TEXT COMMENT '语法分析',
    key_words VARCHAR(500) COMMENT '关键词/生词',
    difficulty TINYINT NOT NULL DEFAULT 2 COMMENT '难度：1基础/2进阶/3冲刺',
    source VARCHAR(100) COMMENT '来源（考研真题/模拟等）',
    show_date VARCHAR(10) COMMENT '展示日期（YYYY-MM-DD）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日长难句表';
