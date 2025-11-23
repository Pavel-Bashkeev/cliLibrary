package ru.bashkeev.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bashkeev.exception.ResourceNotFoundException;
import ru.bashkeev.model.Book;
import ru.bashkeev.model.Author;
import ru.bashkeev.dto.BookDto;
import ru.bashkeev.repository.BookRepository;
import ru.bashkeev.exception.ValidationException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookService {

    private final BookRepository    bookRepository;
    private final AuthorService     authorService;
    private final ValidationService validationService;

    public BookService(BookRepository bookRepository, AuthorService authorService,
                       ValidationService validationService) {
        this.bookRepository    = bookRepository;
        this.authorService     = authorService;
        this.validationService = validationService;
    }

    public Book createBook(BookDto bookDto) {
        validationService.validate(bookDto);

        List<Author> authors = authorService.findAuthorsByName(bookDto.getAuthorName());

        if (authors.isEmpty()) {
            throw new ValidationException("Автор не найден: " + bookDto.getAuthorName());
        }

        Author author;
        if (authors.size() == 1) {
            author = authors.getFirst();
        } else {
            throw new ValidationException(
                    "Найдено несколько авторов. Уточните запрос: " +
                            authors.stream()
                                    .map(Author::getFullName)
                                    .reduce((a, b) -> a + ", " + b)
                                    .orElse("")
            );
        }

        if (bookRepository.existsByTitleAndAuthorId(bookDto.getTitle(), author.getId())) {
            throw new ValidationException("Книга с таким названием и автором уже существует");
        }

        Book book = new Book(bookDto.getTitle(), bookDto.getPublishYear(), author);
        return bookRepository.save(book);
    }

    public List<Book> findBooksByAuthorName(String authorName) {
        if (authorName == null || authorName.trim().isEmpty()) {
            throw new ValidationException("Имя автора для поиска не может быть пустым");
        }

        return bookRepository.findByAuthorNameContainingIgnoreCase(authorName.trim());
    }

    public Page<Book> findBooksByAuthorName(String authorName, Pageable pageable) {
        if (authorName == null || authorName.trim().isEmpty()) {
            throw new ValidationException("Имя автора для поиска не может быть пустым");
        }

        return bookRepository.findByAuthorNameContainingIgnoreCase(authorName.trim(), pageable);
    }


    public Optional<Book> findBookById(Long id) {
        return bookRepository.findById(id);
    }

    public Book getBookById(Long id) {
        return findBookById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книга", id));
    }

    public Page<Book> findAllBooks(Pageable pageable) {
        return bookRepository.findAllWithAuthors(pageable);
    }

    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книга с ID " + id + " не найдена"));

        bookRepository.delete(book);
    }

    public List<Book> findBooksByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Название книги для поиска не может быть пустым");
        }

        return bookRepository.findByTitleContainingIgnoreCase(title.trim());
    }

    public Page<Book> findBooksByTitle(String title, Pageable pageable) {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Название книги для поиска не может быть пустым");
        }

        return bookRepository.findByTitleContainingIgnoreCase(title, pageable);
    }
}