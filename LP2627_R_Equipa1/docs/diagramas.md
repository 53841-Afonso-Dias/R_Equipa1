# Diagramas – Gestão de Ocorrências (LP 2026/2027, Recurso)

Cola cada bloco em https://mermaid.live para exportar PNG/SVG e inseri-lo no relatório.

## Diagrama de classes

```mermaid
classDiagram
    class Utilizador {
        +Long id
        +String nome
        +String email
        +String password
        +Perfil perfil
    }
    class Categoria {
        +Long id
        +String nome
    }
    class Local {
        +Long id
        +String nome
    }
    class Ocorrencia {
        +Long id
        +String descricao
        +Estado estado
        +LocalDateTime dataRegisto
        +LocalDateTime dataAtribuicao
        +LocalDateTime dataUltimaAlteracao
        +LocalDateTime dataResolucao
        +String descricaoResolucao
    }
    class Perfil {
        <<enumeration>>
        ESTUDANTE
        COLABORADOR
        GESTOR
    }
    class Estado {
        <<enumeration>>
        REPORTADA
        EM_TRATAMENTO
        RESOLVIDA
    }
    Utilizador "1" --> "0..*" Ocorrencia : reportadaPor
    Utilizador "0..1" --> "0..*" Ocorrencia : atribuidaA (colaborador)
    Utilizador "0..1" --> "0..*" Ocorrencia : resolvidaPor (colaborador)
    Categoria "1" --> "0..*" Ocorrencia : classifica
    Local "1" --> "0..*" Ocorrencia : localiza
    Utilizador --> Perfil
    Ocorrencia --> Estado
```

## Modelo E-R

```mermaid
erDiagram
    UTILIZADOR ||--o{ OCORRENCIA : "reporta"
    UTILIZADOR |o--o{ OCORRENCIA : "é responsável"
    UTILIZADOR |o--o{ OCORRENCIA : "resolve"
    CATEGORIA ||--o{ OCORRENCIA : "classifica"
    LOCAIS ||--o{ OCORRENCIA : "localiza"

    UTILIZADOR {
        bigint id PK
        varchar nome
        varchar email UK
        varchar password
        varchar perfil
    }
    CATEGORIA {
        bigint id PK
        varchar nome UK
    }
    LOCAIS {
        bigint id PK
        varchar nome UK
    }
    OCORRENCIA {
        bigint id PK
        varchar descricao
        varchar estado
        timestamp data_registo
        timestamp data_atribuicao
        timestamp data_ultima_alteracao
        timestamp data_resolucao
        varchar descricao_resolucao
        bigint reportada_por_id FK
        bigint atribuida_a_id FK
        bigint resolvida_por_id FK
        bigint categoria_id FK
        bigint local_id FK
    }
```
