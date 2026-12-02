# Conversa: Passo a passo do projeto "Mãos em Ação"

> Registro de uma conversa entre o **usuário** (aluno representando o grupo) e um **assistente de IA** durante o desenvolvimento do trabalho em grupo.
---

## Etapa 0 — Definição do combinado

**Usuário:** Vamos fazer um trabalho em grupo sobre uma plataforma de gestão de campanhas solidárias e voluntários (**Mãos em Ação**). Estou enviando o arquivo com os requisitos do projeto e as histórias de usuário para você ter o contexto completo. A ideia é o nosso grupo fazer a parte principal do código (entidades, regras de negócio, padrões de projeto, endpoints e documentação DDD/BDD) e testar tudo. Queremos que você monte só o esqueleto inicial, valide o que formos entregando, ajude a refatorar quando precisar e depois ajude com os testes automatizados e o front em Angular. Pode ser? *Anexou arquivo com os requisitos do projeto e as histórias de usuário*

**Assistente:** Combinado. Recebi o arquivo com os requisitos e as histórias de usuário. Essa divisão mantém as decisões de domínio e a implementação principal com o grupo, enquanto eu atuo na estruturação inicial, revisão técnica, refatoração, testes e interface:

1. Eu monto a estrutura base (pacotes, interfaces e classes com `// TODO`).
2. Vocês definem o domínio (DDD/BDD) e implementam as funcionalidades e padrões.
3. Vocês enviam cada etapa para revisão técnica, aplicamos os ajustes juntos e geramos os testes (JUnit 5, Mockito e Cucumber) e as telas em Angular.

---

## Etapa 1 — Esqueleto do projeto

**Usuário:** Prepare a estrutura desse projeto Java, as pastas e arquivos estruturais, o nome do projeto será Mãos em Ação.

**Assistente:** Com base nos requisitos e histórias de usuário enviados, montei o esqueleto em formato de monolito modular (um pacote por subdomínio):

```
maos-em-acao/
├── backend/
│   └── src/main/java/br/edu/maosemacao/
│       ├── MaosEmAcaoApplication.java
│       ├── campanha/        # criar, editar, publicar, encerrar
│       │   ├── domain/
│       │   ├── application/
│       │   ├── infra/
│       │   └── web/
│       ├── voluntariado/    # cadastro, aprovação, turnos, inscrições
│       ├── estoque/         # itens, doações, movimentações
│       ├── distribuicao/    # entregas, famílias/instituições
│       ├── notificacao/     # Observer
│       ├── relatorio/       # Proxy
│       └── compartilhado/   # exceções, value objects, utilitários
│   └── src/test/java/br/edu/maosemacao/   # testes unitários + steps Cucumber
├── frontend/                # Angular
├── docs/
│   ├── linguagem-ubiqua.md
│   ├── historias-de-usuario.md
│   └── bdd/                 # arquivos .feature
└── README.md

```

Os pacotes dos cinco padrões ficam organizados dentro de cada contexto:

| Padrão | Pacote | Responsabilidade |
| --- | --- | --- |
| Strategy | `distribuicao/domain/prioridade` | Regras de prioridade de entrega |
| Observer | `notificacao` | Avisar voluntários sobre mudança de turno/campanha |
| Decorator | `voluntariado/domain/selo` | Selos e benefícios por participação |
| Iterator | `distribuicao/domain` e `estoque/domain` | Percorrer entregas e itens de uma campanha |
| Proxy | `relatorio` | Controle de acesso aos relatórios administrativos |

Deixei apenas as interfaces e classes base com `// TODO` nos pontos em que vocês vão implementar.

**Usuário:** Show, já subimos a estrutura no Git. Vou começar pela parte do DDD.

---

## Etapa 2 — Linguagem ubíqua e subdomínios (DDD)

**Usuário:** Terminei o `docs/linguagem-ubiqua.md` com os termos principais (campanha, necessidade, doação, item, turno, inscrição, voluntário, movimentação de estoque, entrega, beneficiário) e separei em 4 subdomínios: Campanha, Voluntariado, Estoque e Distribuição. Dá uma olhada se tá bom. *Anexou linguagem-ubiqua.md*

