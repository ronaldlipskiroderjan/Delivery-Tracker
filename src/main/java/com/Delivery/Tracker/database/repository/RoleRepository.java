package com.Delivery.Tracker.database.repository;

import com.Delivery.Tracker.database.enums.RoleTypeEnum;
import com.Delivery.Tracker.database.model.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {
    Optional<RoleEntity> findByName(RoleTypeEnum name);
}
