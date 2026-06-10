# 🛒 E-Commerce API

Plataforma de e-commerce full-stack desenvolvida com Java Spring Boot no backend e React no frontend. O projeto cobre desde a modelagem relacional do banco de dados até uma API REST completa, segura e pronta para produção — com dois perfis de acesso distintos: cliente (B2C) e administrador (Backoffice).

---

## Proposta

O objetivo do projeto é construir uma base sólida e escalável para uma operação de e-commerce real, cobrindo os principais desafios do domínio:

- Controle de estoque com **reserva temporal** durante a jornada de compra
- Fluxo de checkout **transacional e atômico** — nenhuma venda acontece com estoque inconsistente
- Sistema de **cupons de desconto** com regras flexíveis por tipo, validade e limite de uso
- **Cálculo de frete** dinâmico por CEP integrado à ViaCEP
- Segurança robusta com **JWT stateless** e controle de acesso por perfil (RBAC)
- Backoffice completo para gestão de produtos, pedidos, clientes, categorias e cupons

---

## Stack Tecnológica

### Backend
| Tecnologia | Versão | Papel |
|---|---|---|
| Java | 21 | Linguagem principal |
| Spring Boot | 4.x | Framework base |
| Spring Web | — | Camada REST |
| Spring Security | 6.3+ | Autenticação e autorização |
| Spring Data JPA | — | Persistência e ORM |
| Hibernate | 7.x | Implementação JPA |
| MySQL | 8.0 | Banco de dados relacional |
| JJWT | 0.12.6 | Geração e validação de JWT |
| BCrypt | — | Hash de senhas |
| Lombok | — | Redução de boilerplate |
| Bean Validation | — | Validação de entrada |
| Docker | — | Containerização do MySQL |

### Frontend *(em desenvolvimento)*
| Tecnologia | Papel |
|---|---|
| React 18 + Vite | Framework e build |
| Tailwind CSS | Estilização |
| shadcn/ui | Componentes de UI |
| Axios | HTTP Client com interceptors JWT |
| React Router DOM v6 | Roteamento |
| React Hook Form + Zod | Formulários e validação |
| Zustand | Estado global |

---

## Arquitetura do Backend

```
ecommerce-api/
├── config/          # SecurityConfig, AppConfig, CORS
├── config/security/ # JwtAuthenticationFilter, AuthUtils, SecurityExceptionHandler
├── controller/      # REST Controllers (Customer)
├── controller/admin/# REST Controllers (Admin — RBAC protegido)
├── domain/
│   ├── entity/      # Entidades JPA
│   └── enums/       # Enums do domínio
├── dto/
│   ├── request/     # Payloads de entrada com Bean Validation
│   └── response/    # Payloads de saída
├── exception/       # Exceções customizadas + GlobalExceptionHandler
├── repository/      # Interfaces JPA com queries JPQL customizadas
├── scheduled/       # CartExpirationJob — liberação de reservas
├── service/         # Regras de negócio
└── util/            # SlugUtils e utilitários
```

A arquitetura segue rigorosamente o padrão em camadas com separação clara de responsabilidades: os **Controllers** apenas delegam, os **Services** concentram as regras de negócio e os **Repositories** isolam o acesso a dados.

---

## Modelagem do Banco de Dados

O banco conta com **11 tabelas** projetadas para suportar todos os cenários do e-commerce:

```
users               → clientes e administradores
addresses           → endereços de entrega por usuário
categories          → árvore de categorias (auto-referenciada)
products            → catálogo com estoque físico e reservado
product_images      → imagens por produto com ordenação
cart_items          → carrinho com expiração temporal de reserva
orders              → pedidos com status e rastreio
order_items         → snapshot imutável de cada item comprado
payments            → pagamento agnóstico ao método (Pix/Boleto/Cartão)
coupons             → cupons com regras de tipo, validade e limite
order_coupons       → relação N:N entre pedidos e cupons aplicados
saved_payment_methods → tokens de cartão salvos por usuário
```

