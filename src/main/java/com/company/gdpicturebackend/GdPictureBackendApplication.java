package com.company.gdpicturebackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@MapperScan("com.company.gdpicturebackend.mapper")
@EnableAspectJAutoProxy(exposeProxy = true)
public class GdPictureBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(GdPictureBackendApplication.class, args);
    }

}
