package ru.bashkeev.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import ru.bashkeev.model.Author;
import ru.bashkeev.model.Book;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByAuthorFirstNameContainingIgnoreCaseOrAuthorLastNameContainingIgnoreCase(
            String firstName, String lastName);

    @Query("SELECT b FROM Book b JOIN FETCH b.author " +
            "WHERE LOWER(b.author.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "OR LOWER(b.author.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Book> findByAuthorNameContainingIgnoreCase(String name);

    @Query("SELECT b FROM Book b JOIN FETCH b.author " +
            "WHERE LOWER(b.author.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "OR LOWER(b.author.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Book> findByAuthorNameContainingIgnoreCase(String name, Pageable pageable);

    boolean existsByTitleAndAuthor(String title, Author author);

    @Query("SELECT COUNT(b) > 0 FROM Book b WHERE b.title = :title AND b.author.id = :authorId")
    boolean existsByTitleAndAuthorId(String title, Long authorId);

    @Query("SELECT b FROM Book b JOIN FETCH b.author")
    Page<Book> findAllWithAuthors(Pageable pageable);

    List<Book> findByTitleContainingIgnoreCase(String title);
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}