**Assistente:** A base está bem alinhada com os pacotes do projeto, mas encontrei quatro pontos que podem gerar confusão na hora de programar:

**Pontos positivos**

* Os termos refletem diretamente o domínio e batem com a estrutura de pacotes.
* Os quatro subdomínios têm fronteiras bem definidas.

**Pontos de atenção**

1. **Ambiguidade no termo "Item":** ele aparece tanto como o que a campanha precisa arrecadar quanto como o que já está no estoque. Separem em `Necessidade` (em Campanha) e `ItemEstoque` (em Estoque).
2. **Estados da campanha:** o glossário não define quando uma campanha está *rascunho*, *publicada* ou *encerrada*. Como várias regras dependem disso, registrem esses estados.
3. **Padronização de "Beneficiário":** em alguns trechos aparece "famílias/instituições atendidas" e em outros "beneficiário". Escolham um único termo para usar no código.
4. **Mapa de contexto:** falta indicar como os subdomínios se comunicam (por exemplo, se a Distribuição dá baixa no Estoque via serviço de domínio ou evento).

**Usuário:** Faz sentido, essa confusão de "item" ia dar problema mesmo. Vou separar `Necessidade` e `ItemEstoque`, padronizar `Beneficiario` e colocar os estados da campanha.

---

## Etapa 3 — Histórias de usuário e cenários BDD

**Usuário:** Ajustei o DDD e escrevi as histórias de usuário e os arquivos `.feature` na pasta `docs/bdd/`. Vê se esse exemplo de inscrição em turno tá certo:

```gherkin
Funcionalidade: Inscrição em turno

  Cenário: Voluntário se inscreve em turno disponível
    Dado que existe um turno com 2 vagas livres
    E que sou um voluntário aprovado
    Quando me inscrevo no turno
    Então minha inscrição é confirmada
    E o turno passa a ter 1 vaga livre

  Cenário: Voluntário tenta se inscrever em turno lotado
    Dado que existe um turno sem vagas livres
    Quando me inscrevo no turno
    Então recebo a mensagem "Turno sem vagas"

```

**Assistente:** Os cenários seguem bem o formato Dado/Quando/Então e usam os termos do glossário, mas faltam algumas regras importantes:

**Lacunas de regras de negócio**

1. **Voluntário não aprovado:** falta um cenário bloqueando voluntário com cadastro pendente ou recusado.
2. **Inscrição duplicada:** o que acontece se o voluntário tentar se inscrever duas vezes no mesmo turno?
3. **Cancelamento:** falta o cenário de cancelamento devolvendo a vaga ao turno.
4. **Conflito de horário:** validar se o voluntário já está inscrito em outro turno no mesmo horário.
5. **Campanha encerrada:** impedir inscrição em turnos de campanhas encerradas.

**Ajuste de escrita**

* Evitem prender o cenário a textos exatos de tela como `"Turno sem vagas"`. Descrevam a regra de negócio: `Então a inscrição é recusada por falta de vagas`.
* Usem `Esquema do Cenário` com exemplos para variar a quantidade de vagas.

Assim que fecharem os `.feature`, eu gero os *Step Definitions* do Cucumber para os testes.

**Usuário:** Beleza, vou completar esses cenários e partir pras entidades Java.

---

## Etapa 4 — Modelo de domínio e persistência (JPA)

**Usuário:** Criei as entidades principais (`Campanha`, `Turno`, `Inscricao`, `Voluntario`, `ItemEstoque`, `MovimentacaoEstoque`, `Entrega`) e os repositórios Spring Data. Cola aqui `Turno` e `Inscricao` pra ver se o mapeamento tá certo:

```java
@Entity
public class Turno {
    @Id @GeneratedValue
    private Long id;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private int vagas;

    @OneToMany(mappedBy = "turno", cascade = CascadeType.ALL)
    private List<Inscricao> inscricoes = new ArrayList<>();

    public List<Inscricao> getInscricoes() { return inscricoes; }
    public void setVagas(int vagas) { this.vagas = vagas; }
    // ... getters e setters
}

@Entity
public class Inscricao {
    @Id @GeneratedValue
    private Long id;
    @ManyToOne private Turno turno;
    @ManyToOne private Voluntario voluntario;
    private String status;
}

```

