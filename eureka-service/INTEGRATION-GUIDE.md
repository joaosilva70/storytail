# Guia de Integração - Eureka Server

## 📌 O que é o Eureka Server?

O Eureka Server é o **registro central** onde todos os microserviços do StoryTail AI se registram automaticamente. Funciona como uma "lista telefônica" de serviços.

**Vantagens:**
- Não precisa configurar IPs fixos dos serviços
- Os serviços se descobrem automaticamente
- Se um serviço cair, o Eureka detecta e remove do registro
- Permite balanceamento de carga automático

---

## 🔌 Como Plugar Seu Microserviço no Eureka

### 1️⃣ Adicionar Dependências no pom.xml
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

No `<properties>`:
```xml
<spring-cloud.version>2025.0.0</spring-cloud.version>
```

No `<dependencyManagement>`:
```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

---

### 2️⃣ Ativar o Cliente Eureka na Classe Principal
```java
package com.storytail.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient  // ← Adicionar esta anotação
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
```

---

### 3️⃣ Configurar application.yaml

**Ambiente Local (application.yaml):**
```yaml
spring:
  application:
    name: user-service  # ← Nome do seu serviço (IMPORTANTE!)

server:
  port: 8081  # ← Porta do seu serviço

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true
    fetch-registry: true
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 30
    lease-expiration-duration-in-seconds: 90
```

**Ambiente Docker (application-docker.yaml):**
```yaml
spring:
  application:
    name: user-service

server:
  port: 8081

eureka:
  client:
    service-url:
      defaultZone: http://eureka-server:8761/eureka/  # ← Nome do container
    register-with-eureka: true
    fetch-registry: true
  instance:
    prefer-ip-address: true
    hostname: user-service  # ← Nome do container do seu serviço
```

---

## 🚀 Testando o Registro

### Iniciar o Eureka Server
```bash
# Local
cd eureka-service
./mvnw spring-boot:run

# Docker
cd eureka-service
docker-compose up -d
```

### Iniciar Seu Microserviço
```bash
cd seu-servico
./mvnw spring-boot:run
```

### Verificar Registro

Acesse: http://localhost:8761

Você deve ver seu serviço listado em **"Instances currently registered with Eureka"**:
```
Application          AMIs        Availability Zones    Status
USER-SERVICE         n/a (1)     (1)                   UP (1) - 192.168.1.100:user-service:8081
```

---

## 🔍 Como Chamar Outros Microserviços

### Opção 1: RestTemplate com LoadBalancer
```java
@Configuration
public class RestTemplateConfig {
    
