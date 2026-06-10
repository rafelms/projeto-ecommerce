// service/ProductService.java
package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.Product;
import com.example.ecommerce_api.dto.request.ProductFilterRequest;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.dto.response.ProductDetailResponse;
import com.example.ecommerce_api.dto.response.ProductSummaryResponse;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    // ---------------------------------------------------------------
    // Listagem com filtros dinâmicos e paginação
    // Todos os parâmetros são opcionais — null = sem filtro
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> findWithFilters(ProductFilterRequest filter) {
        Pageable pageable = buildPageable(filter);

        Page<Product> page = productRepository.findWithFilters(
                filter.categoryId(),
                filter.minPrice(),
                filter.maxPrice(),
                filter.search(),
                filter.onSale(),
                pageable
        );

        return PageResponse.from(page.map(ProductSummaryResponse::from));
    }

    // ---------------------------------------------------------------
    // Detalhe completo do produto por slug
    // JOIN FETCH nas imagens evita N+1 queries
    // Usa construtor String do ResourceNotFoundException pois slug
    // é o identificador semântico, não um ID numérico
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public ProductDetailResponse findBySlug(String slug) {
        Product product = productRepository.findBySlugWithImages(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", slug));
        return ProductDetailResponse.from(product);
    }

    // ---------------------------------------------------------------
    // Produtos em promoção — ordenados pelo menor preço promocional
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> findOnSale(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("promotionalPrice").ascending());
        Page<Product> result = productRepository.findByPromotionalPriceIsNotNullAndIsActiveTrue(pageable);
        return PageResponse.from(result.map(ProductSummaryResponse::from));
    }

    // ---------------------------------------------------------------
    // Constrói o Pageable com a ordenação correta baseada no sortBy
    // Valores aceitos: price_asc | price_desc | newest (padrão)
    // ---------------------------------------------------------------
    private Pageable buildPageable(ProductFilterRequest filter) {
        Sort sort = switch (filter.getSortBy()) {
            case "price_asc"  -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            default           -> Sort.by("createdAt").descending();
        };
        return PageRequest.of(filter.getPage(), filter.getSize(), sort);
    }
}