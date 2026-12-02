CREATE TABLE roles (
    id UUID PRIMARY KEY,
    name VARCHAR(32) NOT NULL UNIQUE
);

CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE users_roles (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_users_roles_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_users_roles_role
        FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
);

CREATE TABLE orders (
    id UUID PRIMARY KEY,
    cliente_id UUID NOT NULL,
    entregador_id UUID,
    product_name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    status VARCHAR(32) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_orders_cliente
        FOREIGN KEY (cliente_id) REFERENCES users (id),
    CONSTRAINT fk_orders_entregador
        FOREIGN KEY (entregador_id) REFERENCES users (id),
    CONSTRAINT ck_orders_status
        CHECK (status IN ('PENDENTE', 'EM_ANDAMENTO', 'ENTREGUE'))
);

CREATE INDEX idx_orders_cliente_id ON orders (cliente_id);
CREATE INDEX idx_orders_entregador_id ON orders (entregador_id);
CREATE INDEX idx_orders_status ON orders (status);

INSERT INTO roles (id, name)
VALUES ('00000000-0000-0000-0000-000000000001', 'ROLE_CLIENTE');

INSERT INTO roles (id, name)
VALUES ('00000000-0000-0000-0000-000000000002', 'ROLE_ENTREGADOR');