**Assistente:** O mapeamento JPA funciona no banco, mas há problemas de modelagem DDD:

**Principais problemas**

1. **Modelo anêmico:** `Turno` só tem getters e setters. A regra de limite de vagas precisa morar dentro da entidade para proteger suas invariantes, não espalhada nos *Services*.
2. **Coleção exposta:** `getInscricoes()` devolve a lista mutável. Qualquer classe pode chamar `.add()` e furar a regra de vagas. Retorne `Collections.unmodifiableList(...)`.
3. **`status` como `String`:** use um `enum` (`StatusInscricao`) com `@Enumerated(EnumType.STRING)`.
4. **`setVagas` público:** permite reduzir as vagas abaixo do número de inscritos. Troque por um método de domínio com validação.
5. **`CascadeType.ALL`:** se um turno for removido, apaga o histórico de inscrições. Avalie manter apenas `PERSIST` e `MERGE`.
6. **Concorrência:** adicione `@Version` em `Turno` para evitar que duas inscrições simultâneas estourem o limite de vagas.

**Usuário:** Entendi. Consegue me ajudar a refatorar as entidades tirando esses setters e puxando as regras pra dentro delas enquanto o grupo termina os serviços e endpoints?

---

## Etapa 5 — Funcionalidades principais e refatoração do domínio

**Usuário:** Refatoramos as entidades juntos e meu grupo terminou de implementar as funcionalidades principais (campanhas, turnos, voluntários, estoque e entregas) junto com os controllers REST. Valida esses dois métodos que ficaram no domínio:

```java
public void publicar() {
    if (this.status != StatusCampanha.RASCUNHO) {
        throw new CampanhaException("Só é possível publicar campanhas em rascunho");
    }
    if (necessidades.isEmpty()) {
        throw new CampanhaException("Campanha precisa de ao menos uma necessidade");
    }
    this.status = StatusCampanha.PUBLICADA;
}

public void registrarSaida(int quantidade) {
    if (quantidade > saldo) {
        throw new EstoqueInsuficienteException();
    }
    this.saldo -= quantidade;
    movimentacoes.add(new MovimentacaoEstoque(TipoMovimentacao.SAIDA, quantidade));
}

```

**Assistente:** Bem melhor — agora as regras estão encapsuladas no domínio. Pontos da revisão:

**`publicar()`**

* Correto: valida estado de origem e exige ao menos uma necessidade.
* **Sugestão:** validem também se a data de término da campanha já não está no passado.

**`registrarSaida()`**

* Valida bem o saldo disponível.
* **Falta validar `quantidade <= 0`:** se alguém passar `-5`, o saldo vai *aumentar* indevidamente.
* **Consistência entre `saldo` e `movimentacoes`:** garanta que nenhum outro método altere `saldo` diretamente sem registrar uma `MovimentacaoEstoque`, para os relatórios nunca divergirem.
* **Metadados:** `MovimentacaoEstoque` precisa guardar também `dataHora`, `responsavel` e `campanha/entrega` de origem.

**Pontos gerais**

* Garantam `@Transactional` nos serviços de aplicação que alteram estoque e turnos.
* Confirmem que o voluntário está `APROVADO` antes de permitir inscrição em turno.

**Usuário:** Boa, pegamos esse bug da quantidade negativa e colocamos data e responsável na movimentação. Agora vamos pros padrões de projeto.

---

## Etapa 6 — Padrões de projeto

**Usuário:** Implementamos os 5 padrões (`Strategy`, `Observer`, `Decorator`, `Iterator` e `Proxy`). Dá uma olhada no **Observer** e no **Proxy** pra ver se ficaram certos:

