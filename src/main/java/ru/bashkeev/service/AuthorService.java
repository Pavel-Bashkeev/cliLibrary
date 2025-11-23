package ru.bashkeev.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bashkeev.exception.ResourceNotFoundException;
import ru.bashkeev.model.Author;
import ru.bashkeev.dto.AuthorDto;
import ru.bashkeev.repository.AuthorRepository;
import ru.bashkeev.exception.ValidationException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final ValidationService validationService;

    public AuthorService(AuthorRepository authorRepository, ValidationService validationService) {
        this.authorRepository = authorRepository;
        this.validationService = validationService;
    }

    public Author createAuthor(AuthorDto authorDto) {
        validationService.validate(authorDto);

        if (authorRepository.existsByFirstNameAndLastName(
                authorDto.getFirstName(), authorDto.getLastName())) {
            throw new ValidationException("Автор с таким именем и фамилией уже существует");
        }

        Author author = new Author(
                authorDto.getFirstName(),
                authorDto.getLastName(),
                authorDto.getMiddleName()
        );

        return authorRepository.save(author);
    }

    public List<Author> findAuthorsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Имя для поиска не может быть пустым");
        }

        return authorRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                name.trim(), name.trim());
    }

    public Page<Author> findAuthorsByName(String name, Pageable pageable) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Имя для поиска не может быть пустым");
        }

        return authorRepository.findAuthorsByNameWithBooks(name.trim(), pageable);
    }

    public Optional<Author> findAuthorById(Long id) {
        return authorRepository.findById(id);
    }

    public List<Author> findAllAuthors() {
        return authorRepository.findAllWithBooks();
    }

    public Page<Author> findAllAuthors(Pageable pageable) {
        return authorRepository.findAllWithBooks(pageable);
    }

    public void deleteAuthor(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Автор", id));

        if (!author.getBooks().isEmpty()) {
            throw new ValidationException("Нельзя удалить автора, у которого есть книги");
        }

        authorRepository.delete(author);
    }

    public Author getAuthorById(Long id) {
        return findAuthorById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Автор", id));
    }

    public boolean authorExists(Long id) {
        return authorRepository.existsById(id);
    }
}