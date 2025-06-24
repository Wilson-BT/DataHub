package com.dpline.api;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;

import javax.annotation.PostConstruct;
import java.util.TimeZone;


@ServletComponentScan
@SpringBootApplication
@ComponentScan(basePackages={
        "com.dpline.api",
        "com.dpline.dao",
        "com.dpline.common"})
public class DataHubServer extends SpringBootServletInitializer {

    @Value("${spring.jackson.time-zone}")
    private String timezone;

    public static void main(String[] args) {
        SpringApplication.run(DataHubServer.class);
    }

    @PostConstruct
    public void run() {
        TimeZone.setDefault(TimeZone.getTimeZone(timezone));
    }

}