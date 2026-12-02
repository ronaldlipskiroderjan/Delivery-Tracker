# Delivery Tracker

Backend do sistema de gerenciamento e rastreamento de entregas, desenvolvido com Java 21, Spring Boot e PostgreSQL.

## Executar com Docker

Requisitos: Docker com o plugin Docker Compose.

```bash
cp .env.example .env
docker compose up --build
```

A API ficará disponível em `http://localhost:8080`. O PostgreSQL fica disponível em `localhost:5432`. Na primeira inicialização, o Flyway executa automaticamente as migrations de `src/main/resources/db/migration`.

Para encerrar os containers:

```bash
docker compose down
```

Use `docker compose down -v` somente quando também quiser apagar o volume e recriar o banco do zero.

## Executar localmente

Inicie apenas o PostgreSQL:

```bash
docker compose up -d postgres
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

A configuração local padrão usa o banco `delivery_tracker`, usuário `delivery_tracker` e senha `delivery_tracker`. Os valores podem ser substituídos pelas variáveis `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

Fora do perfil `local`, configure `JWT_KEY` com um segredo aleatório de pelo menos 32 bytes antes de iniciar a aplicação. O `.env.example` ativa o perfil `local` para o Docker Compose de desenvolvimento.

## Testes

```bash
./mvnw test
```

Os testes usam H2 em modo de compatibilidade com PostgreSQL e executam as mesmas migrations do Flyway antes de validar o mapeamento JPA.
# Delivery-Tracker
# Delivery-Tracker
