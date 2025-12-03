package com.example.library_management.controller;

import com.example.library_management.model.Book;
import com.example.library_management.model.Issue;
import com.example.library_management.model.Student;
import com.example.library_management.repository.BookRepository;
import com.example.library_management.repository.IssueRepository;
import com.example.library_management.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueRepository issueRepository;
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;

    public IssueController(IssueRepository issueRepository,
                           StudentRepository studentRepository,
                           BookRepository bookRepository) {
        this.issueRepository = issueRepository;
        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
    }

    // All issues (just for checking)
    @GetMapping
    public List<Issue> getAllIssues() {
        return issueRepository.findAll();
    }

    // Issue book to student
    @PostMapping
    public ResponseEntity<String> issueBook(@RequestParam Long studentId,
                                            @RequestParam Long bookId) {

        Optional<Student> studentOpt = studentRepository.findById(studentId);
        Optional<Book> bookOpt = bookRepository.findById(bookId);

        if (studentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Student not found");
        }
        if (bookOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Book not found");
        }

        Book book = bookOpt.get();
        if (Boolean.FALSE.equals(book.getAvailable())) {
            return ResponseEntity.badRequest().body("Book is already issued");
        }

        book.setAvailable(false);
        bookRepository.save(book);

        Issue issue = new Issue(studentOpt.get(), book, LocalDate.now());
        issueRepository.save(issue);

        return ResponseEntity.ok("Book issued successfully. Issue ID = " + issue.getId());
    }

    // Return book
    @PostMapping("/{issueId}/return")
    public ResponseEntity<String> returnBook(@PathVariable Long issueId) {
        Optional<Issue> issueOpt = issueRepository.findById(issueId);
        if (issueOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Issue record not found");
        }

        Issue issue = issueOpt.get();
        if (issue.getReturnDate() != null) {
            return ResponseEntity.badRequest().body("Book already returned");
        }

        issue.setReturnDate(LocalDate.now());
        issueRepository.save(issue);

        Book book = issue.getBook();
        book.setAvailable(true);
        bookRepository.save(book);

        return ResponseEntity.ok("Book returned successfully.");
    }
}
