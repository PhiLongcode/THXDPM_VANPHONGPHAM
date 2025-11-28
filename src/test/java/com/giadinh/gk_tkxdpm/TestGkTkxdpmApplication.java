package com.giadinh.gk_tkxdpm;

import org.springframework.boot.SpringApplication;

public class TestGkTkxdpmApplication {

    public static void main(String[] args) {
        SpringApplication.from(GkTkxdpmApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
