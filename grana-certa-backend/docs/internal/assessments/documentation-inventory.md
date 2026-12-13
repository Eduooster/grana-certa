# Inventário e auditoria documental do Grana-Certa

> Registro técnico preservado da etapa em que foi escrito. Diagnósticos e resultados são datados; para o funcionamento atual, consulte a [documentação pública](../../architecture.md).

13/12/2026. Rodada exclusivamente documental. Única alteração: criação deste arquivo. Não foram executados testes, aplicação, builds, containers ou auditorias funcionais/de segurança adicionais. READMEs, código, testes, configuração e documentos anteriores foram preservados.

## 1. Resumo executivo

O material existente é suficiente para produzir documentação pública concisa, mas está distribuído por registros de implementação, correções e homologação. Não é adequado publicar essa coleção como narrativa principal sem seleção e atualização temporal.

Há dois pontos de entrada distintos: `../README.md` apresenta o produto; `README.md` do backend apresenta ambientes e execução. O workspace mobile não tem README na raiz. Existem dois READMEs internos de features. O inventário ao final inclui os documentos Markdown próprios encontrados nos dois workspaces e na raiz comum; exclui dependências, artefatos de build e metadados de ferramentas. Não foram encontrados ADRs em diretório dedicado. Este próprio relatório não é contado como documento de origem.

**Prioridade aplicada:** implementação → testes → configuração/migrations → documentação recente compatível → histórico. A leitura confirma existência de mecanismos, não certifica funcionamento atual de todos eles. Resultados de execução citados nos documentos permanecem evidências datadas, não resultados reproduzidos nesta rodada.

Recomendação: manter o foco público no MVP manual e na projeção usada pelo Planning; expor integrações e operação como escopos separados. Evitar transformar “apto com ressalvas em demonstração local” em “pronto para produção”.

## 2. Estado e classificação da documentação

As categorias indicam o destino editorial recomendado, não uma nota de qualidade. PUBLIC-CORE identifica fonte direta da apresentação; PUBLIC-SOURCE fornece insumo detalhado; INTERNAL-AUDIT guarda evidência; INTERNAL-DECISION registra escolhas; HISTORICAL descreve etapa superada; OBSOLETE não deve orientar execução atual; UNCERTAIN exige confirmação adicional.

Classificar uma auditoria como histórica não invalida suas evidências originais. Um documento pode ter categoria principal e trechos obsoletos; isso aparece na coluna de validade. As estimativas de tamanho usam linhas e KiB dos arquivos, sem sugerir metas de escrita por número de linhas. “Conferência parcial” significa que o tema foi comparado com referências atuais relevantes, sem reauditar cada afirmação.

## 3. READMEs: produto e entrada técnica

### Raiz comum: `../README.md`

Para recrutador, em 30 segundos é possível entender o produto e a pergunta “posso gastar?”. Começa pelo problema e não pela stack. O texto descreve saldo versus compromissos e a simulação antes de gastar. É curto e acessível, mas repete a motivação em Sobre/Problema/Proposta. As funcionalidades são amplas e não distinguem bem o implementado, limitações e planejamento.

Para desenvolvedor faltam stack, limites do MVP, links para backend/mobile, arquitetura resumida, execução, testes e navegação técnica. Não há arquitetura exagerada: ela praticamente não aparece. Também não há tecnologias inexistentes anunciadas, pois a stack não é listada. “Quanto permanece disponível” e “gastos planejados” precisam ser delimitados: estimado não garante disponibilidade; simular gasto não significa persistir plano/agendamento. Referências a parcelas no problema não comprovam um fluxo completo de compra parcelada no aplicativo. Não se deve inferir essa feature da descrição do problema.

Não há excesso de detalhes internos nesse README. Falta evidência visual real, engenharia e status verificável. O melhor ajuste futuro é condensar repetição e completar a entrada técnica, sem substituir o produto por auditorias.

### Backend: `README.md`

É um guia operacional útil e relativamente curto. Explica JDK 21, Maven Wrapper, PostgreSQL explícito, H2 opcional, segredos por ambiente, ausência de carregamento automático de `.env`, Flyway/validate e Dockerfile/compose limitados. Há links para execução local, testes e histórico. Para recrutador, o produto não está explicado: começa pelo ambiente e histórico P2. Para desenvolvedor backend, a orientação local é substancialmente mais útil que a raiz comum.

Há espaço excessivo de apresentação para H2, baseline e correções históricas; parte disso deve continuar em guias aprofundados. Os comandos não foram reexecutados nesta rodada. O Dockerfile existe, mas sua presença não comprova build reproduzível em qualquer ambiente nem deployment. O README não anuncia cloud/CI/CD prontos, o que deve ser preservado. Os testes são apresentados com comandos úteis; detalhes de matriz, números datados e incidentes pertencem ao README de testes/relatórios.

### Mobile e READMEs internos

Não há README mobile de entrada. O README de conexão bancária explica um fluxo técnico existente, mas não comprova integração externa estabilizada. O README de perfil financeiro está materialmente obsoleto em endpoints e persistência de reserva; precisa de atualização futura antes de orientar desenvolvedores.

## 4. Estado técnico real

