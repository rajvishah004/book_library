package com.example.library.controller;

import com.example.library.model.BorrowRecord;
import com.example.library.model.Borrower;
import com.example.library.repository.BorrowRecordRepository;
import com.example.library.repository.BorrowerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/borrowers")
public class BorrowerController {
    private final BorrowerRepository borrowerRepo;
    private final BorrowRecordRepository recordRepo;

    public BorrowerController(BorrowerRepository borrowerRepo, BorrowRecordRepository recordRepo) {
        this.borrowerRepo = borrowerRepo;
        this.recordRepo = recordRepo;
    }

    @PostMapping
    public ResponseEntity<Borrower> create(@RequestBody Borrower borrower) {
        if (borrower.getId() == null) borrower.setId(UUID.randomUUID());
        // set default limits based on membership if not set
        if (borrower.getMembershipType() == null) borrower.setMembershipType(com.example.library.model.MembershipType.BASIC);
        if (borrower.getMaxBorrowLimit() == 0) borrower.setMaxBorrowLimit(borrower.getMembershipType() == com.example.library.model.MembershipType.BASIC ? 2 : 5);
        return ResponseEntity.ok(borrowerRepo.save(borrower));
    }

    @GetMapping("/{id}/records")
    public ResponseEntity<List<BorrowRecord>> history(@PathVariable UUID id) {
        return ResponseEntity.ok(recordRepo.findByBorrowerId(id));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<BorrowRecord>> overdue() {
        return ResponseEntity.ok(recordRepo.findOverdue(java.time.LocalDate.now()));
    }
}
