package ru.bashkeev.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bashkeev.dto.AuthorDto;
import ru.bashkeev.exception.ResourceNotFoundException;
import ru.bashkeev.exception.ValidationException;
import ru.bashkeev.model.Author;
import ru.bashkeev.repository.AuthorRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private ValidationService validationService;

    @InjectMocks
    private AuthorService authorService;

    @Test
    void createAuthor_ShouldSuccess() {
        AuthorDto authorDto = new AuthorDto("Иван", "Иванов", "Иванович");
        Author author = new Author("Иван", "Иванов", "Иванович");

        when(authorRepository.existsByFirstNameAndLastName("Иван", "Иванов")).thenReturn(false);
        when(authorRepository.save(any(Author.class))).thenReturn(author);

        Author result = authorService.createAuthor(authorDto);

        assertNotNull(result);
        assertEquals("Иван", result.getFirstName());
        assertEquals("Иванов", result.getLastName());
        verify(validationService).validate(authorDto);
        verify(authorRepository).save(any(Author.class));
    }

    @Test
    void createAuthor_WhenAuthorExists_ShouldThrowException() {
        AuthorDto authorDto = new AuthorDto("Иван", "Иванов", "Иванович");

        when(authorRepository.existsByFirstNameAndLastName("Иван", "Иванов")).thenReturn(true);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> authorService.createAuthor(authorDto));

        assertEquals("Автор с таким именем и фамилией уже существует", exception.getMessage());
        verify(authorRepository, never()).save(any(Author.class));
    }

    @Test
    void findAuthorsByName_WithValidName_ShouldReturnAuthors() {
        String name = "Иван";
        Author author = new Author("Иван", "Иванов", null);

        when(authorRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name))
                .thenReturn(List.of(author));

        List<Author> result = authorService.findAuthorsByName(name);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("Иван", result.getFirst().getFirstName());
    }

    @Test
    void findAuthorsByName_WithEmptyName_ShouldThrowException() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> authorService.findAuthorsByName(""));

        assertEquals("Имя для поиска не может быть пустым", exception.getMessage());
    }

    @Test
    void findAuthorsByName_WithNullName_ShouldThrowException() {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> authorService.findAuthorsByName(null));

        assertEquals("Имя для поиска не может быть пустым", exception.getMessage());
    }

    @Test
    void deleteAuthor_WhenAuthorHasBooks_ShouldThrowException() {
        Long authorId = 1L;
        Author author = new Author("Иван", "Иванов", null);
        author.getBooks().add(mock(ru.bashkeev.model.Book.class));

        when(authorRepository.findById(authorId)).thenReturn(Optional.of(author));

        ValidationException exception = assertThrows(ValidationException.class,
                () -> authorService.deleteAuthor(authorId));

        assertEquals("Нельзя удалить автора, у которого есть книги", exception.getMessage());
        verify(authorRepository, never()).delete(any(Author.class));
    }

    @Test
    void deleteAuthor_WhenAuthorNotFound_ShouldThrowException() {
        Long authorId = 999L;
        when(authorRepository.findById(authorId)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> authorService.deleteAuthor(authorId));

        assertEquals("Автор с ID 999 не найден", exception.getMessage());
    }
}