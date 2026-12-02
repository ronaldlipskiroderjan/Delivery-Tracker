# Delivery Tracker — Plano de Desenvolvimento por Sprints

## Visão geral

**Objetivo:** desenvolver um sistema enxuto de gerenciamento e rastreamento de entregas em tempo real, com autenticação, `ROLE_CLIENTE` e `ROLE_ENTREGADOR`, pedidos e acompanhamento do GPS pelo cliente.

- **Stack:** Java 21, Spring Boot, Spring Security + JWT, Spring Data JPA, PostgreSQL, WebSocket/STOMP, React + TypeScript, Leaflet + OpenStreetMap.
- **Modelagem:** entidades persistentes `User` e `Order`; `Location` como `@Embeddable`, armazenada na tabela `orders` (apenas última posição, sem histórico).
- **Escopo:** uma rota ativa por pedido e um entregador responsável por pedido, sem pagamentos, carrinho ou cálculo de frete.
- **Duração:** 8 sprints de **2 a 4 dias**, total previsto de **28 dias de desenvolvimento**.
- **Qualidade:** testes unitários com JUnit 5 e Mockito; testes de integração para persistência, concorrência, segurança e comunicação em tempo real, conforme necessário.

## Acompanhamento geral

- [x] Sprint 1 — Configuração e banco de dados (2 dias)
- [ ] Sprint 2 — Autenticação e autorização (4 dias)
- [ ] Sprint 3 — Criação e consulta de pedidos (3 dias)
- [ ] Sprint 4 — Aceite e finalização de pedidos (4 dias)
- [ ] Sprint 5 — Persistência da localização (3 dias)
- [ ] Sprint 6 — WebSocket em tempo real (4 dias)
- [ ] Sprint 7 — Frontend do cliente e entregador (4 dias)
- [ ] Sprint 8 — Mapa e integração final (4 dias)

---

## Sprint 1 — Configuração e banco de dados

**Duração:** 2 dias  
**Objetivo:** preparar a base do projeto e o esquema do banco de dados.

### Checklist

- [x] Criar o projeto Spring Boot (Java 21 e Maven).
- [x] Configurar conexão com PostgreSQL.
- [x] Adicionar e configurar Spring Data JPA.
- [x] Adicionar e configurar Docker & Docker Compose.
- [x] Criar entidade `User`.
- [x] Criar entidade `Order`.
- [x] Criar enums `Role` e `OrderStatus`.
- [x] Mapear os relacionamentos: cliente → pedidos e entregador → pedidos.
- [x] Configurar migrations com Flyway.
- [x] Subir a aplicação e validar as tabelas no banco.

**Resultado esperado:** aplicação executando e conectada ao PostgreSQL, com as tabelas e relacionamentos criados corretamente.

**Critério de aceitação:** inicializar a aplicação do zero e confirmar que as migrations criaram o esquema sem erros.

---

## Sprint 2 — Autenticação e autorização

**Duração:** 4 dias  
**Objetivo:** permitir cadastro e login seguros, restringindo funcionalidades por role.

### Checklist

- [x] Implementar cadastro de usuários.
- [x] Validar email único e dados obrigatórios.
- [x] Armazenar senha com hash seguro (`PasswordEncoder`).
- [x] Implementar login.
- [x] Configurar emissão e validação de JWT.
- [x] Configurar Spring Security.
- [x] Aplicar autorização por `ROLE_CLIENTE` e `ROLE_ENTREGADOR` nas rotas de adição de perfil, limitadas à própria conta.
- [x] Criar testes unitários de cadastro de ambos os perfis, e-mail duplicado, login e credenciais inválidas.
- [x] Validar via testes de integração o acesso permitido e o bloqueio com `401` para JWT ausente ou inválido e `403` para perfil incorreto ou outra conta.
- [x] Exigir `JWT_KEY` fora do perfil `local` e testar a inicialização com e sem a chave.

**Resultado esperado:** usuários conseguem criar contas, realizar login e acessar apenas as rotas permitidas por sua role.

**Critério de aceitação:** cadastrar um cliente e um entregador, autenticar ambos e comprovar o bloqueio de acessos indevidos.

