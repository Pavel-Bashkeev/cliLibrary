package ru.bashkeev.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BookDto {

    @NotBlank(message = "Название книги обязательно")
    @Size(min = 1, max = 100, message = "Название должно быть от 1 до 100 символов")
    private String title;

    @NotNull(message = "Год издания обязателен")
    @Min(value = 1000, message = "Год издания должен быть не меньше 1000")
    @Max(value = 2100, message = "Год издания должен быть не больше 2100")
    private Integer publishYear;

    @NotBlank(message = "Имя автора обязательно")
    private String authorName;

    public BookDto(String title, Integer publishYear, String authorName) {
        this.title = title;
        this.publishYear = publishYear;
        this.authorName = authorName;
    }
}