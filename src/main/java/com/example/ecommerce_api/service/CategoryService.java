package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.Category;
import com.example.ecommerce_api.dto.response.CategoryResponse;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // Retorna apenas categorias raiz com seus filhos aninhados
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAllRoots() {
        return categoryRepository.findByParentIsNull()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", 0L));
        return CategoryResponse.from(category);
    }
}
