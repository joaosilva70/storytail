# API Gateway - Comandos Úteis

## 📋 Índice

- [Desenvolvimento Local](#desenvolvimento-local)
- [Docker](#docker)
- [Kubernetes](#kubernetes)
- [Testes](#testes)
- [Troubleshooting](#troubleshooting)
- [Monitoramento](#monitoramento)

---

## 🖥️ Desenvolvimento Local

### Compilar o Projeto
```bash
# Compilação completa com testes
mvn clean install

# Compilação sem testes (mais rápido)
mvn clean install -DskipTests

# Apenas compilar (sem instalar)
mvn clean compile
```

### Executar Localmente
```bash
# Modo padrão
mvn spring-boot:run

# Com profile específico
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=docker

# Com debug habilitado
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

### Limpar Build
```bash
mvn clean
rm -rf target/
```

---

## 🐳 Docker

### Build da Imagem
```bash
# Usando script (recomendado)
./build.sh          # Linux/Mac
build.bat           # Windows

# Manual
mvn clean package -DskipTests
docker build -t storytail/api-gateway:latest .

# Com tag específica
docker build -t storytail/api-gateway:1.0.0 .
```

### Executar Container
```bash
# Standalone (sem compose)
docker run -d \
  --name api-gateway \
  --network storytail-network \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=docker \
  storytail/api-gateway:latest

# Parar container
docker stop api-gateway

# Remover container
docker rm api-gateway

# Ver logs
docker logs -f api-gateway

# Executar comando dentro do container
docker exec -it api-gateway sh
```

### Docker Compose
```bash
# Subir todos os serviços
docker-compose up -d

# Subir apenas Gateway (e dependências)
docker-compose up -d api-gateway

# Ver logs
docker-compose logs -f api-gateway

# Ver logs de todos os serviços
docker-compose logs -f

# Parar serviços
docker-compose stop

# Parar e remover containers
docker-compose down

# Rebuild e subir
docker-compose up -d --build api-gateway

# Ver status
docker-compose ps

# Restart de um serviço
docker-compose restart api-gateway
```

### Limpeza Docker
```bash
# Remover imagem
docker rmi storytail/api-gateway:latest

# Remover imagens não usadas
docker image prune -a

# Limpar tudo (cuidado!)
docker system prune -a --volumes
```

---

## ☸️ Kubernetes

### Deploy
```bash
# Aplicar manifests
kubectl apply -f k8s/gateway-deployment.yaml

# Deploy com namespace
kubectl apply -f k8s/gateway-deployment.yaml -n storytail

# Aplicar todos os manifests do diretório
kubectl apply -f k8s/
```

### Verificar Status
```bash
# Listar pods
kubectl get pods -n storytail

# Detalhe de um pod
kubectl describe pod api-gateway-xxxxx -n storytail

# Listar deployments
kubectl get deployments -n storytail

# Listar services
kubectl get services -n storytail

# Ver eventos
kubectl get events -n storytail --sort-by='.lastTimestamp'
```

### Logs
```bash
# Logs de um pod
kubectl logs api-gateway-xxxxx -n storytail

# Logs em tempo real
kubectl logs -f api-gateway-xxxxx -n storytail

# Logs de todos os pods do deployment
kubectl logs -f deployment/api-gateway -n storytail

# Logs anteriores (se o pod crashou)
kubectl logs api-gateway-xxxxx -n storytail --previous
```

### Scale
```bash
# Escalar para 3 réplicas
kubectl scale deployment api-gateway --replicas=3 -n storytail

# Autoscale
kubectl autoscale deployment api-gateway --min=2 --max=5 --cpu-percent=80 -n storytail
```

### Port Forward
```bash
# Acesso local ao pod
kubectl port-forward pod/api-gateway-xxxxx 8080:8080 -n storytail

# Acesso via service
kubectl port-forward svc/api-gateway 8080:8080 -n storytail
```

### Restart/Update
```bash
# Restart do deployment
kubectl rollout restart deployment/api-gateway -n storytail

# Ver status do rollout
kubectl rollout status deployment/api-gateway -n storytail

# Histórico de rollouts
kubectl rollout history deployment/api-gateway -n storytail

# Rollback
kubectl rollout undo deployment/api-gateway -n storytail
```

### Deletar
```bash
# Deletar deployment
kubectl delete deployment api-gateway -n storytail

# Deletar service
kubectl delete service api-gateway -n storytail

# Deletar tudo do manifest
kubectl delete -f k8s/gateway-deployment.yaml
```

---

## 🧪 Testes

### Testes Unitários
```bash
# Executar todos os testes
mvn test

# Executar teste específico
mvn test -Dtest=ApiGatewayApplicationTests

# Com coverage
mvn test jacoco:report
```

### Testes de Integração
```bash
# Com Maven
mvn verify

# Com perfil específico
mvn verify -Pintegration-tests
```

### Health Checks
```bash
# Health geral
curl http://localhost:8080/actuator/health

# Liveness
curl http://localhost:8080/actuator/health/liveness

# Readiness
curl http://localhost:8080/actuator/health/readiness

# Com formatação JSON
curl -s http://localhost:8080/actuator/health | jq .
```

### Testar Rotas
```bash
# Verificar se Gateway está roteando
curl -v http://localhost:8080/api/users/health

# Com header específico
curl -H "X-Request-ID: 123" http://localhost:8080/api/users/

# POST request
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Test User","email":"test@example.com"}'
```

---

## 🔍 Troubleshooting

### Verificar Conectividade com Eureka
```bash
# Health do Eureka
curl http://localhost:8761/actuator/health

# Listar aplicações registadas
curl http://localhost:8761/eureka/apps

# JSON formatado
curl -s http://localhost:8761/eureka/apps | jq .
```

### Debug de Rede (Docker)
```bash
# Inspecionar network
docker network inspect storytail-network

# Ver IPs dos containers
docker network inspect storytail-network | jq '.[0].Containers'

# Ping entre containers
docker exec api-gateway ping eureka-server

# DNS lookup
docker exec api-gateway nslookup eureka-server
```

### Verificar Variáveis de Ambiente
```bash
# Local
printenv | grep SPRING

# Docker
docker exec api-gateway printenv

# Kubernetes
kubectl exec api-gateway-xxxxx -n storytail -- printenv
```

### Análise de Logs
```bash
# Filtrar erros
docker-compose logs api-gateway | grep ERROR

# Últimas 100 linhas
docker-compose logs --tail=100 api-gateway

# Desde timestamp
docker-compose logs --since 2025-11-22T10:00:00 api-gateway
```

---

## 📊 Monitoramento

### Métricas Prometheus
```bash
# Todas as métricas
curl http://localhost:8080/actuator/prometheus

# Filtrar métrica específica
curl -s http://localhost:8080/actuator/prometheus | grep spring_cloud_gateway

# Métricas em formato JSON
curl http://localhost:8080/actuator/metrics

# Métrica específica detalhada
curl http://localhost:8080/actuator/metrics/spring.cloud.gateway.routes.count
```

### Informações do Sistema
```bash
# Info da aplicação
curl http://localhost:8080/actuator/info

# Uso de memória (se exposto)
curl http://localhost:8080/actuator/metrics/jvm.memory.used

# Threads ativas
curl http://localhost:8080/actuator/metrics/jvm.threads.live
```

### Monitoramento Contínuo
```bash
# Watch health check (atualiza a cada 2s)
watch -n 2 'curl -s http://localhost:8080/actuator/health | jq .'

# Monitorar logs em tempo real
docker-compose logs -f api-gateway | grep -E "ERROR|WARN"

# Stats do container
docker stats api-gateway
```

---

## 🔧 Utilitários

### Verificar Porta em Uso
```bash
# Linux/Mac
lsof -i :8080
netstat -tuln | grep 8080

# Windows
netstat -ano | findstr :8080
```

### Matar Processo na Porta
```bash
# Linux/Mac
kill -9 $(lsof -t -i:8080)

# Windows
FOR /F "tokens=5" %P IN ('netstat -ano ^| findstr :8080') DO TaskKill /PID %P /F
```

### Backup de Configurações
```bash
# Backup do application.yaml
cp src/main/resources/application.yaml application.yaml.backup

# Backup completo do projeto
tar -czf api-gateway-backup-$(date +%Y%m%d).tar.gz \
  --exclude='target' \
  --exclude='.git' \
  .
```

---

## 📦 Maven Avançado

### Dependências
```bash
# Listar dependências
mvn dependency:tree

# Verificar atualizações
mvn versions:display-dependency-updates

# Baixar sources
mvn dependency:sources

# Analisar dependências não usadas
mvn dependency:analyze
```

### Plugins
```bash
# Executar Checkstyle
mvn checkstyle:check

# Gerar site com documentação
mvn site

# Verificar versões de plugins
mvn versions:display-plugin-updates
```

---

## 🎯 Quick Commands (Cheat Sheet)

```bash
# Desenvolvimento rápido
mvn spring-boot:run

# Build + Docker
./build.sh && docker-compose up -d

# Ver tudo funcionando
docker-compose ps && curl http://localhost:8080/actuator/health

# Logs de tudo
docker-compose logs -f

# Rebuild total
docker-compose down && ./build.sh && docker-compose up -d

# Limpeza completa
docker-compose down -v && mvn clean && docker system prune -f
```

---

**Última Atualização:** 22 de Novembro de 2025  
**Versão:** 1.0.0