| Área | Confirmado no workspace | Limite para apresentação |
| --- | --- | --- |
| Backend | Java 21; Spring Boot 4.1.1 no parent; MVC, Security, Data JPA/Hibernate, Validation; Auth0 java-jwt 4.2.1; MapStruct 1.5.5.Final; Maven Wrapper; springdoc; Lombok | Versões são declarações do build, não auditoria de compatibilidade/CVEs. WebFlux também é dependência, mas o servidor principal é MVC; não anunciar backend reativo. |
| Persistência | PostgreSQL padrão via ambiente, Flyway V0–V15 (SQL e Java), Hibernate validate; guard de ambiente; H2 explícito para desenvolvimento/testes | Não anunciar H2 como banco padrão nem schema update como estratégia PostgreSQL. |
| Modularização | Pacotes `modules/<feature>` com domínio, aplicação, adapters/persistência e HTTP; composição em `config/BeanConfig` | Monólito organizado por módulos/pacotes, sem garantia de isolamento estrito via build/JPMS/Spring Modulith. |
| Clean Architecture | Commands, casos de uso, Results, repositories/gateways e adapters separados do HTTP em fluxos reais | Não é independência completa: domínio Recurrence importa CreateRecurrenceCommand; FinancialSummaryService usa projeções de `infra`; aplicação usa transações Spring. Descrever inspiração/separação de responsabilidades, não conformidade absoluta. |
| Mensageria | Spring AMQP, RabbitTemplate, configuração, publisher e consumer de webhooks Pluggy | Integração externa, não fundamento de todos os fluxos manuais. Não anunciar toda operação financeira como assíncrona/event-driven. |
| Docker | Dockerfile multistage Maven/JDK21 → JRE21 e `java -jar`; compose com RabbitMQ | Não há stack compose completa API + PostgreSQL + app; build da imagem não foi realizado aqui. |
| Testes backend | JUnit, Mockito, testes JPA H2, Spring/PostgreSQL Testcontainers, migrations, concorrência e rollback; Failsafe para IT | Contagens históricas não são total atual certificado. Nenhuma suíte executada nesta rodada. |
| Frontend | React Native 0.88.1, Expo ~58.0.22, Expo Router, React 19.3.0, TypeScript ~6.0.3, NativeWind, Axios; pastas por features | Targets Android/iOS/web e dependências existem; não equivale a homologação atual de todos os targets. |
| Sessão/API | AuthContext, sessão persistida, tokenStorage, interceptadores Bearer/401, nome informativo do JWT; serviços reais para módulos manuais | Não há refresh/revogação individual comprovados. Não expor tokens nem credenciais em documentação/exemplos reais. |
| Testes frontend | Harness Node test + transpile TypeScript/VM, testes de componentes/hooks/serviços, typecheck, ESLint/Prettier | Não são equivalentes a E2E nativo ou garantia de layout em todo aparelho. `package.json` não define um script geral `test`; documentar comandos reais. |
| Telas | Login/cadastro, Home, contas, movimentações/detalhes, categorias, recorrências, faturas/pagamento, budgets, Planning, perfil | A rota Reports só mostra cabeçalho; alguns componentes de Planning não usados pelo fluxo atual ainda referenciam mocks. Não anunciar relatórios completos por existir uma tab. |

## 5. Módulos de domínio confirmados

| Conceito / módulo | Classificação | Conteúdo a aproveitar / limite |
| --- | --- | --- |
| User | Implementado e utilizado | Identidade persistida, ativo e role; não há CRUD administrativo completo nem gerenciamento de senha apenas por existir entidade. GET users/me é consulta de perfil, não administração. |
| Authentication | Implementado e utilizado | Cadastro/login, credencial local, emissão JWT e carteira/perfil iniciais no cadastro. |
| FinancialProfile | Implementado e utilizado | Perfil permanente por usuário, GET/PUT, reserva não negativa; não é conta bancária nem perfil de login. |
| FinancialAccount | Implementado e utilizado | BANK/WALLET com saldo; CREDIT com limite/ciclo. Crédito não entra como dinheiro disponível em contas consideradas. |
| Transaction | Implementado e utilizado | Receita/despesa, POSTED/PENDING, origem/propósito e vínculos com ocorrência, fatura ou transferência. Postagem e projeção são conceitos distintos. |
| Transfer | Implementado e utilizado | Agregado com origem/destino e duas movimentações associadas; edição/exclusão coordenadas, não duas transações manuais independentes. |
| Category | Implementado e utilizado | Categorias de sistema/usuário, hierarquia e compatibilidade com receita/despesa; catálogo não deve duplicar no bootstrap. |
| Recurrence | Implementado e utilizado | Regra e cursor; ocorrência é uma Transaction separada. Cadastro isolado materializa devidas com limite; COMPLETED encerra geração, não quita pendências. |
| Invoice | Implementado e utilizado | Compras de crédito agrupadas por ciclo; compromisso por fatura evita contar compra e fatura duas vezes; pagamento integral existente. Não pressupor pagamento parcial implementado. |
| Budget | Implementado e utilizado | Limite por categoria/período, progresso, edição/status; exclusão de sobreposição ativa. “Goal” em textos/nomes legados não prova módulo autônomo de metas de poupança. |
| Dashboard | Implementado e utilizado | Read model composto: saldo, compromissos, resumo mensal, budgets, recentes e projeção. Não entidade de lançamento. |
| Planning | Implementado e utilizado | Simula gasto hipotético com motor de fluxo compartilhado e menor saldo; não efetiva nem agenda a compra. |
| FinancialConnection | Implementado parcialmente quanto à prontidão de produto | Domínio, controllers, gateways, importação e sincronização externos presentes; cobertura técnica não demonstra prontidão bancária ponta a ponta. |
| FinancialInstitution | Infraestrutura presente, secundária ao MVP manual | Instituição/provedor associado às conexões; não centro do domínio financeiro manual. |
| Notification | Implementado parcialmente / infraestrutura sem jornada comprovada | Classes de domínio/entidade/repositório, sem caso de uso/controller/tela funcional localizados nesse módulo. Sino na Home não comprova serviço de notificações. |
| Reports frontend | Planejado/placeholder no escopo encontrado | Cabeçalho de rota sem relatório implementado. Não anunciar como recurso pronto. |

