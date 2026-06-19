package com.example.demo.controller;

import com.example.demo.dto.CategoryResponse;
import com.example.demo.dto.CreateCategoryRequest;
import com.example.demo.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public CategoryResponse create(
            @RequestBody CreateCategoryRequest request) {

        return categoryService.create(request);
    }

    @GetMapping
    public List<CategoryResponse> getAll() {

        return categoryService.getAll();
    }
}
