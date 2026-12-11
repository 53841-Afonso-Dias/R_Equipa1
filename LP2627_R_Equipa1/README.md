# LP2627_R_Equipa1

Laboratório de Programação 2026/2027 (Época de Recurso) – Tema 1: Gestão de Ocorrências.
Um único projeto Maven com a **API REST** (Spring Boot + Hibernate) e o **cliente JavaFX**.

```
src/main/java/pt/upt/lp/api
   ├─ HibernateUtil.java      → SessionFactory (lê hibernate.cfg.xml)
   ├─ model/                  → entidades (Utilizador, Ocorrencia, Categoria, Local) + enums
   ├─ service/                → GereUtilizadores, GereOcorrencias, Tabelas (Hibernate)
   ├─ controller/             → endpoints REST
   ├─ dto/  exception/  config/
src/main/java/pt/upt/lp/consola → Main: menu interativo na consola
src/main/java/pt/upt/lp/cliente → cliente JavaFX
src/main/resources/hibernate.cfg.xml → ligação ao MySQL
src/test                      → testes da API (H2 em memória)
docs/                         → diagramas, coleção Postman, passo a passo
```

## Pré-requisitos
- JDK 21 e Maven
- **MySQL** a correr em `localhost:3306` com utilizador `root` / palavra-passe `password`
  (se for outra, altera `src/main/resources/hibernate.cfg.xml`). A base de dados `lp2627_r_equipa1`
  e as tabelas são criadas automaticamente.

## A base de dados começa VAZIA
Não há dados pré-inseridos. Primeiro cria os dados com o **menu da consola**.

## 1) Menu interativo (consola)
No Eclipse: botão direito em `pt/upt/lp/consola/Main.java` → Run As → Java Application.
Ordem sugerida: *Criar utilizador* (um Gestor, um Colaborador, um Estudante) → entrar como Gestor →
*Criar categoria* e *Criar local* → entrar como Estudante e *Registar ocorrência* → Gestor *Atribuir* →
Colaborador *Em tratamento* e *Resolver*.

## 2) API REST + cliente JavaFX (usam os mesmos dados)
```bash
mvn spring-boot:run     # API em http://localhost:8080  (Swagger: /swagger-ui.html)
mvn javafx:run          # Cliente (noutro terminal, com a API a correr)
mvn test                # testes (H2 em memória, criam os seus próprios dados)
```
Para entrar na API/cliente usa os utilizadores que criaste no menu (email + palavra-passe).
Se mudares a porta em `application.properties`, muda também `BASE_URL` em `ApiClient.java`.

## Endpoints
| Método | Caminho | Perfil | User story |
|---|---|---|---|
| POST | /api/auth/login | todos | US1 |
| POST | /api/ocorrencias | estudante, colaborador | US2 |
| GET | /api/ocorrencias/minhas | todos | US3, US7 |
| GET | /api/ocorrencias?estado&categoriaId&localId&q | gestor | US4, US10 |
| PATCH | /api/ocorrencias/{id}/atribuicao | gestor | US5 |
| GET | /api/utilizadores/colaboradores | gestor | US5 |
| GET | /api/ocorrencias/atribuidas | colaborador | US6 |
| PATCH | /api/ocorrencias/{id}/estado | colaborador responsável | US8 |
| PATCH | /api/ocorrencias/{id}/resolucao | colaborador responsável | US9 |
| GET | /api/ocorrencias/{id} | gestor, autor, responsável | detalhe |
| GET/POST | /api/categorias, /api/locais | todos / gestor (POST) | apoio |

## Postman
Importar `docs/postman/LP2627_Ocorrencias.postman_collection.json` e executar com o Collection Runner
(cria antes no menu os utilizadores gestor@upt.pt/gestor123, colab1@upt.pt/colab123, colab2@upt.pt/colab123,
aluno1@upt.pt/aluno123, aluno2@upt.pt/aluno123, mais uma categoria e um local; devem ficar com id 1).
