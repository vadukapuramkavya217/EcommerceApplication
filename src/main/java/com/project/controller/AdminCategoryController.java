package com.project.controller;

import com.project.entity.Category;
import com.project.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public String categoriesPage(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/categories";
    }

    @PostMapping("/add")
    public String addCategory(@ModelAttribute Category category,
                              @RequestParam MultipartFile imageFile) throws IOException {

        categoryService.addCategory(category, imageFile);
        return "redirect:/admin/categories";
    }

    @GetMapping("/get/{id}")
    @ResponseBody
    public Category getCategory(@PathVariable Long id) {
        return categoryService.getCategoryById(id);
    }

    @PostMapping("/update")
    public String updateCategory(@ModelAttribute Category category,
                                 @RequestParam(required = false) MultipartFile imageFile) throws IOException {

        categoryService.updateCategory(category, imageFile);
        return "redirect:/admin/categories";
    }

    @PostMapping("/delete")
    public String deleteCategory(@RequestParam Long id) {
        categoryService.deleteCategory(id);
        return "redirect:/admin/categories";
    }
}
