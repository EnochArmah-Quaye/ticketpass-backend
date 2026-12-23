package com.ticketpass.ticketpass_api.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.ticketpass.ticketpass_api.enums.OrderStatus;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "buyer_id", nullable = false, updatable = false) private UUID buyerId;
    @Column(name = "event_id", nullable = false, updatable = false) private UUID eventId;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private OrderStatus status = OrderStatus.PENDING;
    @Column(name = "total_pesewas", nullable = false) private long totalPesewas;
    @Column(name = "expires_at", nullable = false) private Instant expiresAt;
    @Column(name = "idempotency_key", nullable = false, updatable = false) private String idempotencyKey;
    @Column(name = "paystack_reference", nullable = false, updatable = false) private String paystackReference;
    @Column(name = "payment_url") private String paymentUrl;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true) private List<OrderItem> items = new ArrayList<>();
    @CreationTimestamp private Instant createdAt;
    @UpdateTimestamp private Instant updatedAt;

}
