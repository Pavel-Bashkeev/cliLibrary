package ru.bashkeev.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.bashkeev.dto.BookDto;
import ru.bashkeev.exception.ResourceNotFoundException;
import ru.bashkeev.exception.ValidationException;
import ru.bashkeev.model.Author;
import ru.bashkeev.model.Book;
import ru.bashkeev.repository.BookRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorService authorService;

    @Mock
    private ValidationService validationService;

    @InjectMocks
    private BookService bookService;

    @Test
    void createBook_ShouldSuccess() {
        BookDto bookDto = new BookDto("Новая книга", 2024, "Иван Иванов");
        Author author = new Author("Иван", "Иванов", null);
        author.setId(1L);
        Book book = new Book("Новая книга", 2024, author);

        when(authorService.findAuthorsByName("Иван Иванов")).thenReturn(List.of(author));
        when(bookRepository.existsByTitleAndAuthorId("Новая книга", 1L)).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        Book result = bookService.createBook(bookDto);

        assertNotNull(result);
        assertEquals("Новая книга", result.getTitle());
        assertEquals(2024, result.getPublishYear());
        verify(validationService).validate(bookDto);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void createBook_WhenMultipleAuthorsFound_ShouldThrowException() {
        BookDto bookDto = new BookDto("Новая книга", 2024, "Иван");
        Author author1 = new Author("Иван", "Иванов", null);
        Author author2 = new Author("Иван", "Петров", null);

        when(authorService.findAuthorsByName("Иван")).thenReturn(List.of(author1, author2));

        ValidationException exception = assertThrows(ValidationException.class,
                () -> bookService.createBook(bookDto));

        assertTrue(exception.getMessage().contains("Найдено несколько авторов"));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void createBook_WhenAuthorNotFound_ShouldThrowException() {
        BookDto bookDto = new BookDto("Новая книга", 2024, "Несуществующий автор");

        when(authorService.findAuthorsByName("Несуществующий автор")).thenReturn(List.of());

        ValidationException exception = assertThrows(ValidationException.class,
                () -> bookService.createBook(bookDto));

        assertEquals("Автор не найден: Несуществующий автор", exception.getMessage());
    }

    @Test
    void createBook_WhenBookAlreadyExists_ShouldThrowException() {
        BookDto bookDto = new BookDto("Существующая книга", 2024, "Иван Иванов");
        Author author = new Author("Иван", "Иванов", null);
        author.setId(1L);

        when(authorService.findAuthorsByName("Иван Иванов")).thenReturn(List.of(author));
        when(bookRepository.existsByTitleAndAuthorId("Существующая книга", 1L)).thenReturn(true);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> bookService.createBook(bookDto));

        assertEquals("Книга с таким названием и автором уже существует", exception.getMessage());
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void findBooksByAuthorName_ShouldReturnBooks() {
        String authorName = "Иван";
        Author author = new Author("Иван", "Иванов", null);
        Book book = new Book("Книга", 2024, author);

        when(bookRepository.findByAuthorNameContainingIgnoreCase(authorName))
                .thenReturn(List.of(book));

        List<Book> result = bookService.findBooksByAuthorName(authorName);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("Книга", result.getFirst().getTitle());
    }

    @Test
    void deleteBook_WhenBookNotFound_ShouldThrowException() {
        Long bookId = 999L;
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> bookService.deleteBook(bookId));

        assertEquals("Книга с ID 999 не найдена", exception.getMessage());
        verify(bookRepository, never()).delete(any(Book.class));
    }

    @Test
    void findAllBooks_WithPagination_ShouldReturnPage() {
        Pageable pageable = PageRequest.of(0, 5);
        Author author = new Author("Иван", "Иванов", null);
        Book book = new Book("Книга", 2024, author);
        Page<Book> expectedPage = new PageImpl<>(List.of(book), pageable, 1);

        when(bookRepository.findAllWithAuthors(pageable)).thenReturn(expectedPage);

        Page<Book> result = bookService.findAllBooks(pageable);

        assertFalse(result.getContent().isEmpty());
        assertEquals(1, result.getTotalElements());
        assertEquals("Книга", result.getContent().getFirst().getTitle());
    }
}