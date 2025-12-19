package com.project.service;

import com.project.entity.Category;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface CategoryService {

    List<Category> getAllCategories();

    Category getCategoryById(Long id);

    void addCategory(Category category, MultipartFile imageFile) throws IOException;

    void updateCategory(Category category, MultipartFile imageFile) throws IOException;

    void deleteCategory(Long id);
}
