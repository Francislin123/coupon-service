# Coupon Service

API REST para gestão de cupons de desconto, desenvolvida como entrega de desafio técnico com foco em **DDD**, testes, containerização e documentação OpenAPI.

## Stack

- Java 17
- Spring Boot 3.4
- Spring Data JPA + H2 (memória)
- Springdoc OpenAPI (Swagger UI)
- JUnit 5 + Mockito
- Docker

## Estrutura do projeto

```
src/main/java/com/coupon/
├── config/          # OpenAPI e demais configurações
├── controller/      # Endpoints REST (sem regra de negócio)
├── domain/          # Entidade Coupon + regras (create, delete, validações)
├── dto/             # Request/Response separados da entidade
├── exception/       # BusinessException + GlobalExceptionHandler
├── repository/      # Persistência JPA
└── service/         # Orquestração de casos de uso
```

## Decisões técnicas

| Tópico | Decisão |
|--------|---------|
| Regras de negócio | Concentradas em `Coupon.create()`, validações estáticas e `delete()` |
| Sanitização do código | Remove caracteres especiais, normaliza para 6 caracteres alfanuméricos (padding com `0` ou truncamento) |
| Soft delete | Campo `deleted`; filtro automático via `@SQLRestriction("deleted = false")` (Hibernate 6) |
| Desconto | Percentual entre 0,01% e 100% |
| Respostas | Envelope `ApiResponse<T>` com `success`, `data` e `message` |
| Validação de entrada | Bean Validation no DTO + regras de domínio na entidade |

## Executar localmente

```bash
cd coupon-service
mvn spring-boot:run
```

- API: http://localhost:8080/api/v1/coupons
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console (JDBC: `jdbc:h2:mem:coupons`)

## Testes e cobertura

```bash
mvn clean test
mvn jacoco:report
```

Relatório JaCoCo: `target/site/jacoco/index.html`

Inclui testes de domínio (sanitização, desconto, expiração, soft delete), testes de serviço com Mockito e teste de integração com `@SpringBootTest`.

## Docker

```bash
mvn clean package -DskipTests
docker compose up --build
```

## Endpoints

| Método | Path | Descrição |
|--------|------|-----------|
| `POST` | `/api/v1/coupons` | Criar cupom |
| `GET` | `/api/v1/coupons` | Listar cupons ativos |
| `GET` | `/api/v1/coupons/{id}` | Buscar por ID |
| `GET` | `/api/v1/coupons/code/{code}` | Buscar por código |
| `DELETE` | `/api/v1/coupons/{id}` | Soft delete |

### Exemplo — criar cupom

```bash
curl -X POST http://localhost:8080/api/v1/coupons \
  -H "Content-Type: application/json" \
  -d '{
    "code": "PROMO@1",
    "discountPercent": 15.5,
    "expirationDate": "2026-12-31"
  }'
```

Resposta:

```json
{
  "success": true,
  "data": {
    "id": 1,
    "code": "PROMO1",
    "discountPercent": 15.5,
    "expirationDate": "2026-12-31",
    "expired": false
  },
  "message": null
}
```
