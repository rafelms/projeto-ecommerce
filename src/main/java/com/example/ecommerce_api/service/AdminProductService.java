package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.Category;
import com.example.ecommerce_api.domain.entity.Product;
import com.example.ecommerce_api.domain.entity.ProductImage;
import com.example.ecommerce_api.dto.request.AdminProductRequest;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.dto.response.ProductDetailResponse;
import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.CategoryRepository;
import com.example.ecommerce_api.repository.ProductRepository;
import com.example.ecommerce_api.util.SlugUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public PageResponse<ProductDetailResponse> findAll(String search, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return PageResponse.from(
                productRepository.findWithFilters(
                        null, null, null,
                        (search != null && !search.isBlank()) ? search.trim() : null,
                        null,
                        pageable
                ).map(ProductDetailResponse::from)
        );
    }

    @Transactional
    public ProductDetailResponse create(AdminProductRequest request) {
        // Valida SKU único
        if (request.sku() != null && productRepository.existsBySku(request.sku())) {
            throw new BusinessException("SKU já cadastrado: " + request.sku());
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", request.categoryId()));

        // Gera slug a partir do nome
        String slug = SlugUtils.generate(request.name());
        if (productRepository.existsBySlug(slug)) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Product product = Product.builder()
                .category(category)
                .name(request.name())
                .slug(slug)
                .description(request.description())
                .price(request.price())
                .promotionalPrice(request.promotionalPrice())
                .sku(request.sku())
                .stockQuantity(request.stockQuantity())
                .reservedQuantity(0)
                .isActive(request.isActive())
                .images(new ArrayList<>())
                .build();

        // Processa imagens — primeira da lista é a primária
        buildImages(product, request.imageUrls());

        return ProductDetailResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductDetailResponse update(Long productId, AdminProductRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", productId));

        // Valida SKU único (ignora o próprio produto)
        if (request.sku() != null
                && !request.sku().equals(product.getSku())
                && productRepository.existsBySku(request.sku())) {
            throw new BusinessException("SKU já cadastrado: " + request.sku());
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", request.categoryId()));

        product.setCategory(category);
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setPromotionalPrice(request.promotionalPrice());
        product.setSku(request.sku());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(request.isActive());

        // Substitui imagens completamente
        product.getImages().clear();
        buildImages(product, request.imageUrls());

        log.info("[AdminProductService] Produto {} atualizado.", productId);
        return ProductDetailResponse.from(productRepository.save(product));
    }

    @Transactional
    public void toggleActive(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", productId));

        // Alterna entre ativo/inativo em vez de deletar fisicamente
        product.setActive(!product.isActive());
        productRepository.save(product);

        log.info("[AdminProductService] Produto {} — isActive: {}", productId, product.isActive());
    }

    // ---------------------------------------------------------------
    // Helpers privados
    // ---------------------------------------------------------------

    // Constrói lista de ProductImage — primeira URL é sempre a primária
    private void buildImages(Product product, List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) return;

        for (int i = 0; i < imageUrls.size(); i++) {
            product.getImages().add(
                    ProductImage.builder()
                            .product(product)
                            .url(imageUrls.get(i))
                            .isPrimary(i == 0)      // primeira é a primária
                            .displayOrder(i)
                            .build()
            );
        }
    }
}