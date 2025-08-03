package com.chaouki.jms.listener;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;

@SpringBootApplication
@EnableJms
public class DynamicListnerApplication {

	public static void main(String[] args) {
		SpringApplication.run(DynamicListnerApplication.class, args);
	}

}
