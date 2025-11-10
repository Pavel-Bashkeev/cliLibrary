package ru.bashkeev.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;
import ru.bashkeev.dto.AuthorDto;
import ru.bashkeev.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidationServiceTest {

    @Mock
    private Validator validator;

    @Test
    void validate_WithValidObject_ShouldNotThrowException() {
        ValidationService validationService = new ValidationService(validator);
        AuthorDto authorDto = new AuthorDto("Иван", "Иванов", null);

        doAnswer(invocation -> {
            Object target = invocation.getArgument(0);
            Errors errors = invocation.getArgument(1);
            return null;
        }).when(validator).validate(any(), any(Errors.class));

        assertDoesNotThrow(() -> validationService.validate(authorDto));
        verify(validator).validate(eq(authorDto), any(Errors.class));
    }

    @Test
    void validate_WithInvalidObject_ShouldThrowException() {
        ValidationService validationService = new ValidationService(validator);
        AuthorDto authorDto = new AuthorDto("", "", null);

        doAnswer(invocation -> {
            Errors errors = invocation.getArgument(1);
            errors.rejectValue("firstName", "blank", "Имя автора обязательно");
            errors.rejectValue("lastName", "blank", "Фамилия автора обязательна");
            return null;
        }).when(validator).validate(any(), any(Errors.class));

        ValidationException exception = assertThrows(ValidationException.class,
                () -> validationService.validate(authorDto));

        assertTrue(exception.getMessage().contains("firstName: Имя автора обязательно"));
        assertTrue(exception.getMessage().contains("lastName: Фамилия автора обязательна"));
        verify(validator).validate(eq(authorDto), any(Errors.class));
    }

    @Test
    void validate_WithSingleError_ShouldThrowExceptionWithSingleMessage() {
        ValidationService validationService = new ValidationService(validator);
        AuthorDto authorDto = new AuthorDto("", "Иванов", null);

        doAnswer(invocation -> {
            Errors errors = invocation.getArgument(1);
            errors.rejectValue("firstName", "blank", "Имя автора обязательно");
            return null;
        }).when(validator).validate(any(), any(Errors.class));

        ValidationException exception = assertThrows(ValidationException.class,
                () -> validationService.validate(authorDto));

        assertEquals("firstName: Имя автора обязательно", exception.getMessage());
    }

    @Test
    void validate_WithNoErrors_ShouldNotThrowException() {
        ValidationService validationService = new ValidationService(validator);
        AuthorDto authorDto = new AuthorDto("Иван", "Иванов", null);

        doNothing().when(validator).validate(any(), any(Errors.class));

        assertDoesNotThrow(() -> validationService.validate(authorDto));
        verify(validator).validate(eq(authorDto), any(Errors.class));
    }
}