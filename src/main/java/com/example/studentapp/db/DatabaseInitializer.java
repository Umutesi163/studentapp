package com.example.studentapp.db;

import com.example.studentapp.model.Student;
import com.example.studentapp.model.User;
import com.example.studentapp.repository.StudentRepository;
import com.example.studentapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DatabaseInitializer {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initDatabase(StudentRepository studentRepository,
                                   UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(User.builder()
                        .username("admin")
                        .email("admin@example.com")
                        .password(passwordEncoder.encode("admin123"))
                        .roles(Set.of("ROLE_ADMIN"))
                        .build());

                userRepository.save(User.builder()
                        .username("clementine")
                        .email("clementine@example.com")
                        .password(passwordEncoder.encode("clementine123"))
                        .roles(Set.of("ROLE_STUDENT"))
                        .build());
            }

            if (studentRepository.count() == 0) {
                studentRepository.save(Student.builder()
                        .name("clementine").email("clementine@example.com").course("Computer Science").build());
                studentRepository.save(Student.builder()
                        .name("ange").email("ange@example.com").course("Mathematics").build());
            }
        };
    }
}
