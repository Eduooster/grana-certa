# Testes do backend

Requisitos: JDK 21 e, para testes PostgreSQL, Docker em execução com acesso ao
daemon e às imagens do Docker Hub. Não é necessário PostgreSQL local.

```powershell
# Testes existentes, incluindo os testes com H2; não inicia containers.
.\mvnw.cmd test

# Testes existentes e testes PostgreSQL (*IT), via Failsafe.
.\mvnw.cmd verify

# Somente a infraestrutura PostgreSQL, sem repetir os testes do Surefire.
.\mvnw.cmd -Dtest=NoTests -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=PostgresInfrastructureIT verify
```

As versões das dependências e do Failsafe são gerenciadas pelo Spring Boot.
O driver PostgreSQL e o starter Flyway existentes são reutilizados. O módulo
Flyway PostgreSQL tem escopo `runtime`, para aplicar também as migrations fora
dos testes. As dependências Testcontainers têm escopo `test`.

Novos testes PostgreSQL devem terminar em `IT` e estender
`AbstractPostgresIntegrationTest`. A classe base ativa apenas o profile
`integration` e importa `PostgresTestConfiguration`. O Spring gerencia o ciclo de
vida do container `postgres:17.10-alpine` e fornece a mesma conexão ao DataSource
e ao Flyway por `@ServiceConnection`, com porta aleatória e banco descartável.
O container acompanha o contexto de testes, que pode ser reutilizado pelo cache
do Spring. Não há reuso persistente entre execuções. Sem Docker, o teste falha
explicitamente; não é ignorado nem substituído por H2.

A classe base não impõe `@Transactional` nem limpeza de dados: cada futuro teste
deve definir seu isolamento e suas transações conforme o cenário. Testes que
reutilizam o contexto compartilham o banco. Pluggy e a autoconfiguração RabbitMQ
ficam desabilitados no profile de integração.

## Migrations e compatibilidade

Já existe `src/main/resources/db/migration/V1__add_transaction_purpose.sql`, que
pressupõe tabelas preexistentes. Para inicializar um banco vazio sem alterar essa
migration nem a configuração de produção, o profile de integração executa:

1. `src/test/resources/db/integration-baseline/V0__initial_jpa_schema.sql`;
2. as migrations reais de `classpath:db/migration`: `V1` (purpose), `V2`
   (next_occurrence opcional para recorrências concluídas) e `V4`
   (chave de idempotência e origem da criação da recorrência);
3. `V3__add_transfer_update_at.sql`, exclusiva de integração, adiciona
   `grana_certa_transfer.update_at TIMESTAMP(6)` nullable, sem alterar V0/V1/V2.

O baseline reproduz as 13 entidades JPA, tipos, nulabilidade, precisão,
constraints únicas, checks dos enums e índices declarados. `YearMonthConverter`
persiste `reference_month` como `VARCHAR(255)`. UUIDs são gerados pelo Hibernate;
o identificador de notificações usa identity PostgreSQL. Após o Flyway,
`ddl-auto=validate` valida o schema, sem criar ou atualizar tabelas pelo Hibernate.
O teste verifica o histórico Flyway, checksums, ausência de migrations pendentes,
a conexão com o container e a inicialização da EntityManagerFactory.

As referências representadas apenas por UUIDs escalares preservam o mapeamento
atual, sem acrescentar FKs. A associação JPA entre conexão financeira e
instituição financeira possui FK. Há uma inconsistência preexistente:
`NotificationEntity.userId` é `Long`, mas `UserEntity.id` é `UUID`. O baseline
mantém `user_id BIGINT` em notificações, sem FK incompatível e sem modificar o
domínio. Esse relacionamento precisa ser decidido antes de exigir integridade
referencial para notificações.

Esse baseline é exclusivo dos testes e não resolve o bootstrap de um banco de
produção vazio. Os arquivos e o profile H2 existentes permanecem inalterados.

## Atomicidade e concorrência nas compras de cartão

`CreditCardPurchaseIT` reutiliza a infraestrutura acima e contém quatro testes:

