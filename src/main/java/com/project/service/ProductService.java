package com.project.service;

import com.project.entity.Product;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProductService {

    List<Product> getAllProducts();

    Product getProductById(Long id);

    void addProduct(Product product, MultipartFile imageFile) throws IOException;

    void updateProduct(Product product, MultipartFile imageFile) throws IOException;

    void deleteProduct(Long id);
}
