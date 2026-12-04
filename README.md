# spring-boot-estudos

Repositório de estudos de **Spring Boot** com Java, JPA e Oracle. Cada pasta é uma API REST de CRUD completa, organizada em camadas (controller, service, repository e model).

| Projeto | Origem |
|---|---|
| `produtos` | Desenvolvido **guiado**, acompanhando as aulas do curso (FIAP) |
| `habitos` | Refeito **por mim, do zero**, em um tema novo, consultando o projeto `produtos` nas dúvidas. Depois revisado e corrigido (veja "Sobre o processo") |

## Tecnologias

- Java 21 e Maven
- Spring Boot 4.1.2 (Spring Web, Spring Data JPA e Bean Validation)
- Hibernate (ORM)
- Oracle Database 19c

## Estrutura de cada projeto

```
src/main/java/br/com/fiap/<projeto>/
├── controller/   recebe a requisição HTTP e devolve o status (inclui o GlobalExceptionHandler)
├── service/      regras de negócio
├── repository/   acesso ao banco (interface que estende JpaRepository)
└── model/        entidade JPA (@Entity) e dados de entrada (HabitoRequest)
```

## Endpoints do projeto `habitos`

| Verbo | URL | Ação | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/api/habitos` | Cadastra um hábito | 201 | 400 |
| GET | `/api/habitos` | Lista todos | 200 | |
| GET | `/api/habitos/{id}` | Busca por id | 200 | 404 |
| PUT | `/api/habitos/{id}` | Atualiza o hábito do id da URL | 200 | 400, 404 |
| DELETE | `/api/habitos/{id}` | Exclui | 204 | 404 |

Exemplo de corpo do `POST` e do `PUT`:

```json
{
  "nome": "Ler",
  "inicio": "2026-09-18",
  "descricao": "Ler 10 páginas por dia",
  "vezesPorSemana": 5
}
```

### Validação

| Campo | Regra |
|---|---|
| `nome` | obrigatório, até 100 caracteres |
| `descricao` | obrigatória, até 200 caracteres |
| `inicio` | obrigatório, formato `AAAA-MM-DD` |
| `vezesPorSemana` | obrigatório, de 1 a 7 |

Um `id` enviado no corpo é ignorado: no POST o id vem sempre da sequence, e no PUT vale o id da URL.

### Respostas de erro

Os erros seguem o formato ProblemDetail (RFC 9457). Exemplo de `400` para um POST com `{}`:

```json
{
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Um ou mais campos estão inválidos",
  "instance": "/api/habitos",
  "campos": {
    "descricao": "A descrição é obrigatória",
    "inicio": "A data de início é obrigatória",
    "nome": "O nome é obrigatório",
    "vezesPorSemana": "A quantidade de vezes por semana é obrigatória"
  }
}
```

Exemplo de `404` para `GET /api/habitos/999`:

```json
{
  "title": "Hábito não encontrado",
  "status": 404,
  "detail": "Hábito com id 999 não encontrado",
  "instance": "/api/habitos/999"
}
```

O `produtos` segue o mesmo padrão de rotas em `/api/produtos`. A validação e as respostas 400/404 acima são só do `habitos`.

## Como rodar o `habitos`

1. Crie a tabela e a sequence no seu Oracle (veja abaixo).
2. Defina as variáveis de ambiente com os dados de conexão. O `application.properties` está no repositório e lê esses valores, então a senha nunca fica no código:

| Variável | Exemplo |
|---|---|
| `DB_URL` | `jdbc:oracle:thin:@HOST:1521:SID` |
| `DB_USER` | seu usuário |
| `DB_PASSWORD` | sua senha |

No PowerShell (vale só para o terminal aberto):

```powershell
$env:DB_URL="jdbc:oracle:thin:@HOST:1521:SID"
$env:DB_USER="SEU_USUARIO"
$env:DB_PASSWORD="SUA_SENHA"
```

No Bash: `export DB_URL=...` (mesmos nomes). Na IDE, configure as três em *Run Configuration → Environment variables*.

3. Dentro da pasta `habitos/habitos`, execute `.\mvnw.cmd spring-boot:run` (Windows) ou `./mvnw spring-boot:run`. A API sobe em `http://localhost:8080`.

Se aparecer `'url' must start with "jdbc"`, as variáveis não foram definidas no terminal em que você rodou o comando.

O `produtos` ainda usa o `application.properties` local (não versionado), com os dados de conexão escritos no arquivo.

## Banco de dados (habitos)

```sql
CREATE SEQUENCE SEQ_HABITOS START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- CHAR: o limite conta caracteres, igual à validação da API (sem ele, "ç" e "ã" ocupam 2 bytes)
CREATE TABLE tbl_habitos (
    id                   NUMBER             NOT NULL,
    nm_habito            VARCHAR2(100 CHAR) NOT NULL,
    ds_descricao         VARCHAR2(200 CHAR) NOT NULL,
    nr_vezes_por_semana  NUMBER(3)          NOT NULL,
    dt_inicio            DATE               NOT NULL
);

ALTER TABLE tbl_habitos ADD CONSTRAINT pk_habitos PRIMARY KEY (id);
```

## Em andamento

- [x] Retornar **404** quando o id não existe (GET, PUT e DELETE)
- [x] Validação de entrada com Bean Validation (`@Valid`, resposta 400 com os campos inválidos)
- [x] PUT usando o id da URL (antes o id vinha do corpo e podia criar registros duplicados)
- [ ] Testes automatizados

## Sobre o processo

Escrevi a primeira versão do código (controllers, services, repositories e entidades), usando IA como tutora para entender erros e conceitos (leitura de logs, ORA-01400, injeção de dependência).

Depois usei IA para revisar o projeto, que encontrou bugs reais: busca e exclusão de id inexistente respondendo 500 e 204, PUT ignorando o id da URL, POST capaz de sobrescrever registros e nenhuma validação de entrada. As correções foram aplicadas em passos pequenos (injeção por construtor, 404, validação, PUT pelo id da URL), e eu revisei, testei no Insomnia e fiz o commit de cada um.
