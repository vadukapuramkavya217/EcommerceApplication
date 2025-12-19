package com.project.service;

import com.project.entity.Category;
import com.project.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    // 👇 YOUR STATIC UPLOAD FOLDER
    private final String UPLOAD_DIR = System.getProperty("user.dir")
            + "/src/main/resources/static/uploads/";

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @Override
    public void addCategory(Category category, MultipartFile imageFile) throws IOException {

        if (imageFile != null && !imageFile.isEmpty()) {

            File folder = new File(UPLOAD_DIR);
            if (!folder.exists()) folder.mkdirs();

            String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);

            Files.write(filePath, imageFile.getBytes());

            category.setImageUrl("/uploads/" + fileName);
        }

        categoryRepository.save(category);
    }

    @Override
    public void updateCategory(Category category, MultipartFile imageFile) throws IOException {

        Category oldCategory = categoryRepository.findById(category.getId()).orElse(null);

        if (oldCategory == null) return;

        oldCategory.setName(category.getName());
        oldCategory.setDescription(category.getDescription());

        if (imageFile != null && !imageFile.isEmpty()) {

            File folder = new File(UPLOAD_DIR);
            if (!folder.exists()) folder.mkdirs();

            String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);

            Files.write(filePath, imageFile.getBytes());

            oldCategory.setImageUrl("/uploads/" + fileName);
        }

        categoryRepository.save(oldCategory);
    }

    @Override
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }
}
