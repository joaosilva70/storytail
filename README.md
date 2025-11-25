# 👤 User Service - StoryTail AI

Microserviço responsável pela gestão de usuários (pais/mães) e seus filhos na plataforma StoryTail.

## 📋 Índice

- [Visão Geral](#visão-geral)
- [Tecnologias](#tecnologias)
- [Funcionalidades](#funcionalidades)
- [Configuração](#configuração)
- [Execução](#execução)
- [Endpoints](#endpoints)
- [Testes](#testes)

---

## 🎯 Visão Geral

O User Service centraliza:
- ✅ Autenticação JWT (login, refresh token)
- ✅ Gestão de perfis de usuários
- ✅ Cadastro e gestão de filhos
- ✅ Upload de fotografias (MinIO)
- ✅ Validações condicionais para necessidades especiais

**Porta:** `8082`  
**Versão:** `0.1.0`

---

## 🛠️ Tecnologias

| Tecnologia | Versão | Uso |
|------------|--------|-----|
| Spring Boot | 3.5.7 | Framework principal |
| Spring Cloud | 2025.0.0 | Integração com Eureka |
| Java | 17 | Linguagem |
| PostgreSQL | 15+ | Banco de dados |
| Spring Security | 6.x | Autenticação e autorização |
| JWT | 0.12.3 | Tokens de acesso |
| MinIO | 8.5.7 | Armazenamento de fotos |
| Docker | - | Containerização |

---

## ⚡ Funcionalidades

### **Autenticação**
- 🔐 Registro de usuários com validação
- 🔑 Login com geração de JWT
- 🔄 Refresh token (renovação automática)
- 🔒 Proteção de endpoints sensíveis

### **Gestão de Usuários**
- 👤 Consultar perfil próprio
- ✏️ Atualizar dados (nome, telefone)
- 🗑️ Deletar conta (cascade para filhos)

### **Gestão de Filhos**
- 👶 Cadastrar filhos com validações completas
- 📸 Upload de fotos (5MB máx, PNG/JPG)
- 📋 Listar filhos do usuário
- 🔍 Consultar dados específicos de um filho
- ✏️ Atualizar informações
- 🗑️ Remover filho

### **Validações Especiais**
- **TDAH:** Requer tipo (Desatento, Hiperativo-Impulsivo, Combinado)
- **TEA:** Requer nível (1, 2 ou 3)
- **Dislexia:** Requer nível (Leve, Moderada, Intensa)

---

## ⚙️ Configuração

### **1. Variáveis de Ambiente**
```bash
# Banco de Dados
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=storytail_users
POSTGRES_USER=storytail
POSTGRES_PASSWORD=storytail123

# JWT
JWT_SECRET=storytail-super-secret-key-change-in-production-min-256-bits
JWT_EXPIRATION=3600000
JWT_REFRESH_EXPIRATION=86400000

# MinIO
MINIO_ENDPOINT=http://localhost:9000
MINIO_ACCESS_KEY=storytail
MINIO_SECRET_KEY=storytail123
MINIO_BUCKET=storytail-photos

# Eureka
EUREKA_URL=http://localhost:8761/eureka/
```

### **2. Profiles**

- **`default`** - Execução local
- **`docker`** - Execução em Docker/Docker Compose
- **`test`** - Testes com H2 in-memory

---

## 🚀 Execução

### **Local**
```bash
# Subir dependências (PostgreSQL + MinIO)
docker run -d -p 5432:5432 \
  -e POSTGRES_DB=storytail_users \
  -e POSTGRES_USER=storytail \
  -e POSTGRES_PASSWORD=storytail123 \
  postgres:15-alpine

docker run -d -p 9000:9000 -p 9001:9001 \
  -e MINIO_ROOT_USER=storytail \
  -e MINIO_ROOT_PASSWORD=storytail123 \
  minio/minio server /data --console-address ":9001"

# Executar o serviço
cd user-service
./mvnw spring-boot:run
```

Acesse: http://localhost:8082/actuator/health

---

### **Docker**
```bash
# Build da imagem
cd user-service
./build.sh  # ou build.bat no Windows

# Subir com docker-compose (na raiz do projeto)
cd ..
docker-compose up -d user-service
```

Verificar logs:
```bash
docker logs user-service -f
```

---

### **Kubernetes**
```bash
# Deploy
kubectl apply -f user-service/k8s/

# Verificar status
kubectl get pods -l app=user-service
kubectl logs -f deployment/user-service

# Port forward para testes
kubectl port-forward svc/user-service 8082:8082
```

---

## 📡 Endpoints

### **Públicos (sem autenticação)**

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/users/register` | Registrar novo usuário |
| POST | `/api/users/login` | Login e obtenção de tokens |
| POST | `/api/users/token/refresh` | Renovar token de acesso |

### **Protegidos (requerem JWT)**

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/users/{id}` | Consultar perfil próprio |
| PUT | `/api/users/{id}` | Atualizar dados do usuário |
| DELETE | `/api/users/{id}` | Deletar conta |
| POST | `/api/users/{userId}/children/upload-photo` | Upload de foto |
| POST | `/api/users/{userId}/children` | Cadastrar filho |
| GET | `/api/users/{userId}/children` | Listar filhos |
| GET | `/api/users/{userId}/children/{childId}` | Consultar filho |
| PUT | `/api/users/{userId}/children/{childId}` | Atualizar filho |
| DELETE | `/api/users/{userId}/children/{childId}` | Deletar filho |

### **Actuator**

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/actuator/health` | Health check |
| GET | `/actuator/health/liveness` | Liveness probe |
| GET | `/actuator/health/readiness` | Readiness probe |
| GET | `/actuator/metrics` | Métricas |
| GET | `/actuator/prometheus` | Métricas Prometheus |

---

## 🧪 Testes

### **Executar todos os testes**
```bash
./mvnw test
```

### **Executar testes de integração**
```bash
./mvnw test -Dtest=*IntegrationTest
```

### **Cobertura de código**
```bash
./mvnw clean verify
# Relatório em: target/site/jacoco/index.html
```

---

## 📮 Postman

Importe as collections localizadas em `postman/`:
- `user-service.postman_collection.json` - Todas as requisições
- `environments/local.postman_environment.json` - Ambiente local
- `environments/docker.postman_environment.json` - Ambiente Docker

---

## 🐛 Troubleshooting

### **Erro: "Failed to configure a DataSource"**
➡️ PostgreSQL não está rodando. Suba o container:
```bash
docker run -d -p 5432:5432 -e POSTGRES_DB=storytail_users -e POSTGRES_USER=storytail -e POSTGRES_PASSWORD=storytail123 postgres:15-alpine
```

### **Erro: "FATAL: password authentication failed"**
➡️ Credenciais incorretas no `application.yaml`. Verifique usuário e senha.

### **Erro: MinIO connection refused**
➡️ MinIO não está rodando. Suba o container:
```bash
docker run -d -p 9000:9000 -p 9001:9001 -e MINIO_ROOT_USER=storytail -e MINIO_ROOT_PASSWORD=storytail123 minio/minio server /data --console-address ":9001"
```

### **Erro: 401 Unauthorized em endpoint protegido**
➡️ Token JWT ausente ou inválido. Faça login novamente e use o token no header:
```
Authorization: Bearer {seu-token-aqui}
```

---

## 📝 Estrutura do Projeto
```
user-service/
├── src/
│   ├── main/
│   │   ├── java/.../user/
│   │   │   ├── config/          # Configurações (Security, MinIO)
│   │   │   ├── controller/      # REST Controllers
│   │   │   ├── service/         # Lógica de negócio
│   │   │   ├── repository/      # Acesso a dados
│   │   │   ├── model/           # Entidades, DTOs, Enums
│   │   │   ├── security/        # JWT Provider e Filter
│   │   │   └── exception/       # Tratamento de erros
│   │   └── resources/
│   │       ├── application.yaml
│   │       └── application-docker.yaml
│   └── test/                    # Testes unitários e integração
├── postman/                     # Collections Postman
├── k8s/                         # Manifests Kubernetes
├── Dockerfile
├── build.sh
└── pom.xml
```

---

## 🤝 Integração com Outros Serviços

- **Eureka Service:** Registro e descoberta de serviços
- **API Gateway:** Roteamento de requisições (porta 8080)
- **Story Service:** Consome dados de usuários/filhos (futuro)

---

## 📄 Licença

Este projeto é parte do StoryTail AI - Todos os direitos reservados.

---

## 👨‍💻 Contato

Para dúvidas ou suporte, entre em contato com a equipe de desenvolvimento.