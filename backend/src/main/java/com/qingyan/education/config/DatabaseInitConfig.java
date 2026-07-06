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

            System.out.println("数据库表结构更新完成，默认数据初始化完成");
        } catch (Exception e) {
            System.out.println("数据库表结构更新失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}