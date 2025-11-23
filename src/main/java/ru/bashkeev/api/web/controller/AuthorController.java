package ru.bashkeev.api.web.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.bashkeev.dto.AuthorDto;
import ru.bashkeev.model.Author;
import ru.bashkeev.service.LibraryService;

@Controller
@RequestMapping("/authors")
public class AuthorController {
    private final LibraryService libraryService;

    public AuthorController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping({"", "/"})
    public String getAllAuthors(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        int          zeroBasedPage = Math.max(0, page - 1);
        Page<Author> authorPage    = libraryService.findAllAuthors(zeroBasedPage, size);

        model.addAttribute("authors", authorPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", authorPage.getTotalPages());
        model.addAttribute("totalItems", authorPage.getTotalElements());
        return "authors/list";
    }

    @GetMapping({"/add", "/add/"})
    public String showAddAuthorForm(Model model) {
        model.addAttribute("authorDto", new AuthorDto());
        return "authors/add";
    }

    @PostMapping({"/add", "/add/"})
    public String addAuthor(@ModelAttribute AuthorDto authorDto, RedirectAttributes redirectAttributes) {
        try {
            libraryService.createAuthor(
                    authorDto.getFirstName(),
                    authorDto.getLastName(),
                    authorDto.getMiddleName()
            );
            redirectAttributes.addFlashAttribute("successMessage", "Автор успешно добавлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/authors";
    }

    @PostMapping({"/delete/{id}", "/delete/{id}/"})
    public String deleteAuthor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            libraryService.deleteAuthor(id);
            redirectAttributes.addFlashAttribute("successMessage", "Автор успешно удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/authors";
    }
}