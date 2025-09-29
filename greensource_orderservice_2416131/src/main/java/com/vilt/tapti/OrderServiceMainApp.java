package com.vilt.tapti;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients; 

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.vilt.tapti.client")
public class OrderServiceMainApp {

	public static void main(String[] args) {
		SpringApplication.run(OrderServiceMainApp.class, args);
	}

}