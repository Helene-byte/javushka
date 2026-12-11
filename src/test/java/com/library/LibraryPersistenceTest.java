package com.library;

import com.library.entity.Author;
import com.library.entity.Book;
import com.library.entity.BookLoan;
import com.library.entity.Category;
import com.library.repository.BookLoanRepository;
import com.library.repository.BookRepository;
import com.library.config.JpaConfig;
import com.library.service.LibraryService;
import jakarta.persistence.EntityManager;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@Import({LibraryService.class, JpaConfig.class})
public class LibraryPersistenceTest {
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookLoanRepository bookLoanRepository;

    @Autowired
    private LibraryService libraryService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void testSaveAndDerivedQueries() {
        Author author = Author.builder().firstName("Joshua").lastName("Bloch").birthDate(LocalDate.of(1961, 8, 28)).build();
        Category cat = Category.builder().name("Java").build();
        Book book = Book.builder()
                .title("Effective Java")
                .isbn("978-0134685991")
                .publicationYear(2018)
                .author(author)
                .categories(Set.of(cat))
                .build();

        libraryService.saveBook(book);

        List<Book> availableBooks = bookRepository.findByAvailableTrue();
        assertThat(availableBooks).hasSize(1);
        assertThat(availableBooks.get(0).getTitle()).isEqualTo("Effective Java");

        List<Book> blochBooks = bookRepository.findByAuthorLastName("Bloch");
        assertThat(blochBooks).hasSize(1);
    }

    @Test
    void testOptimisticLockingConflict() {
        Author author = Author.builder().firstName("Test").lastName("Author").build();
        Book book = Book.builder().title("Concurrent Book").isbn("123456789").publicationYear(2023).author(author).build();
        Book savedBook = libraryService.saveBook(book);

        // Load bookTx1 then detach it — it becomes a stale copy with the original version
        Book bookTx1 = bookRepository.findById(savedBook.getId()).get();
        entityManager.detach(bookTx1);

        // bookTx2 is loaded fresh (L1 cache slot freed by detach)
        Book bookTx2 = bookRepository.findById(savedBook.getId()).get();
        bookTx2.setTitle("Updated by Tx2");
        bookRepository.save(bookTx2);
        entityManager.flush(); // version incremented in DB

        // bookTx1 still holds the old version — merging it must conflict
        bookTx1.setTitle("Updated by Tx1");
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> {
            bookRepository.save(bookTx1);
            entityManager.flush();
        });
    }

    @Test
    void testBorrowAndReturnFlow() {
        Author author = Author.builder().firstName("Robert").lastName("Martin").build();
        Book book = Book.builder().title("Clean Code").isbn("978-0132350884").publicationYear(2008).author(author).build();
        Book saved = libraryService.saveBook(book);

        BookLoan loan = libraryService.borrowBook(saved.getId(), "Alice");
        assertThat(loan.getId()).isNotNull();
        assertThat(bookRepository.findById(saved.getId()).get().isAvailable()).isFalse();

        // Double-borrow prevention test
        assertThrows(IllegalStateException.class, () -> libraryService.borrowBook(saved.getId(), "Bob"));

        libraryService.returnBook(loan.getId());
        assertThat(bookRepository.findById(saved.getId()).get().isAvailable()).isTrue();
    }
}
