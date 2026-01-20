package com.mallmember;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 商贸城会员管理系统启动类
 * 
 * @author MallMember Team
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.mallmember.mapper")
@EnableScheduling
public class MallMemberAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(MallMemberAdminApplication.class, args);
        System.out.println("==================================================");
        System.out.println("商贸城会员管理系统启动成功！");
        System.out.println("管理后台访问地址: http://localhost:7301");
        System.out.println("API文档地址: http://localhost:7301/swagger-ui.html");
        System.out.println("==================================================");
    }
}
