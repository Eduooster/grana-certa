# Autenticação, autorização e ownership

O Grana-Certa usa autenticação local com JWT e verificações de propriedade dos recursos financeiros. Esta página descreve mecanismos existentes; não é certificação de segurança nem declaração de prontidão de infraestrutura pública.

## Cadastro e credenciais

O cadastro público cria usuário com role USER, credencial local, perfil financeiro permanente e carteira inicial. Validações de entrada e limites do encoder são aplicados antes de persistir a operação. Senha não é armazenada em texto puro: o adapter usa o `BCryptPasswordEncoder` configurado no Spring Security.

O login exige usuário ativo e credencial disponível. Quando não encontra usuário/credencial utilizável, executa uma comparação sintética com BCrypt e devolve erro genérico. Isso reduz diferenças óbvias entre caminhos de autenticação; não significa tempo constante garantido nem elimina toda possibilidade de enumeração, especialmente no cadastro.

Não há endpoint administrativo completo de gerenciamento de usuários apenas porque o modelo possui USER e ADMIN. O perfil financeiro controla configurações financeiras do próprio usuário, não senha ou administração da conta de login.

## Token e sessão

A API é stateless no gerenciamento de sessão HTTP. O JWT é assinado com HS256; o segredo deve ser fornecido explicitamente pelo ambiente, com pelo menos 32 bytes UTF-8. Tokens possuem issuer, subject UUID do usuário, expiração e claims como email, role e nome informativo. A validade emitida atualmente é de 20 horas.

O filtro verifica assinatura/emissor/expiração e consulta o usuário ativo no banco. A identidade e a role usadas para construir o principal refletem esse usuário persistido. A claim `name` serve à apresentação do avatar, sem decidir autorização; sua ausência em tokens anteriores não invalida por si só a sessão.

Stateless não significa ausência de consultas ao banco. Também não equivale a revogação individual de token: não há fluxo comprovado de refresh ou lista individual de revogação. Alterar o segredo afeta tokens assinados com a chave anterior.

No aplicativo, a sessão é persistida pelo mecanismo existente, com SecureStore no ambiente nativo e armazenamento web no navegador. O cliente envia Bearer, verifica expiração e reage a respostas 401. Essas escolhas não tornam os dois armazenamentos equivalentes em proteção: a segurança do navegador e do dispositivo continua relevante.

## Três verificações diferentes

| Conceito | Pergunta respondida |
| --- | --- |
| Autenticação | Quem está fazendo a requisição? |
| Autorização | A ação é permitida nesse contexto? |
| Ownership | O recurso financeiro pertence ao usuário autenticado? |

Controllers obtêm identidade do principal, enquanto casos de uso e consultas validam conta, categoria e recursos associados. Enviar um `userId` ou conhecer o UUID de outra pessoa não autoriza usar seus recursos.

USER e ADMIN podem operar seus próprios dados financeiros; a role ADMIN não concede automaticamente acesso aos dados financeiros de outros usuários. Categorias de sistema possuem políticas próprias de leitura/uso/alteração, distintas das categorias privadas.

Ownership também vale para vínculos: uma conta não pode financiar uma operação alheia apenas por estar relacionada a um registro já persistido. Há verificações específicas em fluxos de fatura, recorrência, transferência e criação de movimentações, além dos controles HTTP.

## Respostas e configuração HTTP

Em termos gerais, 401 identifica falha/ausência de autenticação; 403 representa ação proibida; operações com busca por proprietário podem responder 404 tanto para recurso inexistente quanto alheio. Não é uma matriz uniforme para qualquer falha: validações e conflitos de domínio possuem respostas próprias.

A cadeia Spring Security mantém entry point e denied handler explícitos. O processamento interno de erro não deve expor detalhes técnicos. Documentação de API e autenticação possuem rotas públicas; isso não libera as operações financeiras do Swagger de enviar token.

CORS permite origens locais explícitas e os métodos usados pela aplicação, incluindo PATCH; não habilita credentials CORS. É uma política de navegador, não substituto para autenticação/ownership. Uma implantação com outra origem precisará de configuração apropriada, sem assumir que o exemplo local é uma política pública universal.

O console H2 só é liberado no profile explícito de desenvolvimento, não na configuração padrão PostgreSQL. Segredos de banco, JWT e integrações devem ser fornecidos ao processo; arquivos `.env` do backend não são carregados automaticamente pelo Spring Boot. Não usar segredos sintéticos dos testes fora de seu contexto.

## Integrações e evidência

Webhooks externos não são sessões de usuário. A infraestrutura Pluggy possui configuração/proteção própria; sua existência não comprova homologação da integração em produção. O núcleo manual pode ser executado com essa integração desativada.

Testes de autenticação, ownership, erros HTTP e concorrência de operações financeiras estão presentes no backend. Há testes unitários e integrações PostgreSQL. Eles sustentam cenários específicos, não uma afirmação de ausência universal de vulnerabilidades. Relatórios anteriores preservam condições, escopo e data no [índice interno](internal/README.md).

## Limitações operacionais

Refresh/revogação individual não estão demonstrados como recursos disponíveis. Rate limiting operacional e controles externos de abuso não foram comprovados como implantação pronta. TLS, proxy, gestão operacional de segredos, backup e exposição pública não são certificados por esta documentação.

O projeto é de portfólio com MVP manual, não uma implantação pública de produção validada. A [execução local](local-manual-demo.md) explica os ambientes suportados; a [arquitetura](architecture.md) e o [domínio](domain.md) contextualizam os controles sem transformar esta página em uma auditoria.
