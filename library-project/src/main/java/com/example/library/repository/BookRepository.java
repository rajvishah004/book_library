package com.example.library.repository;

import com.example.library.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID> {
    Optional<Book> findByTitleIgnoreCaseAndDeletedFalse(String title);

    Page<Book> findAllByDeletedFalse(Pageable pageable);

    @Query("select b from Book b where b.deleted = false and (:category is null or b.category = :category) and (:available is null or b.availableCopies > 0 = :available)")
    Page<Book> filter(String category, Boolean available, Pageable pageable);
}
