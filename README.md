
# spring-boot-estudos

Repositório de estudos de **Spring Boot** com Java, JPA e Oracle. Cada pasta é uma API REST de CRUD completa, organizada em camadas (controller, service, repository e model).

| Projeto | Origem |
|---|---|
| `produtos` | Desenvolvido **guiado**, acompanhando as aulas do curso (FIAP) |
| `habitos` | Refeito **por mim, do zero**, em um tema novo, consultando o projeto `produtos` nas dúvidas |

## Tecnologias

- Java e Maven
- Spring Boot 4.1.2 (Spring Web, Spring Data JPA e Bean Validation)
- Hibernate (ORM)
- Oracle Database 19c

## Estrutura de cada projeto

```
src/main/java/br/com/fiap/<projeto>/
├── controller/   recebe a requisição HTTP e devolve o status
├── service/      regras de negócio
├── repository/   acesso ao banco (interface que estende JpaRepository)
└── model/        entidade JPA (@Entity)
```

## Endpoints do projeto `habitos`

| Verbo | URL | Ação | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/api/habitos` | Cadastra um hábito | 201 | 400 (dados inválidos) |
| GET | `/api/habitos` | Lista todos | 200 | — |
| GET | `/api/habitos/{id}` | Busca por id | 200 | 404 (id não existe) |
| PUT | `/api/habitos/{id}` | Atualiza | 200 | 400 (dados inválidos), 404 (id não existe) |
| DELETE | `/api/habitos/{id}` | Exclui | 204 | 404 (id não existe) |

Nas rotas com `{id}`, um id não numérico (ex.: `/api/habitos/abc`) também responde 400.

Exemplo de corpo do `POST` e do `PUT`. O `id` não vai no corpo (se vier, é ignorado): no `POST` ele é gerado pela sequence e no `PUT` vem da URL.

```json
{
  "nome": "Ler",
  "inicio": "2026-09-18",
  "descricao": "Ler 10 páginas por dia",
  "vezesPorSemana": 5
}
```

Regras de validação do corpo:

| Campo | Regra |
|---|---|
| `nome` | obrigatório, até 100 caracteres |
| `descricao` | obrigatório, até 200 caracteres |
| `inicio` | obrigatório, no formato `AAAA-MM-DD` |
| `vezesPorSemana` | obrigatório, de 1 a 7 |

Os erros de validação (400) e de id inexistente (404) seguem o formato ProblemDetail (RFC 9457). Exemplo de 400, com cada campo inválido e o motivo:

```json
{
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Um ou mais campos estão inválidos",
  "instance": "/api/habitos",
  "campos": {
    "nome": "O nome é obrigatório",
    "vezesPorSemana": "A quantidade de vezes por semana deve ser no máximo 7"
  }
}
```

Exemplo de 404:

```json
{
  "title": "Hábito não encontrado",
  "status": 404,
  "detail": "Hábito com id 99 não encontrado",
  "instance": "/api/habitos/99"
}
```

O `produtos` usa as mesmas rotas, em `/api/produtos`. A validação e as respostas 400/404 acima são só do `habitos`.

## Como rodar

1. Crie a tabela e a sequence no seu Oracle (veja abaixo).
2. Configure a conexão com o banco, como descrito para cada projeto logo a seguir.
3. Dentro da pasta do projeto, execute `./mvnw spring-boot:run` (no Windows, `mvnw.cmd spring-boot:run`). A API sobe em `http://localhost:8080`.

### Conexão do `habitos`: variáveis de ambiente

O `application.properties` do `habitos` já vem no repositório e lê as credenciais de três variáveis de ambiente:

| Variável | Exemplo |
|---|---|
| `DB_URL` | `jdbc:oracle:thin:@HOST:1521:SID` |
| `DB_USER` | `SEU_USUARIO` |
| `DB_PASSWORD` | `SUA_SENHA` |

No PowerShell (vale só para o terminal aberto):

```powershell
$env:DB_URL = "jdbc:oracle:thin:@HOST:1521:SID"
$env:DB_USER = "SEU_USUARIO"
$env:DB_PASSWORD = "SUA_SENHA"
.\mvnw.cmd spring-boot:run
```

No Bash:

```bash
export DB_URL="jdbc:oracle:thin:@HOST:1521:SID"
export DB_USER="SEU_USUARIO"
export DB_PASSWORD="SUA_SENHA"
./mvnw spring-boot:run
```

Para rodar pela IDE, cadastre as mesmas variáveis na configuração de execução. Se a aplicação falhar ao subir com `'url' must start with "jdbc"`, a `DB_URL` não está definida.

### Conexão do `produtos`: arquivo local

Em `src/main/resources/`, crie o arquivo `application.properties`. Ele **não vem no repositório**, pois contém credenciais:

```properties
spring.application.name=produtos
spring.datasource.url=jdbc:oracle:thin:@HOST:1521:SID
spring.datasource.username=SEU_USUARIO
spring.datasource.password=SUA_SENHA
spring.jpa.show-sql=true
```

## Banco de dados (habitos)

```sql
CREATE SEQUENCE SEQ_HABITOS START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- CHAR: o limite conta caracteres, como a validação da API; sem ele conta bytes, e "ç" ou "ã" ocupam 2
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
- [ ] Testes automatizados

## Sobre o processo

Escrevi o código dos controllers, services, repositories e entidades. Usei IA como tutora para entender erros e conceitos (leitura de logs, ORA-01400, injeção de dependência), e não para gerar o código pronto.