## 6. Diferenciais técnicos e evidências defensáveis

Escolher poucos pontos, evitando adjetivos como “robusto”, “seguro” ou “escalável” sem medida:

1. **Projeção cronológica compartilhada com simulação:** `CashFlowProjectionService`, `CashFlowProjectionCalculator`, `FinancialSnapshotAdapter`, `SimulateSpendingUseCase`; mínimo conservador, datas, vencidos e receita esperada.
2. **Integridade em escritas financeiras:** transações e pessimistic locks em criação/edição de transferência, pagamento, confirmação e budgets; constraints e idempotência em operações específicas. Não generalizar idempotência para todos os endpoints.
3. **Regra versus ocorrência:** cursor, deduplicação por regra/data, processamento limitado e continuação; mesma operação individual usada no cadastro isolado e scheduler.
4. **Ownership independente da role:** controllers usam principal e consultas por proprietário; ADMIN não ganha visão financeira de terceiros. Token não substitui checagem de recurso no banco.
5. **Evidência por PostgreSQL e migrations reais:** testes de concorrência, rollback, snapshot e migração versionada, complementando H2/unidade.

Exemplos concretos de testes: `integration/TransferIT.java`, `TransactionConcurrencyIT.java`, `BudgetConcurrencyIT.java`, `FinancialReadSnapshotIT.java`, `ImmediateRecurrenceProcessingIT.java`, `SpringSecurityHardeningIT.java` e `AuthenticationSecurityIT.java`, sob `src/test/java/com/granacerta/`. A lista comprova presença de cobertura, não que tudo foi reexecutado agora.

## 7. Insumos para architecture.md (não produzido)

Explicar monólito modular, composição dos beans, camadas predominantes, portas em aplicação/domínio e adapters JPA/externos. Mostrar persistência com entidades distintas dos modelos de domínio e mapeadores MapStruct. HTTP resolve identidade e valida request; aplicação opera com Commands/Results, sem depender de ResponseEntity em fluxos examinados. Reconhecer dependências pragmáticas e variações de nomenclatura entre módulos.

Dois exemplos adequados:

- Cadastro de recorrência: `RecurrenceController` → `RecurrenceMapper` → `CreateRecurrenceCommand` → `CreateRecurrenceUseCase` → repositório/adapter → flush → bean `ProcessSingleRecurrenceUseCase` → fábrica de pendência → releitura → Result/Response. Explicar uma transação, sem publicar todo o código.
- Planejamento: controller → Command → `SimulateSpendingUseCase` → `FinancialSnapshotGateway`/adapter → resumo + motor compartilhado → reserva/avaliação → Result. Distinguir leitura/simulação de escritas de saldo.

RabbitMQ e Pluggy devem aparecer como caminho opcional externo, não atravessando o diagrama de cada fluxo manual. SQL, locks e detalhes completos dos testes ficam em fontes aprofundadas.

## 8. Insumos para domain.md (não produzido)

Usar a matriz de módulos e explicar relações conceituais: User possui perfil e contas; categorias classificam movimentos; Transfer coordena duas pernas; CREDIT organiza compras em Invoice; Recurrence materializa Transactions; Budget observa gastos por categoria/período. FinancialConnection é fonte de dados, não requisito para controlar dinheiro manualmente.

Invariantes a selecionar: valor/precisão, ownership de conta/categoria, crédito não somado como saldo, pendência sem efeito até confirmação, período e limite de recorrência, fatura sem dupla contagem, não sobreposição de budgets ativos e reserva não negativa. Não reproduzir árvore de getters nem cada constraint/migration. Não tratar nome legado Goal como funcionalidade adicional.

## 9. Insumos para financial-projection.md (não produzido)

Código atual confirma: `totalBalance` soma contas ativas BANK/WALLET; `committedBalance` agrega obrigações elegíveis; `estimatedAvailableBalance = totalBalance - committedBalance`, sem receita esperada/reserva. Fluxo cronológico inclui receitas previstas, saldo final e mínimo conservador, com data. No dia, compromissos precedem receitas para o mínimo. Despesa vencida é alocada no início do cálculo; receita vencida não é recebimento futuro presumido.

Horizonte hoje → +30 inclusivo, com até 31 datas. É definido em três pontos (`GetDashboardUseCase`, conveniência de `FinancialSummaryService`, `FinancialSnapshotAdapter`), embora use calendário financeiro comum `America/Sao_Paulo`. Pares regra/data deduplicam ocorrências persistidas; PENDING substitui projeção, não duplica. Fatura usa vencimento e não repete compras. A projeção não incorpora automaticamente obrigações após o horizonte.

