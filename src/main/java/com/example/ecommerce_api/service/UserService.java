package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.Address;
import com.example.ecommerce_api.domain.entity.SavedPaymentMethod;
import com.example.ecommerce_api.domain.entity.User;
import com.example.ecommerce_api.dto.request.AddressRequest;
import com.example.ecommerce_api.dto.request.ChangePasswordRequest;
import com.example.ecommerce_api.dto.request.UpdateProfileRequest;
import com.example.ecommerce_api.dto.response.AddressResponse;
import com.example.ecommerce_api.dto.response.SavedPaymentMethodResponse;
import com.example.ecommerce_api.dto.response.UserProfileResponse;
import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.AddressRepository;
import com.example.ecommerce_api.repository.SavedPaymentMethodRepository;
import com.example.ecommerce_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final SavedPaymentMethodRepository savedPaymentMethodRepository;
    private final PasswordEncoder passwordEncoder;

    // ---------------------------------------------------------------
    // PERFIL
    // ---------------------------------------------------------------

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        User user = findUserById(userId);
        return UserProfileResponse.from(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUserById(userId);
        user.setName(request.name());
        user.setPhone(request.phone());
        return UserProfileResponse.from(userRepository.save(user));
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = findUserById(userId);

        // Valida se a senha atual confere antes de trocar
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException("Senha atual incorreta.");
        }

        if (request.currentPassword().equals(request.newPassword())) {
            throw new BusinessException("A nova senha deve ser diferente da senha atual.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public UserProfileResponse acceptPrivacyPolicy(Long userId) {
        User user = findUserById(userId);

        // Só registra aceite se ainda não foi feito
        if (user.getPrivacyAcceptedAt() == null) {
            user.setPrivacyAcceptedAt(LocalDateTime.now());
            userRepository.save(user);
        }

        return UserProfileResponse.from(user);
    }

    // ---------------------------------------------------------------
    // ENDEREÇOS
    // ---------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(Long userId) {
        return addressRepository.findByUserId(userId)
                .stream()
                .map(AddressResponse::from)
                .toList();
    }

    @Transactional
    public AddressResponse addAddress(Long userId, AddressRequest request) {
        User user = userRepository.getReferenceById(userId);

        // Se novo endereço é padrão, remove padrão do anterior
        if (request.isDefault()) {
            resetDefaultAddress(userId);
        }

        Address address = Address.builder()
                .user(user)
                .label(request.label())
                .zipCode(request.zipCode().replaceAll("[^0-9]", ""))
                .street(request.street())
                .number(request.number())
                .complement(request.complement())
                .neighborhood(request.neighborhood())
                .city(request.city())
                .state(request.state().toUpperCase())
                .isDefault(request.isDefault())
                .build();

        return AddressResponse.from(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço", addressId));

        // Se está definindo como padrão, remove o padrão atual
        if (request.isDefault() && !address.isDefault()) {
            resetDefaultAddress(userId);
        }

        address.setLabel(request.label());
        address.setZipCode(request.zipCode().replaceAll("[^0-9]", ""));
        address.setStreet(request.street());
        address.setNumber(request.number());
        address.setComplement(request.complement());
        address.setNeighborhood(request.neighborhood());
        address.setCity(request.city());
        address.setState(request.state().toUpperCase());
        address.setDefault(request.isDefault());

        return AddressResponse.from(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Endereço", addressId));

        // Impede deleção do único endereço padrão se houver pedidos pendentes
        // (regra de negócio simples — pode ser expandida)
        if (address.isDefault() && addressRepository.findByUserId(userId).size() > 1) {
            throw new BusinessException(
                    "Não é possível remover o endereço padrão. Defina outro como padrão primeiro."
            );
        }

        addressRepository.delete(address);
    }

    // ---------------------------------------------------------------
    // MÉTODOS DE PAGAMENTO SALVOS
    // ---------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<SavedPaymentMethodResponse> getSavedPaymentMethods(Long userId) {
        return savedPaymentMethodRepository.findByUserId(userId)
                .stream()
                .map(SavedPaymentMethodResponse::from)
                .toList();
    }

    @Transactional
    public void deleteSavedPaymentMethod(Long userId, Long methodId) {
        SavedPaymentMethod method = savedPaymentMethodRepository
                .findByIdAndUserId(methodId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Método de pagamento", methodId));

        savedPaymentMethodRepository.delete(method);
    }

    @Transactional
    public SavedPaymentMethodResponse setDefaultPaymentMethod(Long userId, Long methodId) {
        // Remove padrão atual
        savedPaymentMethodRepository.findByUserIdAndIsDefaultTrue(userId)
                .ifPresent(current -> {
                    current.setDefault(false);
                    savedPaymentMethodRepository.save(current);
                });

        // Define o novo padrão
        SavedPaymentMethod method = savedPaymentMethodRepository
                .findByIdAndUserId(methodId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Método de pagamento", methodId));

        method.setDefault(true);
        return SavedPaymentMethodResponse.from(savedPaymentMethodRepository.save(method));
    }

    // ---------------------------------------------------------------
    // Helpers privados
    // ---------------------------------------------------------------

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", userId));
    }

    // Remove a flag isDefault do endereço padrão atual antes de definir outro
    private void resetDefaultAddress(Long userId) {
        addressRepository.findByUserIdAndIsDefaultTrue(userId)
                .ifPresent(current -> {
                    current.setDefault(false);
                    addressRepository.save(current);
                });
    }
}