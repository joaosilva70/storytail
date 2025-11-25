# 🐰 StoryTail AI - Arquitetura de Mensageria RabbitMQ

## 📋 Visão Geral

Este documento define a arquitetura completa de mensageria assíncrona do StoryTail AI usando RabbitMQ.

**Data:** 24 de Novembro de 2025  
**Versão:** 1.0  
**Status:** Design Aprovado

---

## 🎯 Objetivos da Mensageria

1. **Desacoplamento**: Serviços não precisam conhecer uns aos outros diretamente
2. **Resiliência**: Mensagens persistem mesmo se consumidor estiver offline
3. **Escalabilidade**: Múltiplas instâncias podem consumir da mesma queue
4. **Rastreabilidade**: Histórico de eventos para auditoria
5. **Retry Automático**: Reprocessamento em caso de falha

---

## 🏗️ Fluxo Completo de Eventos
```
┌─────────────────┐
│  Story Service  │
│    (8082)       │
└────────┬────────┘
         │
         │ 1. story.created
         ▼
┌──────────────────────────┐
│  story.created.queue     │
└────────┬─────────────────┘
         │
         ▼
┌─────────────────────────┐
│ Story Generator Service │
│       (8083)            │
└────────┬────────────────┘
         │
         │ 2. story.text.generated
         ▼
┌───────────────────────────────┐
│ story.text.generated.queue    │
└────────┬──────────────────────┘
         │
         ▼
┌─────────────────────────┐
│ Illustration Service    │
│       (8084)            │
└────────┬────────────────┘
         │
         │ 3. illustration.generated
         ▼
┌──────────────────────────────┐
│ illustration.generated.queue │
└────────┬─────────────────────┘
         │
         ▼
┌─────────────────────────┐
│ Image Editor Service    │
│       (8085)            │
└────────┬────────────────┘
         │
         │ 4. image.edited
         ▼
┌──────────────────────────┐
│ image.edited.queue       │
└────────┬─────────────────┘
         │
         ▼
┌─────────────────────────┐
│ Book Composer Service   │
│       (8086)            │
└────────┬────────────────┘
         │
         │ 5. book.composed
         ▼
┌──────────────────────────┐
│ book.composed.queue      │
└────────┬─────────────────┘
         │
         ▼
┌─────────────────┐
│  Story Service  │ (notificação final)
│    (8082)       │
└─────────────────┘
```

---

## 📡 Exchanges

### **1. storytail.story.exchange**
- **Tipo:** `topic`
- **Durável:** `true`
- **Auto-delete:** `false`
- **Descrição:** Eventos relacionados ao ciclo de vida de histórias

**Routing Keys:**
- `story.created` - História criada pelo usuário
- `story.text.generated` - Texto da história foi gerado
- `story.failed` - Falha na geração da história

---

### **2. storytail.illustration.exchange**
- **Tipo:** `topic`
- **Durável:** `true`
- **Auto-delete:** `false`
- **Descrição:** Eventos relacionados à geração de ilustrações

**Routing Keys:**
- `illustration.requested` - Solicitação de ilustração
- `illustration.generated` - Ilustração gerada com sucesso
- `illustration.failed` - Falha na geração da ilustração

---

### **3. storytail.image.exchange**
- **Tipo:** `topic`
- **Durável:** `true`
- **Auto-delete:** `false`
- **Descrição:** Eventos relacionados à edição de imagens

**Routing Keys:**
- `image.edit.requested` - Solicitação de edição
- `image.edited` - Imagem editada com sucesso
- `image.edit.failed` - Falha na edição

---

### **4. storytail.book.exchange**
- **Tipo:** `topic`
- **Durável:** `true`
- **Auto-delete:** `false`
- **Descrição:** Eventos relacionados à composição do livro final

**Routing Keys:**
- `book.compose.requested` - Solicitação de composição
- `book.composed` - Livro composto com sucesso
- `book.compose.failed` - Falha na composição

---

## 📥 Queues

### **1. story.created.queue**
- **Exchange:** `storytail.story.exchange`
- **Routing Key:** `story.created`
- **Consumidor:** Story Generator Service (8083)
- **Durável:** `true`
- **TTL:** 24 horas (86400000ms)
- **Max Length:** 10000 mensagens
- **Dead Letter Exchange:** `storytail.dlx`
- **Dead Letter Routing Key:** `story.created.dlq`

**Payload Esperado:**
```json
{
  "storyId": 123,
  "userId": 456,
  "childId": 789,
  "theme": "Adventure in the forest",
  "chapters": 5,
  "specialNeeds": "ADHD",
  "timestamp": "2025-11-24T10:30:00Z"
}
```

---

