package com.vinodh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.grpc.autoconfigure.server.ConditionalOnGrpcServerEnabled;

@SpringBootApplication
@ComponentScan(basePackages = "com.vinodh.*")
@EnableMongoRepositories(basePackages = "com.vinodh.repository")
public class TrapsServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TrapsServerApplication.class, args);
	}

}
