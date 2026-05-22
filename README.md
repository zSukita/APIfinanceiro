# API Financeiro - Controle Financeiro Pessoal

API RESTful para controle financeiro pessoal, desenvolvida com Java 21 e Spring Boot 3.x.

## 🚀 Tecnologias

- **Java 21** com Records e Virtual Threads
- **Spring Boot 3.4.5**
- **Spring Security** com JWT (Bearer Token)
- **Spring Data JPA** + Hibernate
- **PostgreSQL 16**
- **Flyway** para migrações de banco
- **Maven** como gerenciador de dependências
- **Lombok** para redução de boilerplate
- **MapStruct** para mapeamento de DTOs
- **Springdoc OpenAPI 3** (Swagger UI)
- **Testcontainers** para testes de integração
- **Docker** e **docker-compose**

## 📋 Pré-requisitos

- Java 21 ou superior
- Maven 3.9+
- Docker 24+
- PostgreSQL 16+ (ou usar docker-compose)

## 🛠️ Setup Local

### 1. Clonar o repositório

```bash
git clone https://github.com/seu-usuario/api-financeiro.git
cd api-financeiro
```

### 2. Configurar variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto:

```env
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
POSTGRES_DB=finance_db
JWT_SECRET_KEY=YourSecureSecretKeyHereChangeInProduction12345678901234567890
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

### 3. Rodar com Docker Compose

```bash
docker-compose up -d
```

A aplicação estará disponível em:
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- pgAdmin: http://localhost:5050 (email: admin@admin.com, senha: admin)

### 4. Rodar localmente (sem Docker)

```bash
# Iniciar PostgreSQL
docker-compose up -d db

# Executar a aplicação
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## 📚 Endpoints da API

### Autenticação

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/auth/register` | Cadastro de usuário |
| POST | `/api/v1/auth/login` | Login (retorna access + refresh token) |
| POST | `/api/v1/auth/refresh` | Renova access token |
| POST | `/api/v1/auth/logout` | Logout (invalida refresh token) |
| POST | `/api/v1/auth/logout-all` | Logout de todos os dispositivos |

### Usuários

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/users/profile` | Obter perfil do usuário autenticado |

### Categorias

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/categories` | Listar categorias do usuário |
| POST | `/api/v1/categories` | Criar categoria |
| PUT | `/api/v1/categories/{id}` | Editar categoria |
| DELETE | `/api/v1/categories/{id}` | Excluir categoria |

### Transações

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/transactions` | Listar transações com filtros |
| GET | `/api/v1/transactions/{id}` | Obter transação por ID |
| POST | `/api/v1/transactions` | Criar transação |
| PUT | `/api/v1/transactions/{id}` | Editar transação |
| DELETE | `/api/v1/transactions/{id}` | Excluir transação |

### Dashboard

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/v1/dashboard/summary` | Saldo atual, receitas e despesas do mês |
| GET | `/api/v1/dashboard/monthly` | Receitas e despesas por mês (últimos 12) |
| GET | `/api/v1/dashboard/by-category` | Total por categoria |

## 📝 Exemplos de Uso

### 1. Registrar um novo usuário

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "email": "joao@example.com",
    "password": "password123"
  }'
```

### 2. Fazer login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "joao@example.com",
    "password": "password123"
  }'
```

### 3. Criar uma transação

```bash
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -d '{
    "description": "Salário",
    "amount": 5000.00,
    "type": "INCOME",
    "date": "2026-05-22",
    "categoryId": "<CATEGORY_ID>",
    "notes": "Salário mensal"
  }'
```

### 4. Listar transações com filtros

```bash
curl -X GET "http://localhost:8080/api/v1/transactions?type=INCOME&startDate=2026-05-01&endDate=2026-05-31&page=0&size=20" \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

### 5. Obter dashboard

```bash
curl -X GET http://localhost:8080/api/v1/dashboard/summary \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

## 🔐 Segurança

- JWT com expiração de 15 minutos (access token) e 7 dias (refresh token)
- Refresh tokens armazenados no banco e invalidados no logout
- Rate limiting por IP (100 requisições por minuto)
- CORS configurável por variável de ambiente
- Hash BCrypt para senhas

## 🧪 Testes

### Rodar testes unitários

```bash
mvn test
```

### Rodar testes de integração (com Testcontainers)

```bash
mvn verify
```

### Gerar relatório de cobertura

```bash
mvn clean test jacoco:report
```

## 📊 Estrutura do Projeto

```
api-financeiro/
├── src/main/java/com/finance/api/
│   ├── controller/         # Controladores REST
│   ├── service/            # Lógica de negócio
│   ├── repository/         # Repositórios JPA
│   ├── entity/             # Entidades JPA
│   ├── dto/
│   │   ├── request/        # DTOs de entrada
│   │   └── response/       # DTOs de saída
│   ├── exception/          # Tratamento de exceções
│   ├── security/           # Configuração de segurança JWT
│   └── ApiFinanceiroApplication.java
├── src/main/resources/
│   ├── application.yml     # Configurações principais
│   ├── application-dev.yml # Configurações de desenvolvimento
│   ├── application-prod.yml # Configurações de produção
│   └── db/migration/       # Scripts Flyway
├── src/test/java/          # Testes unitários e integração
├── docker-compose.yml
├── Dockerfile
└── pom.xml
```

## 🔧 Configuração

### Variáveis de Ambiente

| Variável | Descrição | Padrão |
|----------|-----------|--------|
| `SPRING_PROFILES_ACTIVE` | Perfil ativo | `dev` |
| `POSTGRES_HOST` | Host do PostgreSQL | `localhost` |
| `POSTGRES_PORT` | Porta do PostgreSQL | `5432` |
| `POSTGRES_DB` | Nome do banco | `finance_db` |
| `POSTGRES_USER` | Usuário do banco | `postgres` |
| `POSTGRES_PASSWORD` | Senha do banco | `postgres` |
| `JWT_SECRET_KEY` | Chave secreta do JWT | (requerida em produção) |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas | `http://localhost:3000,http://localhost:5173` |

## 🚢 Deploy

### Build da imagem Docker

```bash
docker build -t api-financeiro:latest .
```

### Rodar com Docker

```bash
docker run -d \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e POSTGRES_HOST=your-db-host \
  -e JWT_SECRET_KEY=your-secret-key \
  api-financeiro:latest
```

## 📈 Melhorias Futuras

- [ ] Implementar refresh token rotation
- [ ] Adicionar Redis para cache e rate limiting distribuído
- [ ] Implementar exportação de relatórios (PDF, CSV, Excel)
- [ ] Adicionar notificações por email
- [ ] Implementar websockets para atualizações em tempo real
- [ ] Adicionar testes E2E com Cypress/Playwright
- [ ] Implementar feature flags
- [ ] Adicionar OpenTelemetry para tracing distribuído

## 📄 Licença

MIT License - veja o arquivo LICENSE para detalhes.

## 👥 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📞 Suporte

Para suporte, abra uma issue no GitHub ou entre em contato com o time de desenvolvimento.