**Validação:** Sprint 2 concluída com `./mvnw test`. Os 25 testes passaram.

> **Nota:** para o MVP, a role pode ser selecionada no cadastro. Em uma aplicação real, a concessão de `ROLE_ENTREGADOR` exigiria um processo de aprovação.

---

## Sprint 3 — Criação e consulta de pedidos

**Duração:** 3 dias  
**Objetivo:** permitir que clientes criem pedidos e entregadores vejam os pedidos disponíveis.

### Checklist

- [ ] Definir DTOs de criação e resposta de pedidos.
- [ ] Criar endpoint para cadastrar pedido (`ROLE_CLIENTE`).
- [ ] Associar automaticamente o pedido ao cliente autenticado.
- [ ] Definir status inicial `PENDENTE`.
- [ ] Criar endpoint para cliente consultar seus próprios pedidos.
- [ ] Criar endpoint de pedidos pendentes para entregadores.
- [ ] Validar dados obrigatórios do pedido.
- [ ] Criar testes unitários das regras de criação e consulta.
- [ ] Testar persistência e isolamento dos pedidos entre clientes.

**Resultado esperado:** clientes conseguem criar e consultar seus pedidos; entregadores conseguem visualizar pedidos pendentes.

**Critério de aceitação:** criar pedido como cliente, verificá-lo no PostgreSQL e consultá-lo como pedido disponível para entregadores, sem expor pedidos privados de outros clientes.

---

## Sprint 4 — Aceite e finalização de pedidos

**Duração:** 4 dias  
**Objetivo:** controlar a atribuição de pedidos e seu ciclo de vida.

### Checklist

- [ ] Criar endpoint para entregador aceitar pedido pendente.
- [ ] Vincular o entregador autenticado ao pedido.
- [ ] Implementar transição `PENDENTE` → `EM_ANDAMENTO`.
- [ ] Remover pedidos aceitos da consulta de disponíveis.
- [ ] Impedir aceite simultâneo por dois entregadores usando controle transacional/concorrência.
- [ ] Criar endpoint de finalização para o entregador responsável.
- [ ] Implementar transição `EM_ANDAMENTO` → `ENTREGUE`.
- [ ] Bloquear transições de status inválidas.
- [ ] Criar testes unitários de regras de negócio.
- [ ] Criar teste de integração para concorrência no aceite.

**Resultado esperado:** um entregador pode aceitar e finalizar um pedido, sem que outro entregador assuma o mesmo pedido.

**Critério de aceitação:** simular tentativas concorrentes de aceite, validar que somente uma é bem-sucedida e concluir a entrega com o responsável.

---

## Sprint 5 — Persistência da localização

**Duração:** 3 dias  
**Objetivo:** manter somente a última posição do entregador enquanto a entrega está ativa.

### Checklist

- [ ] Criar classe `Location` com `@Embeddable`.
- [ ] Adicionar `Location` na entidade `Order` com `@Embedded`.
- [ ] Mapear colunas `latitude` e `longitude` na tabela `orders`.
- [ ] Criar migration para os campos de localização.
- [ ] Criar endpoint para envio de coordenadas.
- [ ] Validar intervalos de latitude e longitude.
- [ ] Permitir atualização somente pelo entregador responsável.
- [ ] Permitir atualização somente em pedidos `EM_ANDAMENTO`.
- [ ] Criar endpoint para consultar a última localização (com autorização).
- [ ] Limpar a localização ao finalizar a entrega.
- [ ] Criar testes unitários e teste de persistência.

**Resultado esperado:** última localização persistida no próprio pedido, atualizada a cada envio e apagada ao concluir a entrega.

**Critério de aceitação:** enviar duas posições sucessivas, confirmar que a segunda substituiu a primeira e verificar coordenadas nulas após a conclusão.

---

## Sprint 6 — WebSocket em tempo real

**Duração:** 4 dias  
**Objetivo:** transmitir eventos a usuários autorizados sem recarregar as páginas.

### Checklist

