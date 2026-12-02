package com.Delivery.Tracker.database.repository;

import com.Delivery.Tracker.database.enums.OrderStatusEnum;
import com.Delivery.Tracker.database.model.OrdemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrdemRepository extends JpaRepository<OrdemEntity, UUID> {
    List<OrdemEntity> findByClienteId(UUID clienteId);

    List<OrdemEntity> findByEntregadorId(UUID entregadorId);

    List<OrdemEntity> findByStatus(OrderStatusEnum status);
}
