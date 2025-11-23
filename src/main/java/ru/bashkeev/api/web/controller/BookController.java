package ru.bashkeev.api.web.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.bashkeev.dto.BookDto;
import ru.bashkeev.model.Book;
import ru.bashkeev.service.LibraryService;

@Controller
@RequestMapping("/books")
public class BookController {
    private final LibraryService libraryService;

    public BookController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping({"", "/"})
    public String getAllBooks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "title") String searchBy,
            Model model) {

        int zeroBasedPage = Math.max(0, page - 1);

        Page<Book> bookPage;

        if (search != null && !search.trim().isEmpty()) {
            if ("author".equalsIgnoreCase(searchBy)) {
                bookPage = libraryService.findBooksByAuthorName(search.trim(), zeroBasedPage, size);
            } else {
                bookPage = libraryService.findBooksByTitle(search.trim(), zeroBasedPage, size);
            }
            model.addAttribute("search", search);
            model.addAttribute("searchBy", searchBy);
        } else {
            bookPage = libraryService.findAllBooks(zeroBasedPage, size);
        }

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
        model.addAttribute("totalItems", bookPage.getTotalElements());
        return "books/list";
    }

    @GetMapping({"/add", "/add/"})
    public String showAddBookForm(Model model) {
        model.addAttribute("bookDto", new BookDto());
        return "books/add";
    }

    @PostMapping({"/add", "/add/"})
    public String addBook(@ModelAttribute BookDto bookDto, RedirectAttributes redirectAttributes) {
        try {
            libraryService.createBook(bookDto.getTitle(), bookDto.getPublishYear(), bookDto.getAuthorName());
            redirectAttributes.addFlashAttribute("successMessage", "Книга успешно добавлена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/books";
    }

    @PostMapping({"/delete/{id}", "/delete/{id}/"})
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            libraryService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Книга успешно удалена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/books";
    }
}