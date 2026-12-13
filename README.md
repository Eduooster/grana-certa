# Grana-Certa

O Grana-Certa é um aplicativo de finanças pessoais para acompanhar dinheiro contabilizado, compromissos conhecidos e o impacto de um gasto **antes de realizá-lo**. É um projeto pessoal de portfólio, com backend Java e aplicativo React Native/Expo.

Olhar apenas o saldo pode esconder despesas que ainda vão vencer. A proposta é combinar dinheiro entrando, dinheiro saindo e dinheiro comprometido, mantendo clara a diferença entre registro financeiro e projeção.

## Como interpreta dinheiro

O **saldo atual** reúne contas bancárias e carteiras consideradas; limite de cartão não é dinheiro disponível. O **comprometido** representa obrigações elegíveis até o horizonte. O **estimado** desconta esses compromissos do saldo atual, sem adicionar receitas futuras nem descontar a reserva de segurança.

Em outra leitura, o fluxo projetado também considera receitas esperadas e a ordem dos eventos. O Planning permite perguntar: “se eu gastar este valor agora, qual será o menor saldo previsto?”. Simular não registra nem agenda uma compra.

A janela vai de hoje até hoje +30 dias, incluindo ambas as datas. Obrigações posteriores ficam fora até entrarem no período. Os resultados dependem das informações conhecidas e não garantem dinheiro livre para gastar. Veja a [projeção financeira](grana-certa-backend/docs/financial-projection.md).

## Funcionalidades do MVP manual

- Cadastro/login, sessão autenticada e identificação do usuário.
- Contas BANK/WALLET/CREDIT, receitas/despesas, transferências e categorias.
- Recorrências separadas de suas ocorrências pendentes, com confirmação manual e gestão da regra.
- Cartões, consulta de faturas e pagamento integral.
- Orçamentos por categoria/período e perfil financeiro com reserva de segurança.
- Home com resumo financeiro e fluxo cronológico; Planning com simulação de gasto e avaliação de margem.

## Demonstração

As imagens serão incluídas a partir de execuções reais. Espaços editoriais previstos:

| Tela | O que mostrar |
| --- | --- |
| Home | Saldo, compromissos e período da projeção |
| Planejamento | Impacto de gasto hipotético e menor saldo |
| Movimentações | Registros contabilizados e pendentes |
| Fatura | Consulta e jornada de pagamento integral |

O [roteiro local](grana-certa-backend/docs/local-manual-demo.md) permite explorar essas jornadas. Não há screenshots fictícias nem imagens ainda inexistentes vinculadas nesta página.

## Arquitetura e stack

O backend é um **monólito modular inspirado em Clean Architecture**, com módulos de domínio, casos de uso, gateways/repositories e adapters. O padrão Command → UseCase → Result separa aplicação e transporte HTTP nos fluxos que o adotam. A organização é pragmática, sem isolamento absoluto de camadas. O aplicativo organiza telas, hooks e serviços por features.

| Área | Tecnologias principais |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring Security/JWT, Spring Data JPA/Hibernate, Bean Validation, MapStruct, Maven |
| Dados | PostgreSQL, Flyway; H2 explícito para desenvolvimento/testes |
| App | React Native, Expo, Expo Router, TypeScript, NativeWind e Axios |
| Testes | JUnit, Mockito, Spring, Testcontainers/PostgreSQL; Node test e harness TypeScript no frontend |
| Integração complementar | Pluggy/Open Finance e RabbitMQ para o caminho externo, em evolução |

Detalhes em [arquitetura](grana-certa-backend/docs/architecture.md) e [domínio](grana-certa-backend/docs/domain.md).

## Decisões de engenharia

- Motor cronológico compartilhado entre Dashboard e Planning, com mínimo conservador e tratamento de compromissos vencidos.
- Transações, locks pessimistas e idempotência em operações específicas, para evitar efeitos financeiros repetidos.
- Recorrência como regra separada da movimentação materializada, com deduplicação e processamento limitado por chamada.
- Ownership verificado para recursos financeiros, sem acesso automático a terceiros por possuir role ADMIN.
- Leituras financeiras consistentes e testes PostgreSQL de integração, concorrência, rollback e migrations.

## Executando localmente

Pré-requisitos: JDK 21, Node 22/npm e PostgreSQL próprio. Docker é necessário para integrações Testcontainers; pode fornecer o banco local, mas ainda não existe uma stack compose completa de API, banco e app.

Na pasta `grana-certa-backend`, forneça `DB_URL` no formato JDBC PostgreSQL, `DB_USERNAME`, `DB_PASSWORD` e `JWT_SECRET` ao processo. O segredo JWT precisa de pelo menos 32 bytes UTF-8. Não há carregamento automático de `.env` no backend.

Para a jornada manual, com as variáveis já configuradas, em PowerShell:

```powershell
cd grana-certa-backend
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.arguments=--integration.pluggy.enabled=false --spring.autoconfigure.exclude=org.springframework.boot.amqp.autoconfigure.RabbitAutoConfiguration'
```

Em outro terminal, a partir da raiz comum:

```powershell
cd mobile
npm ci
$env:EXPO_PUBLIC_API_URL = 'http://localhost:8080'
npm run web -- --port 8081
```

`EXPO_PUBLIC_API_URL` não inclui `/api/v1`; o cliente acrescenta esse prefixo. Para dispositivo físico, localhost é o próprio dispositivo: use o endereço acessível da máquina da API e configure rede/origem conforme o ambiente. Os comandos descrevem o setup atual; não representam instalação limpa reexecutada nesta rodada documental.

O [README do backend](grana-certa-backend/README.md) e o [guia local](grana-certa-backend/docs/local-manual-demo.md) detalham banco, profiles, migrations e opções de execução. Swagger local: [interface da API](http://localhost:8080/swagger-ui/index.html).

## Testes e documentação

No backend, `./mvnw test` executa os testes padrão; `./mvnw verify` inclui integrações PostgreSQL via Failsafe e requer Docker. No Windows, use `mvnw.cmd`. Há testes unitários, de persistência, segurança, concorrência e rollback; não se usa uma contagem histórica como garantia de qualidade atual.

No frontend, um exemplo focado é `node --test src/features/home/__tests__/projection.test.cjs`, executado em `mobile`. Typecheck: `npx tsc --noEmit`; lint: `npm run lint`. Veja o [guia de testes backend](grana-certa-backend/src/test/README.md).

| Documento | Conteúdo |
| --- | --- |
| [Arquitetura](grana-certa-backend/docs/architecture.md) | Camadas, fluxos e persistência |
| [Domínio](grana-certa-backend/docs/domain.md) | Entidades, relações e invariantes |
| [Projeção financeira](grana-certa-backend/docs/financial-projection.md) | Indicadores, horizonte e simulação |
| [Segurança](grana-certa-backend/docs/security.md) | Autenticação, ownership e limites |
| [Histórico técnico](grana-certa-backend/docs/internal/README.md) | Auditorias, assessments e decisões datadas |

## Status

O MVP manual está implementado. Open Finance é complementar e continua em evolução; não há declaração de integração bancária completa ou homologação pública. Reports e notificações não são apresentados como jornadas completas. Deployment, CI/CD, cloud e observabilidade operacional serão etapas posteriores. O Dockerfile da API e o compose parcial existente não equivalem a uma infraestrutura de produção validada.
