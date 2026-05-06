package com.daiwenhao.innovationcreditbackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.daiwenhao.innovationcreditbackend.dao")
public class InnovationCreditBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(InnovationCreditBackendApplication.class, args);
	}

}
