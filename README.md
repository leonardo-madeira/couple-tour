# Documentação Técnica e Arquitetura do Sistema CoupleTour

A presente atividade do curso Ciência de Dados e Inteligência Artificial da Universidade Estadual de Londrina, disciplina Laboratório de Programação, ministrada pelo professor Gustavo T. Naozuka tem o objetivo de desenvolver uma aplicação web completa, aplicando os conceitos abordados ao longo do bimestre 3° Bimestre.

Autores:
- Gabriel Antônio Fabian Dors
- Leonardo Madeira Alves Pereira

## 1. Arquitetura Geral

O sistema CoupleTour é uma API REST construída com Spring Boot. Todas as rotas ficam sob o prefixo `/api` e trocam dados em JSON. O envio de fotos usa `multipart/form-data`. A aplicação não renderiza páginas: qualquer cliente (web, mobile) consome a API de forma independente. A persistência usa um banco de dados relacional MySQL. Arquivos binários são armazenados no Google Cloud Storage.

## 2. Estrutura do Banco de Dados

O banco de dados utiliza o esquema nomeado "stage". O projeto define tabelas estritas, empregando normalização e integridade referencial. 

Tabelas fundamentais:
* "usuarios": Armazena identificadores únicos extraídos de provedores externos, chaves internas geradas dinamicamente e chaves estrangeiras apontando para pronomes preferenciais.
* "lugares" e "categorias": Cadastro de destinos avaliados e seus respectivos agrupamentos lógicos.
* "relacionamentos": Estabelece conexões bilaterais entre dois perfis de usuário, possuindo um estado booleano de atividade.
* "avaliacao_individual": Mantém opiniões, descrições, notas seccionadas e configurações de visibilidade de maneira unívoca para cada usuário a respeito de um lugar.
* "fotos_avaliacao_individual": Armazena os caminhos lógicos remotos de imagens atreladas a uma avaliação, possuindo exclusão em cascata configurada no banco de dados.
* "casal_page_respostas": Armazena textos estáticos e URLs de imagens do perfil público do casal.
* "seguidores": Tabela pivot que vincula a chave de um usuário observador à chave primária de um relacionamento seguido, possuindo restrição de unicidade para evitar duplicações.

## 3. Autenticação e Segurança

A autenticação não usa Spring Security. Ela é feita por tokens JWT emitidos pelo `JwtService`.

O cliente obtém o token em `POST /api/auth/login` ou `POST /api/auth/cadastro` e o envia nas requisições seguintes pelo cabeçalho `Authorization: Bearer <token>`.

O `JwtAuthenticationFilter` intercepta todas as rotas `/api/**`, exceto `/api/auth/**`, `GET /api/pronomes` e requisições `OPTIONS`. Com um token válido, o filtro coloca o atributo `usuarioId` na requisição, e os controladores o leem via `@RequestAttribute`. Se o token estiver ausente, for inválido ou estiver expirado, o filtro responde `401` com o corpo de erro padrão.

O CORS de `/api/**` é configurado pela propriedade `app.cors.allowed-origins`.

## 4. Camada de Entidades (Modelos)

Esta camada mapeia as tabelas do esquema "stage" para objetos da linguagem Java, utilizando as anotações do ecossistema JPA (Java Persistence API).

As propriedades destas classes representam diretamente as colunas do banco de dados. Os relacionamentos mapeados com a anotação ManyToOne são configurados exclusivamente com a estratégia de busca FetchType.LAZY. Isso garante que instâncias aninhadas como objetos da classe Usuario ou Categoria não sejam recuperados automaticamente ao carregar um registro da classe AvaliacaoIndividual, poupando recursos operacionais do banco de dados. 

A entidade Relacionamento mantém explicitamente o relacionamento entre dois objetos Usuario, denominados na classe como usuarioA e usuarioB, garantindo traçabilidade das conexões interpessoais em todo o código.

