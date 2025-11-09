package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class BookService {
    private final BookRepository repo;

    public BookService(BookRepository repo) { this.repo = repo; }

    @Transactional
    public Book addOrIncreamentBook(Book book) {
        Optional<Book> existingBookObj = repo.findByTitleAndDeletedFalse(book.getTitle());
        if (existingBookObj.isPresent()) {
            Book existingBook = existingBookObj.get();
	    existingBook.setAvailable(Boolean.TRUE);
            existingBook.setTotalCopies(existingBook.getTotalCopies() + book.getTotalCopies());
            existingBook.setAvailableCopies(existingBook.getAvailableCopies() + book.getAvailableCopies());
            
            return repo.save(existingBook);
        } else {
            if (book.getId() == null) book.setId(UUID.randomUUID());
            book.setAvailable(Boolean.TRUE);
            return repo.save(book);
        }
    }

    public Page<Book> getFiltered(HashMap<String,String> filters , Pageable pageable) {
        return repo.findAll(BookSpecification.getBookFilters(filters), pageable);
    }

    @Transactional
    public Book update(UUID id, Book update) {
        Book bookObj = repo.findById(id);
	if(bookObj.isPresent()){
              	book.setAuthor(update.getAuthor());
              	book.setCategory(update.getCategory());
        	book.setTitle(update.getTitle());
        	book.setAvailableCopies(update.getAvailableCopies());
        	book.setTotalCopies(update.getTotalCopies());
        	book.setAvailable(book.getAvailableCopies() > 0);
        	return repo.save(book);
	}
	else{
		throw new RuntimeException("Book not found");
	}
        
    }

    @Transactional
    public void softDelete(UUID id) {
        Optional<Book> bookObj = repo.findById(id);
	if(bookObj.isPresent()){
             Book b = bookObj.get();
	     b.setDeleted(true);
             repo.save(b);
	}
	else{
	     throw new RuntimeException("Book not found");
	}
    }

    public Book get(UUID id) {
	Optional<Book> bookObj = repo.findById(id);
	if(bookObj.isPresent()){
             return bookObj.get();
	}
	else{
	     throw new RuntimeException("Book not found");
	}
    }
}