1. Falha real no UPDATE da fatura, por trigger PostgreSQL criado apenas para a
   conta do teste. O trigger rejeita a mudança de zero para R$ 400, após a criação
   da fatura e o consumo do limite em memória. A criação da fatura, a transação e
   os efeitos financeiros devem ser revertidos.
2. Compra de R$ 1.200 com limite de R$ 1.000 e uma fatura OPEN já persistida,
   inicialmente zerada. O teste observa a fatura chegar a R$ 1.200 em memória e
   consulta novamente o banco para confirmar que o total persistido continua zero.
3. Duas compras de R$ 700 com chaves diferentes e limite de R$ 1.000: uma deve
   vencer e a outra deve falhar por limite insuficiente, restando R$ 300.
4. Duas compras idênticas de R$ 400, com a mesma chave e limite de R$ 3.000: uma
   única transação, fatura de R$ 400, limite disponível de R$ 2.600 e respostas
   consistentes para a mesma operação.

```powershell
.\mvnw.cmd -Dtest=NoTests -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=CreditCardPurchaseIT verify
```

Os testes chamam o bean real do Use Case e dependem do seu próprio
`@Transactional`, sem transação externa envolvendo a compra. Fixtures e leituras
de verificação usam transações separadas com novos contextos de persistência.
Cada teste cria usuário e conta exclusivos, removidos ao final junto com suas
faturas/transações e eventuais trigger/função de falha. Os testes não alteram
migrations, código de produção ou a configuração PostgreSQL existente.

Uma observação restrita aos testes delega todas as chamadas aos adapters reais,
sem mocks de repositories. Ela captura as referências de domínio retornadas
pelos adapters para comprovar os efeitos em memória e pausa a primeira thread
somente depois da aquisição real do lock da conta. A segunda thread usa outra
conexão/transação. Antes de liberar a primeira, o teste exige que
`pg_stat_activity` reporte a segunda consulta `SELECT ... FOR UPDATE` aguardando
um lock, com o PID da primeira em `pg_blocking_pids`. Latches, Awaitility,
timeouts SQL, limites nos futures e encerramento dos executores limitam a espera.

A constraint `uk_transaction_account_idempotency_key`, para
`(account_id, idempotency_key)`, existe no baseline e na entidade JPA. O quarto
teste confirma sua presença e definição diretamente em `pg_constraint`.

### Timestamp da resposta idempotente

O cenário de chave repetida identificou originalmente uma inconsistência em
`createdAt`: a factory do domínio gerava um valor e `@CreationTimestamp` gerava
outro na inserção. O adapter já havia convertido a entidade para domínio e o
Use Case montado a primeira resposta antes do flush. A repetição retornava o
valor efetivamente persistido, diferente do primeiro, apesar do mesmo ID e dos
efeitos financeiros aplicados uma única vez.

A correção mantém o domínio como única fonte de geração de `createdAt`:
`TransactionEntity` preserva `@Column(name = "created_at", nullable = false)` sem
`@CreationTimestamp`, e `TransactionRepositoryImpl.save` normaliza o valor mapeado
com `truncatedTo(ChronoUnit.MICROS)` antes de chamar o `save` existente. Isso
compatibiliza a precisão com `TIMESTAMP(6)` e evita uma diferença residual de
nanossegundos ao reler o banco, sem antecipar o flush.

O teste compara diretamente o `createdAt` das duas respostas com o timestamp
persistido, além de comparar todos os campos das respostas e os efeitos
financeiros. Todos os caminhos de criação encontrados no código de produção
(manual, compra de cartão, recorrência, transferência, pagamento de fatura e
importação/eventos externos) persistem por `TransactionRepositoryImpl`.

`updatedAt` também possui atribuições no domínio (pagamento de fatura, importação,
alteração e desativação) e `@UpdateTimestamp` na entidade JPA. Essa duplicidade
preexistente permanece inalterada: `updatedAt` não faz parte da resposta de
criação e sua política de atualização exige uma decisão separada.


## Compromissos do Dashboard

