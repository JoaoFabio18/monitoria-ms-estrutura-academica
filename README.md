# Sistema de Monitoria — Microsserviço de Estrutura Acadêmica (`ms-estrutura-academica`)

## Objetivo
Gerenciar a **estrutura acadêmica** do sistema: IES, centros acadêmicos, cursos e disciplinas, respeitando a hierarquia **IES → centro acadêmico → curso → disciplina**. Foi extraído do monolito (`InstituicaoController` e a parte de disciplinas do `CadastroController`).

## Funcionalidades (CRUD)
Rotas pelo Gateway (`:8080`) ou direto (`:8082`). O mesmo CRUD vale para os quatro recursos:

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/{recurso}` | Cadastra |
| `GET` | `/api/{recurso}` | Lista todos |
| `GET` | `/api/{recurso}/{id}` | Busca pelo id |
| `PUT` | `/api/{recurso}/{id}` | Atualiza (inclusive o `status`) |
| `DELETE` | `/api/{recurso}/{id}` | Exclui |

Recursos: `ies`, `centros-academicos`, `cursos`, `disciplinas`.
Extra: `GET /api/ies/estrutura` — relatório IES → centros acadêmicos → cursos (veio do monolito).

- Só é possível vincular a uma IES/centro/curso **ativo** (`status = true`).
- Não é possível excluir um registro que ainda tem filhos vinculados (ex.: curso com disciplinas) — retorna `409`.
- O campo **`status`** é usado pelo **Orquestrador do Gateway** para validar centro acadêmico, curso e disciplina.
- Erros com mensagem: `400` (campo obrigatório, vínculo inativo), `404` (não encontrado), `409` (duplicado ou com vínculos).
- Cada alteração é registrada no `ms-auditoria`; se ele estiver fora do ar, a operação continua.
- Registrado no Eureka como **`ms-estrutura-academica`**, porta **8082**.
- Banco H2 em memória — console: `http://localhost:8082/h2-console` (URL `jdbc:h2:mem:estruturadb`, usuário `sa`, sem senha).

### Exemplo
```json
POST /api/ies
{ "sigla": "UCSAL", "nome": "Universidade Católica do Salvador", "identificacaoReitor": "REITOR-1" }

POST /api/centros-academicos
{ "nome": "CCET", "identificacaoCoordenador": "COORD-CCET", "iesId": 1 }

POST /api/cursos
{ "sigla": "BES", "descricao": "Engenharia de Software", "turnos": "Noturno", "identificacaoCoordenador": "COORD-BES", "centroAcademicoId": 1 }

POST /api/disciplinas
{ "sigla": "POO", "descricao": "Programação Orientada a Objetos", "cargaHoraria": 60, "cursoId": 1 }
```

## Estrutura
```
client/            AuditoriaClient
config/            RestClientConfig
controller/        IesController, CentroAcademicoController, CursoController, DisciplinaController
dto/               *RequestDTO, *ResponseDTO, EstruturaIesDTO
model/entity/      Ies, CentroAcademico, Curso, Disciplina
model/repository/  IesRepository, CentroAcademicoRepository, CursoRepository, DisciplinaRepository
model/service/     IesService, CentroAcademicoService, CursoService, DisciplinaService
```

## Tecnologias
Java 17 · Spring Boot 4 · Spring Web MVC · Spring Data JPA · H2 · Eureka Client · Spring Cloud LoadBalancer

## Como executar
Com o `service-discovery` no ar:
```bash
./mvnw spring-boot:run
./mvnw test
```
