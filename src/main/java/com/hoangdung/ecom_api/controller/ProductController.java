package com.hoangdung.ecom_api.controller;

import com.hoangdung.ecom_api.dto.ProductRequestDTO;
import com.hoangdung.ecom_api.entity.Category;
import com.hoangdung.ecom_api.entity.Product;
import com.hoangdung.ecom_api.repository.CategoryRepository;
import com.hoangdung.ecom_api.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products") // Đường dẫn gốc cho các thao tác với sản phẩm
public class ProductController {

    // Gọi "Thủ kho" quản lý sản phẩm
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    // 1. Lấy danh sách toàn bộ sản phẩm (GET)
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @PostMapping
    public Product createProduct(@RequestBody ProductRequestDTO productDTO) {
        // 1. Tìm Category từ DB dựa vào categoryId trong DTO
        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category với ID: " + productDTO.getCategoryId()));

        // 2. Chuyển đổi dữ liệu từ DTO sang Entity để lưu vào DB
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setStock(productDTO.getStock());
        product.setCategory(category); // Gắn object Category đã tìm được vào Product

        // 3. Lưu xuống DB
        return productRepository.save(product);
    }
}