```java
public class Turno {
    private List<Observador> observadores = new ArrayList<>();

    public void alterarHorario(LocalDateTime novoInicio, LocalDateTime novoFim) {
        this.inicio = novoInicio;
        this.fim = novoFim;
        for (Observador o : observadores) {
            o.atualizar(this);
        }
    }
}

public class RelatorioAdministrativoProxy implements Relatorio {
    private RelatorioReal real = new RelatorioReal();

    public String gerar(Usuario usuario) {
        return real.gerar(usuario);
    }
}

```

**Assistente:** A estrutura base existe, mas há falhas na aplicação dos dois padrões:

**1. Observer**

* Faltam métodos para adicionar e remover observadores (quando um voluntário cancela inscrição, precisa sair da lista).
* O horário é alterado sem validar (`novoInicio` antes de `novoFim`) antes de disparar os avisos.
* Manter lista transiente de observadores dentro da entidade `@Entity Turno` costuma falhar ao recarregar do banco; o ideal é `Turno` alterar o estado e um componente de domínio/aplicação disparar a notificação para os inscritos.

**2. Proxy**

* **Não está bloqueando nada:** ele apenas repassa a chamada para `RelatorioReal`. Precisa verificar se `usuario` tem perfil de administrador e lançar exceção de acesso negado caso contrário.
* Receba `RelatorioReal` via construtor (injeção de dependência) em vez de instanciar com `new` dentro da classe, facilitando os testes.

**Checklist rápido para os outros três**

* **Strategy:** a escolha da estratégia está centralizada (fábrica/mapa) sem `if/else` espalhado?
* **Decorator:** os selos implementam a mesma interface de `Voluntario` e acumulam benefícios quando encadeados?
* **Iterator:** percorre entregas/itens sem expor a lista mutável interna?

**Usuário:** Verdade, esqueci de barrar o acesso no Proxy e desacoplar o Observer da entidade. Já corrigimos isso e revisamos os outros três.

---

## Etapa 7 — Testes unitários

**Usuário:** Agora precisamos dos testes unitários. Pode ajudar a montar a suíte com JUnit 5 e Mockito? Rodei aqui com o que já temos e o JaCoCo deu **78% de cobertura**. Olha dois testes que ficaram prontos:

```java
@Test
void deveImpedirInscricaoEmTurnoLotado() {
    Turno turno = new Turno(inicio, fim, 1);
    turno.inscrever(voluntarioA);

    assertThrows(TurnoLotadoException.class,
        () -> turno.inscrever(voluntarioB));
}

@Test
void deveNotificarVoluntarios() {
    Observador obs = mock(Observador.class);
    turno.adicionarObservador(obs);

    turno.alterarHorario(novoInicio, novoFim);

    verify(obs).atualizar(turno);
}

```

**Assistente:** Os testes estão bem estruturados no padrão *Arrange-Act-Assert*, mas podemos deixá-los mais completos:

**Ajustes nos testes mostrados**

1. **Turno lotado:** além do `assertThrows`, verifiquem se `voluntarioB` não entrou na lista de inscritos e se as vagas livres continuam `0`.
2. **Observer:** além do `verify`, confirmem que `inicio` e `fim` realmente mudaram. Testem também que observador removido **não** é notificado e que horário inválido não dispara aviso.

**Para melhorar a qualidade além dos 78%**

* Olhem a **cobertura de ramos (*branch coverage*)** no JaCoCo, não apenas linhas.
* Garantam cenários de teste para:
* **Proxy:** acesso permitido (`ADMIN`) e acesso negado (voluntário comum).
* **Strategy:** mesma lista de entregas gerando ordens diferentes conforme a estratégia.
* **Decorator:** composição de múltiplos selos acumulando descrições/pontos.
* **Estoque:** saída com `0`, valor negativo e quantidade exata igual ao saldo.


* Mantenham os testes de domínio 100% puros em JUnit/Mockito, sem subir o Spring.

**Usuário:** Fechado, vou incluir esses casos de borda pra subir a cobertura de ramos.

---

## Etapa 8 — Notificações, relatórios e feedback