`DashboardIntegrationTest` usa o H2 existente, adapters/repositories reais e uma
data fixa (31/10/2026, com casos específicos em 2027). Somente `LocalDate.now()` é
controlado com Mockito; as consultas, a geração de ocorrências e a confirmação
usam a implementação real. Não depende de Docker.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
.\mvnw.cmd -Dtest=DashboardIntegrationTest test
```

Em ambientes Windows que impedem o attach dinâmico do Mockito, carregar o agente
Byte Buddy já presente nas dependências ao iniciar a JVM de teste:

```powershell
.\mvnw.cmd '-Dtest=DashboardIntegrationTest' '-DargLine=-javaagent:C:\Users\Pichau\.m2\repository\net\bytebuddy\byte-buddy-agent\1.18.11\byte-buddy-agent-1.18.11.jar' test
```

A mesma data de referência determina o fim inclusivo de 30 dias, o mês calendário
da visão mensal e as metas em vigor. Soma e lista usam as mesmas obrigações; o
limite de dez itens é aplicado apenas depois da soma. Os testes cobrem os estados
das faturas, contas inativas, isolamento por usuário, pendências vencidas,
recorrências concluídas, cancelamentos, geração/confirmação, virada do mês e
ajuste dos dias 29/30/31 em fevereiro com recuperação do dia original em março.

Decisões de contabilização:

- O total persistido da fatura é a fonte do compromisso, conforme o pagamento
  integral existente. Não há saldo de pagamento parcial a deduzir.
- Uma ocorrência persistida bloqueia sua projeção pela regra. O scheduler também
  verifica existência sem filtrar `active`; portanto uma ocorrência inativada não
  é reativada pelo Dashboard. Transações sem fatura só somam se forem despesas
  recorrentes ativas e `PENDING`, independentemente do status da recorrência.
- Para ocorrências faturadas, a data e o status da fatura determinam a obrigação:
  fatura elegível soma uma vez; `PAID` já foi liquidada; vencimento após o horizonte
  fica fora, mesmo se a ocorrência foi anterior. Cancelamentos usam o total da
  fatura após a reversão já implementada, sem recriar a ocorrência cancelada.

Limitações preexistentes preservadas:

- Referências de faturas são UUIDs sem FK. Se uma transação apontar para fatura
  inexistente ou de outro usuário, não é possível inferir uma dívida confiável.
  A ocorrência continua materializada, sem recriar uma obrigação pelo valor da
  regra e sem incluir dados de outro usuário. O teste de referência órfã registra
  essa decisão; a origem dos dados precisa corrigir o vínculo.
- Faturas sem `dueDate` não permitem avaliar o horizonte e ficam fora da consulta
  `dueDate <= endDate`.

A conclusão pelo scheduler real também é coberta: `Recurrence.advanceOccurrence()`
já define `nextOccurrence = null` na última geração. O mapeamento JPA e a migration
`V2__allow_completed_recurrence_without_next_occurrence.sql` passam a permitir
esse estado, sem alterar o scheduler nem as regras do domínio. O baseline `V0`
permanece original e a alteração é aplicada pela `V2`. O teste de infraestrutura
PostgreSQL verifica a aplicação das cinco migrations (V0, V1, V2, V3, V4).


Na validação desta alteração, os 29 casos do Dashboard passaram. A execução
completa do Surefire encontrou 18 falhas/erros em `CreateTransactionUseCaseTest`,
`CreateTransferUseCaseTest` e `UpdateTransactionUseCaseTest`, fora do Dashboard
(mocks de consultas anteriores aos métodos com lock, datas inconsistentes e tipo
de exceção esperado divergente). Esses fluxos/testes não foram modificados.

A migration V3 corrige a ausência de `grana_certa_transfer.update_at` no baseline
usado pela integração. Ela fica somente nos recursos de teste e preserva as
migrations anteriores. O repositório não disponibiliza conexão com PostgreSQL de
produção: a existência dessa coluna no banco real não foi verificada e nenhuma
alteração de produção foi inferida a partir da falha do baseline.
