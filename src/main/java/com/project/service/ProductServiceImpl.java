package com.project.service;

import com.project.entity.Product;
import com.project.repository.ProductRepository;
import com.project.service.ProductService;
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
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    private final String UPLOAD_DIR = System.getProperty("user.dir")
            + "/src/main/resources/static/uploads/";

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @Override
    public void addProduct(Product product, MultipartFile imageFile) throws IOException {

        if (!imageFile.isEmpty()) {

            File folder = new File(UPLOAD_DIR);
            if (!folder.exists()) folder.mkdirs();

            String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);

            Files.write(filePath, imageFile.getBytes());

            product.setImageUrl("/uploads/" + fileName);
        }

        productRepository.save(product);
    }

    @Override
    public void updateProduct(Product product, MultipartFile imageFile) throws IOException {

        Product old = productRepository.findById(product.getId()).orElse(null);

        if (old == null) return;

        old.setName(product.getName());
        old.setDescription(product.getDescription());
        old.setOriginalPrice(product.getOriginalPrice());
        old.setDiscountPrice(product.getDiscountPrice());
        old.setCategory(product.getCategory());

        if (!imageFile.isEmpty()) {

            File folder = new File(UPLOAD_DIR);
            if (!folder.exists()) folder.mkdirs();

            String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);

            Files.write(filePath, imageFile.getBytes());
            old.setImageUrl("/uploads/" + fileName);
        }

        productRepository.save(old);
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