### Decisões de modelagem notáveis

**Reserva de estoque dupla:** `products` mantém dois campos separados — `stock_quantity` (estoque físico real) e `reserved_quantity` (bloqueado por carrinhos ativos). O estoque disponível é sempre `stock_quantity - reserved_quantity`, evitando overselling sem locks pessimistas.

**Snapshot de preço no pedido:** `order_items` armazena `product_name` e `unit_price` desnormalizados intencionalmente. Se o produto mudar de preço ou nome no futuro, o histórico do pedido permanece íntegro e auditável.

**Categorias auto-referenciadas:** A tabela `categories` usa `parent_id` apontando para si mesma, permitindo hierarquias de subcategorias sem complexidade adicional.

---

## Funcionalidades Implementadas

### Autenticação e Segurança
- Registro e login com geração de **Access Token** (24h) e **Refresh Token** (7 dias)
- Renovação automática de token via endpoint `/api/auth/refresh`
- **RBAC** completo — rotas `/api/admin/**` exclusivas para o perfil `ADMIN`
- Senhas armazenadas com **BCrypt** — nunca em texto puro
- **CSRF desabilitado** corretamente para APIs REST stateless
- CORS configurado por variável de ambiente
- Respostas de erro 401 e 403 em JSON (não HTML)
- Lock otimista com `@Version` nos cupons para evitar race conditions

### Catálogo e Produtos
- Listagem paginada com filtros dinâmicos: busca textual, categoria, faixa de preço, promoções e ordenação
- Busca de produto por **slug** com `JOIN FETCH` nas imagens (prevenção de N+1)
- Listagem dedicada de produtos em promoção
- CRUD completo via painel admin com geração automática de slug

### Carrinho e Reserva de Estoque
- Adição, atualização e remoção de itens com **reserva temporal de estoque**
- Expiração configurável via `app.cart.reservation-minutes` no `application.yml`
- **Job agendado** (`@Scheduled`) que roda a cada 5 minutos liberando reservas expiradas
- Proteção contra `reservedQuantity` negativo em atualizações de quantidade

### Checkout e Pedidos
- Conversão **atômica** do carrinho em pedido — tudo em uma única transação
- Confirmação e débito de estoque físico no momento do checkout
- Aplicação de cupom com cálculo de desconto e frete grátis
- Cálculo de frete por CEP integrado à **ViaCEP** com tabela de tarifas por estado
- Frete grátis automático acima de R$ 299,00
- Suporte a Pix, Boleto e Cartão de Crédito via **Strategy Pattern**
- Histórico de pedidos do cliente com paginação

### Painel do Usuário
- Gerenciamento de perfil (nome, telefone, troca de senha)
- CRUD completo de endereços com suporte a endereço padrão
- Aceite e registro de Política de Privacidade (LGPD)
- Listagem e gerenciamento de métodos de pagamento salvos

### Backoffice Admin
- **Dashboard** com métricas: receita, pedidos, carrinhos ativos, abandonados e clientes
- Gestão de clientes com busca por ID, nome ou e-mail
- Gestão de pedidos com filtros e **validação de transição de status** (impede retrocessos inválidos)
- Código de rastreio obrigatório ao marcar pedido como `SHIPPED`
- CRUD de produtos com toggle ativo/inativo (sem deleção física)
- CRUD de categorias com proteção contra deleção de categorias com produtos ou subcategorias
- CRUD de cupons com validações de percentual máximo, intervalo de datas e unicidade de código

---

## Endpoints da API

A API expõe **37 endpoints** organizados em três grupos de acesso:

| Grupo | Prefixo | Autenticação |
|---|---|---|
| Público | `/api/auth/**`, `/api/products/**`, `/api/categories/**`, `/api/shipping/**` | Nenhuma |
| Cliente | `/api/cart/**`, `/api/orders/**`, `/api/user/**`, `/api/coupons/**` | JWT (qualquer role) |
| Admin | `/api/admin/**` | JWT com role `ADMIN` |

