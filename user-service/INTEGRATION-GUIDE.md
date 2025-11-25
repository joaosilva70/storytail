# 🔗 User Service - Guia de Integração

Documentação completa para integração com o User Service do StoryTail.

---

## 📋 Índice

- [Visão Geral](#visão-geral)
- [Autenticação](#autenticação)
- [Endpoints](#endpoints)
- [Modelos de Dados](#modelos-de-dados)
- [Códigos de Erro](#códigos-de-erro)
- [Exemplos de Integração](#exemplos-de-integração)
- [Boas Práticas](#boas-práticas)

---

## 🎯 Visão Geral

### **Informações Básicas**

- **Base URL (Local):** `http://localhost:8082`
- **Base URL (Docker):** `http://user-service:8082`
- **Base URL (Gateway):** `http://localhost:8080/users` (através do API Gateway)
- **Registro Eureka:** `USER-SERVICE`
- **Content-Type:** `application/json`
- **Autenticação:** JWT Bearer Token

### **Descoberta de Serviço**

O User Service se registra automaticamente no Eureka Server. Outros serviços podem descobri-lo usando:
```java
@LoadBalanced
@Bean
public RestTemplate restTemplate() {
    return new RestTemplate();
}

// Uso
String url = "http://USER-SERVICE/api/users/1";
ResponseEntity<UserResponse> response = restTemplate.getForEntity(url, UserResponse.class);
```

---

## 🔐 Autenticação

### **Fluxo de Autenticação**
```
1. Usuário se registra → POST /api/users/register
2. Usuário faz login → POST /api/users/login → Recebe tokens JWT
3. Cliente armazena tokens (access + refresh)
4. Cliente usa access token em requisições protegidas
5. Quando access token expira → POST /api/users/token/refresh
6. Recebe novo access token, continua usando
```

### **Formato do Token JWT**
```
Authorization: Bearer <token>
```

**Estrutura do Token (após decodificação):**
```json
{
  "sub": "1",
  "email": "joao@test.com",
  "name": "João Silva",
  "userType": "FATHER",
  "iat": 1763985899,
  "exp": 1763989499
}
```

### **Tempo de Validade**

- **Access Token:** 1 hora (3600000 ms)
- **Refresh Token:** 24 horas (86400000 ms)

### **Headers Necessários**

**Endpoints Públicos:**
```http
Content-Type: application/json
```

**Endpoints Protegidos:**
```http
Content-Type: application/json
Authorization: Bearer eyJhbGciOiJIUzM4NCJ9...
```

---

## 📡 Endpoints

### **1. Registro de Usuário**

**Endpoint:** `POST /api/users/register`  
**Autenticação:** Não requerida  
**Descrição:** Cria um novo usuário na plataforma

**Request:**
```json
{
  "userType": "FATHER",
  "name": "João Silva",
  "email": "joao@example.com",
  "phone": "+351912345678",
  "password": "Senha123",
  "passwordConfirmation": "Senha123"
}
```

**Response (201 Created):**
```json
{
  "userId": 1,
  "userType": "FATHER",
  "name": "João Silva",
  "email": "joao@example.com",
  "phone": "+351912345678",
  "createdAt": "2025-11-24T12:00:00.000",
  "message": "Registration completed successfully. Welcome to StoryTail!"
}
```

**Validações:**
- `userType`: Obrigatório, valores: `FATHER`, `MOTHER`
- `name`: Obrigatório, 3-100 caracteres
- `email`: Obrigatório, formato válido, único no sistema
- `phone`: Obrigatório, máximo 20 caracteres
- `password`: Obrigatório, mínimo 8 caracteres
- `passwordConfirmation`: Deve ser idêntico a `password`

---

### **2. Login**

**Endpoint:** `POST /api/users/login`  
**Autenticação:** Não requerida  
**Descrição:** Autentica usuário e retorna tokens JWT

**Request:**
```json
{
  "email": "joao@example.com",
  "password": "Senha123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "refreshToken": "eyJhbGciOiJIUzM4NCJ9...",
  "expiresAt": "2025-11-24T13:00:00.000",
  "user": {
    "userId": 1,
    "userType": "FATHER",
    "name": "João Silva",
    "email": "joao@example.com",
    "phone": "+351912345678",
    "createdAt": "2025-11-24T12:00:00.000",
    "message": null
  }
}
```

---

### **3. Refresh Token**

**Endpoint:** `POST /api/users/token/refresh`  
**Autenticação:** Não requerida  
**Descrição:** Renova o access token usando o refresh token

**Request:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzM4NCJ9..."
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "refreshToken": "eyJhbGciOiJIUzM4NCJ9...",
  "expiresAt": "2025-11-24T14:00:00.000"
}
```

---

### **4. Consultar Usuário**

**Endpoint:** `GET /api/users/{id}`  
**Autenticação:** Requerida (JWT)  
**Descrição:** Retorna dados do usuário autenticado

**Headers:**
```http
Authorization: Bearer eyJhbGciOiJIUzM4NCJ9...
```

**Response (200 OK):**
```json
{
  "userId": 1,
  "userType": "FATHER",
  "name": "João Silva",
  "email": "joao@example.com",
  "phone": "+351912345678",
  "createdAt": "2025-11-24T12:00:00.000",
  "message": "Total children: 2"
}
```

**Regra de Autorização:** Usuário só pode consultar seus próprios dados (userId do token = userId da URL)

---

### **5. Atualizar Usuário**

**Endpoint:** `PUT /api/users/{id}`  
**Autenticação:** Requerida (JWT)  
**Descrição:** Atualiza dados do usuário

**Request:**
```json
{
  "name": "João Pedro Silva",
  "phone": "+351919876543"
}
```

**Response (200 OK):**
```json
{
  "userId": 1,
  "userType": "FATHER",
  "name": "João Pedro Silva",
  "email": "joao@example.com",
  "phone": "+351919876543",
  "createdAt": "2025-11-24T12:00:00.000",
  "message": "User profile updated successfully."
}
```

**Campos Atualizáveis:** `name`, `phone`  
**Campos NÃO Atualizáveis:** `email`, `password`, `userType`

---

### **6. Deletar Usuário**

**Endpoint:** `DELETE /api/users/{id}`  
**Autenticação:** Requerida (JWT)  
**Descrição:** Remove a conta do usuário e todos os filhos associados (cascade)

**Response (204 No Content)**

---

### **7. Upload de Foto**

**Endpoint:** `POST /api/users/{userId}/children/upload-photo`  
**Autenticação:** Requerida (JWT)  
**Content-Type:** `multipart/form-data`  
**Descrição:** Faz upload da foto da criança para MinIO

**Request (Form Data):**
```
photo: [arquivo binário]
```

**Response (200 OK):**
```json
{
  "photoUrl": "http://localhost:9000/storytail-photos/abc123.jpg",
  "fileName": "photo.jpg",
  "fileSizeBytes": 2458624,
  "fileSizeMB": "2.34 MB",
  "contentType": "image/jpeg",
  "message": "Photo uploaded successfully!"
}
```

**Validações:**
- Tamanho máximo: 5MB
- Formatos aceitos: PNG, JPG, JPEG

---

### **8. Cadastrar Filho**

**Endpoint:** `POST /api/users/{userId}/children`  
**Autenticação:** Requerida (JWT)  
**Descrição:** Cadastra um filho para o usuário

**Request:**
```json
{
  "name": "Sofia",
  "age": 6,
  "specialNeeds": "ADHD",
  "adhdType": "COMBINED",
  "desiredLesson": "Aprender sobre empatia e respeito",
  "specialInterests": "Animais, natureza, desenhar",
  "storyStyle": "ANIME",
  "readingDevice": "TABLET",
  "photoUrl": "http://localhost:9000/storytail-photos/sofia.jpg"
}
```

**Response (201 Created):**
```json
{
  "childId": 1,
  "userId": 1,
  "name": "Sofia",
  "age": 6,
  "specialNeeds": "ADHD",
  "adhdType": "COMBINED",
  "asdLevel": null,
  "dyslexiaLevel": null,
  "desiredLesson": "Aprender sobre empatia e respeito",
  "specialInterests": "Animais, natureza, desenhar",
  "storyStyle": "ANIME",
  "readingDevice": "TABLET",
  "photoUrl": "http://localhost:9000/storytail-photos/sofia.jpg",
  "createdAt": "2025-11-24T12:30:00.000",
  "updatedAt": null,
  "message": "Child registered successfully! Now we can create amazing stories for Sofia."
}
```

**Validações Condicionais:**
- Se `specialNeeds = "ADHD"` → `adhdType` é obrigatório
- Se `specialNeeds = "ASD"` → `asdLevel` é obrigatório
- Se `specialNeeds = "DYSLEXIA"` → `dyslexiaLevel` é obrigatório
- Se `specialNeeds = "NONE"` → campos condicionais devem ser nulos

---

### **9. Listar Filhos**

**Endpoint:** `GET /api/users/{userId}/children`  
**Autenticação:** Requerida (JWT)  
**Descrição:** Lista todos os filhos do usuário

**Response (200 OK):**
```json
[
  {
    "childId": 1,
    "userId": 1,
    "name": "Sofia",
    "age": 6,
    "specialNeeds": "ADHD",
    "adhdType": "COMBINED",
    "asdLevel": null,
    "dyslexiaLevel": null,
    "desiredLesson": "Aprender sobre empatia e respeito",
    "specialInterests": "Animais, natureza, desenhar",
    "storyStyle": "ANIME",
    "readingDevice": "TABLET",
    "photoUrl": "http://localhost:9000/storytail-photos/sofia.jpg",
    "createdAt": "2025-11-24T12:30:00.000",
    "updatedAt": null,
    "message": null
  }
]
```

---

### **10. Consultar Filho**

**Endpoint:** `GET /api/users/{userId}/children/{childId}`  
**Autenticação:** Requerida (JWT)  
**Descrição:** Retorna dados completos de um filho específico

**Response (200 OK):** *(mesmo formato do cadastro)*

---

### **11. Atualizar Filho**

**Endpoint:** `PUT /api/users/{userId}/children/{childId}`  
**Autenticação:** Requerida (JWT)  
**Descrição:** Atualiza dados de um filho

**Request (todos os campos opcionais):**
```json
{
  "age": 7,
  "desiredLesson": "Coragem e resiliência",
  "storyStyle": "CARTOON"
}
```

**Response (200 OK):**
```json
{
  "childId": 1,
  "userId": 1,
  "name": "Sofia",
  "age": 7,
  "specialNeeds": "ADHD",
  "adhdType": "COMBINED",
  "asdLevel": null,
  "dyslexiaLevel": null,
  "desiredLesson": "Coragem e resiliência",
  "specialInterests": "Animais, natureza, desenhar",
  "storyStyle": "CARTOON",
  "readingDevice": "TABLET",
  "photoUrl": "http://localhost:9000/storytail-photos/sofia.jpg",
  "createdAt": "2025-11-24T12:30:00.000",
  "updatedAt": "2025-11-24T13:00:00.000",
  "message": "Child information updated successfully."
}
```

---

### **12. Deletar Filho**

**Endpoint:** `DELETE /api/users/{userId}/children/{childId}`  
**Autenticação:** Requerida (JWT)  
**Descrição:** Remove um filho do sistema

**Response (204 No Content)**

---

## 📊 Modelos de Dados

### **Enums**

#### **UserType**
```
FATHER - Pai
MOTHER - Mãe
```

#### **SpecialNeeds**
```
ADHD - TDAH
DYSLEXIA - Dislexia
ASD - Transtorno do Espectro Autista
NONE - Não tem necessidades especiais
```

#### **ADHDType** (condicional se `specialNeeds = ADHD`)
```
PREDOMINANTLY_INATTENTIVE - Predominantemente desatento
PREDOMINANTLY_HYPERACTIVE_IMPULSIVE - Predominantemente hiperativo-impulsivo
COMBINED - Combinado
```

#### **ASDLevel** (condicional se `specialNeeds = ASD`)
```
LEVEL_1 - Nível 1 - Requires support
LEVEL_2 - Nível 2 - Requires substantial support
LEVEL_3 - Nível 3 - Requires very substantial support
```

#### **DyslexiaLevel** (condicional se `specialNeeds = DYSLEXIA`)
```
MILD - Leve - Minor reading/writing difficulties
MODERATE - Moderada - Slower reading and frequent errors
SEVERE - Intensa - Reading and writing significantly limit daily tasks
```

#### **StoryStyle**
```
ANIME - Anime
CARTOON - Cartoon
COMIC - Comic book, superhero style
KAWAII - Kawaii, cute drawings
CRAYON - Crayon illustration
BLACK_AND_WHITE - Black and white coloring
```

#### **ReadingDevice**
```
PRINT - I will print it
PHONE - I will show it on phone
TABLET - I will read on tablet
COMPUTER - I will read on computer
```

---

## ❌ Códigos de Erro

### **Estrutura de Erro Padrão**
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Detailed error message",
  "path": "/api/users/register",
  "timestamp": "2025-11-24T12:00:00.000"
}
```

### **Códigos HTTP**

| Código | Descrição              | Quando Ocorre                |
| ------ | ---------------------- | ---------------------------- |
| 200    | OK                     | Requisição bem-sucedida      |
| 201    | Created                | Recurso criado com sucesso   |
| 204    | No Content             | Recurso deletado com sucesso |
| 400    | Bad Request            | Validação falhou             |
| 401    | Unauthorized           | Token ausente ou inválido    |
| 404    | Not Found              | Recurso não encontrado       |
| 409    | Conflict               | Email já existe              |
| 413    | Payload Too Large      | Arquivo maior que 5MB        |
| 415    | Unsupported Media Type | Formato de arquivo inválido  |
| 500    | Internal Server Error  | Erro interno do servidor     |

### **Erros Comuns**

#### **Email já existe**
```json
{
  "status": 409,
  "error": "Conflict",
  "message": "A user with this email already exists.",
  "path": "/api/users/register",
  "timestamp": "2025-11-24T12:00:00.000"
}
```

#### **Senhas não conferem**
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Password and password confirmation do not match.",
  "path": "/api/users/register",
  "timestamp": "2025-11-24T12:00:00.000"
}
```

#### **Credenciais inválidas**
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid email or password.",
  "path": "/api/users/login",
  "timestamp": "2025-11-24T12:00:00.000"
}
```

#### **Token inválido ou expirado**
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid or expired refresh token.",
  "path": "/api/users/token/refresh",
  "timestamp": "2025-11-24T12:00:00.000"
}
```

#### **Validação de campos**
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "name": "Name must be between 3 and 100 characters",
    "email": "Email must be valid"
  },
  "path": "/api/users/register",
  "timestamp": "2025-11-24T12:00:00.000"
}
```

#### **Campo condicional faltando**
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "For ADHD, you must specify the type: PREDOMINANTLY_INATTENTIVE, PREDOMINANTLY_HYPERACTIVE_IMPULSIVE, or COMBINED.",
  "path": "/api/users/1/children",
  "timestamp": "2025-11-24T12:00:00.000"
}
```

---

## 💻 Exemplos de Integração

### **Java (RestTemplate)**
```java
@Service
public class UserServiceClient {

    @LoadBalanced
    private final RestTemplate restTemplate;
    
    private final String baseUrl = "http://USER-SERVICE";

    public UserResponse getUser(Long userId, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        
        ResponseEntity<UserResponse> response = restTemplate.exchange(
            baseUrl + "/api/users/" + userId,
            HttpMethod.GET,
            entity,
            UserResponse.class
        );
        
        return response.getBody();
    }
    
    public AuthResponse login(String email, String password) {
        LoginRequest request = new LoginRequest(email, password);
        
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
            baseUrl + "/api/users/login",
            request,
            AuthResponse.class
        );
        
        return response.getBody();
    }
}
```

### **JavaScript (Fetch API)**
```javascript
// Login
async function login(email, password) {
  const response = await fetch('http://localhost:8082/api/users/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ email, password })
  });
  
  if (!response.ok) {
    throw new Error('Login failed');
  }
  
  const data = await response.json();
  localStorage.setItem('accessToken', data.token);
  localStorage.setItem('refreshToken', data.refreshToken);
  
  return data;
}

// Buscar usuário (com token)
async function getUser(userId) {
  const token = localStorage.getItem('accessToken');
  
  const response = await fetch(`http://localhost:8082/api/users/${userId}`, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  if (response.status === 401) {
    // Token expirado, fazer refresh
    await refreshToken();
    return getUser(userId); // Tentar novamente
  }
  
  return response.json();
}

// Refresh token
async function refreshToken() {
  const refreshToken = localStorage.getItem('refreshToken');
  
  const response = await fetch('http://localhost:8082/api/users/token/refresh', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ refreshToken })
  });
  
  const data = await response.json();
  localStorage.setItem('accessToken', data.token);
}
```

### **Python (Requests)**
```python
import requests

