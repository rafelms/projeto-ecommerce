package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.User;
import com.example.ecommerce_api.dto.response.AdminUserResponse;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.OrderRepository;
import com.example.ecommerce_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    // Listagem com busca por ID, nome ou email
    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> findAll(String search, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return PageResponse.from(
                userRepository.findCustomersWithSearch(
                        // Normaliza search vazio para null — a query trata null como sem filtro
                        (search != null && !search.isBlank()) ? search.trim() : null,
                        pageable
                ).map(user -> AdminUserResponse.from(
                        user,
                        orderRepository.countByUserId(user.getId())
                ))
        );
    }

    @Transactional(readOnly = true)
    public AdminUserResponse findById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", userId));

        return AdminUserResponse.from(user, orderRepository.countByUserId(userId));
    }
}