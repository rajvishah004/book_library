package com.example.library.controller;

import com.example.library.model.BorrowRecord;
import com.example.library.service.BorrowService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

record BorrowRequest(UUID borrowerId, UUID bookId) {}

@RestController
public class BorrowController {
    private final BorrowService service;

    public BorrowController(BorrowService service) { this.service = service; }

    @PostMapping("/borrow")
    public ResponseEntity<BorrowRecord> borrow(@RequestBody BorrowRequest req) {
        BorrowRecord r = service.borrow(req.borrowerId(), req.bookId());
        return new ResponseEntity<>(r,HttpStatus.OK);
    }

    @PostMapping("/return")
    public ResponseEntity<BorrowRecord> returnBook(@RequestBody BorrowRequest req) {
        BorrowRecord r = service.returnBook(req.borrowerId(), req.bookId());
        return new ResponseEntity<>(r,HttpStatus.OK);
    }

    @GetMapping("/records/active")
    public ResponseEntity<List<BorrowRecord>> active() {
        return new ResponseEntity<>(service.activeRecords(),HttpStatus.OK);
    }
}
