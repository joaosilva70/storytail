# ☸️ User Service - Kubernetes Deployment

Guia completo para deploy do User Service no Kubernetes.

---

## 📋 Pré-requisitos

- Kubernetes cluster (v1.28+)
- kubectl configurado
- Namespace `storytail` criado
- PostgreSQL rodando no cluster
- MinIO rodando no cluster
- Eureka Server rodando no cluster

---

## 🚀 Deploy Rápido
```bash
# 1. Criar namespace (se não existir)
kubectl apply -f namespace.yaml

# 2. Aplicar todos os manifests
kubectl apply -f .

# 3. Verificar deployment
kubectl get pods -n storytail -l app=user-service
kubectl get svc -n storytail user-service
```

---

## 📦 Deploy com Kustomize
```bash
# Deploy usando kustomize
kubectl apply -k .

# Verificar recursos
kubectl get all -n storytail -l app.kubernetes.io/name=user-service
```

---

## 🔧 Configuração

### **ConfigMap**

Edite `user-configmap.yaml` para alterar configurações não-sensíveis:
- URLs de serviços
- Tempos de expiração JWT
- Níveis de log

### **Secrets**

Edite `user-secrets.yaml` para alterar credenciais:
```bash
# Gerar novo secret base64
echo -n "sua-senha-aqui" | base64

# Aplicar mudanças
kubectl apply -f user-secrets.yaml
kubectl rollout restart deployment/user-service -n storytail
```

---

## 📊 Monitoramento

### **Health Checks**
```bash
# Liveness
kubectl exec -it deployment/user-service -n storytail -- \
  wget -qO- http://localhost:8082/actuator/health/liveness

# Readiness
kubectl exec -it deployment/user-service -n storytail -- \
  wget -qO- http://localhost:8082/actuator/health/readiness
```

### **Logs**
```bash
# Ver logs
kubectl logs -f deployment/user-service -n storytail

# Logs de pod específico
kubectl logs -f user-service-xxx -n storytail

# Logs anteriores (após restart)
kubectl logs --previous user-service-xxx -n storytail
```

### **Métricas**
```bash
# Métricas do pod
kubectl top pod -n storytail -l app=user-service

# Métricas detalhadas
kubectl get --raw /apis/metrics.k8s.io/v1beta1/namespaces/storytail/pods/user-service-xxx
```

---

## 🔄 Scaling

### **Manual**
```bash
# Escalar para 5 réplicas
kubectl scale deployment user-service --replicas=5 -n storytail
```

### **Horizontal Pod Autoscaler (HPA)**

O HPA está configurado em `hpa.yaml`:
- Min: 2 réplicas
- Max: 10 réplicas
- CPU target: 70%
- Memory target: 80%
```bash
# Ver status do HPA
kubectl get hpa user-service-hpa -n storytail

# Descrever HPA
kubectl describe hpa user-service-hpa -n storytail
```

---

## 🛡️ Alta Disponibilidade

### **Pod Disruption Budget**

Garante que pelo menos 1 pod esteja sempre disponível durante manutenções.
```bash
# Ver PDB
kubectl get pdb user-service-pdb -n storytail
```

### **Rolling Update**

Configurado para zero downtime:
- maxSurge: 1 (permite 1 pod extra durante update)
- maxUnavailable: 0 (nenhum pod pode ficar indisponível)

---

## 🔍 Troubleshooting

### **Pods não iniciam**
```bash
# Ver eventos
kubectl describe pod user-service-xxx -n storytail

# Ver logs
kubectl logs user-service-xxx -n storytail

# Ver eventos do namespace
kubectl get events -n storytail --sort-by='.lastTimestamp'
```

### **Falha em probes**
```bash
# Testar liveness manualmente
kubectl exec -it user-service-xxx -n storytail -- \
  wget -qO- http://localhost:8082/actuator/health/liveness

# Ajustar tempos se necessário em user-deployment.yaml
```

### **Conectividade com outros serviços**
```bash
# Testar conexão com PostgreSQL
kubectl exec -it user-service-xxx -n storytail -- \
  nc -zv postgres-service 5432

# Testar conexão com Eureka
kubectl exec -it user-service-xxx -n storytail -- \
  wget -qO- http://eureka-server:8761/actuator/health
```

---

## 🔄 Update e Rollback

### **Atualizar imagem**
```bash
# Update para nova versão
kubectl set image deployment/user-service \
  user-service=storytail/user-service:0.2.0 \
  -n storytail

# Acompanhar rollout
kubectl rollout status deployment/user-service -n storytail
```

### **Rollback**
```bash
# Ver histórico
kubectl rollout history deployment/user-service -n storytail

# Rollback para versão anterior
kubectl rollout undo deployment/user-service -n storytail

# Rollback para revisão específica
kubectl rollout undo deployment/user-service --to-revision=2 -n storytail
```

---

## 🧹 Limpeza
```bash
# Remover todos os recursos
kubectl delete -f .

# Ou com kustomize
kubectl delete -k .

# Remover namespace (CUIDADO!)
kubectl delete namespace storytail
```

---

## 📝 Notas de Produção

1. **Secrets Management:** Use ferramentas externas (Vault, Sealed Secrets)
2. **Resource Limits:** Ajuste baseado em carga real
3. **Backup:** Configure backup automático do PostgreSQL
4. **Monitoring:** Integre com Prometheus/Grafana
5. **Logs:** Configure agregação de logs (ELK, Loki)
6. **Network Policies:** Adicione políticas de rede para segurança
7. **SSL/TLS:** Configure Ingress com certificados

---

**Última atualização:** 24/11/2025