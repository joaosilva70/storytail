# API Gateway - StoryTail AI

## 📋 Visão Geral

O API Gateway é o ponto de entrada único para todos os microserviços do StoryTail AI. Implementado com Spring Cloud Gateway, ele oferece roteamento inteligente, balanceamento de carga e descoberta dinâmica de serviços através do Eureka Server.

---

## 🎯 Funcionalidades

- ✅ **Roteamento Dinâmico**: Descoberta automática de serviços via Eureka
- ✅ **Balanceamento de Carga**: Distribuição automática entre instâncias
- ✅ **CORS Configurado**: Suporte para frontend web
- ✅ **Health Checks**: Liveness e Readiness probes para Kubernetes
- ✅ **Métricas Prometheus**: Observabilidade completa
- ✅ **Docker Ready**: Containerizado e orquestrado via Docker Compose
- ✅ **Kubernetes Ready**: Manifests prontos para deploy

---

## 🏗️ Arquitetura

```
┌─────────────┐
│   Client    │
│ (Frontend)  │
└──────┬──────┘
       │
       ▼
┌─────────────────────┐
│   API Gateway       │
│   (Port 8080)       │
│                     │
│  - Routing          │
│  - Load Balancing   │
│  - CORS             │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│   Eureka Server     │
│   (Port 8761)       │
│                     │
│  Service Discovery  │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────────────────────────┐
│          Microserviços                  │
├─────────────────────────────────────────┤
│ • UserService (8081)                    │
│ • StoryService (8082)                   │
│ • StoryGeneratorService (8083)          │
│ • IllustrationService (8084)            │
│ • ImageEditorService (8085)             │
│ • BookComposerService (8086)            │
└─────────────────────────────────────────┘
```

---

## 🚀 Quick Start

### Pré-requisitos

- Java 17+
- Maven 3.6+
- Docker & Docker Compose (opcional)
- Eureka Server rodando (porta 8761)

### Executar Localmente

```bash
# 1. Compilar o projeto
mvn clean install

# 2. Executar
mvn spring-boot:run

# 3. Verificar saúde
curl http://localhost:8080/actuator/health
```

O Gateway estará disponível em: **http://localhost:8080**

---

## 🐳 Docker

### Build da Imagem

```bash
# Linux/Mac
./build.sh

# Windows
build.bat
```

Ou manualmente:
```bash
mvn clean package -DskipTests
docker build -t storytail/api-gateway:latest .
```

### Executar via Docker Compose

```bash
# Na raiz do projeto StoryTail
docker-compose up -d

# Ver logs
docker-compose logs -f api-gateway

# Parar
docker-compose down
```

---

## 🔌 Rotas Configuradas

| Rota | Serviço Destino | Porta | Descrição |
|------|----------------|-------|-----------|
| `/api/users/**` | USER-SERVICE | 8081 | Gestão de utilizadores |
| `/api/stories/**` | STORY-SERVICE | 8082 | Criação de histórias |
| `/api/generator/**` | STORY-GENERATOR-SERVICE | 8083 | Geração de texto |
| `/api/illustrations/**` | ILLUSTRATION-SERVICE | 8084 | Geração de imagens |
| `/api/editor/**` | IMAGE-EDITOR-SERVICE | 8085 | Edição de imagens |
| `/api/composer/**` | BOOK-COMPOSER-SERVICE | 8086 | Composição de livros |

**Nota**: As rotas usam `lb://SERVICE-NAME` para balanceamento de carga automático via Eureka.

---

## 🩺 Endpoints de Monitoramento

| Endpoint | Descrição |
|----------|-----------|
| `GET /actuator/health` | Status geral do Gateway |
| `GET /actuator/health/liveness` | Liveness probe (Kubernetes) |
| `GET /actuator/health/readiness` | Readiness probe (Kubernetes) |
| `GET /actuator/prometheus` | Métricas formato Prometheus |

### Exemplo de Health Check

```bash
curl http://localhost:8080/actuator/health
```

Resposta:
```json
{
  "status": "UP",
  "components": {
    "discoveryComposite": {
      "status": "UP",
      "components": {
        "eureka": {
          "status": "UP",
          "details": {
            "applications": {
              "USER-SERVICE": 2,
              "STORY-SERVICE": 1
            }
          }
        }
      }
    }
  }
}
```

---

## ⚙️ Configuração

### Profiles

- **default**: Desenvolvimento local (Eureka em localhost:8761)
- **docker**: Execução em containers (Eureka em eureka-server:8761)