---

## Como Rodar

### Pré-requisitos
- Java 21+
- Maven
- Docker

### 1. Suba o banco de dados
```bash
docker compose up -d
```

Isso inicia:
- **MySQL 8.0** na porta `3306`
- **phpMyAdmin** na porta `8081` (acesso via `http://localhost:8081`)

### 2. Configure as variáveis de ambiente

As seguintes variáveis são lidas pelo `application.yml`:

```bash
JWT_SECRET=sua-chave-secreta-minimo-256-bits
MAIL_USERNAME=seu-email@gmail.com
MAIL_PASSWORD=sua-senha-de-app
```

Para desenvolvimento local, os valores padrão do `application.yml` já funcionam sem configuração adicional.

### 3. Inicie a aplicação
```bash
mvn spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

O banco de dados e todas as tabelas são criados automaticamente pelo Hibernate (`ddl-auto: update`) na primeira execução.

### 4. Crie o usuário Admin
```sql
INSERT INTO users (name, email, password_hash, role, mfa_enabled, created_at, updated_at)
VALUES ('Admin', 'admin@ecommerce.com', '$2a$10$SEU_HASH_BCRYPT', 'ADMIN', false, NOW(), NOW());
```

> Gere o hash com `BCryptPasswordEncoder` do próprio projeto para garantir compatibilidade.

---

## Pontos de Destaque

**Segurança em camadas** — a segurança não depende de um único ponto. Além do filtro JWT, há validação de ownership nos endpoints do cliente (um usuário não acessa dados de outro), validação de Bean Validation na entrada e tratamento global de exceções com respostas JSON padronizadas.

**Transações atômicas no checkout** — o fluxo de finalização de compra executa em uma única transação JPA. Qualquer falha — seja de estoque, endereço ou pagamento — reverte todo o estado, garantindo consistência total do banco.

**Escalabilidade do motor de cupons** — o `CouponService` suporta três tipos de desconto (percentual, valor fixo e frete grátis) com validações de limite global, limite por usuário e intervalo de validade. O lock otimista via `@Version` previne condições de corrida em alta concorrência.

**Sem deleção física** — produtos e cupons usam toggle ativo/inativo em vez de `DELETE`. Isso preserva o histórico de pedidos e evita inconsistências em relatórios.

**Prevenção de N+1** — as queries críticas de listagem usam `JOIN FETCH` explícito para carregar relacionamentos em uma única query, evitando o problema clássico de N+1 do JPA.

**Job de limpeza desacoplado** — a liberação de reservas expiradas no carrinho é responsabilidade exclusiva do `CartExpirationJob`, rodando de forma assíncrona a cada 5 minutos sem impactar o fluxo principal da aplicação.

---

## Status do Projeto

| Módulo | Status |
|---|---|
| Modelagem do banco de dados | ✅ Concluído |
| Entidades JPA e Repositories | ✅ Concluído |
| Autenticação JWT + Spring Security | ✅ Concluído |
| Catálogo de produtos e categorias | ✅ Concluído |
| Carrinho com reserva de estoque | ✅ Concluído |
| Cálculo de frete (ViaCEP) | ✅ Concluído |
| Motor de cupons | ✅ Concluído |
| Checkout e pedidos | ✅ Concluído |
| Painel do usuário | ✅ Concluído |
| Backoffice admin completo | ✅ Concluído |
| Frontend React | 🚧 Em desenvolvimento |
| Testes automatizados (JUnit/Testcontainers) | 🔜 Planejado |
| Integração real com gateway de pagamento | 🔜 Planejado |

---

## Próximos Passos

- Integração com gateway de pagamento real (MercadoPago ou PagSeguro)
- Implementação de MFA via e-mail
- Testes de integração com Testcontainers
- Deploy com Docker Compose completo (API + MySQL + Frontend)
- Documentação automática da API com SpringDoc/OpenAPI