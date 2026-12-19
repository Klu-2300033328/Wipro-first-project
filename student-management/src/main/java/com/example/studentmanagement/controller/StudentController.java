package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository repo;

    public StudentController(StudentRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Student> list(@RequestParam(required = false) String q) {
        if (q == null || q.isBlank()) return repo.findAll();
        return repo.search(q.trim());
    }

    @GetMapping("/{id}")
    public Student get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student s) {
        if (repo.existsByEmailIgnoreCase(s.getEmail()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A student with this email already exists");
        s.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(s));
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student in) {
        Student s = repo.findById(id).orElseThrow(() -> notFound(id));
        if (repo.existsByEmailIgnoreCaseAndIdNot(in.getEmail(), id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A student with this email already exists");
        s.setFirstName(in.getFirstName());
        s.setLastName(in.getLastName());
        s.setEmail(in.getEmail());
        s.setPhone(in.getPhone());
        s.setCourse(in.getCourse());
        s.setYearOfStudy(in.getYearOfStudy());
        s.setGpa(in.getGpa());
        return repo.save(s);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) throw notFound(id);
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Student " + id + " was not found");
    }
}
