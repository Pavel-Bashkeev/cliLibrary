package ru.bashkeev.api.cli.ui;

import org.springframework.stereotype.Component;
import ru.bashkeev.service.LibraryService;

import java.util.Scanner;

@Component
public class CliInterface {

    private final LibraryService libraryService;
    private final Scanner scanner;
    private int currentPage = 0;
    private static final int PAGE_SIZE = 5;

    public CliInterface(LibraryService libraryService) {
        this.libraryService = libraryService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=== Библиотека ===");

        while (true) {
            printMenu();
            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        showAllBooks();
                        break;
                    case "2":
                        showBooksByAuthor();
                        break;
                    case "3":
                        showAllAuthors();
                        break;
                    case "4":
                        addBook();
                        break;
                    case "5":
                        addAuthor();
                        break;
                    case "6":
                        deleteBook();
                        break;
                    case "7":
                        deleteAuthor();
                        break;
                    case "0":
                        System.out.println("Выход из программы...");
                        return;
                    default:
                        System.out.println("Неверный выбор. Попробуйте снова.");
                }
            } catch (Exception e) {
                System.out.println("Произошла ошибка: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\nВыберите действие:");
        System.out.println("1. Вывести все книги (по 5 за раз)");
        System.out.println("2. Вывести книги по автору");
        System.out.println("3. Вывести список авторов");
        System.out.println("4. Добавить книгу");
        System.out.println("5. Добавить автора");
        System.out.println("6. Удалить книгу");
        System.out.println("7. Удалить автора");
        System.out.println("0. Выход");
        System.out.print("Ваш выбор: ");
    }

    public void showAllBooks() {
        currentPage = 0;
        var firstPage = libraryService.findAllBooks(0, PAGE_SIZE);
        int totalPages = firstPage.getTotalPages();

        showBooksPage();

        while (true) {
            printNavigationCommands(totalPages);

            String choice = scanner.nextLine().toLowerCase();

            switch (choice) {
                case "n":
                    if (currentPage < totalPages - 1) {
                        currentPage++;
                        showBooksPage();
                    } else {
                        System.out.println("Это последняя страница.");
                    }
                    break;
                case "p":
                    if (currentPage > 0) {
                        currentPage--;
                        showBooksPage();
                    } else {
                        System.out.println("Это первая страница.");
                    }
                    break;
                case "b":
                    return;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }

    private void printNavigationCommands(int totalPages) {
        System.out.println();

        if (currentPage < totalPages - 1) {
            System.out.print("n - следующая страница");
            if (currentPage > 0) {
                System.out.print(", ");
            }
        }

        if (currentPage > 0) {
            System.out.print("p - предыдущая страница");
        }

        if (currentPage > 0 || currentPage < totalPages - 1) {
            System.out.print(", ");
        }

        System.out.println("b - назад");
        System.out.print("Ваш выбор: ");
    }

    public void showBooksPage() {
        var bookPage = libraryService.findAllBooks(currentPage, PAGE_SIZE);

        System.out.println("\n=== Книги (страница " + (currentPage + 1) + ") ===");

        if (bookPage.getContent().isEmpty()) {
            System.out.println("Книги не найдены.");
            return;
        }

        bookPage.getContent().forEach(book ->
                System.out.println(book.getId() + ". " + book.getTitle() +
                        " (" + book.getPublishYear() + ") - " +
                        book.getAuthor().getFullName()));

        System.out.println("Всего книг: " + bookPage.getTotalElements() +
                ", страниц: " + bookPage.getTotalPages());
    }

    public void showBooksByAuthor() {
        System.out.print("Введите имя или фамилию автора: ");
        String authorName = scanner.nextLine().trim();

        var books = libraryService.findBooksByAuthorName(authorName);

        System.out.println("\n=== Книги автора " + authorName + " ===");
        if (books.isEmpty()) {
            System.out.println("Книги не найдены.");
        } else {
            books.forEach(book ->
                    System.out.println(book.getId() + ". " + book.getTitle() +
                            " (" + book.getPublishYear() + ")"));
        }
    }

    public void showAllAuthors() {
        var authors = libraryService.findAllAuthors();

        System.out.println("\n=== Список авторов ===");
        if (authors.isEmpty()) {
            System.out.println("Авторы не найдены.");
        } else {
            authors.forEach(author ->
                    System.out.println(author.getId() + ". " + author.getFullName() +
                            " (книг: " + author.getBooks().size() + ")"));
        }
    }

    public void addBook() {
        System.out.print("Введите название книги: ");
        String title = scanner.nextLine();

        System.out.print("Введите год издания: ");
        Integer year = parseInt(scanner.nextLine());

        System.out.print("Введите имя автора: ");
        String authorName = scanner.nextLine();

        var book = libraryService.createBook(title, year, authorName);
        System.out.println("Книга успешно добавлена: " + book.getTitle());
    }

    public void addAuthor() {
        System.out.print("Введите имя автора: ");
        String firstName = scanner.nextLine();

        System.out.print("Введите фамилию автора: ");
        String lastName = scanner.nextLine();

        System.out.print("Введите отчество автора (если есть, иначе Enter): ");
        String middleName = scanner.nextLine();
        if (middleName.trim().isEmpty()) {
            middleName = null;
        }

        var author = libraryService.createAuthor(firstName, lastName, middleName);
        System.out.println("Автор успешно добавлен: " + author.getFullName());
    }

    public void deleteBook() {
        System.out.print("Введите ID книги для удаления: ");
        Long bookId = parseLong(scanner.nextLine());

        libraryService.deleteBook(bookId);
        System.out.println("Книга успешно удалена!");
    }

    public void deleteAuthor() {
        System.out.print("Введите ID автора для удаления: ");
        Long authorId = parseLong(scanner.nextLine());

        libraryService.deleteAuthor(authorId);
        System.out.println("Автор успешно удален!");
    }

    private Integer parseInt(String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Неверный формат числа: " + input);
        }
    }

    private Long parseLong(String input) {
        try {
            return Long.parseLong(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Неверный формат ID: " + input);
        }
    }
}