    @Bean
    @LoadBalanced  // ← Importante para descoberta automática
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

Usando:
```java
@Service
public class UserService {
    
    @Autowired
    private RestTemplate restTemplate;
    
    public Story getStory(Long storyId) {
        // Usa o nome do serviço ao invés de IP:porta
        String url = "http://STORY-SERVICE/api/stories/" + storyId;
        return restTemplate.getForObject(url, Story.class);
    }
}
```

### Opção 2: OpenFeign (Recomendado)

**Adicionar dependência:**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

**Ativar na classe principal:**
```java
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients  // ← Adicionar
public class UserServiceApplication {
    // ...
}
```

**Criar interface do cliente:**
```java
@FeignClient(name = "story-service")
public interface StoryClient {
    
    @GetMapping("/api/stories/{id}")
    Story getStory(@PathVariable Long id);
    
    @PostMapping("/api/stories")
    Story createStory(@RequestBody StoryRequest request);
}
```

**Usar no serviço:**
```java
@Service
public class UserService {
    
    @Autowired
    private StoryClient storyClient;
    
    public Story getUserStory(Long storyId) {
        return storyClient.getStory(storyId);
    }
}
```

---

## 🐳 Docker Compose - Múltiplos Serviços

Quando criar seu serviço, adicione ao `docker-compose.yml`:
```yaml
version: '3.8'

services:
  eureka-server:
    image: storytail/eureka-server:latest
    container_name: eureka-server
    ports:
      - "8761:8761"
    networks:
      - storytail-network
    healthcheck:
      test: ["CMD", "wget", "--quiet", "--tries=1", "--spider", "http://localhost:8761/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3

  user-service:
    image: storytail/user-service:latest
    container_name: user-service
    ports:
      - "8081:8081"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
    depends_on:
      eureka-server:
        condition: service_healthy  # ← Espera Eureka estar saudável
    networks:
      - storytail-network

  story-service:
    image: storytail/story-service:latest
    container_name: story-service
    ports:
      - "8082:8082"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
    depends_on:
      eureka-server:
        condition: service_healthy
    networks:
      - storytail-network

networks:
  storytail-network:
    driver: bridge
```

---

## 📋 Checklist de Integração

Antes de considerar seu serviço integrado, verifique:

- [ ] Dependência `spring-cloud-starter-netflix-eureka-client` adicionada
- [ ] Anotação `@EnableDiscoveryClient` na classe principal
- [ ] `spring.application.name` configurado (nome único do serviço)
- [ ] `eureka.client.service-url.defaultZone` apontando para o Eureka
- [ ] Serviço aparece no dashboard do Eureka (http://localhost:8761)
- [ ] Status do serviço está **UP** no dashboard
- [ ] Consegue chamar outros serviços pelo nome (não pelo IP)

---

## 🛠️ Troubleshooting

### Serviço não aparece no Eureka

**Problema:** Serviço inicia mas não aparece registrado.

**Soluções:**
```bash
# 1. Verificar se o Eureka está rodando
curl http://localhost:8761/actuator/health

# 2. Verificar logs do seu serviço
# Deve aparecer: "DiscoveryClient_SERVICE-NAME - registration status: 204"

# 3. Verificar configuração
# Certifique-se que eureka.client.register-with-eureka=true
```

### Erro de conexão com Eureka

**Problema:** `Cannot execute request on any known server`

**Solução:**
- No ambiente local: use `http://localhost:8761/eureka/`
- No Docker: use `http://eureka-server:8761/eureka/`
- Certifique-se que o profile correto está ativo

### Serviço aparece mas está DOWN

**Problema:** Serviço registrado mas status **DOWN**.

**Solução:**
```yaml
# Adicione health check no seu serviço
management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-details: always
```

### Chamadas entre serviços falham

**Problema:** `No instances available for SERVICE-NAME`

**Solução:**
1. Verifique se `@LoadBalanced` está no RestTemplate
2. Use o nome do serviço em **MAIÚSCULAS** (ex: `STORY-SERVICE`)
3. Certifique-se que o serviço destino está **UP** no Eureka

---

## 📞 Convenções do StoryTail AI

### Nomenclatura de Serviços

| Serviço | Nome no Eureka | Porta | Container |
|---------|---------------|-------|-----------|
| Eureka Server | EUREKA-SERVER | 8761 | eureka-server |
| User Service | USER-SERVICE | 8081 | user-service |
| Story Service | STORY-SERVICE | 8082 | story-service |
| Story Generator | STORY-GENERATOR-SERVICE | 8083 | story-generator-service |
| Illustration | ILLUSTRATION-SERVICE | 8084 | illustration-service |
| Image Editor | IMAGE-EDITOR-SERVICE | 8085 | image-editor-service |
| Book Composer | BOOK-COMPOSER-SERVICE | 8086 | book-composer-service |
| API Gateway | API-GATEWAY | 8080 | api-gateway |

### Profiles

- **default**: Desenvolvimento local
- **docker**: Ambiente containerizado
- **test**: Testes automatizados

---

## 👥 Responsabilidades

- **Eureka Server**: João Silva e Rodrigo Fernandes
- **Integração dos Serviços**: Cada desenvolvedor é responsável por integrar seu próprio serviço

---

## 📚 Referências

- [Spring Cloud Netflix Eureka](https://spring.io/projects/spring-cloud-netflix)
- [Service Discovery Pattern](https://microservices.io/patterns/service-registry.html)
- [OpenFeign Documentation](https://spring.io/projects/spring-cloud-openfeign)

---

## ❓ Dúvidas?

Entre em contato com:
- João Silva (8250050)
- Rodrigo Fernandes (8250112)