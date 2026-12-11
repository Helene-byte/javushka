package com.library.service;

import com.library.entity.Book;
import com.library.entity.BookLoan;
import com.library.repository.BookLoanRepository;
import com.library.repository.BookRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Transactional
public class LibraryService {
    private final BookRepository bookRepository;
    private final BookLoanRepository bookLoanRepository;

    public LibraryService(BookRepository bookRepository, BookLoanRepository bookLoanRepository) {
        this.bookRepository = bookRepository;
        this.bookLoanRepository = bookLoanRepository;
    }

    public Book saveBook(Book book) {
        return bookRepository.save(book);
    }

    // Borrow Book Business Logic
    public BookLoan borrowBook(Long bookId, String borrowerName) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        if (!book.isAvailable()) {
            throw new IllegalStateException("Book is already borrowed");
        }

        book.setAvailable(false); // Dirty checking will update this automatically at commit

        BookLoan loan = BookLoan.builder()
                .book(book)
                .borrowerName(borrowerName)
                .loanDate(LocalDateTime.now())
                .returned(false)
                .build();

        return bookLoanRepository.save(loan);
    }

    // Return Book Business Logic
    public void returnBook(Long loanId) {
        BookLoan loan = bookLoanRepository.findById(loanId)
                .orElseThrow(() -> new EntityNotFoundException("Loan not found"));

        if (loan.isReturned()) {
            throw new IllegalStateException("Book loan already returned");
        }

        loan.setReturned(true);
        loan.setReturnDate(LocalDateTime.now());

        Book book = loan.getBook();
        book.setAvailable(true); // Dirty checking updates book availability
    }

    // Demonstrating Dirty Checking
    public void updateBookAvailability(Long id, boolean available) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));
        book.setAvailable(available);
        // No explicit bookRepository.save() needed! Dirty checking detects change and flushes at commit.
    }
}