Planning reutiliza esse fluxo para gasto na abertura; avaliação usa menor saldo após gasto e reserva configurada; margem projetada não deve ser confundida com estimado da Home ou margem legada. `projectionReliability` sinaliza cobertura limitada conforme indicador existente, sem ampliar horizonte. Fontes auxiliares: policy atual e assessment, distinguindo cálculos confirmados de exemplos conceituais não executados. Explicar efeito de borda como decisão, não bug.

## 10. Insumos para security.md (não produzido)

`security/config/SecurityConfig.java` define STATELESS, Bearer filter, CORS com origens locais explícitas e GET/POST/PUT/PATCH/DELETE/OPTIONS, sem credentials CORS. Autenticação/cadastro e documentação de API têm rotas públicas; webhook tem proteção própria externa e não deve ser descrito como autenticação JWT de usuário. Console H2 exige profile explícito. Não confundir CORS com autorização ou documentar configurações locais como adequadas a qualquer deploy.

`JwtService`: HS256, segredo explícito com mínimo de 32 bytes UTF-8, issuer, subject UUID, email/role/name e validade de 20h. Nome é informativo. `SecurityFilter` valida token e busca usuário ativo; identidade/role de execução vêm do persistido. Cadastro atribui USER; enum USER/ADMIN e authorities existem, mas não foi encontrada administração completa de usuários ou autorização administrativa por simples presença da enum.

`PassEncoderAdapter` usa BCrypt e valida limites de entrada; login indisponível compara hash sintético e responde genericamente. Isso reduz canal temporal, não prova tempo constante nem ausência universal de enumeração. `GlobalExceptionHandler`, entry point e denied handler distinguem 401/403 e ocultam recursos por 404 em fluxos com ownership; violação de perfil financeiro obrigatório permanece erro de invariante, não ausência normal.

Segredos vêm do ambiente, sem copiar valores locais para docs. Limitações a declarar: sem garantia absoluta, sem revogação individual/refresh comprovados, sem camada de rate limiting operacional demonstrada, sem validação de TLS/proxy/produção nesta rodada. Relatórios de segurança históricos não são certificados permanentes.

## 11. Open Finance: existência versus prontidão

Confirmados apenas para classificação: SDK Pluggy Java e mobile, geração de token/conexão, adapters/importadores de contas/transações/faturas, webhooks, assinatura e mensageria Rabbit. Há testes específicos e documentos de setup. Isso é implementação técnica, não mera ideia, mas também não prova conexão bancária real estabilizada ou jornada integral homologada em produção.

O fluxo manual funciona conceitualmente sem depender de banco conectado; guias usam integração desativada. Na documentação pública futura, no máximo uma nota/seção “integração externa em evolução”, separada das funcionalidades manuais demonstradas. Não declarar o que está estabilizado sem evidência específica de execução. Não reabrir investigação/correção dessa integração para preparar README.

## 12. Contradições e obsolescências confirmadas

| Documento / afirmação | Estado atual comprovável | Ação futura |
| --- | --- | --- |
| `../mobile/src/features/financial-profile/README.md`: POST/DELETE de perfil e reserva não atualizada pelo PUT | `FinancialProfileController` tem GET/PUT; `FinancialProfile.update` aplica reserva não nula; criação ocorre no cadastro. `financial-profile-lifecycle.md` registra remoções | OBSOLETE para orientar API atual; reescrever futuramente, preservando histórico relevante em local interno. |
| `docs/recurrence-idempotency.md`: POST `/api/v1/recurrence` e retorno `CreateRecurrenceResult` como contrato | Controller expõe `/api/v1/recurrences`, response mapeada para `CreateRecurrenceResponse` | Corrigir rota/limite entre aplicação e HTTP na futura fonte pública. Garantias de idempotência continuam úteis. |
| `docs/immediate-recurrence-processing-assessment.md`: cadastro isolado não materializa | `CreateRecurrenceUseCase` agora chama processador para novo STANDALONE devido e recarrega; IT novo presente | HISTORICAL, com aviso temporal e link à implementação posterior; não usar como estado atual. |
| `docs/mvp-readiness-assessment.md`: cadastro/pagamento/gestão faltantes e MVP NÃO APTO | AuthService/AuthContext, serviços/telas de invoices, budgets e recorrências implementados; relatórios R01–R05 e homologação posteriores | Arquivar como diagnóstico anterior, não página de status atual. |
| `docs/mvp-final-validation.md`: quatro P2 remanescentes | `mvp-final-p2-resolution.md` registra resolução e complemento; código tem leituras/ações posteriores | Preservar sequência histórica, não republicar lista como pendências atuais sem confirmação. |
| `docs/security-authorization-audit-2026-12-02.md`: S01/S02/O01/O02 abertos | Credenciais/compare sintética, PATCH no CORS e entry point atual existem | Leitura histórica encadeada a credential-security/hardening/final assessment; não alegar que achados antigos permanecem sem verificar. |
| `docs/security-final-assessment.md`: criação de categoria manual como F01 pendente | `manual-category-creation-fix.md` e testes `CreateCategoryParentIntegrationTest`/bootstrap posteriores registram correção | Aviso temporal; segurança e prontidão funcional são pareceres separados. |
| Guias/relatórios R05 e demonstração descrevem geração via scheduler como passo necessário | Novo cadastro devido materializa imediatamente; scheduler continua para backlog/futuras | Atualizar roteiro/explicação no futuro sem remover evidência da jornada original. |
| `src/test/README.md`: há seções antigas sobre ambientes/quantidades | Cabeçalho já avisa migração canônica e profiles atuais | Manter como fonte com atualizações localizadas; resultados antigos são datados, não contagem atual. |
| Totais 955/995 backend e 16/173 frontend em relatórios | Testes novos existem desde então; nenhuma regressão completa foi feita aqui | Não anunciar um total global atual com base nesses números. Preferir tipos de cobertura ou medir na futura rodada autorizada. |
| README raiz usa linguagem ampla de disponibilidade e gastos planejados | Horizonte limitado; simulação não persiste gasto; ausência de garantia absoluta | Contextualizar semanticamente na futura apresentação, não anunciar todas as obrigações futuras ou agendamento implementado. |

