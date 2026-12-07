# BaiTap 8 - Spring Boot 3 RESTful API, Swagger 3 & AJAX CRUD

Spring Boot 3 (Java 21) project covering:
- Part 2 & 3: Category CRUD RESTful API with file upload (`MultipartFile`) and Swagger 3 (`springdoc-openapi-starter-webmvc-ui`).
- Part 4: Product & Category CRUD RESTful API rendered via Bootstrap 5 + jQuery AJAX on Thymeleaf.

## Quick start

```bash
mvn spring-boot:run
```

Default database is in-memory H2 (no external setup required). Templates for SQL Server and MySQL are commented in `src/main/resources/application.properties`.

## URLs

- Category AJAX CRUD UI: `http://localhost:8082/admin/categories`
- Product AJAX CRUD UI: `http://localhost:8082/admin/products`
- Swagger 3 UI: `http://localhost:8082/swagger-ui/index.html`
- OpenAPI 3 JSON: `http://localhost:8082/v3/api-docs`
- Category REST API: `http://localhost:8082/api/category`
- Product REST API: `http://localhost:8082/api/product`
- H2 Console: `http://localhost:8082/h2-console` (JDBC URL: `jdbc:h2:mem:baitap8_rest`, user `sa`, empty password)