### **2. story.text.generated.queue**
- **Exchange:** `storytail.story.exchange`
- **Routing Key:** `story.text.generated`
- **Consumidor:** Illustration Service (8084)
- **Durável:** `true`
- **TTL:** 24 horas
- **Max Length:** 10000 mensagens
- **Dead Letter Exchange:** `storytail.dlx`
- **Dead Letter Routing Key:** `story.text.generated.dlq`

**Payload Esperado:**
```json
{
  "storyId": 123,
  "chapters": [
    {
      "chapterNumber": 1,
      "title": "The Beginning",
      "text": "Once upon a time...",
      "imagePrompt": "A child entering a magical forest"
    }
  ],
  "timestamp": "2025-11-24T10:35:00Z"
}
```

---

### **3. illustration.generated.queue**
- **Exchange:** `storytail.illustration.exchange`
- **Routing Key:** `illustration.generated`
- **Consumidor:** Image Editor Service (8085)
- **Durável:** `true`
- **TTL:** 24 horas
- **Max Length:** 10000 mensagens
- **Dead Letter Exchange:** `storytail.dlx`
- **Dead Letter Routing Key:** `illustration.generated.dlq`

**Payload Esperado:**
```json
{
  "storyId": 123,
  "chapterNumber": 1,
  "imageUrl": "https://replicate.com/.../output.png",
  "childPhotoUrl": "s3://bucket/child-photo.jpg",
  "timestamp": "2025-11-24T10:40:00Z"
}
```

---

### **4. image.edited.queue**
- **Exchange:** `storytail.image.exchange`
- **Routing Key:** `image.edited`
- **Consumidor:** Book Composer Service (8086)
- **Durável:** `true`
- **TTL:** 24 horas
- **Max Length:** 10000 mensagens
- **Dead Letter Exchange:** `storytail.dlx`
- **Dead Letter Routing Key:** `image.edited.dlq`

**Payload Esperado:**
```json
{
  "storyId": 123,
  "chapterNumber": 1,
  "editedImageUrl": "s3://bucket/edited/chapter1.png",
  "dimensions": {
    "width": 1920,
    "height": 1080
  },
  "timestamp": "2025-11-24T10:45:00Z"
}
```

---

### **5. book.composed.queue**
- **Exchange:** `storytail.book.exchange`
- **Routing Key:** `book.composed`
- **Consumidor:** Story Service (8082) - Notificação
- **Durável:** `true`
- **TTL:** 24 horas
- **Max Length:** 10000 mensagens
- **Dead Letter Exchange:** `storytail.dlx`
- **Dead Letter Routing Key:** `book.composed.dlq`

**Payload Esperado:**
```json
{
  "storyId": 123,
  "pdfUrl": "s3://bucket/books/story-123.pdf",
  "htmlUrl": "s3://bucket/books/story-123.html",
  "totalPages": 25,
  "fileSize": 5242880,
  "timestamp": "2025-11-24T10:50:00Z"
}
```

---

## 💀 Dead Letter Queues (DLQ)

### **storytail.dlx (Dead Letter Exchange)**
- **Tipo:** `topic`
- **Durável:** `true`
- **Descrição:** Exchange para todas as mensagens que falharam

### **Dead Letter Queues:**

1. **story.created.dlq**
   - Mensagens de `story.created.queue` que falharam após 3 tentativas
   
2. **story.text.generated.dlq**
   - Mensagens de `story.text.generated.queue` que falharam
   
3. **illustration.generated.dlq**
   - Mensagens de `illustration.generated.queue` que falharam
   
4. **image.edited.dlq**
   - Mensagens de `image.edited.queue` que falharam
   
5. **book.composed.dlq**
   - Mensagens de `book.composed.queue` que falharam

**Características das DLQs:**
- **Durável:** `true`
- **TTL:** 7 dias (604800000ms)
- **Max Length:** 1000 mensagens
- **Sem Dead Letter Exchange** (para evitar loops)

---

## 🔄 Retry Policy

### Estratégia de Retry Automático

**Configuração:**
- **Tentativas:** 3 vezes
- **Delay inicial:** 5 segundos
- **Delay máximo:** 60 segundos
- **Multiplicador:** 2x (exponential backoff)

**Exemplo:**
```
Tentativa 1: Imediato
Tentativa 2: +5 segundos
Tentativa 3: +10 segundos
Falha Final: → Dead Letter Queue
```

**Implementação:**
- Via `x-message-ttl` + `x-dead-letter-exchange` nas queues
- Consumidores devem retornar `nack` (not acknowledge) em caso de erro
- RabbitMQ reencaminha automaticamente

---

## 🔐 Segurança e Configuração