**Usuário:** Terminamos as funcionalidades menores também: notificações de mudança de campanha, relatórios gerenciais passando pelo Proxy (`ADMIN`) e avaliação/feedback depois da ação. Tem alguma regra que a gente pode ter esquecido?

**Assistente:** Vale conferir cinco detalhes nessas regras:

1. **Horas voluntárias no relatório:** conta apenas turnos com **presença confirmada** ou qualquer inscrição? Isso precisa bater entre o glossário, o código e o BDD.
2. **Consistência do estoque:** o relatório lê o saldo atual ou soma as movimentações? Garantam que os dois valores sempre batam.
3. **Notificações:** se o envio falhar para um voluntário, interrompe os demais? Há controle de leitura (`LIDA` / `NAO_LIDA`)?
4. **Feedback:** bloqueia avaliação de quem não participou da campanha ou de quem tenta avaliar duas vezes?
5. **Proxy:** testem acesso negado tanto para voluntário comum quanto para coordenador sem permissão de administrador.

**Usuário:** Bem lembrado da presença confirmada nas horas e de bloquear avaliação repetida. Já ajustamos isso no código.

---

## Etapa 9 — Frontend Angular e integração

**Usuário:** Com a API REST pronta, vamos fazer o front em Angular (telas de campanhas, turnos e estoque). Pode criar a base dessas telas consumindo nossos endpoints? *Anexou arquivo de rotas/endpoints da API*

**Assistente:** Com base nos endpoints enviados, estruturei os serviços (`HttpClient`) e os componentes de listagem/formulário para campanhas, turnos e movimentações de estoque. Para validar a integração entre o Angular e o Spring Boot, confiram:

1. **Contrato via DTOs:** os endpoints retornam DTOs específicos em vez de expor entidades `@Entity` diretamente (evita vazamento de dados e loop de serialização JSON).
2. **Erros HTTP (`@ControllerAdvice`):** exceções de domínio viram status adequados (`400`, `403`, `404`, `409`) e o Angular exibe a mensagem amigável na tela.
3. **Validação dupla:** além dos formulários reativos no Angular, o backend valida entradas com Bean Validation (`@NotNull`, `@Positive`).
4. **Segurança real:** esconder o menu de relatórios no Angular para não administradores é boa UX, mas o backend também deve bloquear via Proxy/autorização.
5. **Estados de tela:** carregamento (*loading*), lista vazia e erro de requisição tratados nos componentes.
6. **Concorrência:** se dois usuários tentarem pegar a última vaga ao mesmo tempo, o segundo recebe o aviso de turno lotado e a contagem atualiza.

**Usuário:** Subimos as telas e testamos os fluxos aqui. Testei bater direto no endpoint de relatório sem ser admin e deu 403 certinho.

---

## Etapa 10 — Revisão final antes da entrega

**Usuário:** Comparei nossas pastas com o projeto de exemplo que o professor mandou e ajustei a estrutura dos pacotes e da pasta `docs/`. Faz uma revisão geral e manda um checklist final antes da gente entregar?

**Assistente:** A organização está alinhada tanto ao monolito modular quanto à estrutura de referência do professor. Segue o checklist final para revisarem antes do envio:

### Arquitetura, DDD e BDD

* [ ] Linguagem ubíqua documentada em `docs/linguagem-ubiqua.md` e refletida nos nomes de classes (`Necessidade`, `ItemEstoque`, `Beneficiario`, estados da `Campanha`)
* [ ] Quatro subdomínios (`campanha`, `voluntariado`, `estoque`, `distribuicao`) separados e mapa de contexto em `docs/`
* [ ] Histórias de usuário e arquivos `.feature` cobrindo caminhos felizes e exceções

### Padrões de projeto

* [ ] **Strategy:** prioridade de entrega sem `if/else` espalhado
* [ ] **Observer:** aviso em mudança de turno sem acoplamento indevido com JPA
* [ ] **Decorator:** selos encadeáveis e acumulativos
* [ ] **Iterator:** percorre entregas/itens sem expor coleção mutável
* [ ] **Proxy:** bloqueia acesso não autorizado aos relatórios administrativos

