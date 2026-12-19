package com.example.studentmanagement;

import com.example.studentmanagement.model.AppUser;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.AppUserRepository;
import com.example.studentmanagement.repository.StudentRepository;
import com.example.studentmanagement.security.PasswordHasher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Adds sample students and a default admin account the first time the app runs. */
@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner seed(StudentRepository repo, AppUserRepository userRepo) {
        return args -> {
            if (!userRepo.existsByEmailIgnoreCase("admin@campus.edu")) {
                userRepo.save(new AppUser(
                    "Campus Admin",
                    "admin@campus.edu",
                    PasswordHasher.hash("admin123"),
                    "ADMIN"
                ));
            }
            if (repo.count() > 0) return;
            repo.saveAll(List.of(
                new Student("Ananya", "Reddy", "ananya.reddy@campus.edu", "9876543210", "Computer Science", 3, 9.1),
                new Student("Rohan", "Sharma", "rohan.sharma@campus.edu", "9812345678", "Mechanical Engineering", 2, 7.8),
                new Student("Meera", "Iyer", "meera.iyer@campus.edu", "9898989898", "Electronics", 4, 8.6),
                new Student("Karthik", "Naidu", "karthik.naidu@campus.edu", "9700011122", "Computer Science", 1, 8.2),
                new Student("Sneha", "Patel", "sneha.patel@campus.edu", "9123456780", "Business Administration", 2, 7.4),
                new Student("Arjun", "Menon", "arjun.menon@campus.edu", "9345678123", "Civil Engineering", 3, 6.9),
                new Student("Divya", "Rao", "divya.rao@campus.edu", "9456781234", "Electronics", 2, 9.4),
                new Student("Imran", "Khan", "imran.khan@campus.edu", "9567812345", "Business Administration", 4, 8.0)
            ));
        };
    }
}