class UserServiceClient:
    def __init__(self, base_url="http://localhost:8082"):
        self.base_url = base_url
        self.token = None
    
    def login(self, email, password):
        response = requests.post(
            f"{self.base_url}/api/users/login",
            json={"email": email, "password": password}
        )
        response.raise_for_status()
        
        data = response.json()
        self.token = data["token"]
        return data
    
    def get_user(self, user_id):
        headers = {"Authorization": f"Bearer {self.token}"}
        response = requests.get(
            f"{self.base_url}/api/users/{user_id}",
            headers=headers
        )
        response.raise_for_status()
        return response.json()
    
    def register_child(self, user_id, child_data):
        headers = {"Authorization": f"Bearer {self.token}"}
        response = requests.post(
            f"{self.base_url}/api/users/{user_id}/children",
            json=child_data,
            headers=headers
        )
        response.raise_for_status()
        return response.json()
```

---

## ✅ Boas Práticas

### **1. Gerenciamento de Tokens**

- ✅ Armazene tokens de forma segura (HttpOnly cookies ou local storage seguro)
- ✅ Implemente renovação automática do token (refresh token)
- ✅ Limpe tokens ao fazer logout
- ❌ Nunca exponha tokens em URLs ou logs

### **2. Tratamento de Erros**
```javascript
async function fetchWithRetry(url, options, maxRetries = 3) {
  for (let i = 0; i < maxRetries; i++) {
    try {
      const response = await fetch(url, options);
      
      if (response.status === 401) {
        await refreshToken();
        options.headers.Authorization = `Bearer ${getNewToken()}`;
        continue;
      }
      
      if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message);
      }
      
      return response.json();
    } catch (error) {
      if (i === maxRetries - 1) throw error;
      await sleep(1000 * (i + 1)); // Backoff exponencial
    }
  }
}
```

### **3. Validações no Cliente**

- ✅ Valide formato de email antes de enviar
- ✅ Valide senha (mínimo 8 caracteres)
- ✅ Valide campos condicionais (ADHD, ASD, Dislexia)
- ✅ Valide tamanho/formato de arquivos antes do upload

### **4. Performance**

- ✅ Cache dados do usuário quando apropriado
- ✅ Use paginação para listas grandes (futuro)
- ✅ Implemente debounce em buscas
- ✅ Use Connection Pooling para múltiplas requisições

### **5. Segurança**

- ✅ Sempre use HTTPS em produção
- ✅ Implemente rate limiting no cliente
- ✅ Valide dados de entrada
- ✅ Nunca confie apenas em validações client-side
- ❌ Nunca armazene senhas em texto plano

---

## 📞 Suporte

Para dúvidas sobre integração:
- Consulte a collection Postman em `postman/`
- Verifique os exemplos de código acima
- Entre em contato com a equipe de desenvolvimento

---

**Última atualização:** 24/11/2025  
**Versão do serviço:** 0.1.0