Trechos que descrevem **causa antes da correção** dentro de um relatório de correção não são automaticamente contradições. Deve-se ler a conclusão/cronologia, não converter cada diagnóstico passado em bug atual.

## 13. Estrutura pública futura e limites

A estrutura proposta é suficiente: README + architecture/domain/financial-projection/security. `internal/audits`, `internal/assessments` e `internal/decisions` fazem sentido para esta quantidade de material; uma navegação/index interno evitaria o diretório virar outra coleção plana. Não aplicar movimentações agora. Guias de execução/testes podem permanecer com identidade própria, vinculados à entrada, sem criar deployment de produção fictício.

| Destino futuro | Fontes principais / uso |
| --- | --- |
| README | README raiz, capabilities confirmadas, demonstração local e pontos selecionados do código/testes |
| architecture | snapshot financeiro, persistência, fluxos de transferência/recorrência, código de ports/adapters e BeanConfig |
| domain | account-types, profile-lifecycle, budget, invoices, category, recurrence e invariantes confirmadas |
| financial-projection | horizon-policy/assessment, Planning alignment, calendário, snapshot e motor atual |
| security | credential-security, hardening, ownership, final assessment como evidência datada, código atual |
| internal/audits | quality-audit, auditorias de segurança, homologações, resolução P2 e relatórios de correção/validação |
| internal/assessments | readiness, inspeções de recorrência/horizonte com validade temporal explícita |
| internal/decisions | policy de horizonte, decisões de calendário, precisão, tipos de conta, perfil/reserva e ciclos, separando decisão do histórico de bug |
| Guias técnicos vinculados | local-manual-demo, persistence-environments, src/test/README; setup externo separado |

Limites editoriais aproximados: README 700–1.000 palavras (3–5 minutos); arquitetura/domínio 1.000–1.800 cada (5–10 minutos); projeção 1.400–2.200, com exemplos/tabelas; segurança 700–1.000. Ajustar densidade por assunto, sem metas rígidas de linhas nem repetir os mesmos conceitos nos cinco arquivos.

## 14. Outline recomendado do README (não é o README final)

| Seção | Objetivo / conteúdo | Fora | Extensão aproximada |
| --- | --- | --- | --- |
| Sobre e problema | Duas frases do produto, decisão antes de gastar, limites de curto prazo | Repetição de manifesto e promessas financeiras | 80–120 palavras |
| Como interpreta dinheiro | Saldo, compromissos e simulação com um exemplo curto | Fórmulas completas, cada edge case | 80–120 |
| Funcionalidades e status | MVP manual concreto, o que está em evolução | Reports/integrações tratados como prontos sem evidência | 80–120 |
| Demonstração | 2–4 screenshots reais com legendas e roteiro curto | Imagens fictícias como se fossem execução | Legendas curtas |
| Arquitetura e engenharia | Monólito modular, motor compartilhado, transações/idempotência e link | Código integral e histórico de bugs | 100–150 |
| Stack | Backend/frontend/banco e ferramentas reais | Catálogo de cada dependência, cloud não implantada | Tabela compacta |
| Testes | Tipos, exemplo de teste focal, pré-requisito Docker para IT | Contagem antiga como métrica permanente | 60–100 |
| Executando localmente | Pré-requisitos, links/caminhos backend/mobile, variáveis sem segredos, integração externa opcional | Manual completo de migração de banco legado | 100–160 + comandos mínimos |
| Documentação e limites | Links finais quando existirem; status local e restrições de operação | Links para docs ainda inexistentes como se estivessem prontas | 60–100 |

Fora do README principal: relatórios extensos; números de linha; reprodução de bugs resolvidos; IDs P1/P2 de cada rodada; outputs de Maven; inventário de migrations uma por uma; detalhes internos de todas as asserções; snapshots HTTP de segurança; senhas/tokens/nomes locais de containers; integração externa incompleta como destaque; incidentes específicos de IDE/sandbox; conclusões absolutas de segurança/escala.

## 15. Not ready to claim

- CI/CD, cloud, deploy público, TLS/proxy de produção, backups/restore operacionais, alta disponibilidade ou observabilidade completa: não encontrados artefatos que sustentem prontidão nos diretórios examinados. Ausência no workspace não prova ausência de infraestrutura externa; aqui permanece não demonstrada.
- Infraestrutura completa reproduzível por um único compose: existe apenas RabbitMQ no compose e Dockerfile da API; não há composição integral app/API/PostgreSQL demonstrada.
- Imagem Docker validada, build hermético ou operação sem dependências externas para resolver artefatos: não construídos/atestados nesta rodada.
- Open Finance estabilizado e homologado em bancos reais; importação perfeita de todo provedor; notificações/relatórios completos; CRUD administrativo, refresh/revogação individual de token: não afirmar como prontos.
- Testes E2E nativos atuais em Android/iOS, compatibilidade universal de aparelhos, auditoria atual de segurança sem ressalvas ou total global atual de testes: não comprovados.

