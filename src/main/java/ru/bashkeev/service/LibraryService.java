package ru.bashkeev.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bashkeev.model.Author;
import ru.bashkeev.model.Book;
import ru.bashkeev.dto.AuthorDto;
import ru.bashkeev.dto.BookDto;
import ru.bashkeev.exception.ValidationException;

import java.util.List;

@Service
@Transactional
public class LibraryService {

    private final AuthorService authorService;
    private final BookService   bookService;

    public LibraryService(AuthorService authorService, BookService bookService) {
        this.authorService = authorService;
        this.bookService   = bookService;
    }

    public Book createBook(String title, Integer publishYear, String authorName) {
        BookDto bookDto = new BookDto(title, publishYear, authorName);
        return bookService.createBook(bookDto);
    }

    public Page<Book> findAllBooks(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return bookService.findAllBooks(pageable);
    }

    public List<Book> findBooksByTitle(String title) {
        return bookService.findBooksByTitle(title);
    }

    public Page<Book> findBooksByTitle(String title, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return bookService.findBooksByTitle(title, pageable);
    }

    public List<Book> findBooksByAuthorName(String authorName) {
        return bookService.findBooksByAuthorName(authorName);
    }

    public Page<Book> findBooksByAuthorName(String authorName, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return bookService.findBooksByAuthorName(authorName, pageable);
    }

    public void deleteBook(Long id) {
        bookService.deleteBook(id);
    }

    public Author createAuthor(String firstName, String lastName, String middleName) {
        AuthorDto authorDto = new AuthorDto(firstName, lastName, middleName);
        return authorService.createAuthor(authorDto);
    }

    public List<Author> findAllAuthors() {
        return authorService.findAllAuthors();
    }

    public Page<Author> findAllAuthors(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return authorService.findAllAuthors(pageable);
    }

    public void deleteAuthor(Long id) {
        authorService.deleteAuthor(id);
    }

    public Book findBookById(Long id) {
        return bookService.getBookById(id);
    }

    public Author findAuthorById(Long id) {
        return authorService.getAuthorById(id);
    }
}