### Variáveis de Ambiente

| Variável | Descrição | Padrão |
|----------|-----------|--------|
| `SPRING_PROFILES_ACTIVE` | Profile ativo | `default` |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | URL do Eureka | `http://localhost:8761/eureka/` |
| `SERVER_PORT` | Porta do Gateway | `8080` |

---

## 🧪 Testes

### Testes Unitários

```bash
mvn test
```

### Testar Roteamento (com Postman)

1. Importar collection: `postman/api-gateway.postman_collection.json`
2. Selecionar environment: `local` ou `docker`
3. Executar requests de teste

### Teste Manual

```bash
# Health Check
curl http://localhost:8080/actuator/health

# Testar rota (quando UserService estiver rodando)
curl http://localhost:8080/api/users/health
```

---

## 🎛️ CORS

O Gateway está configurado para aceitar requisições de qualquer origem (`*`) em desenvolvimento.

**Para produção**, altere em `application.yaml`:

```yaml
spring:
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: "https://storytail.app"  # Seu domínio
            allow-credentials: true
```

---

## 📊 Métricas

O Gateway expõe métricas detalhadas via Prometheus:

```bash
curl http://localhost:8080/actuator/prometheus
```

Métricas incluem:
- `spring_cloud_gateway_routes_count`: Número de rotas ativas
- `http_server_requests_seconds`: Latência de requisições
- `jvm_memory_used_bytes`: Uso de memória
- `process_cpu_usage`: Uso de CPU

---

## ☸️ Kubernetes

### Deploy

```bash
kubectl apply -f k8s/gateway-deployment.yaml
```

### Verificar

```bash
kubectl get pods -n storytail
kubectl logs -f deployment/api-gateway -n storytail
kubectl port-forward svc/api-gateway 8080:8080 -n storytail
```

---

## 🔧 Troubleshooting

### Gateway não se regista no Eureka

**Problema**: `Connection refused` ao Eureka

**Solução**:
```bash
# Verificar se Eureka está rodando
curl http://localhost:8761/actuator/health

# Verificar network (Docker)
docker network inspect storytail-network
```

### Rotas retornam 503 Service Unavailable

**Problema**: Serviço destino não registado no Eureka

**Solução**:
1. Verificar se o microserviço está rodando
2. Confirmar registro no Eureka: http://localhost:8761
3. Ver logs: `docker-compose logs -f api-gateway`

### CORS Errors

**Problema**: `Access-Control-Allow-Origin` error

**Solução**: Verificar configuração CORS em `application.yaml`:
```yaml
allowed-origins: "*"  # Ou domínio específico
```

---

## 📚 Documentação Adicional

- [INTEGRATION-GUIDE.md](./INTEGRATION-GUIDE.md) - Como integrar novos microserviços
- [COMMANDS.md](./COMMANDS.md) - Comandos úteis de desenvolvimento
- [Postman Collection](./postman/) - Testes automatizados

---

## 🔐 Segurança

⚠️ **Desenvolvimento**: O Gateway não possui autenticação própria.  
✅ **Produção**: Implementar Spring Security com JWT validation.

### Roadmap de Segurança
- [ ] Validação de JWT no Gateway
- [ ] Rate limiting
- [ ] IP whitelisting
- [ ] HTTPS/TLS obrigatório

---

## 📈 Performance

### Tempos Médios
- **Startup**: ~4.8s (Docker)
- **Latência de roteamento**: <50ms
- **Memória**: ~512MB (recomendado)

### Otimizações
- Conexões keep-alive para Eureka
- Cache de rotas descobertas
- Thread pool otimizado (Netty)

---

## 👥 Equipa

**Responsáveis:**
- João Silva (8250050)
- Rodrigo Fernandes (8250112)

**Instituição:** ESTG - Instituto Politécnico do Porto  
**Curso:** Mestrado em Engenharia Informática - MTDS  
**Data:** Novembro 2025

---

## 📄 Licença

Este projeto faz parte do trabalho académico da disciplina MTDS.  
Todos os direitos reservados aos autores.

---

## 🆘 Suporte

Para questões ou problemas:
1. Verificar [Troubleshooting](#-troubleshooting)
2. Consultar logs: `docker-compose logs api-gateway`
3. Contactar a equipa

---

**Status**: ✅ Production-Ready  
**Versão**: 1.0.0  
**Última Atualização**: 22 de Novembro de 2025