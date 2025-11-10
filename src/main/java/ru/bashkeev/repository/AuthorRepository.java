package ru.bashkeev.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import ru.bashkeev.model.Author;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    Optional<Author> findByFirstNameAndLastName(String firstName, String lastName);

    boolean existsByFirstNameAndLastName(String firstName, String lastName);

    List<Author> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);

    @Query("SELECT a FROM Author a LEFT JOIN FETCH a.books")
    List<Author> findAllWithBooks();

    @Query("SELECT a FROM Author a LEFT JOIN FETCH a.books")
    Page<Author> findAllWithBooks(Pageable pageable);

    @Query("SELECT DISTINCT a FROM Author a LEFT JOIN FETCH a.books " +
            "WHERE LOWER(a.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "OR LOWER(a.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Author> findAuthorsByNameWithBooks(String name, Pageable pageable);

    @Query("SELECT COUNT(b) > 0 FROM Book b WHERE b.title = :title AND b.author.id = :authorId")
    boolean existsByTitleAndAuthorId(String title, Long authorId);
}