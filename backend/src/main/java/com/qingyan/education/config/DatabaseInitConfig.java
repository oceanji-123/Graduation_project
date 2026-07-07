package com.qingyan.education.config;

import cn.hutool.crypto.digest.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

@Component
public class DatabaseInitConfig implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, "exam_question", "%");
            Set<String> existingColumns = new HashSet<>();
            while (columns.next()) {
                existingColumns.add(columns.getString("COLUMN_NAME"));
            }

            if (!existingColumns.contains("create_teacher_id")) {
                stmt.execute("ALTER TABLE exam_question ADD COLUMN create_teacher_id BIGINT COMMENT '上传老师id'");
            }
            if (!existingColumns.contains("year")) {
                stmt.execute("ALTER TABLE exam_question ADD COLUMN year VARCHAR(10) COMMENT '考试年份'");
            }
            if (!existingColumns.contains("is_real")) {
                stmt.execute("ALTER TABLE exam_question ADD COLUMN is_real TINYINT DEFAULT 0 COMMENT '是否真题0否/1是'");
            }

            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN subject VARCHAR(20) COMMENT '科目'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN question_type TINYINT COMMENT '题型0选择/1判断'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN title TEXT COMMENT '题干'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN option_a VARCHAR(255) COMMENT '选项A'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN option_b VARCHAR(255) COMMENT '选项B'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN option_c VARCHAR(255) COMMENT '选项C'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN option_d VARCHAR(255) COMMENT '选项D'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN analysis TEXT COMMENT '解析'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN difficulty TINYINT COMMENT '难度1-5'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN knowledge_id BIGINT COMMENT '知识点id'");
            stmt.execute("ALTER TABLE exam_question MODIFY COLUMN status TINYINT DEFAULT 0 COMMENT '状态0待审核/1已发布'");

            if (existingColumns.contains("score")) {
                stmt.execute("ALTER TABLE exam_question DROP COLUMN score");
            }
            if (existingColumns.contains("update_time")) {
                stmt.execute("ALTER TABLE exam_question DROP COLUMN update_time");
            }

            // 检查并创建 sys_config 表
            ResultSet sysConfigTables = metaData.getTables(null, null, "sys_config", null);
            if (!sysConfigTables.next()) {
                stmt.execute("CREATE TABLE sys_config (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID'," +
                    "config_key VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键'," +
                    "config_value VARCHAR(500) COMMENT '配置值'," +
                    "description VARCHAR(255) COMMENT '配置说明'," +
                    "create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表'");
                System.out.println("sys_config 表创建成功");
            }

            // 初始化默认管理员账号
            ResultSet adminRs = stmt.executeQuery("SELECT COUNT(*) FROM sys_user WHERE username = 'admin'");
            adminRs.next();
            if (adminRs.getInt(1) == 0) {
                String adminPw = BCrypt.hashpw("admin123");
                stmt.execute("INSERT INTO sys_user (username, password, real_name, role, status) VALUES " +
                    "('admin', '" + adminPw + "', '系统管理员', 2, 1)");
                System.out.println("默认管理员账号创建成功: admin / admin123");
            }

            // 初始化默认教师账号
            ResultSet teacherRs = stmt.executeQuery("SELECT COUNT(*) FROM sys_user WHERE username = 'teacher'");
            teacherRs.next();
            if (teacherRs.getInt(1) == 0) {
                String teacherPw = BCrypt.hashpw("teacher123");
                stmt.execute("INSERT INTO sys_user (username, password, real_name, role, status) VALUES " +
                    "('teacher', '" + teacherPw + "', '测试教师', 1, 1)");
                System.out.println("默认教师账号创建成功: teacher / teacher123");
            }

            // 初始化默认学生账号
            ResultSet studentRs = stmt.executeQuery("SELECT COUNT(*) FROM sys_user WHERE username = 'student'");
            studentRs.next();
            if (studentRs.getInt(1) == 0) {
                String studentPw = BCrypt.hashpw("student123");
                stmt.execute("INSERT INTO sys_user (username, password, real_name, role, status, base_level, target_exam) VALUES " +
                    "('student', '" + studentPw + "', '测试学生', 0, 1, '中等', '考研英语')");
                System.out.println("默认学生账号创建成功: student / student123");
            }

            // 检查并扩展 study_plan 表字段
            ResultSet planColumns = metaData.getColumns(null, null, "study_plan", "%");
            Set<String> planExistingColumns = new HashSet<>();
            while (planColumns.next()) {
                planExistingColumns.add(planColumns.getString("COLUMN_NAME"));
            }
            if (!planExistingColumns.contains("current_level")) {
                stmt.execute("ALTER TABLE study_plan ADD COLUMN current_level VARCHAR(20) COMMENT '当前水平'");
            }
            if (!planExistingColumns.contains("target_score")) {
                stmt.execute("ALTER TABLE study_plan ADD COLUMN target_score INT COMMENT '目标分数'");
            }
            if (!planExistingColumns.contains("daily_hours")) {
                stmt.execute("ALTER TABLE study_plan ADD COLUMN daily_hours INT COMMENT '每日学习时长'");
            }
            if (!planExistingColumns.contains("weak_points")) {
                stmt.execute("ALTER TABLE study_plan ADD COLUMN weak_points TEXT COMMENT '薄弱环节'");
            }
            if (!planExistingColumns.contains("plan_items")) {
                stmt.execute("ALTER TABLE study_plan ADD COLUMN plan_items TEXT COMMENT '计划明细JSON'");
            }
            if (!planExistingColumns.contains("start_date")) {
                stmt.execute("ALTER TABLE study_plan ADD COLUMN start_date VARCHAR(20) COMMENT '开始日期'");
            }
            if (!planExistingColumns.contains("end_date")) {
                stmt.execute("ALTER TABLE study_plan ADD COLUMN end_date VARCHAR(20) COMMENT '结束日期'");
            }
            if (!planExistingColumns.contains("total_days")) {
                stmt.execute("ALTER TABLE study_plan ADD COLUMN total_days INT COMMENT '总天数'");
            }

            // 检查并扩展 user_wrong_question 表字段
            ResultSet wrongColumns = metaData.getColumns(null, null, "user_wrong_question", "%");
            Set<String> wrongExistingColumns = new HashSet<>();
            while (wrongColumns.next()) {
                wrongExistingColumns.add(wrongColumns.getString("COLUMN_NAME"));
            }
            if (!wrongExistingColumns.contains("update_time")) {
                stmt.execute("ALTER TABLE user_wrong_question ADD COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'");
            }

            // 初始化默认系统配置
            stmt.execute("INSERT IGNORE INTO sys_config (config_key, config_value, description) VALUES " +
                "('system.name', '清言教育', '系统名称')," +
                "('ai.model', 'qwen-turbo', 'AI默认模型')," +
                "('register.open', '1', '是否开放注册（1是/0否）')," +
                "('exam.default_count', '20', '模拟考试默认题数')," +
                "('exam.default_time', '30', '模拟考试默认时长（分钟）')");

            // 初始化考研英语知识点（INSERT IGNORE避免重复）
            stmt.execute("INSERT IGNORE INTO knowledge_point (subject, chapter, point_name, content, difficulty, create_teacher_id, status) VALUES " +
                "('英语', '核心词汇', '考研高频核心词', '考研英语大纲要求5500词，其中高频核心词约2200个，是历年真题中出现频率大于等于10次的词汇，是备考重点，优先掌握高频词可以覆盖80%的阅读内容，例如：advocate、address、compromise、feature等词均为高频多义词，需要掌握多个释义。', 1, 2, 1)," +
                "('英语', '核心词汇', '熟词僻义考点', '考研英语重点考察词汇的生僻释义，例如：school表示学派、address表示解决或演讲、game表示猎物或规则、run表示运营或持续，这类考点是阅读和翻译的常见失分点，不能只记单词的常见意思。', 2, 2, 1)," +
                "('英语', '语法长难句', '长难句拆分方法', '长难句拆分四步法：1. 找谓语动词确定主句；2. 找连词区分从句；3. 找介词短语划分修饰成分；4. 调整语序通顺翻译。核心是先抓句子主干（主谓宾），再剥离定语、状语等修饰成分，不要逐字翻译。', 2, 2, 1)," +
                "('英语', '语法长难句', '非谓语动词考点', '非谓语动词包括doing（主动或进行）、done（被动或完成）、to do（目的或将来），在句中可以做定语、状语、补语，是长难句中最常见的修饰成分，判断非谓语的逻辑主语是解题关键。', 3, 2, 1)," +
                "('英语', '阅读理解', '主旨题解题技巧', '主旨题正确选项特征：包含全文核心词、概括性强、覆盖每段核心内容；错误选项特征：只包含某一段细节、范围过大或过小、出现文中未提及的信息。主旨题优先看首段尾段和每段首句，不要被细节干扰。', 2, 2, 1)," +
                "('英语', '阅读理解', '细节题定位方法', '细节题解题核心是精准定位：根据题干关键词（人名、地名、数字、专有名词）回到原文定位原句，正确选项是原句的同义替换，原文原词重复出现的选项大概率是干扰项，不要主观脑补答案。', 2, 2, 1)," +
                "('英语', '写作', '英语一大作文三段式结构', '大作文（图画作文）标准三段式：第一段描述图画内容，点出主题；第二段分析原因或影响，用2-3个论点支撑；第三段给出观点或建议或总结，字数控制在160-200词，不要用太复杂的模板句，语法正确优先。', 2, 2, 1)," +
                "('英语', '写作', '小作文书信格式', '小作文书信标准格式：开头称呼Dear XX，第一段开门见山说明写信目的，第二段分点说明具体内容，第三段表达期待或感谢，结尾落款Yours sincerely, Li Ming，注意不同书信类型的语气（邀请信要热情、投诉信要礼貌、建议信要委婉）。', 1, 2, 1)," +
                "('英语', '翻译', '英译汉得分要点', '考研英语翻译评分按点给分，每个句子划分3-4个采分点，重点是词组和被动语态的翻译，中文要通顺符合表达习惯，不要生硬直译，不会的词结合上下文猜意思，不要空着。', 3, 2, 1)," +
                "('英语', '完形填空', '完形填空做题技巧', '完形填空性价比低，建议最后做，重点抓逻辑关系题（转折、因果、并列），固定搭配和词义辨析题优先选高频词，不要花太多时间，平均分在3-4分，不需要花大量时间练习。', 1, 2, 1)");

            // 检查并创建 vocab_word 表
            ResultSet vocabTables = metaData.getTables(null, null, "vocab_word", null);
            if (!vocabTables.next()) {
                stmt.execute("CREATE TABLE vocab_word (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "word VARCHAR(50) NOT NULL COMMENT '英文单词'," +
                    "phonetic VARCHAR(100) COMMENT '音标'," +
                    "meaning_cn VARCHAR(500) NOT NULL COMMENT '中文释义'," +
                    "frequency VARCHAR(20) COMMENT '词频等级'," +
                    "difficulty TINYINT NOT NULL DEFAULT 1 COMMENT '难度1基础/2进阶/3冲刺'," +
                    "root_affix VARCHAR(255) COMMENT '词根词缀'," +
                    "example_sentence TEXT COMMENT '英文例句'," +
                    "example_cn TEXT COMMENT '例句中文翻译'," +
                    "synonyms VARCHAR(500) COMMENT '近义词'," +
                    "collocation VARCHAR(500) COMMENT '常用搭配'," +
                    "create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='单词本表'");
                System.out.println("vocab_word 表创建成功");
            }

            // 检查并创建 user_vocab_record 表
            ResultSet vocabRecTables = metaData.getTables(null, null, "user_vocab_record", null);
            if (!vocabRecTables.next()) {
                stmt.execute("CREATE TABLE user_vocab_record (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "user_id BIGINT NOT NULL," +
                    "word_id BIGINT NOT NULL," +
                    "status TINYINT NOT NULL DEFAULT 0 COMMENT '0未学习/1已掌握/2模糊/3未掌握'," +
                    "review_count INT NOT NULL DEFAULT 0," +
                    "last_review_time DATETIME," +
                    "create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                    "UNIQUE KEY idx_user_word (user_id, word_id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户单词背诵记录表'");
                System.out.println("user_vocab_record 表创建成功");
            }

            // 检查并创建 daily_sentence 表
            ResultSet sentenceTables = metaData.getTables(null, null, "daily_sentence", null);
            if (!sentenceTables.next()) {
                stmt.execute("CREATE TABLE daily_sentence (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "sentence_en TEXT NOT NULL COMMENT '英文长难句'," +
                    "sentence_cn TEXT NOT NULL COMMENT '中文翻译'," +
                    "grammar_analysis TEXT COMMENT '语法分析'," +
                    "key_words VARCHAR(500) COMMENT '关键词'," +
                    "difficulty TINYINT NOT NULL DEFAULT 2 COMMENT '难度'," +
                    "source VARCHAR(100) COMMENT '来源'," +
                    "show_date VARCHAR(10) COMMENT '展示日期'," +
                    "create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日长难句表'");
                System.out.println("daily_sentence 表创建成功");
            }

            // 检查并创建 reading_passage 表
            ResultSet rpTables = metaData.getTables(null, null, "reading_passage", null);
            if (!rpTables.next()) {
                stmt.execute("CREATE TABLE reading_passage (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "passage_text TEXT NOT NULL COMMENT '文章内容'," +
                    "source VARCHAR(100) COMMENT '来源'," +
                    "difficulty TINYINT NOT NULL DEFAULT 2 COMMENT '难度'," +
                    "create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='阅读理解文章表'");
                System.out.println("reading_passage 表创建成功");
            }

            // 检查 exam_question 表是否有 passage_id 字段
            try {
                stmt.execute("ALTER TABLE exam_question ADD COLUMN passage_id BIGINT COMMENT '关联阅读理解文章ID'");
                System.out.println("exam_question 表添加 passage_id 字段成功");
            } catch (Exception e) {
                // 字段已存在会报错，忽略
            }

            System.out.println("数据库表结构更新完成，默认数据初始化完成");
        } catch (Exception e) {
            System.out.println("数据库表结构更新失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}