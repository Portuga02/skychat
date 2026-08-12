# SkyChat — Backend 🌕

API do SkyChat: chat em tempo real feito com **Spring Boot 3 + Java 21**, autenticação **JWT** e mensagens via **WebSocket (STOMP)**.

## Stack

- Spring Boot 3.3.1 (Web, Data JPA, Security, WebSocket, Validation)
- PostgreSQL
- JWT (io.jsonwebtoken / jjwt 0.12.6)
- Lombok

## Configuração

As credenciais **não** ficam mais hardcoded no `application.properties` — são lidas de variáveis de ambiente (com um valor padrão para rodar local). Antes de subir a aplicação, defina:

| Variável | Descrição | Padrão (dev) |
|---|---|---|
| `DB_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/skychat` |
| `DB_USERNAME` | Usuário do banco | `postgres` |
| `DB_PASSWORD` | Senha do banco | `postgres` |
| `JWT_SECRET` | Chave secreta para assinar os tokens (32+ caracteres) | valor de exemplo — **troque em produção** |
| `JWT_EXPIRATION_MS` | Validade do token em ms | `86400000` (24h) |
| `CORS_ORIGINS` | Origens permitidas, separadas por vírgula | `http://localhost:4200,http://localhost:8100` |

> ⚠️ Nunca commite valores reais dessas variáveis. Use um arquivo `.env` local (fora do Git) ou as configs de ambiente da sua IDE/servidor.

Crie o banco antes de rodar:

```sql
CREATE DATABASE skychat;
```

## Rodando localmente

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Endpoints REST

### Autenticação (públicos)

| Método | Rota | Body | Descrição |
|---|---|---|---|
| POST | `/api/auth/register` | `{ nome, email, senha }` | Cria conta e já devolve o token |
| POST | `/api/auth/login` | `{ email, senha }` | Autentica e devolve o token |

Resposta (`AuthResponse`):
```json
{
  "token": "eyJhbGciOi...",
  "id": 1,
  "nome": "Fulano",
  "email": "fulano@email.com",
  "fotoUrl": null,
  "status": "ONLINE"
}
```

Todas as rotas abaixo exigem o header:
```
Authorization: Bearer <token>
```

### Usuários

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/usuarios/me` | Dados do usuário logado |
| GET | `/api/usuarios/buscar?termo=xxx` | Busca por nome ou e-mail (tela "Nova conversa") |

### Conversas

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/conversas` | Lista as conversas do usuário logado |
| POST | `/api/conversas` | Cria conversa. `{ participantesIds: [2], nomeGrupo: null }` — 1 id = privada, 2+ = grupo |

### Mensagens (histórico)

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/conversas/{conversaId}/mensagens?pagina=0&tamanho=30` | Histórico paginado, mais recentes primeiro |

## Chat em tempo real (WebSocket / STOMP)

- **Endpoint de conexão:** `ws://localhost:8080/ws` (com fallback SockJS)
- **Autenticação:** no frame `CONNECT` do STOMP, envie o header `Authorization: Bearer <token>` (mesmo token do login)
- **Enviar mensagem:** publique em `/app/chat.enviar` com o corpo:
  ```json
  { "conversaId": 5, "conteudo": "opa, tudo bem?" }
  ```
- **Receber mensagens:** inscreva-se em `/topic/conversas/{conversaId}` — toda mensagem nova daquela conversa chega ali em tempo real, para todos os participantes conectados.

### Exemplo rápido no Angular (`@stomp/stompjs` + `sockjs-client`)

```ts
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const client = new Client({
  webSocketFactory: () => new SockJS('http://localhost:8080/ws'),
  connectHeaders: { Authorization: `Bearer ${token}` },
  onConnect: () => {
    client.subscribe(`/topic/conversas/${conversaId}`, (msg) => {
      const mensagem = JSON.parse(msg.body);
      // atualizar a tela do chat
    });
  },
});
client.activate();

// para enviar:
client.publish({
  destination: '/app/chat.enviar',
  body: JSON.stringify({ conversaId, conteudo: 'oi!' }),
});
```

## Estrutura do projeto

```
src/main/java/br/com/sky/chat/
├── ChatApplication.java
├── config/
│   └── SecurityConfig.java
├── controller/
│   ├── AuthController.java
│   ├── UsuarioController.java
│   ├── ConversaController.java
│   └── MensagemController.java
├── dto/
│   ├── LoginRequest.java / RegisterRequest.java / AuthResponse.java
│   ├── UsuarioResponse.java
│   ├── ConversaResponse.java / NovaConversaRequest.java
│   └── MensagemRequest.java / MensagemResponse.java
├── exception/
│   ├── ErroResponse.java
│   └── GlobalExceptionHandler.java
├── model/
│   ├── Usuario.java / StatusLua.java
│   ├── Conversa.java / TipoConversa.java
│   └── Mensagem.java
├── repository/
│   ├── UsuarioRepository.java
│   ├── ConversaRepository.java
│   └── MensagemRepository.java
├── security/
│   ├── JwtService.java
│   ├── CustomUserDetailsService.java
│   └── JwtAuthFilter.java
├── service/
│   ├── AuthService.java
│   ├── ConversaService.java
│   ├── MensagemService.java
│   └── UsuarioAutenticadoService.java
└── websocket/
    ├── WebSocketConfig.java
    ├── JwtHandshakeChannelInterceptor.java
    └── ChatWebSocketController.java
```

## Próximos passos sugeridos

- [ ] Indicador de "digitando..." (evento STOMP separado, ex: `/app/chat.digitando`)
- [ ] Atualizar `StatusLua` do usuário em tempo real (online/ausente) quando conecta/desconecta do WebSocket
- [ ] Upload de foto de perfil e de arquivos no chat
- [ ] Confirmação de leitura (campo `lida` da `Mensagem` já existe, falta a rota/evento para marcar)
- [ ] Testes automatizados dos services e controllers
- [ ] Rate limiting no login para evitar força bruta
