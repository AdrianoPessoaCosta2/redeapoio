# Rede de Apoio Comunitário — backend (monolito funcional)

Backend simples e funcional em Java 21 + Spring Boot 3 + PostgreSQL, totalmente
dockerizado, com APIs REST para cadastrar pacientes, ajudadores, e simular o
ciclo básico de uma solicitação de ajuda (criar → aceitar → concluir).

Este é o primeiro marco funcional. As regras completas do documento de visão
(níveis de confiança, categorias detalhadas, chat, avaliações, etc.) ficam
para as próximas iterações.

## Requisitos

- Docker e Docker Compose instalados. Nada mais precisa estar na sua máquina

## Como rodar

```bash
docker compose up --build
```

- API disponível em `http://localhost:8080`
- Postgres exposto em `localhost:5432` (usuário/senha/banco: `redeapoio`)

Para derrubar tudo:

```bash
docker compose down
```

Para derrubar e apagar também os dados do banco:

```bash
docker compose down -v
```

## Endpoints

### Pacientes

```bash
# Cadastrar
curl -X POST http://localhost:8080/api/pacientes \
  -H "Content-Type: application/json" \
  -d '{
    "nomeCompleto": "Maria da Silva",
    "cpf": "12345678900",
    "dataNascimento": "1950-04-12",
    "telefone": "11999990000",
    "endereco": "Rua das Flores, 123 - São Paulo/SP"
  }'

# Listar
curl http://localhost:8080/api/pacientes

# Buscar por id
curl http://localhost:8080/api/pacientes/1
```

### Ajudadores

```bash
# Cadastrar
curl -X POST http://localhost:8080/api/ajudadores \
  -H "Content-Type: application/json" \
  -d '{
    "nomeCompleto": "João Souza",
    "cpf": "98765432100",
    "dataNascimento": "1990-08-20",
    "telefone": "11988887777",
    "endereco": "Av. Central, 456 - São Paulo/SP",
    "disponibilidade": "Sábados e domingos, período da tarde"
  }'

# Listar
curl http://localhost:8080/api/ajudadores

# Buscar por id
curl http://localhost:8080/api/ajudadores/1
```

### Solicitações de ajuda (missões)

```bash
# Criar solicitação (pacienteId precisa existir)
curl -X POST http://localhost:8080/api/solicitacoes \
  -H "Content-Type: application/json" \
  -d '{
    "pacienteId": 1,
    "titulo": "Buscar remédio na farmácia",
    "descricao": "Preciso que alguém retire um remédio na farmácia perto de casa",
    "categoria": "Compras e Recados",
    "urgencia": "HOJE"
  }'

# Listar todas
curl http://localhost:8080/api/solicitacoes

# Listar por status (CRIADA, ACEITA, CONCLUIDA, CANCELADA)
curl "http://localhost:8080/api/solicitacoes?status=CRIADA"

# Ajudador aceita a solicitação (ajudadorId precisa existir)
curl -X POST http://localhost:8080/api/solicitacoes/1/aceitar \
  -H "Content-Type: application/json" \
  -d '{"ajudadorId": 1}'

# Concluir (só funciona se estiver ACEITA)
curl -X POST http://localhost:8080/api/solicitacoes/1/concluir

# Cancelar
curl -X POST http://localhost:8080/api/solicitacoes/1/cancelar
```

## Estrutura do projeto

```
src/main/java/com/redeapoio/
├── RedeApoioApplication.java     # classe principal
├── model/                        # entidades JPA (Paciente, Ajudador, SolicitacaoAjuda)
├── repository/                   # Spring Data JPA repositories
├── controller/                   # controllers REST
├── dto/                          # records de request, com validação
└── exception/                    # exceções de negócio + handler global
```

O schema do banco é criado/atualizado automaticamente pelo Hibernate
(`ddl-auto: update`) — não há migrations (Flyway/Liquibase) nesta primeira
versão.

## Próximos passos

- Autenticação (e-mail/senha + Google OAuth)
- Perfil único (unificar paciente/ajudador em uma única conta, como no
  documento de visão)
- Migrations com Flyway
- Testes automatizados
- Separar em microsserviços conforme a arquitetura já discutida
