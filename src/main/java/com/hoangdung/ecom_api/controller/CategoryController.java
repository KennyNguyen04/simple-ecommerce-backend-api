package com.hoangdung.ecom_api.controller;

import com.hoangdung.ecom_api.entity.Category;
import com.hoangdung.ecom_api.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    // API 1: Lấy danh sách toàn bộ danh mục
    @GetMapping
    public List<Category> getAllCategories() {
        return categoryRepository.findAll(); // Nhờ thủ kho lấy dữ liệu
    }

    // API 2: Thêm mới một danh mục
    @PostMapping
    public Category createCategory(@RequestBody Category category) {
        return categoryRepository.save(category); // Nhờ thủ kho cất vào database
    }
}