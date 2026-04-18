package ru.hogwarts.school123;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition
public class School123Application {

	public static void main(String[] args) {
		SpringApplication.run(School123Application.class, args);
	}

}
