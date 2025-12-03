package com.example.library_management.controller;

import com.example.library_management.model.Book;
import com.example.library_management.repository.BookRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookRepository bookRepository;

    public BookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Add new book
    @PostMapping
    public Book addBook(@RequestBody Book book) {
        book.setAvailable(true);
        return bookRepository.save(book);
    }

    // Get all books
    @GetMapping
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
}