- [ ] Adicionar/configurar Spring WebSocket com STOMP.
- [ ] Definir destinos de mensagens para novos pedidos e atualização das entregas.
- [ ] Notificar entregadores conectados após a criação de um pedido.
- [ ] Emitir evento após o aceite de um pedido.
- [ ] Publicar a nova localização somente após persistência bem-sucedida.
- [ ] Entregar atualizações de rastreamento somente ao cliente autorizado do pedido.
- [ ] Notificar cliente e entregador sobre a conclusão.
- [ ] Configurar autenticação e autorização de conexões/assinaturas WebSocket.
- [ ] Evitar exposição de localização a usuários não autorizados.
- [ ] Testar eventos e fluxo entre sessões conectadas.

**Resultado esperado:** entregadores recebem avisos de novos pedidos e clientes recebem atualizações da posição de suas entregas em tempo real.

**Critério de aceitação:** com sessões simultâneas, criar/aceitar pedido e enviar coordenadas, verificando que os eventos chegam somente aos destinatários autorizados.

---

## Sprint 7 — Frontend do cliente e entregador

**Duração:** 4 dias  
**Objetivo:** permitir que os usuários executem operações centrais pela interface web.

### Checklist

- [ ] Iniciar aplicação React + TypeScript.
- [ ] Criar tela de cadastro.
- [ ] Criar tela de login.
- [ ] Integrar autenticação JWT ao frontend.
- [ ] Criar proteção de páginas de acordo com a role.
- [ ] Criar tela do cliente para cadastrar pedidos.
- [ ] Criar tela para cliente consultar seus pedidos.
- [ ] Criar tela do entregador com pedidos disponíveis.
- [ ] Implementar botão para aceitar pedido.
- [ ] Implementar botão para finalizar entrega.
- [ ] Exibir erros e estados de carregamento.
- [ ] Validar o fluxo de pedidos pela interface.

**Resultado esperado:** clientes e entregadores conseguem se cadastrar, entrar e gerenciar pedidos pelo navegador.

**Critério de aceitação:** executar cadastro, login, criação, aceite e finalização sem precisar usar Postman ou outro cliente HTTP.

---

## Sprint 8 — Mapa e integração final

**Duração:** 4 dias  
**Objetivo:** entregar o rastreamento visual em tempo real com fluxo completo.

### Checklist

- [ ] Integrar Leaflet e OpenStreetMap.
- [ ] Criar mapa na tela de acompanhamento do cliente.
- [ ] Obter consentimento do entregador para captura do GPS.
- [ ] Implementar captura de posição com Geolocation API.
- [ ] Enviar atualizações de GPS ao endpoint do backend.
- [ ] Conectar o frontend ao WebSocket/STOMP.
- [ ] Atualizar a posição do marcador no mapa a cada evento.
- [ ] Consultar a última posição após abrir ou atualizar a página.
- [ ] Tratar desconexão e reconexão do WebSocket.
- [ ] Encerrar o compartilhamento de localização ao finalizar a entrega.
- [ ] Validar que a localização é apagada do banco após a conclusão.
- [ ] Testar fluxo completo em duas sessões/contas diferentes.
- [ ] Documentar instalação, execução, endpoints e demonstração no `README.md`.

**Resultado esperado:** cliente cria pedido, entregador aceita e compartilha o GPS, e o cliente acompanha o movimento no mapa até a conclusão da entrega.

**Critério de aceitação:** executar o fluxo ponta a ponta com duas contas; o cliente deve receber atualizações sem atualizar a página e deixar de receber posições após a finalização.

> **Nota técnica:** em celulares, a Geolocation API normalmente exige HTTPS. Navegadores também podem limitar a captura de localização em segundo plano.

---

## Definição de pronto (para todas as sprints)

- [ ] Funcionalidades previstas implementadas.
- [ ] Regras de negócio validadas.
- [ ] Testes relevantes executados e passando.
- [ ] Código organizado e versionado em Git.
- [ ] Resultado esperado demonstrável.
- [ ] Documentação atualizada quando necessário.

## Escopo fora do MVP

- Pagamentos e carrinho de compras.
- Cálculo de frete ou otimização de rotas.
- Histórico completo de posições GPS.
- Múltiplos entregadores no mesmo pedido.
- Rastreamento confiável em segundo plano com aplicativo nativo.
