# Idempotência no cadastro de recorrências

`POST /api/v1/recurrence` exige `idempotencyKey` (UUID) no JSON. Mantém HTTP 201
e passa a retornar `CreateRecurrenceResult`, incluindo o identificador da regra e
a chave. O reenvio com os mesmos dados retorna o mesmo identificador e o estado
atual da regra, sem persistir alterações. Dados diferentes retornam HTTP 409 com
`code=IDEMPOTENCY_CONFLICT`, pelo handler existente.

## Escopo e comparação

A chave é única por `(user_id, idempotency_key)`, inclusive entre contas
diferentes do mesmo usuário. Usuários diferentes podem usar a mesma chave;
regras semelhantes com chaves diferentes continuam permitidas.

A comparação inclui conta, categoria, tipo, valor (`BigDecimal.compareTo`),
descrição, frequência, intervalo, início e fim. Status, próxima ocorrência e
datas de processamento não fazem parte da comparação e nunca são reiniciados
por um reenvio. A busca de reenvio acontece antes das validações de conta e
categoria ativas, preservando o retorno da regra já cadastrada.

Chave e origem são imutáveis no domínio e não atualizáveis pelo mapeamento JPA.
`creation_mode` distingue `STANDALONE` de `WITH_INITIAL_TRANSACTION`. Reutilizar
uma chave entre esses dois fluxos produz 409, mesmo com parâmetros semelhantes.
O escopo de transações manuais continua sendo o existente, por conta e chave.

## Concorrência e fluxo combinado

Novos cadastros bloqueiam a conta com o mesmo método usado pelo orquestrador e
repetem a consulta após o lock. Requisições idênticas concorrentes para a mesma
conta retornam a mesma regra. Para contas diferentes, a restrição única protege
o escopo do usuário. A persistência faz flush e traduz apenas violações dessa
restrição para conflito de idempotência; propaga o erro e reverte a transação,
sem consultar uma transação PostgreSQL abortada.

`CreateTransactionOrchestrator` continua em uma única transação com a criação da
regra, a primeira movimentação POSTED, seus efeitos financeiros e o avanço da
ocorrência. Sua consulta da transação por conta e chave continua antes da criação
da regra. O command agora propaga a chave e a origem combinada.

Se uma regra com a chave já existe e a transação inicial não foi encontrada,
`CreateRecurrenceUseCase` rejeita o fluxo combinado. Ele nunca empresta uma regra
existente para criar outra movimentação inicial. Os reenvios combinados válidos
retornam exclusivamente pela transação original, sem novo débito nem avanço.

## Migração

Aplicar `V4__add_recurrence_idempotency.sql` antes de disponibilizar o novo
contrato. As duas colunas são nullable para preservar registros antigos; não há
geração retroativa de chaves nem inferência da origem. A restrição PostgreSQL
permite múltiplos registros antigos com chave nula. Reenvios combinados antigos
continuam ancorados na chave já registrada na transação inicial.

O módulo Flyway PostgreSQL está disponível em runtime. A configuração padrão do
repositório desativa Flyway e usa H2/ddl-auto; no ambiente PostgreSQL é necessário
habilitar Flyway com a configuração de conexão apropriada ou aplicar a migration
pelo processo de implantação existente. Não depender de ddl-auto em produção.
O baseline V0 e a migration V3 de transferência continuam exclusivos dos testes.

## Verificação realizada

Nenhuma classe ou cenário de teste novo foi adicionado. Foram ajustados os dados
de entrada do teste existente de endpoints e a lista de migrations esperadas
pelo teste de infraestrutura existente.

- Compilação e empacotamento com Java 21: sucesso.
- Execução isolada dos testes existentes: 31 do Dashboard e um de persistência
  passaram; dos 31 de endpoints, 26 passaram e cinco de cancelamento falharam
  por expectativas/mocks incompatíveis com o use case de cancelamento atual,
  que não foi alterado.
- `PostgresInfrastructureIT`: passou com PostgreSQL 17, Flyway V0/V1/V2/V3/V4 e
  validação Hibernate do schema.
- A suíte completa não compila por imports antigos de use cases de transação
  em classes de teste; essa falha também ocorreu antes da implementação.
- A execução isolada usou um POM temporário em `target`, para compilar somente
  os testes existentes pertinentes sem alterar os testes de outros módulos.

Conferências manuais por HTTP e SQL em uma instância local com PostgreSQL 17
descartável, sem acesso a dados de produção:

| Cenário | Resultado observado |
| --- | --- |
| Chave ausente / cadastro novo | 400 / 201 |
| Mesma chave e dados; valor 10 e 10.00 | 201, mesmo identificador |
| Mesma chave e dados diferentes | 409 |
| Mesmos dados e chave diferente | Nova regra permitida |
| Duas chamadas independentes concorrentes na mesma conta | Mesmo identificador, uma regra |
| Mesma chave concorrente em contas diferentes | Uma regra; uma resposta 201 e outra 409; violação única real provocada com atraso em trigger |
| Criação combinada e reenvio | Uma regra, uma transação POSTED, próximo vencimento avançado uma vez e um débito |
| Duas chamadas combinadas concorrentes | Mesma transação, um débito e um avanço |
| Reutilização da chave entre fluxos | 409 nos dois sentidos |
| Falha forçada no INSERT da primeira transação | Nenhuma regra/transação parcial e saldo revertido |
| Reenvio após cancelar a regra independente ou combinada | Mesmo identificador; regra INACTIVE e próxima ocorrência nula |
| Reenvio com próxima ocorrência já avançada | Data preservada; estado de processamento preparado por SQL |

O scheduler real foi exercitado pelos testes existentes do Dashboard. O cenário
de reenvio após processamento foi conferido manualmente com estado preparado
por SQL, sem uma nova automação de teste. A falha de INSERT forçada foi exposta
como HTTP 403 pela configuração atual de erro/segurança da aplicação; o rollback
foi confirmado diretamente no PostgreSQL. Esse tratamento genérico de erro não
foi alterado nesta implementação. Os recursos locais descartáveis são encerrados
após a verificação.
