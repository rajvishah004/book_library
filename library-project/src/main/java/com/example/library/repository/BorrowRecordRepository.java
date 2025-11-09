package com.example.library.repository;

import com.example.library.model.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, UUID> {
    List<BorrowRecord> findByBorrowerId(java.util.UUID borrowerId);

    @Query("select br from BorrowRecord br where br.returnDate is null")
    List<BorrowRecord> findActiveRecords();

    @Query("select br from BorrowRecord br where br.dueDate < :today and br.returnDate is null")
    List<BorrowRecord> findOverdue(java.time.LocalDate today);

    long countByBorrowerIdAndReturnDateIsNull(java.util.UUID borrowerId);
}