## 5. Camada de Transferência (DTOs e Projeções)

Os Data Transfer Objects (DTOs) isolam e protegem as entidades mapeadas do banco de dados do contato direto com a camada de controladores e visualizações web.

A camada adota "Projections" nativas providas pelo ecossistema Spring Data JPA. Interfaces arquitetadas como FeedProjection e CasalSeguidoProjection definem apenas métodos "getter". Ao executar as junções pesadas nos repositórios, a interface do Hibernate converte os dados literais selecionados diretamente em instâncias concretas destas interfaces. Isso elimina a necessidade de inicializar as entidades base e injetá-las em construtores de DTOs manualmente.

Classes de manipulação complexa como CasalPageViewDTO funcionam como agregadores pesados. O CasalPageViewDTO transporta simultaneamente dados individuais do usuário A, do usuário B, dados de acompanhamento de seguidores e coleções de projeções utilizadas para renderizar blocos dinâmicos da interface web.

## 6. Camada de Acesso a Dados (Repositórios)

Os Repositórios definem interfaces que abstraem a comunicação direta com o banco de dados via JpaRepository.

Ao invés de dependência integral em métodos gerados automaticamente pelo Spring Data JPA, este projeto utiliza extensivamente anotações do tipo "@Query" declaradas como Native Queries. 

O arquivo FeedRepository.java é o componente crítico do acesso a dados. Ele ignora mapeamentos Hibernate em prol de consultas SQL brutas contendo cláusulas LEFT JOIN encadeadas, agregadores GROUP_CONCAT e manipulações cronológicas via instruções nativas do banco MySQL (INTERVAL). Esta abordagem garante a recuperação completa do Feed e fusão das notas isoladas do casal em um único disparo consolidado contra o sistema gerenciador de banco de dados.

## 7. Camada de Negócio (Serviços)

Onde ocorre a validação condicional e integração de fluxo, protegida pela anotação Transactional.

A classe CasalPageService é responsável por consolidar metadados dispersos no banco de dados. Ela realiza verificações constantes para descobrir qual usuário solicitou a página, compara contra os dois integrantes do relacionamento e constrói respostas seguras baseando-se no nível de acesso.

A classe PostagemService orquestra gravações de dados interdependentes. O fluxo inicia associando entidades secundárias e procede para o armazenamento de texto. Simultaneamente, este serviço itera sobre arquivos de imagem providos em requisições MultipartFile, delegando a subida dos binários para a classe GcpStorageService e aguardando resoluções externas antes de comitar URLs de forma persistente.

A classe VinculacaoService gerencia as máquinas de estado de relacionamentos. Produz chaves criptografadas de convite, valida expirações parciais e muda definitivamente o estado booleano de vinculação ativa que dita a visibilidade global do casal nos feeds principais.

## 8. Camada de Rotas (Controladores REST)

