package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.BorrowRecord;
import com.example.library.model.Borrower;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BorrowRecordRepository;
import com.example.library.repository.BorrowerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class BorrowService {
    private final BorrowRecordRepository recordRepo;
    private final BorrowerRepository borrowerRepo;
    private final BookRepository bookRepo;
    private final double defaultFinePerDay = 1.0;

    public BorrowService(BorrowRecordRepository recordRepo, BorrowerRepository borrowerRepo, BookRepository bookRepo) {
        this.recordRepo = recordRepo;
        this.borrowerRepo = borrowerRepo;
        this.bookRepo = bookRepo;
    }

    @Transactional
    public BorrowRecord borrow(UUID borrowerId, UUID bookId) {
        Borrower borrower = borrowerRepo.findById(borrowerId).orElseThrow(() -> new RuntimeException("Borrower not found"));
        long active = recordRepo.countByBorrowerIdAndReturnDateIsNull(borrowerId);
        if (active >= borrower.getMaxBorrowLimit()) throw new RuntimeException("Borrow limit exceeded");

        Book book = bookRepo.findById(bookId).orElseThrow(() -> new RuntimeException("Book not found"));
        if (book.getAvailableCopies() <= 0) throw new RuntimeException("No copies available");

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.setAvailable(book.getAvailableCopies() > 0);
        bookRepo.save(book);

        BorrowRecord rec = new BorrowRecord();
        rec.setBook(book);
        rec.setBorrower(borrower);
        rec.setBorrowDate(LocalDate.now());
        rec.setDueDate(LocalDate.now().plusDays(14));
        rec.setFineAmount(0.0);
        return recordRepo.save(rec);
    }

    @Transactional
    public BorrowRecord returnBook(UUID borrowerId, UUID bookId) {
        List<BorrowRecord> active = recordRepo.findActiveRecords();
        BorrowRecord rec = active.stream()
                .filter(r -> r.getBorrower().getId().equals(borrowerId) && r.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Active borrow record not found"));

        rec.setReturnDate(LocalDate.now());
        if (rec.getReturnDate().isAfter(rec.getDueDate())) {
            long daysLate = ChronoUnit.DAYS.between(rec.getDueDate(), rec.getReturnDate());
            rec.setFineAmount(daysLate * defaultFinePerDay);
        }
        Book book = rec.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        book.setAvailable(book.getAvailableCopies() > 0);
        bookRepo.save(book);
        return recordRepo.save(rec);
    }

    public List<BorrowRecord> activeRecords() {
        return recordRepo.findActiveRecords();
    }

    public List<BorrowRecord> overdueRecords() {
        return recordRepo.findOverdue(LocalDate.now());
    }
}
