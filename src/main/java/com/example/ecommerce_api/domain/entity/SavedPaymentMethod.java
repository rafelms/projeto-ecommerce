package com.example.ecommerce_api.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "saved_payment_methods")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedPaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Referência ao usuário dono do cartão salvo
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Token retornado pelo gateway — nunca dados brutos do cartão
    @Column(name = "gateway_token", nullable = false, length = 255)
    private String gatewayToken;

    @Column(name = "card_brand", length = 30)
    private String cardBrand;

    @Column(name = "card_last_four", length = 4)
    private String cardLastFour;

    @Column(name = "is_default", nullable = false)
    private boolean isDefault = false;
}