Os controladores são `@RestController`, recebem DTOs validados com `@Valid` e delegam toda a regra de negócio aos serviços. Eles respondem com o status HTTP adequado: `201` na criação, `204` em remoções e ações sem corpo.

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/auth/cadastro` | Cadastra usuário e devolve o token (`201`) |
| POST | `/api/auth/login` | Autentica e devolve o token |
| GET | `/api/usuarios/me` | Dados do usuário autenticado |
| GET | `/api/pronomes` | Lista pronomes (pública) |
| GET | `/api/categorias` | Lista categorias |
| GET | `/api/lugares?busca=` | Lista lugares, com filtro opcional por nome/categoria |
| GET | `/api/feed?categoriaId=` | Feed geral ou por categoria |
| GET | `/api/vinculacao` | Status do vínculo e token único do usuário |
| POST | `/api/vinculacao` | Vincula ao parceiro pelo `tokenParceiro` (`201`) |
| DELETE | `/api/vinculacao` | Desfaz o relacionamento ativo (`204`) |
| POST | `/api/postagens` | Cria avaliação (multipart: `lugarId`, `nota1..4`, `descricao`, `postVisibility`, `fotos`) (`201`) |
| GET | `/api/postagens/{lugarId}` | Avaliação do usuário para o lugar |
| PUT | `/api/postagens/{lugarId}` | Atualiza avaliação (multipart, aceita `fotosRemovidas`) |
| DELETE | `/api/postagens/{lugarId}` | Remove avaliação (`204`) |
| GET | `/api/casais/me` | Perfil do próprio casal |
| GET | `/api/casais/me/respostas` | Respostas e perguntas do perfil para edição |
| PUT | `/api/casais/me/respostas` | Salva respostas e foto de perfil (multipart: `resposta1..3`, `fotoPerfil`) |
| GET | `/api/casais/{publicId}` | Perfil público de um casal |
| POST | `/api/casais/{publicId}/seguidores` | Segue o casal (`204`) |
| DELETE | `/api/casais/{publicId}/seguidores` | Deixa de seguir o casal (`204`) |

## 9. Tratamento de Erros

O `GlobalExceptionHandler` (`@RestControllerAdvice`) centraliza o tratamento de erros. Todo erro segue o mesmo formato:

```json
{
  "timestamp": "2026-11-27T12:00:00Z",
  "status": 409,
  "erro": "Conflict",
  "mensagem": "Você já possui um relacionamento ativo.",
  "campos": null
}
```

Os serviços lançam exceções de domínio, todas filhas de `ApiException`, e cada uma carrega o seu status:

| Exceção | Status |
|---|---|
| `RecursoNaoEncontradoException` | 404 |
| `ConflitoException` | 409 |
| `RegraNegocioException` | 422 |
| `CredenciaisInvalidasException` | 401 |
| `AcessoNegadoException` | 403 |

O handler também trata os erros de validação com status `400`, preenchendo `campos` com a mensagem de cada campo inválido. Também respondem `400` o JSON malformado, o parâmetro ausente e o parâmetro com tipo inválido. Os demais casos são:
- método não suportado: `405`;
- `Content-Type` não suportado: `415`;
- upload acima do limite: `413`;
- rota inexistente: `404`;
- qualquer outro erro: `500`, com log no servidor.

## 10. Fluxos de Domínio Essenciais

Processo de Vincular e Desvincular:
O aplicativo atrela o início de conexões utilizando o algoritmo JWT assinado pelo serviço local, transmutando a chave do remetente em um pacote assinado. O destinatário engatilha a quebra do pacote através da rota associada. A verificação procede pela checagem de parcerias existentes. Em caso afirmativo a relação é atualizada para ativa. O processo de desvincular engatilha o sinal inverso no relacionamento, inabilitando instantaneamente as projeções conjuntas via consultas filtradas condicionalmente em toda a extensão do Repositório central de avaliações.

Processo de Avaliação de Múltiplos Arquivos:
A submissão flui desde formulários estáticos, sendo mapeada automaticamente em vetores de objetos MultipartFile pelo manipulador do controlador. Fotos marcadas explicitamente para exclusão pela interface são enviadas paralelamente através de propriedades contendo arrays de strings lógicas de deleção. O Serviço analisa os subconjuntos de entrada, efetua comandos locais de deleção em banco e simultaneamente executa requisições remotas (via SDK próprio ativado por credenciais ambientais providas via base64 decodificada em tempo real) para provisionar os novos arquivos na nuvem.

Processo de Visibilidade e Segurança:
Os posts possuem atributos nulos validados por coalescências manuais em SpEL nas páginas HTML. Um atributo omisso representa validação irrestrita. Atributos registrados como falsos nas postagens isolam completamente as ocorrências da exibição em consultas públicas, retendo-as contudo nas consultas exclusivas limitadas ao espaço reservado de navegação do relacionamento atrelado ao usuário.
