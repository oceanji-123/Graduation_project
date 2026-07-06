package com.qingyan.education.config;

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

            System.out.println("数据库表结构更新完成");
        } catch (Exception e) {
            System.out.println("数据库表结构更新失败: " + e.getMessage());
        }
    }
}