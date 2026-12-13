# Projeção financeira

O saldo bancário não descreve sozinho o impacto das obrigações conhecidas. O Grana-Certa mantém duas leituras complementares: um resumo do saldo descontado dos compromissos considerados e um fluxo cronológico com receitas esperadas. O Planning usa o segundo para avaliar um gasto hipotético.

Todos os valores dependem dos dados registrados e do período analisado. São projeções, não promessa de dinheiro disponível para gastar.

## Indicadores

| Indicador | Interpretação |
| --- | --- |
| Saldo atual (`totalBalance`) | Soma dos saldos de contas BANK/WALLET ativas consideradas |
| Comprometido (`committedBalance`) | Obrigações elegíveis consideradas até o horizonte, incluindo vencidas conforme as regras do sistema |
| Estimado (`estimatedAvailableBalance`) | Saldo atual menos comprometido; não adiciona receitas previstas nem deduz reserva |
| Receitas esperadas | Receitas PENDING elegíveis e ocorrências de receita ainda projetadas dentro do intervalo |
| Saldo final projetado | Resultado do fluxo cronológico até o fim do período |
| Menor saldo conservador | Menor valor observado no fluxo, incluindo abertura e hipótese conservadora de ordem intradiária |
| Data do menor saldo | Data do mínimo; empates mantêm a primeira ocorrência |
| Reserva de segurança | Valor configurado no perfil, usado na avaliação do Planning |
| Margem segura projetada | Menor saldo após o gasto simulado menos reserva, quando configurada |

“Estimado” não é sinônimo de saldo final projetado: as receitas esperadas participam do fluxo, mas não daquela subtração do resumo. A margem do Planning também não é outro nome para o estimado da Home.

## Horizonte e data financeira

O recorte de curto prazo é **hoje → hoje +30 dias, inclusivo**. São até 31 datas calendáricas possíveis, contando hoje e o último dia. `FinancialCalendar` determina o dia financeiro em `America/Sao_Paulo`, a partir do relógio; o aparelho não calcula uma janela diferente para os indicadores.

Em 28/01/2027, por exemplo, a data final é 27/02/2027. Uma obrigação em 28/02 fica fora. Na consulta de 29/01 ela passa a estar dentro, mesmo sem novo lançamento ou alteração de saldo.

Esse efeito de borda é um trade-off explícito: a janela é previsível e mantém uma visão de curto prazo. Ampliá-la só deslocaria a borda; uma extensão adaptativa exigiria decidir como tratar despesas, receitas, faturas e Planning no período adicional. A interface apresenta a data final real e contextualiza os indicadores. A [decisão detalhada](internal/decisions/projection-horizon-policy.md) registra essa escolha.

## Fontes consideradas

Despesas recorrentes são expandidas desde `nextOccurrence` até o limite da projeção e o término inclusivo da regra. Quando a ocorrência já foi materializada, o par regra/data impede reprojetá-la. Uma pendência elegível substitui a previsão correspondente; não é um segundo compromisso para a mesma data.

Pendências de despesa recorrente continuam devidas mesmo após conclusão ou cancelamento da regra. Ocorrências excluídas logicamente ou já postadas também não são regeneradas como previsão. Não existe uma consulta genérica que transforme toda despesa manual PENDING em compromisso desse resumo: a origem e os vínculos da operação importam.

Faturas OPEN/CLOSED/OVERDUE entram pelo vencimento, quando ele não ultrapassa o fim do horizonte. A compra individual não é contada novamente como obrigação independente da fatura. Fatura posterior ao limite não é antecipada por existir compra já registrada.

Receitas esperadas combinam movimentações PENDING elegíveis e receitas recorrentes ainda não materializadas. Os pares regra/data persistidos evitam duplicidade. Contas, proprietários, estados e tipos continuam sujeitos às regras de elegibilidade; limite de crédito não é receita esperada.

## Vencidos e ordem dos eventos

Compromissos vencidos permanecem no cálculo e são alocados na data inicial para o fluxo. A data original persistida não é modificada. Receitas vencidas são excluídas das receitas futuras: o sistema não presume que dinheiro atrasado foi recebido.

Dentro do mesmo dia, compromissos precedem receitas para avaliar o mínimo conservador. O fechamento diário pode ser positivo e ainda assim existir um mínimo negativo naquele dia. Uma entrada posterior também não financia retrospectivamente um gasto na abertura.

```mermaid
flowchart LR
    Saldo[Saldo atual] --> Fluxo[Eventos em ordem de data]
    Receita[Receitas esperadas] --> Fluxo
    Obrigacao[Compromissos elegíveis] --> Fluxo
    Fluxo --> Final[Saldo final]
    Fluxo --> Minimo[Menor saldo e data]
```

### Exemplo conceitual

Considere início em 01/01, saldo R$ 2.000 e apenas os eventos abaixo dentro do horizonte. Não são dados reais de usuário.

| Data | Evento | Fechamento após o evento |
| --- | --- | ---: |
| 01/01 | Abertura | R$ 2.000 |
| 10/01 | Despesa de R$ 500 | R$ 1.500 |
| 15/01 | Receita esperada de R$ 1.000 | R$ 2.500 |
| 20/01 | Despesa de R$ 800 | R$ 1.700 |

O comprometido é R$ 1.300 e o estimado do resumo é R$ 700. O saldo final projetado é R$ 1.700, pois inclui a receita esperada. O menor saldo é R$ 1.500 em 10/01. Portanto, o saldo final sozinho não descreve o ponto de maior pressão financeira do período.

## Dashboard e Planning

O Dashboard combina resumo e fluxo com uma fotografia consistente dos dados. A lista de próximos compromissos limita itens de apresentação, sem limitar a soma financeira aos itens exibidos. Resumo mensal e budgets possuem seus próprios períodos e não devem ser interpretados como outra versão da janela móvel.

No Planning, `SimulateSpendingUseCase` acrescenta o gasto na data inicial e usa o mesmo motor. Sobre o exemplo, um gasto hipotético de R$ 1.600 deixa o saldo imediato em R$ 400 e produz mínimo de -R$ 100 em 10/01, apesar do fechamento final de R$ 100. A avaliação identifica pressão de caixa que o saldo final positivo esconderia.

Com reserva configurada, o mínimo após gasto determina a margem projetada. Mínimo negativo gera alerta de alto comprometimento; mínimo não negativo abaixo da reserva exige cautela; preservar a reserva permite avaliação dentro da margem. Sem reserva, o sistema pode apresentar déficit objetivo, mas não atribui avaliação favorável de margem apenas por não haver mínimo negativo.

O resultado distingue déficit que já existia de déficit introduzido pela simulação. Campos legados de disponibilidade e margem mantêm suas fórmulas, mas não substituem os indicadores cronológicos na avaliação. **Simular não registra, agenda ou confirma a compra.**

## Limites da interpretação

O indicador de confiabilidade pode sinalizar cobertura limitada de dados externos e impedir avaliação favorável no Planning. Ele não garante completude bancária, não amplia o horizonte e não busca automaticamente uma obrigação depois da borda.

A reserva é um colchão configurado, não uma incorporação automática de dívidas futuras. A projeção depende das informações conhecidas, das datas e da elegibilidade dos registros. Conforme o tempo passa, eventos entram na janela e indicadores podem mudar sem alteração financeira naquele dia.

Para entender as entidades, consulte [domínio](domain.md). Para transações de leitura e composição do motor, veja [arquitetura](architecture.md). [Histórico e evidências](internal/README.md) são complementares à descrição atual.
