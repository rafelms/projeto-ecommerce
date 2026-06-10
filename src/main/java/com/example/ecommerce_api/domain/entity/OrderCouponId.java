package com.example.ecommerce_api.domain.entity;


import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class OrderCouponId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long orderId;
    private Long couponId;
}
