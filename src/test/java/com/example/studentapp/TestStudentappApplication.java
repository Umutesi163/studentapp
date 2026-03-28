package com.example.studentapp;

import org.springframework.boot.SpringApplication;

public class TestStudentappApplication {

	public static void main(String[] args) {
		SpringApplication.from(StudentappApplication::main).with(TestcontainersConfiguration.class).run(args);
	}
}
