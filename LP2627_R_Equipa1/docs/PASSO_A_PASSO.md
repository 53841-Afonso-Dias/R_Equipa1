# Passo a passo até ao projeto completo

## 0. Calendário (confirmar com o professor)
O guia tem datas contraditórias (entrega 30 jan 2027; Moodle "22 jan 2026"; apresentação "6 fev 2026").
Pergunta a pmorais@upt.pt qual é a correta e planeia para a mais cedo.
A equipa e o tema têm de ser comunicados por email a pmorais@upt.pt (CC à equipa) até 28 nov ou 27 dez.

## 1. Preparar o ambiente
1. Instalar JDK 21 (ou 17: altera `java.version` e `maven.compiler.release` nos dois `pom.xml`).
2. Instalar Maven 3.9+ e o Eclipse ou IntelliJ IDEA.
3. Instalar e arrancar o **MySQL** (utilizador `root`, palavra-passe `password`, porta 3306). Se tiveres outra palavra-passe, altera `src/main/resources/hibernate.cfg.xml`. A base `lp2627_r_equipa1` é criada automaticamente e começa vazia: os dados inseres-os no menu da consola (`pt.upt.lp.consola.Main`).
3. `java -version` e `mvn -version` devem funcionar no terminal.

## 2. GitHub
1. Criar o repositório **LP2627_R_Equipa1** (E1 = equipa 1; muda se o número for outro).
2. Partilhar com **pmorais@upt.pt** e **tiago.bastos@upt.pt** (Settings → Collaborators).
3. Todos os elementos têm de fazer commits (conta para "Uso do GitHub", 5%).
4. Copiar para o repositório o conteúdo desta pasta e fazer o primeiro commit:
   ```bash
   git init && git add . && git commit -m "Estrutura inicial do projeto"
   git branch -M main && git remote add origin <URL> && git push -u origin main
   ```
5. Boas práticas: um branch por user story (`feature/us2-registar-ocorrencia`), commits pequenos com mensagens claras, merge via Pull Request.

## 3. Correr e testar a API
1. `mvn spring-boot:run`.
2. Abrir http://localhost:8080/swagger-ui.html → botão **Authorize** → `gestor@upt.pt` / `gestor123`.
3. Experimentar cada endpoint (ver tabela no README).
4. `mvn test` deve passar tudo (5 testes).
5. A API usa Hibernate com MySQL (`hibernate.cfg.xml`). Os testes (`mvn test`) usam H2 em memória (`hibernate-test.cfg.xml`).

## 4. Correr o cliente JavaFX
1. Com a API a correr: `mvn javafx:run`.
2. Testar o fluxo completo:
   estudante regista → gestor atribui → colaborador "Iniciar tratamento" → colaborador "Resolver..." → gestor pesquisa/filtra → estudante vê o estado.
3. Em IntelliJ: abrir as pastas `api` e `client` como projetos Maven (ou criar um pom pai se preferires um só projeto).

## 5. Preparar-te para a discussão do código (40% de cada componente; mínimo 10/20)
Todos os elementos têm de saber explicar:
- Camadas: `controller` (HTTP) → `service` (classes `Gere...`: regras de negócio + Hibernate `Session`/`Transaction`) → `model` (entidades).
- Porque usamos DTOs (records) e não expomos as entidades.
- Mapeamento ORM: `hibernate.cfg.xml`, `HibernateUtil`, `@Entity`, `@ManyToOne`, `@JoinColumn`, `@Enumerated`.
- Máquina de estados em `OcorrenciaService` (REPORTADA → EM_TRATAMENTO → RESOLVIDA) e quem pode fazer cada transição.
- Segurança: HTTP Basic validado por `AutenticacaoInterceptor` (palavra-passe com hash SHA-256) e autorização por perfil em `Permissoes` + verificações de propriedade em `GereOcorrencias`.
- Validação de erros: Bean Validation nos DTOs, `GlobalExceptionHandler`, códigos 400/401/403/404/409.
- Filtros combináveis e pesquisa por palavras-chave com a Criteria API do Hibernate (`GereOcorrencias.pesquisar`).
- No cliente: `ApiClient` (HttpClient + Jackson), `MainView` por perfil, tratamento de erros com `Alert`.

## 6. Relatório (15%) – seguir as normas de formatação da UPT
1. **Introdução**: contexto, objetivos, tecnologias (Java, Spring Boot, Hibernate, JavaFX, Maven, Git).
2. **Especificação de requisitos – product backlog**: as 10 user stories do Planner com critérios de aceitação + diagrama de classes (`docs/diagramas.md`). Podes acrescentar print do Planner.
3. **Desenho – modelo de dados**: diagrama E-R, tabela com atributos, PK e FK (`docs/diagramas.md`).
4. **Conclusão**: o que correu bem / mal / melhorias (ex.: JWT em vez de Basic, paginação, notificações por email, fotos nas ocorrências).
5. **Anexos**: Declaração de Autoria (modelo no Regulamento Pedagógico).

## 7. Entrega
1. Ficheiros com o nome **R_Equipa1** (ex.: `R_Equipa1.zip` com API + cliente, e o relatório em PDF). Um só elemento submete no Moodle.
2. Antes de submeter: `mvn clean test` na API, apagar as pastas `target/` e `data/`, confirmar que o repositório GitHub está atualizado.

## 8. Apresentação (40% de cada componente)
Diapositivos curtos: problema → user stories → arquitetura → demo ao vivo (1 fluxo completo) → pontos fortes/fracos → conclusão. Respeitar o tempo e treinar a voz.


> **Atualização:** o projeto é agora um único projeto Maven (`LP2627_R_Equipa1`), com a API em `pt.upt.lp.api` e o cliente em `pt.upt.lp.cliente`. Os comandos `mvn spring-boot:run`, `mvn javafx:run` e `mvn test` correm todos na pasta raiz. No Eclipse: `File → Import → Existing Maven Projects` e escolher a pasta `LP2627_R_Equipa1` (uma só vez).

