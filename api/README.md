# Achados e perdidos

Sistema web para registrar e buscar itens perdidos ou encontrados no campus.

## Tecnologias
- Kotlin + Ktor (API)
- Exposed (acesso ao banco)
- PostgreSQL (banco de dados)
- HTML, CSS e JavaScript (primeira tela)

## Como rodar

1. Suba o banco (precisa do Docker):

```
docker run --name pg-achados -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=achados_perdidos -p 5432:5432 -d postgres:16
```

2. Abra a pasta no IntelliJ IDEA (ele importa o Gradle sozinho).
3. Rode a função `main` do arquivo `src/main/kotlin/com/achados/Application.kt`.
4. Abra http://localhost:8080 no navegador.

## Rotas da API

| Método | Rota | O que faz |
| --- | --- | --- |
| GET | /itens | Lista os itens (aceita `?busca=` e `?tipo=`) |
| POST | /itens | Cadastra um item |
| PATCH | /itens/{id}/devolvido | Marca o item como devolvido |

## Teste rápido da API

```
curl -X POST http://localhost:8080/itens -H "Content-Type: application/json" -d '{"nome":"Garrafa azul","local":"Biblioteca","tipo":"PERDIDO","contato":"aluno@email.com"}'
curl http://localhost:8080/itens
```

## Estrutura

- `schema.sql`: estrutura do banco
- `src/main/kotlin/com/achados/Application.kt`: API e conexão com o banco
- `src/main/resources/static/index.html`: primeira tela