### Credenciais (Desenvolvimento)
```yaml
username: storytail
password: storytail123
```

⚠️ **PRODUÇÃO:** Alterar para credenciais fortes e usar Secrets do Kubernetes

### Persistência
- **Mensagens:** Marcadas como `persistent` (delivery_mode=2)
- **Queues:** Declaradas como `durable`
- **Volume Docker:** `/var/lib/rabbitmq` montado

### Virtual Host
- **Default:** `/` (root vhost)
- **Produção:** Considerar criar `/storytail` vhost dedicado

---

## 📊 Monitoramento

### Métricas Importantes

1. **Queue Depth**: Número de mensagens pendentes
   - ⚠️ Alerta: > 1000 mensagens
   - 🔴 Crítico: > 5000 mensagens

2. **Consumer Lag**: Tempo entre publicação e consumo
   - ⚠️ Alerta: > 5 minutos
   - 🔴 Crítico: > 30 minutos

3. **Dead Letter Count**: Mensagens nas DLQs
   - ⚠️ Alerta: > 10 mensagens
   - 🔴 Crítico: > 50 mensagens

4. **Publish Rate**: Mensagens/segundo publicadas
5. **Consume Rate**: Mensagens/segundo consumidas

**Ferramentas:**
- RabbitMQ Management UI (http://localhost:15672)
- Prometheus + Grafana (futuro)
- CloudWatch (se em AWS)

---

## 🧪 Testes

### Cenários de Teste

**1. Happy Path**
```
Story Created → Text Generated → Illustration → Edit → Compose → Done
```

**2. Falha no Generator**
```
Story Created → Generator falha 3x → DLQ → Alerta manual
```

**3. Consumidor Offline**
```
Story Created → Queue acumula mensagens → Consumer volta → Processa backlog
```

**4. Mensagem Inválida**
```
Payload JSON inválido → Reject imediato → DLQ → Log de erro
```

---

## 🚀 Integração com Serviços

### Como Publicar (Producer)

**Exemplo - Story Service publicando `story.created`:**
```java
@Service
public class StoryEventPublisher {
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    public void publishStoryCreated(Story story) {
        StoryCreatedEvent event = new StoryCreatedEvent(
            story.getId(),
            story.getUserId(),
            story.getChildId(),
            story.getTheme(),
            story.getChapters()
        );
        
        rabbitTemplate.convertAndSend(
            "storytail.story.exchange",
            "story.created",
            event
        );
    }
}
```

---

### Como Consumir (Consumer)

**Exemplo - Story Generator consumindo `story.created`:**
```java
@Service
public class StoryCreatedConsumer {
    
    @RabbitListener(queues = "story.created.queue")
    public void handleStoryCreated(StoryCreatedEvent event) {
        try {
            // Gerar texto da história
            String text = gemmaService.generateStory(event);
            
            // Publicar evento de texto gerado
            publishTextGenerated(event.getStoryId(), text);
            
        } catch (Exception e) {
            log.error("Failed to generate story: {}", event.getStoryId(), e);
            throw new AmqpRejectAndDontRequeueException(e);
        }
    }
}
```

---

## 📝 Convenções de Nomenclatura

### Exchanges
- Formato: `storytail.{domain}.exchange`
- Exemplos: `storytail.story.exchange`, `storytail.book.exchange`

### Queues
- Formato: `{event}.queue`
- Exemplos: `story.created.queue`, `book.composed.queue`

### Routing Keys
- Formato: `{entity}.{action}`
- Exemplos: `story.created`, `illustration.generated`

### Dead Letter Queues
- Formato: `{event}.dlq`
- Exemplos: `story.created.dlq`, `book.composed.dlq`

---

## 🔮 Futuras Melhorias

- [ ] Adicionar exchange de notificações (email/push)
- [ ] Implementar event sourcing completo
- [ ] Adicionar tracing distribuído (Zipkin)
- [ ] Configurar clustering RabbitMQ (alta disponibilidade)
- [ ] Implementar priority queues para histórias urgentes
- [ ] Adicionar queue de analytics para métricas de uso

---

## 📚 Referências

- [RabbitMQ Documentation](https://www.rabbitmq.com/documentation.html)
- [Spring AMQP Reference](https://docs.spring.io/spring-amqp/reference/)
- [Topic Exchange Tutorial](https://www.rabbitmq.com/tutorials/tutorial-five-java.html)
- [Dead Letter Exchanges](https://www.rabbitmq.com/dlx.html)

---

**Última Atualização:** 24 de Novembro de 2025  
**Responsáveis:** João Silva (8250050) e Rodrigo Fernandes (8250112)  
**Status:** ✅ Design Aprovado - Pronto para Implementação
```

---

## ✅ Pronto!