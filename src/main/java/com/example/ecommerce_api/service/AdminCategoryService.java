package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.Category;
import com.example.ecommerce_api.dto.request.CategoryRequest;
import com.example.ecommerce_api.dto.response.CategoryResponse;
import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.CategoryRepository;
import com.example.ecommerce_api.repository.ProductRepository;
import com.example.ecommerce_api.util.SlugUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        // Retorna árvore completa de categorias com filhos aninhados
        return categoryRepository.findByParentIsNull()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        // Valida nome único
        if (categoryRepository.existsByName(request.name())) {
            throw new BusinessException("Categoria já existe com o nome: " + request.name());
        }

        String slug = SlugUtils.generate(request.name());

        // Garante slug único com sufixo de timestamp se necessário
        if (categoryRepository.existsBySlug(slug)) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Category parent = null;
        if (request.parentId() != null) {
            parent = categoryRepository.findById(request.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria pai", request.parentId()));
        }

        Category category = Category.builder()
                .name(request.name())
                .slug(slug)
                .parent(parent)
                .build();

        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long categoryId, CategoryRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", categoryId));

        // Valida nome único ignorando a própria categoria
        if (!category.getName().equals(request.name())
                && categoryRepository.existsByName(request.name())) {
            throw new BusinessException("Categoria já existe com o nome: " + request.name());
        }

        // Impede que uma categoria seja pai de si mesma
        if (request.parentId() != null && request.parentId().equals(categoryId)) {
            throw new BusinessException("Uma categoria não pode ser pai de si mesma.");
        }

        Category parent = null;
        if (request.parentId() != null) {
            parent = categoryRepository.findById(request.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria pai", request.parentId()));
        }

        category.setName(request.name());
        category.setParent(parent);

        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", categoryId));

        // Impede deleção se houver subcategorias
        if (!category.getChildren().isEmpty()) {
            throw new BusinessException(
                    "Não é possível remover categoria com subcategorias. Remova-as primeiro."
            );
        }

        // Impede deleção se houver produtos vinculados
        if (productRepository.existsByCategoryId(categoryId)) {
            throw new BusinessException(
                    "Não é possível remover categoria com produtos vinculados."
            );
        }

        categoryRepository.delete(category);
        log.info("[AdminCategoryService] Categoria {} removida.", categoryId);
    }
}