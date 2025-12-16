package com.skillpath.app.config;

import com.skillpath.app.entity.Goal;
import com.skillpath.app.repository.GoalRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

import com.skillpath.app.entity.Provider;
import com.skillpath.app.entity.Role;
import com.skillpath.app.entity.User;
import com.skillpath.app.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(GoalRepository goalRepository, UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // Seed Goals
            if (goalRepository.count() == 0) {
                goalRepository.saveAll(Arrays.asList(
                        // General Paths
                        new Goal(null, "Learn Programming", "Start your journey into coding with fundamental concepts.",
                                "General"),
                        new Goal(null, "Improve English", "Enhance your communication skills for professional growth.",
                                "General"),
                        new Goal(null, "Start Cybersecurity", "Learn how to protect systems and networks.", "General"),
                        new Goal(null, "Start UI/UX Design", "Master the art of designing user-friendly interfaces.",
                                "General"),
                        new Goal(null, "Data Analysis Basics", "Learn to interpret and visualize data effectively.",
                                "General"),
                        new Goal(null, "Start Artificial Intelligence",
                                "Learn the fundamentals of AI, machine learning, and intelligent systems.", "General"),

                        // Riwi Paths
                        new Goal(null, "NestJS", "Build efficient, scalable Node.js server-side applications.", "Riwi"),
                        new Goal(null, "Next.js", "The React Framework for the Web.", "Riwi"),
                        new Goal(null, "Java + Spring Boot", "Enterprise-grade backend development.", "Riwi"),
                        new Goal(null, "C# .NET", "Build web, mobile, and desktop applications.", "Riwi"),
                        new Goal(null, "Python", "Versatile language for web, data science, and AI.", "Riwi"),
                        new Goal(null, "Ruby on Rails",
                                "A web-application framework that includes everything needed to create database-backed web applications.",
                                "Riwi")));
                System.out.println("Goals seeded successfully!");
            }

            // Seed Admin User
            if (userRepository.findByEmail("admin@skillpath.com").isEmpty()) {
                User admin = User.builder()
                        .email("admin@skillpath.com")
                        .password(passwordEncoder.encode("admin123")) // NOTE: Hardcoded password for
                                                                      // development/seeding purposes only.
                        .role(Role.ADMIN)
                        .provider(Provider.LOCAL)
                        .build();
                userRepository.save(admin);
                System.out.println("Admin user seeded: admin@skillpath.com / admin123");
            }
        };
    }
}
