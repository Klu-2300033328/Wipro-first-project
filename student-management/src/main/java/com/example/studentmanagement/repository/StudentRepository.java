package com.example.studentmanagement.repository;

import com.example.studentmanagement.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
           SELECT s FROM Student s
           WHERE LOWER(s.firstName) LIKE LOWER(CONCAT('%', :q, '%'))
              OR LOWER(s.lastName)  LIKE LOWER(CONCAT('%', :q, '%'))
              OR LOWER(s.email)     LIKE LOWER(CONCAT('%', :q, '%'))
              OR LOWER(s.course)    LIKE LOWER(CONCAT('%', :q, '%'))
           ORDER BY s.firstName
           """)
    List<Student> search(@Param("q") String q);
}
