package com.Delivery.Tracker.database.model;

import com.Delivery.Tracker.database.enums.OrderStatusEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrdemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "cliente_id",
            nullable = false
    )
    private UserEntity cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "entregador_id"
    )
    private UserEntity entregador;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    @Builder.Default
    private OrderStatusEnum status = OrderStatusEnum.PENDENTE;

    @Version
    @Column(nullable = false)
    private long version;

    @PrePersist
    void initializeCreatedAt() {
        if (createAt == null) {
            createAt = LocalDateTime.now();
        }
    }
}
