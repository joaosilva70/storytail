# API Gateway - Guia de Integração

## 📋 Objetivo

Este guia explica como **integrar novos microserviços** ao API Gateway do StoryTail AI, garantindo descoberta automática, roteamento e balanceamento de carga.

---

## 🎯 Pré-requisitos

Antes de integrar um microserviço ao Gateway, certifica-te que:

1. ✅ O microserviço está registado no **Eureka Server** (8761)
2. ✅ O microserviço tem **Spring Boot Actuator** configurado
3. ✅ O microserviço expõe endpoints REST válidos
4. ✅ O **application.name** está configurado corretamente

---

## 🚀 Passo a Passo: Integrar Novo Microserviço

### 1️⃣ Configurar o Microserviço

No teu microserviço (ex: `user-service`), adiciona as dependências necessárias:

#### `pom.xml`
```xml
<dependencies>
    <!-- Eureka Client -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>
    
    <!-- Spring Boot Actuator -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
</dependencies>
```

#### Classe Principal
```java
@SpringBootApplication
@EnableDiscoveryClient  // ← IMPORTANTE!
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
```

#### `application.yaml`
```yaml
spring:
  application:
    name: user-service  # ← Nome usado no Gateway

server:
  port: 8081  # ← Porta do serviço

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    fetch-registry: true
    register-with-eureka: true
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10

management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-details: always
```

---

### 2️⃣ Adicionar Rota no API Gateway

Edita `api-gateway/src/main/resources/application.yaml`:

```yaml
spring:
  cloud:
    gateway:
      routes:
        # ... rotas existentes ...
        
        # Nova rota para o User Service
        - id: user-service
          uri: lb://USER-SERVICE  # ← lb:// = load balanced
          predicates:
            - Path=/api/users/**  # ← Padrão de URL
          filters:
            - StripPrefix=0  # ← Mantém o prefixo /api/users
```

**Explicação:**
- `id`: Identificador único da rota
- `uri: lb://USER-SERVICE`: Load balancer com o nome do serviço no Eureka (maiúsculas)
- `Path=/api/users/**`: Todas as URLs que começam com `/api/users/`
- `StripPrefix=0`: Não remove nenhum segmento do path

---

### 3️⃣ Testar a Integração

#### 1. Iniciar o Eureka Server
```bash
cd eureka-service
mvn spring-boot:run
```

#### 2. Iniciar o Microserviço
```bash
cd user-service
mvn spring-boot:run
```

#### 3. Iniciar o API Gateway
```bash
cd api-gateway
mvn spring-boot:run
```

#### 4. Verificar Registo no Eureka
Acede a: http://localhost:8761

Deves ver:
- `EUREKA-SERVER`
- `API-GATEWAY`
- `USER-SERVICE` ← Novo!

#### 5. Testar Roteamento
```bash
# Direto no serviço
curl http://localhost:8081/api/users/health

# Via Gateway (roteado)
curl http://localhost:8080/api/users/health
```

Ambos devem retornar a mesma resposta! ✅

---

## 🔄 Múltiplas Instâncias (Load Balancing)

O Gateway distribui automaticamente o tráfego entre instâncias do mesmo serviço.

### Exemplo: Executar 2 instâncias do User Service

**Instância 1:**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

**Instância 2:**
```bash
mvn spring-boot.run -Dspring-boot.run.arguments=--server.port=8082
```

O Gateway balanceia automaticamente entre `8081` e `8082`! 🎯

---

## 🎨 Padrões de Rota

### 1. Rota Simples
```yaml
- id: user-service
  uri: lb://USER-SERVICE
  predicates:
    - Path=/api/users/**
```

### 2. Rota com Múltiplos Paths
```yaml
- id: story-service
  uri: lb://STORY-SERVICE
  predicates:
    - Path=/api/stories/**, /api/chapters/**
```

### 3. Rota com Header Específico
```yaml
- id: admin-service
  uri: lb://ADMIN-SERVICE
  predicates:
    - Path=/api/admin/**
    - Header=X-Admin-Token, .+
```

### 4. Rota com StripPrefix
```yaml
- id: legacy-service
  uri: lb://LEGACY-SERVICE
  predicates:
    - Path=/v1/legacy/**
  filters:
    - StripPrefix=1  # Remove "/v1"
```

---

## 🐳 Integração Docker

### 1. Dockerfile do Microserviço

Segue o padrão do `api-gateway/Dockerfile`:

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--spring.profiles.active=docker"]
```

### 2. application-docker.yaml

```yaml
eureka:
  client:
    service-url:
      defaultZone: http://eureka-server:8761/eureka/  # ← hostname Docker
  instance:
    hostname: user-service
    prefer-ip-address: false
