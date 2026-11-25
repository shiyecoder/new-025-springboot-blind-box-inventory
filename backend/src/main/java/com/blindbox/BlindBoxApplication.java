package com.blindbox;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 潮玩盲盒抽盒与库存盲池管理系统 · 启动类
 * 端口 8082（通道 3），数据库 new_025
 */
@SpringBootApplication
@MapperScan("com.blindbox.mapper")
public class BlindBoxApplication {

    public static void main(String[] args) {
        SpringApplication.run(BlindBoxApplication.class, args);
    }
}
