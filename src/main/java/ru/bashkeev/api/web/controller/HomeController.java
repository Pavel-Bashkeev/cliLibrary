package ru.bashkeev.api.web.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"", "/"})
    public String index(Model model) {
        model.addAttribute("message", "Добро пожаловать в библиотеку!");
        return "index";
    }
}