```

### 3. docker-compose.yml

Adiciona o serviço:

```yaml
services:
  # ... Eureka e Gateway ...
  
  user-service:
    image: storytail/user-service:latest
    container_name: user-service
    ports:
      - "8081:8081"
    networks:
      - storytail-network
    environment:
      - SPRING_PROFILES_ACTIVE=docker
    depends_on:
      eureka-server:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "wget", "--no-verbose", "--tries=1", "--spider", "http://localhost:8081/actuator/health/liveness"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s
    restart: unless-stopped
```

---

## ☸️ Integração Kubernetes

### 1. Deployment do Microserviço

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
  namespace: storytail
spec:
  replicas: 2  # ← Load balancing automático
  selector:
    matchLabels:
      app: user-service
  template:
    metadata:
      labels:
        app: user-service
    spec:
      containers:
      - name: user-service
        image: storytail/user-service:latest
        ports:
        - containerPort: 8081
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "k8s"
        - name: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
          value: "http://eureka-server:8761/eureka/"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8081
          initialDelaySeconds: 60
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8081
          initialDelaySeconds: 30
          periodSeconds: 5
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
---
apiVersion: v1
kind: Service
metadata:
  name: user-service
  namespace: storytail
spec:
  selector:
    app: user-service
  ports:
  - port: 8081
    targetPort: 8081
  type: ClusterIP
```

---

## 📝 Checklist de Integração

Antes de considerar o microserviço integrado, verifica:

- [ ] Microserviço compila sem erros (`mvn clean install`)
- [ ] Microserviço inicia sem erros (`mvn spring-boot:run`)
- [ ] Microserviço aparece no Eureka (http://localhost:8761)
- [ ] Health check funciona (`/actuator/health`)
- [ ] Rota adicionada no `api-gateway/application.yaml`
- [ ] Gateway reiniciado após adicionar rota
- [ ] Requisição via Gateway retorna resposta esperada
- [ ] Docker build funciona (`docker build -t ...`)
- [ ] Docker Compose orquestra corretamente
- [ ] Load balancing funciona com múltiplas instâncias

---

## 🐛 Troubleshooting Comum

### Problema: Serviço não aparece no Eureka

**Causas possíveis:**
1. `@EnableDiscoveryClient` não está na classe principal
2. Eureka URL incorreto em `application.yaml`
3. Porta do Eureka está bloqueada

**Solução:**
```bash
# Verificar logs
docker-compose logs user-service

# Testar conectividade com Eureka
curl http://localhost:8761/actuator/health
```

### Problema: Gateway retorna 503 Service Unavailable

**Causas possíveis:**
1. Serviço não registado no Eureka
2. Nome do serviço incorreto no `uri: lb://...`
3. Health check do serviço falhando

**Solução:**
```bash
# Verificar registro
curl http://localhost:8761/eureka/apps

# Ver logs do Gateway
docker-compose logs api-gateway
```

### Problema: CORS error no frontend

**Causa:** CORS não configurado corretamente

**Solução:** Verificar `application.yaml` do Gateway:
```yaml
spring:
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: "*"
            allowed-methods: [GET, POST, PUT, DELETE, PATCH, OPTIONS]
```

---

## 🎓 Boas Práticas

1. **Nomenclatura Consistente**
   - `spring.application.name` em lowercase-with-dashes: `user-service`
   - URI no Gateway em UPPERCASE: `lb://USER-SERVICE`

2. **Health Checks**
   - Sempre expor `/actuator/health/liveness` e `/readiness`
   - Testar antes de integrar ao Gateway

3. **Profiles**
   - `default`: Desenvolvimento local
   - `docker`: Containers
   - `k8s`: Kubernetes

4. **Versionamento de APIs**
   - Usar prefixo de versão: `/api/v1/users`
   - Facilita migração futura

5. **Documentação**
   - Manter README atualizado
   - Documentar endpoints com Swagger/OpenAPI

---

## 📚 Referências

- [Spring Cloud Gateway Docs](https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/)
- [Netflix Eureka Guide](https://spring.io/guides/gs/service-registration-and-discovery/)
- [StoryTail Architecture Docs](../../docs/architecture.md)

---

**Próximos Microserviços a Integrar:**
1. ✅ API Gateway (concluído)
2. ⏳ User Service (8081)
3. ⏳ Story Service (8082)
4. ⏳ Story Generator Service (8083)
5. ⏳ Illustration Service (8084)
6. ⏳ Image Editor Service (8085)
7. ⏳ Book Composer Service (8086)

---

**Última Atualização:** 22 de Novembro de 2025  
**Versão:** 1.0.0