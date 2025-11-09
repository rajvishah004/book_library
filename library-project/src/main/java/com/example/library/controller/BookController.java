package com.example.library.controller;

import com.example.library.model.Book;
import com.example.library.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService service;

    public BookController(BookService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Book> add(@RequestBody Book book) {
        Book bookObject = service.addOrIncreamentBook(book);
        return new ResponseEntity<>(bookObject , HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<Book>> list(@ RequestParam HashMap<String,String> filters,
					   @RequestParam int pageNo,
                                           @RequestParam int rowCount,
                                           @RequestParam String sortBy) {
        PageRequest pageRequest = PageRequest.of(pageNo, rowCount, Sort.by(sortBy));
        return new ResponseEntity<>(service.getFiltered(filters , pageRequest),HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable UUID id, @RequestBody Book book) {
        return new ResponseEntity<>(service.update(id, book),HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.softDelete(id);
S        return ResponseEntity.noContent().build();
    }
}
