# Entrega

As quatro tarefas estão implementadas com testes das regras

## Decisões técnicas

### Tarefa 1: disponibilidade no `listar`
- **A disponibilidade é calculada a partir dos empréstimos ativos e não
  guardada.** Um contador separado ficaria errado quando tivesse um
  fluxo que esquecesse de atualizá-lo
- **Os empréstimos são contados uma vez para a lista inteira** e não uma vez
  por livro. Em memória o ganho é
  pequeno, mas um método por livro obrigaria uma leitura por linha se o
  armazenamento mudar e corrigir isso depois afetaria todos os que o chamam

### Tarefa 2: `buscar`
- **A busca é por trecho em título, autor e gênero, ignorando maiúsculas e
  acentos.**. Com isso, `romance` também acha *Neuromancer*

### Tarefa 3: `emprestar` e `devolver`
- **Os comandos recebem ids e não nomes.** Nomes podem ser
  ambíguos
- **No dia do prazo, o empréstimo ainda não está atrasado**
- **As regras são conferidas numa ordem fixa,** porque só o primeiro motivo
    aparece: primeiro o que o membro precisa resolver e por último a falta de exemplar
- **Regra extra: o membro não pega dois exemplares do mesmo título.** O
  `devolver <livro> <membro>` identifica o empréstimo pelo par livro + membro e
  a regra garante que esse par aponte para um empréstimo só
- **O `Loan` ganhou:**
  - **`id`:** o mesmo livro e membro se repetem no histórico.
  - **`dueDate` gravado,** em vez de calculado: se o prazo mudar, quem já pegou
    um livro mantém o prazo que valia quando pegou.
  - **`returnedAt`:** devolver marca a data em vez de apagar o registro.
- **O `Loan` responde fatos sobre si mesmo e as decisões da biblioteca ficam no service** Os records não validam os próprios dados, porque só o service os
  cria
- **`Clock` e `LoanPolicy` injetados no `LoanService`:** com um relógio fixo, o
  atraso fica testável e os limites mudam sem alterar o service.

### Tarefa 4: `membro <id>`
- **O service devolve a resposta pronta** (`ActiveLoan`: empréstimo, livro e
  dias de atraso), e o `cli` só formata
- **Os títulos são buscados em lote** pelo mesmo motivo da Tarefa 1.
- **O comando `membros` existe** porque os comandos pedem o id do membro e não
  havia como descobri-lo

### Para o projeto todo
- **O repositório responde "quais dados" e o service decide "o que fazer".** Os
  filtros e as contagens ficam nos repositórios
- **Erros:**
  - **Dois tipos de exceção:** recusa de regra (`BusinessException`) e recurso
    inexistente (`NotFoundException`)
  - **Tratamento num ponto só,** o `Shell`, para os comandos ficarem só com o
    caminho feliz.
  - **Erro inesperado:** o usuário vê uma mensagem genérica, os detalhes vão
    para `biblioteca.log`, e o programa continua
- **O que os services recebem:** ids quando o dado vem do usuário e objetos
  quando já veio de outro service
- **O que os services devolvem:** DTOs quando a resposta junta várias fontes e
  o record do `model` quando a resposta é o próprio dado, pois os records são
  imutáveis

### Testes
- **`LoanServiceTest` cobre as regras das Tarefas 1, 3 e 4**.
  `CatalogServiceTest` cobre a busca e os ids inexistentes

## O que mudei no que já existia

Mantive a direção `cli → service → data` e dividi cada camada pelos mesmos três
assuntos: catálogo, membros e empréstimos.

- **`LibraryService` → `CatalogService`, `MemberService` e `LoanService`.** Ele
  misturava três assuntos. A disponibilidade ficou no `LoanService`, para que
  só ele acesse os empréstimos
- **`Library` → um repositório por assunto,** e os dados iniciais foram para
  `config/SeedData`. Cada service enxerga só os próprios dados e a camada de
  dados deixou de precisar do relógio.
- **O terminal saiu do `Main` e foi para o `cli`.**
  - **Grupos de comandos:** cada grupo (`CatalogCommands`, `MemberCommands`,
    `LoanCommands`) declara os próprios comandos, como um controller declara
    suas rotas.
  - **`Shell`:** só conhece a interface `CommandGroup` e gera a ajuda a partir
    dela. Considerei uma classe por comando, mas preferi manter juntos os
    comandos de um mesmo assunto.
  - **`Main`:** agora só monta as peças.
- **Pacotes novos para o que não pertence a uma camada só:**
  - **`dto` e `exception`:** o service produz e o `cli` consome;
  - **`util`:** o `TextNormalizer`, que não conhece regra de negócio;
  - **`config`:** log e dados iniciais.

  As camadas continuam planas, porque cada assunto tem poucas classes.

**O que me incomodou:**
- **O `Main` fazia o papel do `cli`** e usava `System.out` direto
- **`Library.loans()` entregava a lista interna,** que qualquer um podia
  alterar.
- **`LocalDate.now()` espalhado** impedia testar o atraso

## O que ficou de fora

Priorizei as
quatro tarefas e os testes, mas os dois cabem na estrutura atual:
- **Persistência em arquivo:** mudaria só os repositórios, que já são os únicos donos dos
  dados.
- **Relatório de atrasados:** seria uma consulta no `LoanRepository` e uma
  resposta no formato do `ActiveLoan`, que já traz os dias de atraso.

## O que faria diferente com mais tempo

- **Daria um motivo tipado a cada erro de negócio,** como um enum dentro da
  `BusinessException`, porque hoje é só uma frase e os testes checam
  trechos dela
- **Aceitaria nomes, além de ids, no `emprestar` e no `devolver`** e quando o nome combinasse com mais de
  um livro ou membro, o comando daria erro pedindo o id