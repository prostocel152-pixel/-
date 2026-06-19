package com.example.demo.service;

import com.example.demo.dto.CategoryResponse;
import com.example.demo.dto.CreateCategoryRequest;

import java.util.List;

public interface CategoryService {

    CategoryResponse create(CreateCategoryRequest request);

    List<CategoryResponse> getAll();
}
