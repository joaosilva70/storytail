# Eureka Server - StoryTail AI

Servidor de descoberta de serviços para a arquitetura de microserviços do StoryTail AI.

## 🎯 Propósito

O Eureka Server atua como registro centralizado onde todos os microserviços do sistema se registram dinamicamente. Permite que os serviços descubram uns aos outros sem configuração estática de endereços.

## 🚀 Tecnologias

- **Spring Boot** 3.5.7
- **Spring Cloud Netflix Eureka Server** 2025.0.0
- **Spring Boot Actuator** (monitoramento)
- **Java** 17
- **Maven**

## 📋 Pré-requisitos

- Java 17+
- Maven 3.8+

## ▶️ Como Executar

### Modo desenvolvimento
```bash
./mvnw spring-boot:run
```

### Build e execução
```bash
./mvnw clean package
java -jar target/eureka-service-0.0.1-SNAPSHOT.jar
```

## 🔍 Acesso

Após iniciar o serviço:

- **Dashboard Eureka**: http://localhost:8761
- **Health Check**: http://localhost:8761/actuator/health
- **Métricas**: http://localhost:8761/actuator/metrics

## ⚙️ Configurações

### Porta
```yaml
server:
  port: 8761
```

### Self-preservation
Desabilitado para ambiente de desenvolvimento:
```yaml
eureka:
  server:
    enable-self-preservation: false
```

### Actuator Endpoints
Expostos: `health`, `info`, `metrics`

## 📦 Estrutura do Projeto
```
eureka-service/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/storytail/eureka_service/
│   │   │       └── EurekaServiceApplication.java
│   │   └── resources/
│   │       └── application.yaml
│   └── test/
│       └── java/
└── pom.xml
```

## 🧪 Testes
```bash
./mvnw test
```

## 📝 Notas de Desenvolvimento

- O Eureka não se registra a si mesmo (`register-with-eureka: false`)
- Eviction interval configurado para 15 segundos (desenvolvimento)
- Self-preservation desabilitado para testes mais ágeis

## 👥 Autores

- João Silva - 8250050
- Rodrigo Fernandes - 8250112

## 📄 Licença

ESTG - Instituto Politécnico do Porto - MTDS 2025

## 🐳 Docker

### Build da imagem

**Linux/Mac:**
```bash
chmod +x build.sh
./build.sh
```

**Windows:**
```bash
build.bat
```

### Executar com Docker Compose
```bash
docker-compose up -d
```

### Verificar logs
```bash
docker-compose logs -f eureka-server
```

### Parar o serviço
```bash
docker-compose down
```

### Acessar o container
```bash
docker exec -it eureka-server sh
```