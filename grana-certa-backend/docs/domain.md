# Modelo de domínio

O núcleo manual do Grana-Certa organiza dinheiro contabilizado, obrigações conhecidas e decisões hipotéticas. Registrar uma despesa, transferir entre contas, prever uma recorrência e simular um gasto são operações diferentes. O modelo mantém essas diferenças para não confundir saldo, compromisso e disponibilidade projetada.

## Identidade e configurações

`User` representa a identidade autenticada. `Authentication` trata cadastro, credencial local e login. O cadastro cria o usuário com role USER, uma carteira inicial e seu `FinancialProfile` permanente.

O perfil financeiro reúne configurações como renda informada, objetivo, dificuldade e reserva de segurança. Não é uma conta nem armazena saldo disponível. A reserva é um valor configurado, não uma busca automática por todas as obrigações futuras. O perfil é consultado e atualizado pelo próprio usuário; não há criação/exclusão independente na API atual.

As relações principais são:

```text
User
 ├── FinancialProfile
 ├── FinancialAccounts
 │    ├── Transactions
 │    └── Invoices, para contas de crédito
 ├── Categories próprias, além das categorias do sistema
 ├── Recurrences
 └── Budgets

Transfer coordena contas e duas Transactions associadas.
FinancialConnection fornece dados externos complementares.
```

## Contas: saldo e crédito

| Tipo | Significado |
| --- | --- |
| BANK | Conta com saldo contabilizado |
| WALLET | Carteira com saldo contabilizado |
| CREDIT | Conta de cartão, com limite e ciclo de faturamento |

O saldo consolidado considera contas BANK/WALLET ativas. Limite de crédito não é dinheiro disponível: uma compra no cartão representa obrigação associada a uma fatura, não um acréscimo ao saldo bancário.

Contas têm proprietário e estado operacional. Uma conta de outro usuário não pode ser usada apenas porque seu identificador foi informado. Também há regras específicas de elegibilidade por operação: uma recorrência manual, por exemplo, não aceita conta CREDIT.

## Movimentações e transferências

Uma `Transaction` representa receita ou despesa, com valor, data, conta e metadados de origem/propósito. Os vínculos distinguem uma movimentação manual, uma ocorrência recorrente, uma perna de transferência ou uma compra associada a fatura.

`POSTED` é uma movimentação contabilizada segundo as regras da operação. `PENDING` representa uma ocorrência ainda não confirmada: sua materialização não aplica o mesmo efeito financeiro da postagem. O estado não é um botão genérico para criar qualquer combinação de lançamento; fluxos específicos controlam quais estados são permitidos.

Uma `Transfer` coordena uma saída e uma entrada em contas do mesmo proprietário. Suas pernas não são duas transações independentes que o usuário deve editar separadamente. Criação, edição e exclusão precisam preservar contas, valores e vínculos conjuntamente. Transferências entre contas consideradas não são receita nova nem despesa externa do usuário.

## Categorias

Categorias classificam receitas/despesas e podem pertencer ao sistema ou ao usuário. A disponibilidade depende da origem, proprietário e status. A hierarquia permite organizar categorias e subcategorias; referências a pais também respeitam as regras de acesso.

O tipo da categoria deve ser compatível com o tipo da movimentação nos fluxos aplicáveis. Categoria não determina se uma operação é transferência ou recorrência: esses conceitos possuem vínculos explícitos próprios.

## Recorrência e ocorrência

`Recurrence` é uma regra: valor, tipo, frequência, intervalo, início/término e próxima ocorrência. Uma movimentação materializada para uma data é outra entidade, `Transaction`, associada à regra e à data da ocorrência.

Uma regra isolada nova, com ocorrências devidas, materializa imediatamente pendências na mesma transação do cadastro. Há um limite de 24 datas examinadas por chamada; histórico excedente continua pelo processamento periódico. Repetir o mesmo cadastro com a mesma chave e dados não dispara outro bloco de materialização.

O scheduler diário processa regras devidas, e o cursor avança sem substituir datas históricas por hoje. O par regra/data evita duplicidade, inclusive para ocorrências já excluídas logicamente. O encerramento `COMPLETED` significa que a regra terminou de gerar datas: pendências existentes continuam disponíveis para confirmação.

Existe ainda o fluxo combinado, que cria uma movimentação inicial `POSTED` junto à regra. Ele preserva seus efeitos e avança a primeira ocorrência sem criar uma pendência adicional para a mesma data.

## Cartões e faturas

Uma `Invoice` agrupa obrigações de uma conta de crédito em um ciclo. A compra individual e a fatura não devem ser somadas duas vezes como se fossem dívidas independentes. Para projeção, a fatura elegível entra pelo vencimento e pelo total, dentro do horizonte.

O ciclo possui datas de abertura/fechamento e vencimento. Alterações de configuração do cartão seguem regras de vigência e consistência com períodos persistidos, em vez de reescrever livremente faturas existentes. O fluxo atual oferece pagamento integral a partir de conta elegível; não implica suporte a pagamento parcial ou refinanciamento.

## Orçamentos

`Budget` limita gastos por categoria e período. Progresso, valor gasto e restante são consultas desse recorte, não uma conta que guarda dinheiro. Não podem coexistir budgets ativos do mesmo usuário/categoria com períodos sobrepostos; as fronteiras de período participam dessa regra.

O aplicativo permite consultar, criar, editar e alterar status de orçamentos. “Goal” encontrado em nomes históricos não representa um módulo independente de metas de poupança. O orçamento também não substitui a projeção cronológica: são perspectivas diferentes sobre os dados financeiros.

## Leituras e fontes complementares

Dashboard reúne saldo, compromissos, orçamento e fluxo projetado. Planning avalia um gasto hipotético sobre esse motor, sem persistir compra ou reserva de dinheiro. A diferença entre estimado, saldo final e menor saldo está na [projeção financeira](financial-projection.md).

`FinancialConnection` e `FinancialInstitution` apoiam a obtenção de dados externos. São fontes complementares: o domínio manual não depende de conexão bancária. Infraestrutura de notificação e uma rota de relatórios não devem ser confundidas com jornadas completas desses recursos.

## Invariantes que orientam o modelo

- Propriedade do recurso e elegibilidade da conta/categoria são verificadas, não inferidas do payload.
- Valores monetários respeitam precisão representável; a reserva de segurança não pode ser negativa.
- Crédito não é somado ao dinheiro contabilizado das contas consideradas.
- Uma pendência não equivale a pagamento confirmado; completar uma regra não quita suas ocorrências.
- Transferência, compra/fatura e regra/ocorrência mantêm vínculos para evitar efeitos ou contagens independentes indevidos.

Essas regras aparecem em domínio, aplicação e persistência, com testes específicos. Não constituem uma especificação formal de cada endpoint. Consulte [arquitetura](architecture.md), [segurança](security.md) e, para decisões detalhadas e evidências datadas, o [índice interno](internal/README.md).
