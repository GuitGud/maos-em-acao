# Requisitos e rastreabilidade

Referência: enunciado **Trabalho em grupo.pdf**, disponibilizado pelo solicitante. O PDF foi lido como especificação acadêmica. As decisões de publicar no GitHub público e realizar individualmente vieram diretamente do usuário. O documento não foi incluído no repositório porque não é artefato autoral do projeto.

**Revisão de 14/10/2026:** consulte a [auditoria contra o PDF original](AUDITORIA_DE_REQUISITOS.md). O defeito identificado na soma de unidades diferentes foi corrigido nos novos relatórios e nos indicadores, com testes de regressão. Permanecem as pendências de equipe/entrega das interações com IA. “Implementado” não significa conformidade integral nem aprovação docente.

## Critérios do enunciado

| Critério | Evidência entregue | Situação |
|---|---|---|
| Sistema web | Angular em `frontend/`, Spring MVC em `web/` | Implementado |
| Banco relacional | H2 persistente local, configuração PostgreSQL, Flyway | Implementado; ambientes executados em VALIDACAO.md |
| Java | Código de domínio, aplicação e adaptadores Java 21 | Implementado |
| Funcionalidades completas, não apenas leitura | Comandos com validação, persistência, interface e testes | Implementado |
| 4 a 6 integrantes | Usuário informou **1 integrante** | **Divergência que exige autorização do professor** |
| Carga por integrante | Opção: 2 altas, ou 1 média + 2 baixas, ou 4 baixas | Escopo excede 2 candidatas a alta; classificação sujeita ao professor |
| Repositório público ou acesso docente | [GuitGud/maos-em-acao](https://github.com/GuitGud/maos-em-acao) | Publicado; CI aprovada |
| Descrição de domínio e linguagem onipresente | `DOMINIO_E_DDD.md` | Entregue |
| Mapa da história do usuário | `MAPA_DE_HISTORIAS.md` | Entregue |
| Protótipos de alta fidelidade | Interface executável, imagens e galeria em `prototipos/` | Entregue |
| Modelo em Context Mapper (CML) | `modelo/maos-em-acao.cml` e validador oficial separado | Entregue |
| Cenários BDD | `src/test/resources/features/*.feature` | Implementado |
| Automação com Cucumber | `RunCucumberTest`, passos por agregado e relatórios HTML/JSON | Implementado |
| DDD preliminar, estratégico, tático e operacional | `DOMINIO_E_DDD.md`, domínio e casos de uso | Documentado e aplicado no monólito |
| Arquitetura limpa | Dependências apontam para dentro; teste ArchUnit | Implementado |
| Quatro ou mais padrões da lista | Strategy, Observer, Decorator, Iterator, Proxy | Cinco padrões utilizados por fluxos reais |
| Persistência ORM | Entidades `*Row`, `JpaStore`, Hibernate/JPA | Implementado |
| Apresentação web | Angular responsivo com perfis | Implementado |
| Declaração de IA / interações | `USO_DE_IA.md` e registro do pedido/respostas | Uso declarado; entrega completa das interações ao professor pendente |

## Requisitos funcionais

| ID | Requisito verificável | Regras verificadas no Cucumber | Cenários |
|---|---|---|---|
| RF01 | Cadastrar voluntário pendente com senha protegida | E-mail normalizado e único, cadastro pendente, formato dos dados, limites da senha e credencial armazenada com hash | [pessoas.feature](../src/test/resources/features/pessoas.feature) |
| RF02 | Autenticar e encerrar sessão | Senha correta abre o painel, senha incorreta é recusada e logout encerra a sessão | [pessoas.feature](../src/test/resources/features/pessoas.feature) |
| RF03 | Aprovar cadastro e avisar voluntário | Permissão da gestão, aprovação única, aviso persistido e inscrição liberada | [pessoas.feature](../src/test/resources/features/pessoas.feature) |
| RF04 | Criar e editar campanha | Criação em rascunho, autorização da gestão, campos obrigatórios e edição bloqueada após encerrar | [campanhas.feature](../src/test/resources/features/campanhas.feature) |
| RF05 | Definir necessidade com meta por item | Item cadastrado, meta positiva, substituição da meta e bloqueio após encerrar | [campanhas.feature](../src/test/resources/features/campanhas.feature) |
| RF06 | Publicar e encerrar respeitando estados | Rascunho com necessidade para publicação e campanha publicada sem turno aberto para encerramento | [campanhas.feature](../src/test/resources/features/campanhas.feature) |
| RF07 | Cadastrar catálogo de itens e unidades | Campos obrigatórios, nome único sem distinção de caixa e saldo inicial zero | [estoque.feature](../src/test/resources/features/estoque.feature) |
| RF08 | Receber doações e manter histórico | Origem, autor, instante, quantidade positiva e campanha publicada | [estoque.feature](../src/test/resources/features/estoque.feature) |
| RF09 | Ajustar estoque mediante justificativa | Mudanças em ambos os sentidos, motivo obrigatório, tipos aceitos e limites de saldo | [estoque.feature](../src/test/resources/features/estoque.feature) |
| RF10 | Criar, editar, cancelar ou concluir turno | Datas, duração, capacidade, autorização, edição de turno aberto, conclusão após término e cancelamento das inscrições | [voluntariado.feature](../src/test/resources/features/voluntariado.feature) |
| RF11 | Inscrever, cancelar e reinscrever voluntário | Aprovação, campanha publicada, turno disponível, cancelamento pelo titular ou gestor antes do início e reinscrição no mesmo registro | [voluntariado.feature](../src/test/resources/features/voluntariado.feature) |
| RF12 | Impedir sobreposição, duplicidade e lotação | Vagas ocupadas por pessoas distintas, duplicidade apesar de vaga livre, conflitos ao se inscrever e ao editar turno, horários consecutivos permitidos | [voluntariado.feature](../src/test/resources/features/voluntariado.feature) |
| RF13 | Confirmar presença e calcular horas | Gestão informa presença ou ausência uma única vez após conclusão. A duração do turno determina as horas | [voluntariado.feature](../src/test/resources/features/voluntariado.feature) |
| RF14 | Registrar entrega com baixa atômica | Estoque suficiente, quantidade e destinatário válidos, participação na própria campanha, prioridade, saldo compartilhado e saída ligada à entrega | [distribuicao.feature](../src/test/resources/features/distribuicao.feature) |
| RF15 | Estornar uma entrega uma única vez | Gestão, motivo, devolução integral, preservação do histórico e estorno após encerramento | [distribuicao.feature](../src/test/resources/features/distribuicao.feature) |
| RF16 | Notificar alterações e registrar leitura | Eventos de turno e campanha, deduplicação, destinatário e leitura autorizada. A aprovação também gera aviso em [pessoas.feature](../src/test/resources/features/pessoas.feature) | [notificacoes.feature](../src/test/resources/features/notificacoes.feature) |
| RF17 | Salvar, baixar e excluir relatório | Acesso gerencial, totais por unidade, estornos excluídos, horas, conteúdo salvo e exclusão sem afetar estoque. O teste Playwright verifica o download TXT | [relatorios.feature](../src/test/resources/features/relatorios.feature) |
| RF18 | Registrar e editar feedback após presença | Presença confirmada, titular ou gestor, nota entre 1 e 5, comentário e uma avaliação por inscrição | [avaliacoes.feature](../src/test/resources/features/avaliacoes.feature) |
| RF19 | Calcular selos a partir das horas | Selo base sem horas, participação acima de zero e dedicação a partir de 20 horas | [pessoas.feature](../src/test/resources/features/pessoas.feature) |
| RF20 | Editar nome do próprio perfil | Nome obrigatório, atualização da própria conta e preservação dos outros dados | [pessoas.feature](../src/test/resources/features/pessoas.feature) |

O cenário de privacidade do painel também verifica campanhas e necessidades visíveis, dados do próprio voluntário e a restrição de movimentações e relatórios à gestão. [Cenários de pessoas](../src/test/resources/features/pessoas.feature)

`ConcurrencyTest` verifica a disputa pela última vaga, entregas simultâneas contra o mesmo saldo e rollback após mutação. O relatório `target/cucumber.html` mostra a execução de cada cenário e das linhas de exemplos.

## Requisitos não funcionais

| ID | Critério | Implementação / verificação |
|---|---|---|
| RNF01 | Backend Java e banco relacional | JDK 21+, Spring Boot 3.5.7, JPA, migrações |
| RNF02 | Integridade de saldo e vagas | Transações, locks pessimistas, `@Version`, constraints e testes concorrentes |
| RNF03 | Autorização no servidor | Perfil e propriedade validados nos casos de uso; frontend não decide permissões |
| RNF04 | Credenciais protegidas | BCrypt, sessão HttpOnly, SameSite, CSRF e ausência de hash nos DTOs |
| RNF05 | Reprodutibilidade | Wrapper Maven, versões fixadas, lockfile pnpm, CI |
| RNF06 | Separação de dependências | Domínio/aplicação sem Spring e JPA; ArchUnit |
| RNF07 | Usabilidade web | Formulários nomeados, feedback de erro, layout desktop/móvel, Playwright |
| RNF08 | Auditoria operacional | Movimentações imutáveis, autor/data, estorno explícito; não é auditoria completa de todas as edições |
| RNF09 | Internacionalização da entrega | UI, documentação e BDD em português; identificadores de código em inglês com mapeamento no glossário |

## Complexidade e responsabilidade individual

A classificação abaixo é uma **estimativa técnica**, não uma aprovação docente. Cadastrar um campo ou listar registros isoladamente não foi contabilizado como funcionalidade alta.

| Fluxo completo | Estimativa | Justificativa |
|---|---|---|
| Gerir campanha com necessidades e transições | Alta | Regras de publicação, agregados relacionados, encerramento condicionado, autorização e notificações |
| Gerir estoque por doações e ajustes | Alta | Entrada/saída, histórico, invariantes numéricas, transações, concorrência e rastreabilidade |
| Gerir turnos e participação | Alta | Capacidade, calendário, duplicidade, conflito, cancelamento, presença e horas |
| Distribuir e estornar doações | Alta | Estoque integrado, elegibilidade do autor, estratégia de prioridade e reversão única |
| Cadastro e aprovação | Média | Autenticação, proteção de senha, aprovação e perfis |
| Notificações internas | Média | Observer, persistência e controle de proprietário |
| Relatórios salvos | Média | Agregação e histórico de snapshots com Proxy de acesso |
| Feedback e perfil | Baixa/média | Escrita validada, limites, propriedade e estado da participação |

Responsabilidade real: todo o escopo pertence ao único integrante informado, com assistência de IA. Não há divisão nominal fictícia. Se o professor exigir equipe, será necessário formar o grupo e atribuir trabalho e autoria reais; documentação não substitui contribuições efetivas.
