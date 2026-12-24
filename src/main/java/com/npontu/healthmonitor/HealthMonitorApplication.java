package com.npontu.healthmonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.npontu.healthmonitor.config.HealthProperties;

@EnableConfigurationProperties(HealthProperties.class)
@SpringBootApplication
public class HealthMonitorApplication {

	public static void main(String[] args) {
		SpringApplication.run(HealthMonitorApplication.class, args);
	}

}
