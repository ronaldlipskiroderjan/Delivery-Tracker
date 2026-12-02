package com.Delivery.Tracker.database;

import com.Delivery.Tracker.database.enums.OrderStatusEnum;
import com.Delivery.Tracker.database.enums.RoleTypeEnum;
import com.Delivery.Tracker.database.model.OrdemEntity;
import com.Delivery.Tracker.database.model.RoleEntity;
import com.Delivery.Tracker.database.model.UserEntity;
import com.Delivery.Tracker.database.repository.OrdemRepository;
import com.Delivery.Tracker.database.repository.RoleRepository;
import com.Delivery.Tracker.database.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DatabaseSchemaIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository rolesRepository;

    @Autowired
    private OrdemRepository ordemRepository;

    @Test
    void flywayCreatesSchemaAndJpaPersistsRelationships() {
        RoleEntity clientRole = rolesRepository.findByName(RoleTypeEnum.ROLE_CLIENTE).orElseThrow();
        RoleEntity courierRole = rolesRepository.findByName(RoleTypeEnum.ROLE_ENTREGADOR).orElseThrow();

        UserEntity client = UserEntity.builder()
                .name("Cliente")
                .email("cliente@example.com")
                .password("hash")
                .build();
        client.getRoles().add(clientRole);
        client = userRepository.saveAndFlush(client);

        UserEntity courier = UserEntity.builder()
                .name("Entregador")
                .email("entregador@example.com")
                .password("hash")
                .build();
        courier.getRoles().add(courierRole);
        courier = userRepository.saveAndFlush(courier);

        OrdemEntity order = OrdemEntity.builder()
                .cliente(client)
                .productName("Pedido de teste")
                .build();
        order = ordemRepository.saveAndFlush(order);

        assertThat(ordemRepository.findByClienteId(client.getId()))
                .singleElement()
                .extracting(OrdemEntity::getStatus)
                .isEqualTo(OrderStatusEnum.PENDENTE);

        order.setEntregador(courier);
        order.setStatus(OrderStatusEnum.EM_ANDAMENTO);
        ordemRepository.saveAndFlush(order);

        assertThat(ordemRepository.findByEntregadorId(courier.getId()))
                .singleElement()
                .extracting(OrdemEntity::getCliente)
                .isEqualTo(client);
    }
}
