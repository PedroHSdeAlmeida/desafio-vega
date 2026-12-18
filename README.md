# Armazém de Ingredientes

API RESTful em Java 21, Spring Boot, Spring Data JPA e MySQL para controlar o estoque dos cinco compartimentos C1 a C5 de uma fábrica de alimentos.

## Executar com Docker Compose

Pré-requisito Docker com Compose. No diretório do projeto, execute:

```bash
docker compose up --build -d
docker compose logs -f api
```

- API e descoberta HATEOAS em [http://localhost:8080/](http://localhost:8080/)
- Swagger UI em [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI JSON em [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- phpMyAdmin em [http://localhost:8081](http://localhost:8081). Servidor `db`, usuário `armazem`, senha padrão `armazem` e banco `armazem`.

O MySQL usa volume persistente e healthcheck. O Flyway cria as tabelas, índices, restrições e os cinco compartimentos automaticamente. As variáveis opcionais `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD` e `ARMAZEM_TIMEZONE` podem ser configuradas em um arquivo `.env` local. Os valores padrão são destinados ao desenvolvimento.

Para parar os serviços, execute `docker compose down`. O estoque e o histórico permanecem no volume.

## Endpoints

| Método | Caminho | Descrição |
|---|---|---|
| GET | / | Descobrir os recursos e ações disponíveis |
| POST | /ingredientes | Cadastrar ingrediente e registrar entrada inicial |
| GET | /ingredientes | Listar ingredientes cadastrados |
| GET | /ingredientes/{id} | Consultar saldo individual |
| POST | /ingredientes/{id}/entradas | Repor estoque de ingrediente cadastrado |
| POST | /ingredientes/{id}/saidas | Registrar retirada ou venda |
| GET | /ingredientes/volume | Total armazenado por tipo, incluindo tipos com saldo zero |
| GET | /compartimentos | Listar C1 a C5 |
| GET | /compartimentos/{id} | Consultar compartimento e espaços disponíveis |
| GET | /compartimentos/disponiveis?tipo=SECO&quantidade=100 | Consultar compartimentos que aceitam a entrada |
| GET | /compartimentos/disponiveis-para-venda?tipo=SECO | Consultar compartimentos com saldo do tipo |
| GET | /historico?sortBy=date&order=desc | Listar histórico ordenado |
| GET | /historico/{id} | Consultar movimentação individual |

O histórico permite `sortBy=date` (padrão) ou `sortBy=compartimento` e `order=asc|desc` (padrão `desc`). A ordenação inclui um critério secundário e o UUID para desempate.

### Fluxo de exemplo

Consulte os compartimentos disponíveis e selecione seu `id`. Os UUIDs dos compartimentos são criados pelo Flyway. O ID de C1 termina em `0001`.

**POST /ingredientes**

```json
{
  "nome": "Farinha de Trigo",
  "tipo": "SECO",
  "quantidade": 400.000,
  "compartimentoId": "00000000-0000-0000-0000-000000000001",
  "responsavel": "Pedro"
}
```

Use o `id` retornado ou siga o link `registrar-saida` para enviar uma retirada.

**POST /ingredientes/{id}/saidas**

```json
{
  "quantidade": 150.125,
  "responsavel": "Ana"
}
```

O mesmo formato atende ao endpoint de entrada para um ingrediente existente. O cadastro cria uma nova posição de estoque, mesmo que já exista um ingrediente com o mesmo nome. Para aumentar a quantidade de uma posição existente, use `entradas` com seu UUID.

A API usa os tipos canônicos `SECO`, `LIQUIDO` e `REFRIGERADO`. As formas plurais exemplificadas no PDF também são aceitas na entrada.

As criações retornam HTTP 201 e cabeçalho `Location` para o recurso criado. Consultas retornam 200. Dados ou regras inválidos retornam 400. Recursos inexistentes retornam 404. Conflito de aquisição de lock retorna 409. Os erros seguem o formato Problem Details (`application/problem+json`).

A API segue os quatro níveis do modelo de maturidade de Richardson. Usa recursos com URLs próprias, semântica dos métodos HTTP, status, cabeçalhos e hipermídia HAL (`application/hal+json`). Respostas individuais incluem `_links`, e coleções incluem `_embedded` com os recursos e seus links. O cliente pode descobrir os endpoints pelo recurso raiz, navegar entre ingredientes, compartimentos e histórico e seguir os links de entrada e saída via POST.

## Regras e decisões

| Tipo | Capacidade máxima por compartimento |
|---|---:|
| SECO | 600 kg |
| LIQUIDO | 500 L |
| REFRIGERADO | 400 kg |

- A capacidade considera a soma dos saldos de todos os ingredientes de um compartimento.
- Cada compartimento aceita um único tipo por vez. Após zerar o estoque, o compartimento pode receber outro tipo a partir do dia seguinte, no fuso de São Paulo configurável.
- Quantidades são `BigDecimal` mapeadas para `DECIMAL(12,3)`, com mínima precisão de 0,001 kg/L (1 g ou 1 mL). Isso evita erros de arredondamento de ponto flutuante.
- Datas são `Instant` em Java e `DATETIME(6)` UTC no MySQL. A regra de virada do dia usa o fuso do armazém. O horário é atribuído pelo servidor.
- UUIDs em `VARCHAR(36)` permitem identificar os recursos e facilitam inspeção no phpMyAdmin.
- Ingredientes com saldo zero permanecem cadastrados para preservar as referências do histórico.

## Arquitetura

- `controller` — recursos HTTP, DTOs validados e status.
- `dto` — contratos de entrada e resposta.
- `service` — regras de negócio, agregações e transações.
- `entity` e `repository` — modelo persistente e consultas JPA.
- `hypermedia` — links HAL e representação de coleções.
- `exception` — tratamento centralizado de erros.
- `config` — timezone e metadados OpenAPI.

O banco possui três tabelas, `compartimentos` (último tipo e horário), `ingredientes` (saldo e FK para compartimento) e `movimentacoes` (FKs, tipo, operação, quantidade, data e responsável). Todas as alterações de estoque adquirem um lock pessimista de escrita (`SELECT FOR UPDATE`) na linha do compartimento antes de consultar o saldo. O isolamento READ COMMITTED garante que a leitura após o lock veja as alterações já confirmadas. A atualização do saldo, o estado do compartimento e o registro do histórico ocorrem na mesma transação. As consultas agregam quantidades no banco, com índices por compartimento, tipo e data.

## Testes

Com Java 21 ou superior e Docker em execução:

```bash
./mvnw test
```

No Windows, use `mvnw.cmd test`.

Os testes unitários validam capacidade, compatibilidade dos tipos, virada do dia, saldo, registro do histórico e ordem de aquisição do lock. Os testes de ponta a ponta iniciam a aplicação em uma porta aleatória com MySQL 8.4 via Testcontainers e exercitam o HTTP real, migrações, validações, HATEOAS e corridas entre entradas e saídas concorrentes. Eles são ignorados quando o Docker está indisponível.

Para rodar somente os testes unitários:

```bash
./mvnw -Dtest=PoliticaArmazenamentoTest,EstoqueServiceTest test
```
