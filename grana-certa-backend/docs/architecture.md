# Arquitetura

O Grana-Certa combina uma API Java/Spring Boot e um aplicativo React Native/Expo. O backend é um **monólito modular inspirado em Clean Architecture**: uma aplicação implantável, organizada em módulos de domínio, com separação entre transporte HTTP, casos de uso e persistência. O frontend se organiza por features e consome a API autenticada.

Essa organização permite acompanhar uma operação financeira sem atravessar uma arquitetura distribuída. Não há promessa de isolamento absoluto entre módulos: eles compartilham banco, configuração e algumas representações. A modularidade é principalmente de pacotes e responsabilidades, não de serviços independentes.

## Organização e responsabilidades

| Área | Responsabilidade predominante |
| --- | --- |
| `modules/*/domain` | Modelos, estados, operações e invariantes; contratos de repositório em vários módulos |
| `modules/*/application` | Commands, casos de uso, Results, serviços e gateways para coordenar operações |
| `infra`, adapters e persistência | Implementações JPA, consultas, mapeamento e integrações externas |
| Web | Controllers, validação dos requests, identidade autenticada e mapeamento de respostas |
| `config/BeanConfig` e `security` | Composição dos casos de uso e configuração transversal |
| `shared` | Precisão monetária, calendário financeiro, paginação e tratamento HTTP de erros |

A nomenclatura e o posicionamento de Web variam entre módulos. Commands e Results separam a aplicação dos DTOs de transporte nos fluxos que adotam esse padrão. Gateways e repositories expressam acesso necessário ao caso de uso; adapters realizam consultas, persistência ou chamadas externas.

O fluxo predominante é:

```mermaid
flowchart LR
    HTTP[Request HTTP] --> Web[Controller e mapper]
    Web --> App[Command e caso de uso]
    App --> Domain[Modelo de domínio]
    App --> Port[Gateway ou repository]
    Port --> Adapter[Adapter e persistência]
    App --> Result[Result]
    Result --> Response[Mapper e response HTTP]
```

O diagrama representa colaboração, não uma regra de imports aplicada a toda classe. Por exemplo, modelos de domínio podem receber Commands de aplicação, e alguns serviços usam projeções localizadas em infraestrutura. Transações Spring também fazem parte da aplicação. São escolhas pragmáticas do código atual.

## Exemplo: criação de uma recorrência

`RecurrenceController` obtém o proprietário do principal autenticado e valida o request. O mapper constrói um `CreateRecurrenceCommand`, com modo isolado `STANDALONE`. `CreateRecurrenceUseCase` valida conta, categoria e idempotência antes de criar a regra.

O cadastro bloqueia a conta e persiste a regra com flush. Se a regra recém-criada está devida na data financeira atual, chama o bean existente `ProcessSingleRecurrenceUseCase`. Esse processador bloqueia a regra, verifica cada par regra/data e cria movimentações `PENDING` ausentes. Examina até 24 ocorrências por chamada, avança o cursor e respeita o término.

Cadastro, materialização e releitura do estado final participam da mesma transação. Uma falha de materialização não vira sucesso parcial. Replays de cadastro retornam antecipadamente, sem consumir outro bloco de histórico. O scheduler continua responsável pelas datas futuras e pelo backlog restante.

O fluxo combinado de movimentação com recorrência é diferente: `CreateTransactionOrchestrator` cria uma movimentação inicial `POSTED` e avança a primeira ocorrência. O cadastro da regra não dispara materialização imediata nesse modo. A diferença preserva o significado da operação e evita uma pendência duplicada.

## Exemplo: simular antes de gastar

O Planning transforma o request em `SimulateSpendingCommand`. `SimulateSpendingUseCase` pede uma fotografia financeira por `FinancialSnapshotGateway`; o adapter combina resumo financeiro e o motor de projeção compartilhado com o Dashboard.

O gasto hipotético é acrescentado na data inicial. A avaliação usa o menor saldo conservador após o gasto e a reserva do perfil, quando configurada. O Result mantém indicadores objetivos e datas, que o frontend apresenta. Essa operação é leitura/simulação: não registra compra, não agenda lançamento e não altera saldo.

Dashboard e Planning usam fronteiras de leitura `REPEATABLE_READ` para evitar respostas compostas por estados incompatíveis de saldo e obrigações durante uma operação concorrente. Isso garante uma visão transacional da consulta, não congela informações entre consultas futuras.

## Persistência e consistência

PostgreSQL é o banco padrão. Flyway versiona o schema, e Hibernate valida sua compatibilidade em vez de gerar alterações automaticamente. O profile H2 é explícito para desenvolvimento descartável; testes também possuem configuração própria. O guard de persistência impede combinações incompatíveis de ambiente.

Modelos de domínio e entidades JPA são separados onde aplicável, com mapeadores MapStruct. Como o domínio pode ser reconstruído pelo mapper, um objeto anterior a outra operação não recebe automaticamente o novo estado persistido: a criação de recorrência, por exemplo, relê a regra antes de responder.

As escritas financeiras usam transações e bloqueios em pontos específicos. Transferências coordenam contas e pernas; budgets serializam a verificação de períodos; confirmação de pendências evita reaplicar saldo; idempotência e constraints protegem operações que possuem esse contrato. Esses mecanismos não devem ser generalizados como uma garantia de idempotência de toda a API.

## Frontend e integrações

No aplicativo, features agrupam telas, hooks, serviços e tipos. Expo Router define rotas; AuthContext e armazenamento de sessão mantêm o token; Axios fornece autenticação e tratamento de expiração/401. Hooks financeiros refazem leituras ao receber foco e tratam carregamento, falha e atualização de dados.

Pluggy/Open Finance é um caminho complementar de obtenção de dados. Existem gateways, adapters, webhooks e mensageria RabbitMQ para essa integração. RabbitMQ não está no caminho de cada lançamento manual. A integração externa permanece em evolução e não é requisito conceitual para usar o núcleo financeiro manual.

## Trade-offs e navegação

Um único backend e banco mantêm operações locais e transações compreensíveis, ao custo de compartilhamento entre módulos. A separação pragmática favorece rastreabilidade sem impor microserviços ou abstrações para cada classe. Dockerfile e compose parcial existem, mas não representam uma plataforma de deployment completa.

Continue pelo [domínio](domain.md), pela [projeção financeira](financial-projection.md) e pela [segurança](security.md). Para execução e testes: [guia local](local-manual-demo.md) e [guia de testes](../src/test/README.md). Evidências e decisões detalhadas ficam no [índice interno](internal/README.md).
