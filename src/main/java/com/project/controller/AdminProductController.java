package com.project.controller;

import com.project.entity.Product;
import com.project.entity.Category;
import com.project.service.ProductService;
import com.project.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public AdminProductController(ProductService pService, CategoryService cService) {
        this.productService = pService;
        this.categoryService = cService;
    }

    @GetMapping
    public String viewProducts(Model model) {

        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("categories", categoryService.getAllCategories());

        return "admin/products"; // products.html
    }

    @PostMapping("/add")
    public String addProduct(@ModelAttribute Product product,
                             @RequestParam MultipartFile imageFile) throws Exception {

        productService.addProduct(product, imageFile);
        return "redirect:/admin/products";
    }

    @GetMapping("/get/{id}")
    @ResponseBody
    public Product getProduct(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @PostMapping("/update")
    public String updateProduct(@ModelAttribute Product product,
                                @RequestParam MultipartFile imageFile) throws Exception {

        productService.updateProduct(product, imageFile);
        return "redirect:/admin/products";
    }

    @PostMapping("/delete")
    public String deleteProduct(@RequestParam Long id) {

        productService.deleteProduct(id);
        return "redirect:/admin/products";
    }
}
