# 🛠️ User Service - Comandos Úteis

Guia rápido de comandos para desenvolvimento, build, deploy e troubleshooting.

---

## 📋 Índice

- [Maven](#maven)
- [Docker](#docker)
- [Docker Compose](#docker-compose)
- [Kubernetes](#kubernetes)
- [Database](#database)
- [MinIO](#minio)
- [Logs e Debug](#logs-e-debug)
- [Testes](#testes)
- [Troubleshooting](#troubleshooting)

---

## 📦 Maven

### **Build e Compilação**
```bash
# Compilar o projeto
./mvnw clean compile

# Build completo (sem testes)
./mvnw clean package -DskipTests

# Build completo (com testes)
./mvnw clean package

# Instalar no repositório local
./mvnw clean install
```

### **Execução**
```bash
# Executar localmente
./mvnw spring-boot:run

# Executar com profile específico
./mvnw spring-boot:run -Dspring-boot.run.profiles=docker

# Executar com debug remoto (porta 5005)
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"
```

### **Dependências**
```bash
# Listar árvore de dependências
./mvnw dependency:tree

# Verificar dependências desatualizadas
./mvnw versions:display-dependency-updates

# Baixar fontes das dependências
./mvnw dependency:sources
```

### **Limpeza**
```bash
# Limpar target/
./mvnw clean

# Limpar e remover cache local
./mvnw clean -U
```

---

## 🐳 Docker

### **Build**
```bash
# Build da imagem
docker build -t storytail/user-service:latest .

# Build com tag específica
docker build -t storytail/user-service:0.1.0 .

# Build sem cache
docker build --no-cache -t storytail/user-service:latest .
```

### **Executar Container**
```bash
# Executar container standalone
docker run -d \
  --name user-service \
  -p 8082:8082 \
  -e SPRING_PROFILES_ACTIVE=docker \
  -e JWT_SECRET=your-secret-here \
  storytail/user-service:latest

# Executar com variáveis de ambiente de arquivo
docker run -d \
  --name user-service \
  --env-file .env \
  -p 8082:8082 \
  storytail/user-service:latest
```

### **Gerenciar Container**
```bash
# Listar containers
docker ps

# Ver logs
docker logs user-service
docker logs -f user-service  # follow
docker logs --tail 100 user-service  # últimas 100 linhas

# Entrar no container
docker exec -it user-service sh

# Parar container
docker stop user-service

# Remover container
docker rm user-service

# Parar e remover
docker rm -f user-service
```

### **Inspeção**
```bash
# Inspecionar container
docker inspect user-service

# Ver estatísticas de uso
docker stats user-service

# Ver processos rodando
docker top user-service
```

---

## 🐙 Docker Compose

### **Executar Serviços**
```bash
# Subir todos os serviços
docker-compose up -d

# Subir apenas o user-service
docker-compose up -d user-service

# Subir com rebuild
docker-compose up -d --build user-service

# Subir e ver logs
docker-compose up user-service
```

### **Gerenciar Serviços**
```bash
# Listar serviços rodando
docker-compose ps

# Ver logs de um serviço
docker-compose logs user-service
docker-compose logs -f user-service  # follow
docker-compose logs --tail 50 user-service

# Parar serviços
docker-compose stop
docker-compose stop user-service

# Parar e remover
docker-compose down

# Parar, remover e limpar volumes
docker-compose down -v
```

### **Restart e Rebuild**
```bash
# Reiniciar serviço
docker-compose restart user-service

# Rebuild e restart
docker-compose up -d --build user-service

# Forçar recriação do container
docker-compose up -d --force-recreate user-service
```

### **Executar Comandos**
```bash
# Executar comando em container rodando
docker-compose exec user-service sh

# Executar comando em novo container
docker-compose run --rm user-service sh
```

---

## ☸️ Kubernetes

### **Deploy**
```bash
# Aplicar todos os manifests
kubectl apply -f k8s/

# Aplicar manifest específico
kubectl apply -f k8s/user-deployment.yaml

# Aplicar com namespace
kubectl apply -f k8s/ -n storytail
```

### **Status**
```bash
# Listar pods
kubectl get pods
kubectl get pods -l app=user-service

# Descrever pod
kubectl describe pod user-service-xxx

# Ver logs
kubectl logs user-service-xxx
kubectl logs -f user-service-xxx  # follow
kubectl logs --tail=100 user-service-xxx

# Logs de deployment
kubectl logs -f deployment/user-service
```

### **Gerenciar Deployment**
```bash
# Ver status do deployment
kubectl get deployment user-service
kubectl describe deployment user-service

# Escalar deployment
kubectl scale deployment user-service --replicas=3

# Atualizar imagem
kubectl set image deployment/user-service user-service=storytail/user-service:0.2.0

# Rollout
kubectl rollout status deployment/user-service
kubectl rollout history deployment/user-service
kubectl rollout undo deployment/user-service

# Restart deployment
kubectl rollout restart deployment/user-service
```

### **Debug**
```bash
# Entrar no pod
kubectl exec -it user-service-xxx -- sh

# Port forward
kubectl port-forward svc/user-service 8082:8082
kubectl port-forward pod/user-service-xxx 8082:8082

# Ver eventos
kubectl get events --sort-by=.metadata.creationTimestamp
```

### **Remover**
```bash
# Deletar recursos
kubectl delete -f k8s/
kubectl delete deployment user-service
kubectl delete service user-service
```

---

## 🗄️ Database

### **PostgreSQL - Docker**
```bash
# Subir PostgreSQL
docker run -d \
  --name postgres \
  -p 5432:5432 \
  -e POSTGRES_DB=storytail_users \
  -e POSTGRES_USER=storytail \
  -e POSTGRES_PASSWORD=storytail123 \
  postgres:15-alpine

# Conectar ao PostgreSQL
docker exec -it postgres psql -U storytail -d storytail_users

# Backup do banco
docker exec postgres pg_dump -U storytail storytail_users > backup.sql

# Restaurar backup
docker exec -i postgres psql -U storytail storytail_users < backup.sql
```

### **Queries Úteis**
```sql
-- Conectar ao banco
\c storytail_users

-- Listar tabelas
\dt

-- Descrever tabela
\d users
\d children

-- Ver usuários cadastrados
SELECT id, name, email, user_type, created_at FROM users;

-- Ver filhos de um usuário
SELECT c.id, c.name, c.age, c.special_needs, u.name as parent_name
FROM children c
JOIN users u ON c.user_id = u.id
WHERE u.id = 1;

-- Contar usuários
SELECT COUNT(*) FROM users;

-- Contar filhos
SELECT COUNT(*) FROM children;

-- Limpar tabelas (CUIDADO!)
TRUNCATE TABLE children CASCADE;
TRUNCATE TABLE users CASCADE;
```

---

## 📦 MinIO

### **MinIO - Docker**
```bash
# Subir MinIO
docker run -d \
  --name minio \
  -p 9000:9000 \
  -p 9001:9001 \
  -e MINIO_ROOT_USER=storytail \
  -e MINIO_ROOT_PASSWORD=storytail123 \
  minio/minio server /data --console-address ":9001"

# Acessar console
# http://localhost:9001
# User: storytail
# Pass: storytail123
```

### **MinIO Client (mc)**
```bash
# Configurar alias
mc alias set local http://localhost:9000 storytail storytail123

# Listar buckets
mc ls local

# Criar bucket
mc mb local/storytail-photos

# Configurar acesso público
mc anonymous set download local/storytail-photos

# Listar arquivos
mc ls local/storytail-photos

# Upload de arquivo
mc cp photo.jpg local/storytail-photos/

# Remover arquivo
mc rm local/storytail-photos/photo.jpg
```

---

## 📊 Logs e Debug

### **Ver Logs da Aplicação**
```bash
# Docker
docker logs user-service
docker logs -f user-service --tail 100

# Docker Compose
docker-compose logs user-service
docker-compose logs -f user-service --tail 100

# Kubernetes
kubectl logs -f deployment/user-service
kubectl logs user-service-xxx --tail 100
```

### **Logs em Tempo Real**
```bash
# Seguir logs (Docker)
docker logs -f user-service

# Seguir logs (Docker Compose)
docker-compose logs -f user-service

# Seguir logs (Kubernetes)
kubectl logs -f deployment/user-service
```

### **Debug Remoto**
```bash
# Executar com debug habilitado
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"

# Conectar IDE na porta 5005
```

---

## 🧪 Testes

### **Executar Testes**
```bash
# Todos os testes
./mvnw test

# Testes específicos
./mvnw test -Dtest=UserServiceTest
./mvnw test -Dtest=UserControllerIntegrationTest

# Testes de integração apenas
./mvnw test -Dtest=*IntegrationTest

# Testes unitários apenas
./mvnw test -Dtest=*Test
```

### **Cobertura de Código**
```bash
# Gerar relatório de cobertura
./mvnw clean verify

# Ver relatório
open target/site/jacoco/index.html  # Mac
start target/site/jacoco/index.html  # Windows
xdg-open target/site/jacoco/index.html  # Linux
```

### **Testes com Profile**
```bash
# Executar com profile de teste
./mvnw test -Dspring.profiles.active=test
```

---

## 🔧 Troubleshooting

### **Verificar Health**
```bash
# Health check
curl http://localhost:8082/actuator/health

# Liveness
curl http://localhost:8082/actuator/health/liveness

# Readiness
curl http://localhost:8082/actuator/health/readiness
```

### **Verificar Registro no Eureka**
```bash
# Ver instâncias registradas
curl http://localhost:8761/eureka/apps/USER-SERVICE
```

### **Testar Endpoints**
```bash
# Registrar usuário
curl -X POST http://localhost:8082/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"userType":"FATHER","name":"Test","email":"test@test.com","phone":"+351911111111","password":"Test123","passwordConfirmation":"Test123"}'

# Login
curl -X POST http://localhost:8082/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"Test123"}'

# Endpoint protegido (use o token do login)
curl -X GET http://localhost:8082/api/users/1 \
  -H "Authorization: Bearer SEU_TOKEN_AQUI"
```

### **Verificar Conexões**
```bash
# PostgreSQL
docker exec postgres pg_isready -U storytail

# MinIO
curl http://localhost:9000/minio/health/live

# Eureka
curl http://localhost:8761/actuator/health
```

### **Limpar Tudo e Recomeçar**
```bash
# Parar e remover containers
docker-compose down -v

# Remover imagens
docker rmi storytail/user-service:latest

# Limpar build
./mvnw clean

# Rebuild e restart
./mvnw clean package -DskipTests
docker-compose up -d --build user-service
```

---

## 📌 Atalhos Rápidos
```bash
# Build completo + Docker + Deploy
./mvnw clean package -DskipTests && \
docker build -t storytail/user-service:latest . && \
docker-compose up -d user-service

# Ver logs em tempo real
docker-compose logs -f user-service

# Restart rápido
docker-compose restart user-service && docker-compose logs -f user-service

# Verificar saúde completa
curl http://localhost:8082/actuator/health && \
curl http://localhost:8761/eureka/apps/USER-SERVICE
```

---

## 🆘 Comandos de Emergência
```bash
# Matar tudo
docker-compose down -v
docker system prune -af --volumes

# Resetar banco de dados
docker exec postgres psql -U storytail -d storytail_users -c "TRUNCATE TABLE children, users CASCADE;"

# Ver uso de recursos
docker stats user-service

# Ver processos no container
docker exec user-service ps aux
```