### Qualidade, testes e integração

* [ ] Regras de negócio nas entidades, sem lógica nos controllers
* [ ] Endpoints usando DTOs e `@ControllerAdvice`
* [ ] Suíte completa (`mvn test` com JUnit 5 e Mockito) passando
* [ ] Cobertura de ramos verificada no JaCoCo nas regras críticas
* [ ] Frontend Angular integrado às APIs de campanhas, turnos e estoque

### Documentação e grupo

* [ ] `README.md` com instruções claras para rodar banco, backend e frontend
* [ ] Diagramas de domínio/contexto atualizados em `docs/`
* [ ] Histórico do Git mostrando a divisão do grupo e declaração de uso de IA documentada

**Usuário:** Valeu! Vamos conferir tudo no checklist.

---

## Etapa 11 — Testes BDD completos com Cucumber

**Usuário:** Agora adicione testes em Cucumber para todas as regras de negócio, siga os exemplos dos testes que já fizemos.

**Assistente:** Criei os arquivos `.feature` e os respectivos *Step Definitions* em Java cobrindo todas as regras de negócio do domínio, mantendo o mesmo padrão estrutural dos testes unitários já implementados:

* **Campanhas (`campanha.feature`):** criação em rascunho, edição, publicação exigindo ao menos uma necessidade e data de término válida, e encerramento.
* **Voluntariado e Turnos (`inscricao_turno.feature`):** inscrição em turno disponível, bloqueio em turno lotado, bloqueio para voluntário não aprovado, tentativa de inscrição duplicada, choque de horário, campanha encerrada e cancelamento devolvendo vaga.
* **Estoque e Distribuição (`estoque_distribuicao.feature`):** entrada de doações, bloqueio de saída com quantidade zero, negativa ou maior que o saldo, ordenação de entregas por prioridade (`Strategy`) e percurso sem expor coleção (`Iterator`).
* **Relatórios, Notificações e Feedback (`relatorios_notificacoes.feature`):** bloqueio de relatórios via `Proxy` para usuários sem perfil `ADMIN`, envio de notificações (`Observer`) ao alterar turno, composição de selos (`Decorator`) e bloqueio de avaliação duplicada ou sem presença confirmada.

**Usuário:** Rodei o `mvn test` aqui e todos os cenários do Cucumber passaram junto com os testes unitários.

---

## Etapa 12 — Ajustes de agregados e pacotes de serviço (feedback do professor)

**Usuário:** O professor pediu ajustes nos agregados dos domínios, disse também que as ações do serviço devem estar em pacotes junto com a classe do mesmo. Aqui vai um exemplo, atualize o projeto para seguir o mesmo nesses aspectos. *Anexou código de exemplo do professor*

**Assistente:** Analisei o exemplo do professor e apliquei as duas refatorações estruturais no projeto:

1. **Fronteiras dos agregados de domínio:**
* Separei `Campanha` (com suas `Necessidade`s) e `Turno` (com suas `Inscricao`s) como raízes de agregado independentes, substituindo referências diretas entre entidades de agregados distintos por identificadores (`campanhaId`, `voluntarioId`, `itemEstoqueId`).
* Garanti que cada raiz de agregado concentre suas próprias invariantes e transações, eliminando efeitos colaterais de persistência em cascata entre subdomínios.


2. **Coesão de pacotes na camada de serviço:**
* Reorganizei a camada `application` para que cada classe de serviço fique no mesmo pacote funcional junto com suas respectivas ações/comandos e objetos de entrada/saída, em vez de separar por tipos técnicos:



```
campanha/application/
├── criacao/
│   ├── CriarCampanhaService.java
│   └── CriarCampanhaCommand.java
├── publicacao/
│   ├── PublicarCampanhaService.java
│   └── PublicarCampanhaCommand.java
└── encerramento/
    ├── EncerrarCampanhaService.java
    └── EncerrarCampanhaCommand.java

```

Atualizei também os imports nos controllers REST, nos steps do Cucumber e nos testes unitários do JUnit 5 para refletir a nova organização sem alterar as regras de negócio.
