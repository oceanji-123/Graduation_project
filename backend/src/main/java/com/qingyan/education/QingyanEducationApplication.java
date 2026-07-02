package com.qingyan.education;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.qingyan.education.mapper")
public class QingyanEducationApplication {

    public static void main(String[] args) {
        SpringApplication.run(QingyanEducationApplication.class, args);
        System.out.println("====清研堂后端启动成功====");
    }

}
