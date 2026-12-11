package com.library.repository;

import com.library.entity.Book;
import com.library.projection.BookSummaryProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {
    // Derived Query Methods
    List<Book> findByAvailableTrue();

    List<Book> findByAuthorLastName(String lastName);

    List<Book> findByTitleContainingIgnoreCase(String text);

    List<Book> findByPublicationYearGreaterThan(int year);

    List<Book> findByCategoriesName(String categoryName);

    // JPQL with JOIN FETCH (Resolves N+1 / LazyInitialization issues)
    @Query("select b from Book b join fetch b.author where b.id = :id")
    Optional<Book> findBookWithAuthor(@Param("id") Long id);

    // Native SQL Query
    @Query(value = "SELECT * FROM books WHERE publication_year < :year", nativeQuery = true)
    List<Book> findOldBooksNative(@Param("year") int year);

    // Projection
    List<BookSummaryProjection> findByAuthorLastNameStartingWith(String prefix);
}