## 16. Plano para a próxima rodada

1. Aprovar foco público: produto manual, projeção e Planning; escolher screenshots reais e escopo de demonstração.
2. Redigir README da raiz e decidir como o README backend/mobile se conectam, sem misturar apresentação com histórico operacional.
3. Produzir as quatro docs públicas a partir do código e das fontes classificadas, respeitando limites e registrando trade-offs.
4. Corrigir fontes obsoletas prioritárias (perfil financeiro, rota de recorrência, roteiro de materialização) e rotular assessments antigos. Movimentar somente com autorização posterior e atualizar links juntos.
5. Conferir links, contratos e comandos na rodada de execução/documentação apropriada. Docker/CI/cloud/CD são trabalho futuro separado; documentar prontidão só após implementação e validação correspondentes.

## 17. Inventário por documento

Cada linha abaixo resulta de leitura de título/seções, contexto, conclusões e trechos suficientes para classificação, com confronto pontual de fatos relevantes. Não constitui validação linha a linha. “Excesso” indica granularidade inadequada ao README, não recomendação de apagar evidência. Auditoria/evidência é assinalada separadamente da categoria editorial.

| Caminho | Tamanho aprox. | Categoria | Assunto / finalidade | Validade e conteúdo potencialmente obsoleto | Uso público | Excesso para entrada? | Evidência/auditoria predominante? |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `../README.md` | 79 linhas / 3.1 KiB | PUBLIC-CORE | Apresentação de produto/problema | Atual como proposta; pouca evidência técnica e sem delimitação explícita do horizonte. | Direto | Não; falta síntese técnica | Não; guia/decisão |
| `README.md` | 81 linhas / 4.1 KiB | PUBLIC-CORE | Entrada backend e execução local | Atual em configuração principal; comandos não reexecutados. Produto e stack merecem ligação à raiz. | Direto | Parcial | Não; guia/decisão |
| `HELP.md` | 27 linhas / 1.2 KiB | HISTORICAL | Links gerados pelo Spring Initializr | Referência genérica de ferramenta; não descreve arquitetura/produto real. | Histórico selecionado | Parcial | Sim, registro de etapa |
| `src/test/README.md` | 260 linhas / 14.9 KiB | PUBLIC-SOURCE | Execução, ambientes e catálogo de testes | Cabeçalho atual e seções históricas; evitar publicar totais/ensaios como estado global. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/authentication-credential-security.md` | 126 linhas / 11.9 KiB | PUBLIC-SOURCE | Correções de cadastro/login e evidências S01/S02 | BCrypt, validação e comparação sintética conferidos; execuções datadas. | Síntese/insumo | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/budget-concurrency-validation.md` | 103 linhas / 11.8 KiB | INTERNAL-AUDIT | Validação de sobreposição e locks de budgets | Conferência parcial do caso de uso/lock; matriz executada é histórica. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/card-billing-cycle-transition.md` | 208 linhas / 12.7 KiB | INTERNAL-DECISION | Vigência de alterações de ciclo do cartão | Fonte de decisão e testes BillingCycleTransitionIT; não revalidado integralmente. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/category-movement-compatibility.md` | 110 linhas / 6.2 KiB | PUBLIC-SOURCE | Compatibilidade categoria/tipo e status de criação | Validação no fluxo de criação atual; narrativa de correção deve ser condensada. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/external-invoice-identity.md` | 100 linhas / 5.4 KiB | INTERNAL-AUDIT | Identidade e corrida em importação de faturas | Evidência externa datada; não implica prontidão Open Finance geral. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/financial-account-types.md` | 127 linhas / 7.2 KiB | PUBLIC-SOURCE | BANK/WALLET/CREDIT e migração de DEBIT | Enum/agregação atuais corroboram tipos; preflight de migração é detalhe interno. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/financial-calendar.md` | 136 linhas / 8.4 KiB | INTERNAL-DECISION | Calendário financeiro e fuso compartilhado | FinancialCalendar e testes atuais confirmam data; preservar decisão e extrair regra curta. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/financial-profile-lifecycle.md` | 137 linhas / 7.7 KiB | PUBLIC-SOURCE | Perfil obrigatório e API GET/PUT | Controller/update atuais confirmam; contradiz README antigo da feature. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/financial-read-snapshot.md` | 148 linhas / 8.5 KiB | PUBLIC-SOURCE | Consistência transacional de Dashboard/Planning | REPEATABLE_READ atual e FinancialReadSnapshotIT presentes; logs são evidência datada. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/immediate-recurrence-processing-assessment.md` | 944 linhas / 58.7 KiB | HISTORICAL | Inspeção antes da materialização imediata | Cadastro sem geração foi superado; futuras lacunas não equivalem à cobertura atual. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/immediate-recurrence-processing.md` | 68 linhas / 9.0 KiB | PUBLIC-SOURCE | Implementação atômica de materialização no cadastro | Fluxo atual confirmado; 173 é resultado daquela rodada, não total global atual. | Síntese/insumo | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/internal-ownership-integrity.md` | 166 linhas / 17.4 KiB | INTERNAL-AUDIT | Correções dos vínculos internos e ownership | Use como evidência datada; não como auditoria permanente de todos os módulos. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/local-manual-demo.md` | 125 linhas / 9.7 KiB | PUBLIC-SOURCE | Guia de execução e roteiro de demonstração | Útil para setup; etapa de geração deve refletir novo cadastro imediato, não somente scheduler. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/manual-category-creation-fix.md` | 70 linhas / 6.9 KiB | INTERNAL-AUDIT | Correção de criação manual e code de categoria | Sucessor da pendência funcional na reauditoria; evidências/fixtures históricas. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/monetary-precision.md` | 36 linhas / 2.3 KiB | INTERNAL-DECISION | Precisão e representabilidade monetária | MonetaryPrecision usado nos casos de uso atuais; extrair invariantes, não histórico completo. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/mvp-final-p2-resolution.md` | 249 linhas / 32.1 KiB | INTERNAL-AUDIT | Correções finais P2 e complemento de ações de transferência | Posterior à homologação; validade local/datada, sem readiness pública automática. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/mvp-final-validation.md` | 225 linhas / 29.5 KiB | INTERNAL-AUDIT | Homologação manual local | Quatro P2 superados no documento posterior; conservar marco e ressalvas originais. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/mvp-r01-registration-integration.md` | 109 linhas / 8.7 KiB | HISTORICAL | Integração frontend cadastro/autenticação | Fluxo foi ampliado com nome JWT; limitações de execução originais não resumem toda a história posterior. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/mvp-r02-invoice-payment.md` | 109 linhas / 9.8 KiB | PUBLIC-SOURCE | Jornada de pagamento integral e reconciliação | Fonte para feature/contrato; não generalizar para pagamentos parciais. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/mvp-r03-budget-management.md` | 149 linhas / 12.2 KiB | PUBLIC-SOURCE | Gestão de budgets e consulta de metadados | Útil para jornada real; diagnóstico de contrato anterior não representa API final. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/mvp-r04-planning-contract-alignment.md` | 166 linhas / 11.6 KiB | PUBLIC-SOURCE | Contrato cronológico Planning e estados Dashboard | Campos atuais corroboram; cópia de UI ganhou semântica de período posteriormente. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/mvp-r05-recurrence-management.md` | 132 linhas / 9.6 KiB | PUBLIC-SOURCE | Confirmação de pendências e gestão de regras | Jornada existe; geração no cadastro evoluiu depois do registro. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/mvp-readiness-assessment.md` | 232 linhas / 38.6 KiB | HISTORICAL | Diagnóstico de bloqueadores R01–R05 | NÃO APTO é parecer anterior às correções; não usar como status atual. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/nonnegative-safety-reserve.md` | 84 linhas / 4.8 KiB | INTERNAL-DECISION | Invariante da reserva não negativa e migração | Update do perfil aplica reserva e validação; detalhe de remediação é interno. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/openfinance-security-setup.md` | 98 linhas / 5.2 KiB | PUBLIC-SOURCE | Configuração técnica de segurança da integração externa | Útil somente em apêndice opcional; configuração/cobertura não são homologação externa atual. | Síntese/insumo | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/persistence-environments.md` | 151 linhas / 9.7 KiB | PUBLIC-SOURCE | Decisão de persistência, perfis e guard | Base PostgreSQL/Flyway/validate conferida; causas anteriores são históricas. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/projection-horizon-assessment.md` | 354 linhas / 42.9 KiB | INTERNAL-AUDIT | Inspeção do recorte e alternativas temporais | Backend atual consistente; seção de UI é retrato anterior ao ajuste semântico. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/projection-horizon-policy.md` | 68 linhas / 6.5 KiB | INTERNAL-DECISION | Decisão explícita de horizonte e semântica UX | Fonte recente consistente com +30 inclusivo e ajuste UI; adequada para síntese pública. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/recurrence-idempotency.md` | 101 linhas / 6.0 KiB | PUBLIC-SOURCE | Idempotência da regra e fluxo combinado | Rota singular/Result como contrato HTTP obsoletos; invariantes continuam úteis. | Síntese/insumo | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/recurrence-processing-fairness.md` | 76 linhas / 4.6 KiB | INTERNAL-DECISION | Continuidade por UUID diante de lotes com falhas | Despachante atual mantém lote 100; não confundir com teto 24 por regra. | Síntese/insumo | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/security-authorization-audit-2026-12-02.md` | 444 linhas / 50.2 KiB | HISTORICAL | Auditoria de autorização e achados iniciais | Achados precedem correções; não afirmação de vulnerabilidades abertas hoje. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/security-final-assessment.md` | 243 linhas / 30.5 KiB | INTERNAL-AUDIT | Reauditoria de segurança manual | Parecer limitado/datado; pendência funcional de categoria foi corrigida depois. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/spring-security-hardening.md` | 213 linhas / 24.4 KiB | PUBLIC-SOURCE | Stateless, CORS, erros e proteção de credenciais | SecurityConfig/handlers atuais corroboram mecanismos; não certifica produção. | Síntese/insumo | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/test-suite-quality-audit.md` | 340 linhas / 61.1 KiB | INTERNAL-AUDIT | Qualidade da suíte e lacunas por etapa | Inventário de 955 aprovações e lacunas é temporal; novos testes posteriores existem. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/transaction-confirmation-concurrency.md` | 121 linhas / 7.0 KiB | INTERNAL-AUDIT | Confirmação/exclusão concorrentes e rollback | Fonte de testes e estratégia de lock; não prova concorrência de todo o domínio. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/transaction-creation-idempotency.md` | 136 linhas / 7.9 KiB | PUBLIC-SOURCE | Idempotência e efeitos únicos de movimentações | Atualização F06 já ressalva status; resumir escopo e limitações de replay. | Síntese/insumo | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/transaction-transfer-synchronization.md` | 74 linhas / 3.9 KiB | INTERNAL-DECISION | Sincronização das pernas de transferência | Modelo reconhecidamente misto com setters; não vender domínio completamente encapsulado. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `docs/transfer-postgres-tests.md` | 119 linhas / 6.8 KiB | INTERNAL-AUDIT | Validação PostgreSQL de transferência | Evidência real datada para locks/rollback, não resultado executado agora. | Histórico selecionado | Sim, granularidade técnica | Sim, registro de etapa |
| `docs/transfer-update.md` | 90 linhas / 4.3 KiB | PUBLIC-SOURCE | Semântica de edição de transferência | Fonte para operação agregada e saldo; omitir narrativa longa de bugs na apresentação. | Síntese/insumo | Sim, granularidade técnica | Não; guia/decisão |
| `../mobile/src/features/financial-connections/README.md` | 97 linhas / 6.2 KiB | PUBLIC-SOURCE | Fluxo de SDK e conexão bancária no app | Técnico, parcial em prontidão de produto; uso público separado da jornada manual. | Síntese/insumo | Parcial | Não; guia/decisão |
| `../mobile/src/features/financial-profile/README.md` | 26 linhas / 3.8 KiB | OBSOLETE | Integração e limitações antigas do perfil | POST/DELETE e reserva não persistida contradizem controller/domínio atuais. | Não orientar contrato atual | Sim, detalhes locais | Não; guia/decisão |

Total de fontes: **45**. Categorias: HISTORICAL: 5, INTERNAL-AUDIT: 11, INTERNAL-DECISION: 7, OBSOLETE: 1, PUBLIC-CORE: 2, PUBLIC-SOURCE: 19.

Não foi necessário classificar um documento inteiro como UNCERTAIN: as incertezas são qualificadas por conteúdo/escopo, sobretudo operação externa e validade de resultados antigos. OBSOLETE foi reservado ao guia com contratos atuais materialmente contraditos, sem desqualificar auditorias corretas para sua época.

## 18. Referências pontuais ao estado atual

Linhas extraídas do workspace; evidência de implementação, não de execução.

- `src/main/java/com/granacerta/security/config/SecurityConfig.java:50` — `.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))`.
- `src/main/java/com/granacerta/security/config/SecurityConfig.java:85` — `public CorsConfigurationSource corsConfigurationSource() {`.
- `src/main/java/com/granacerta/security/config/SecurityFilter.java:62` — `User user = userRepository.findByIdAndActiveTrue(tokenData.userId())`.
- `src/main/java/com/granacerta/security/jwt/JwtService.java:42` — `public String generateToken(AuthenticationContext user) {`.
- `src/main/java/com/granacerta/modules/authentication/application/usecase/RegisterUserLocalUseCase.java:62` — `FinancialProfile financialProfile = FinancialProfile.create(savedUser.getId());`.
- `src/main/java/com/granacerta/modules/financialProfile/web/controller/FinancialProfileController.java:49` — `@PutMapping`.
- `src/main/java/com/granacerta/modules/financialProfile/domain/entity/FinancialProfile.java:59` — `if (safetyReserveAmount != null) {`.
- `src/main/java/com/granacerta/modules/recurrence/application/usecase/create/CreateRecurrenceUseCase.java:116` — `if (savedRecurrence.getCreationMode() == RecurrenceCreationMode.STANDALONE) {`.
- `src/main/java/com/granacerta/modules/recurrence/application/usecase/process/ProcessSingleRecurrenceUseCase.java:20` — `private static final int MAX_OCCURRENCES_PER_RUN = 24;`.
- `src/main/java/com/granacerta/modules/dashboard/application/usecase/GetDashboardUseCase.java:41` — `@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)`.
- `src/main/java/com/granacerta/modules/dashboard/application/usecase/GetDashboardUseCase.java:45` — `LocalDate endDate = startDate.plusDays(30);`.
- `src/main/java/com/granacerta/modules/dashboard/application/service/FinancialSummaryService.java:118` — `BigDecimal estimatedAvailableBalance =`.
- `src/main/java/com/granacerta/modules/dashboard/application/service/CashFlowProjectionCalculator.java:48` — `BigDecimal dailyMinimum = balance.min(afterCommitments).min(closing);`.
- `src/main/java/com/granacerta/modules/planning/application/useCase/SimulateSpendingUseCase.java:69` — `BigDecimal projectedRemainingSafeMargin = safetyReserve == null ? null : minimumAfter.subtract(safetyReserve);`.
- `src/main/java/com/granacerta/modules/financialConnection/messaging/consumer/PluggyWebhookConsumer.java:16` — `@RabbitListener(queues = PluggyRabbitConfiguration.QUEUE)`.
- `src/main/java/com/granacerta/modules/recurrence/domain/entity/Recurrence.java:5` — `import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceCommand;`.
