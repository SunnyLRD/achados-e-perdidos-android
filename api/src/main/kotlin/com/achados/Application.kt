package com.achados

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.staticResources
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

// ---------- Banco de dados: a tabela "itens" ----------

object Itens : Table("itens") {
    val id = integer("id").autoIncrement()
    val nome = varchar("nome", 100)
    val descricao = text("descricao")
    val categoria = varchar("categoria", 50)
    val local = varchar("local", 100)
    val tipo = varchar("tipo", 10) // PERDIDO ou ENCONTRADO
    val contato = varchar("contato", 100)
    val devolvido = bool("devolvido").default(false)

    override val primaryKey = PrimaryKey(id)
}

// ---------- Modelos que entram e saem da API (JSON) ----------

@Serializable
data class ItemRequest(
    val nome: String,
    val descricao: String = "",
    val categoria: String = "",
    val local: String,
    val tipo: String,
    val contato: String,
)

@Serializable
data class ItemResponse(
    val id: Int,
    val nome: String,
    val descricao: String,
    val categoria: String,
    val local: String,
    val tipo: String,
    val contato: String,
    val devolvido: Boolean,
)

@Serializable
data class Erro(val erro: String)

private fun ResultRow.paraResposta() = ItemResponse(
    id = this[Itens.id],
    nome = this[Itens.nome],
    descricao = this[Itens.descricao],
    categoria = this[Itens.categoria],
    local = this[Itens.local],
    tipo = this[Itens.tipo],
    contato = this[Itens.contato],
    devolvido = this[Itens.devolvido],
)

// ---------- Conexão com o PostgreSQL ----------

private fun conectarBanco() {
    val url = System.getenv("DB_URL") ?: "jdbc:postgresql://localhost:5432/achados_perdidos"
    val usuario = System.getenv("DB_USER") ?: "postgres"
    val senha = System.getenv("DB_PASSWORD") ?: "postgres"

    Database.connect(url, driver = "org.postgresql.Driver", user = usuario, password = senha)
    transaction { SchemaUtils.create(Itens) } // cria a tabela se ela ainda não existir
}

// ---------- Servidor e rotas ----------

fun main() {
    embeddedServer(Netty, port = 8080, module = Application::module).start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) { json() }
    conectarBanco()

    routing {
        // Primeira tela: serve o arquivo src/main/resources/static/index.html
        staticResources("/", "static")

        route("/itens") {
            // GET /itens?busca=garrafa&tipo=PERDIDO
            get {
                val busca = call.request.queryParameters["busca"]?.trim()?.lowercase()
                val tipo = call.request.queryParameters["tipo"]?.uppercase()

                val lista = transaction {
                    Itens.selectAll().map { it.paraResposta() }
                }.filter { item ->
                    val combinaBusca = busca.isNullOrEmpty() ||
                        item.nome.lowercase().contains(busca) ||
                        item.local.lowercase().contains(busca) ||
                        item.categoria.lowercase().contains(busca)
                    val combinaTipo = tipo.isNullOrEmpty() || item.tipo == tipo
                    combinaBusca && combinaTipo
                }.sortedByDescending { it.id }

                call.respond(lista)
            }

            // POST /itens  (cadastra um item perdido ou encontrado)
            post {
                val req = call.receive<ItemRequest>()
                val tipo = req.tipo.uppercase()

                if (req.nome.isBlank() || req.local.isBlank() || req.contato.isBlank()) {
                    call.respond(HttpStatusCode.BadRequest, Erro("Preencha nome, local e contato."))
                    return@post
                }
                if (tipo != "PERDIDO" && tipo != "ENCONTRADO") {
                    call.respond(HttpStatusCode.BadRequest, Erro("O tipo deve ser PERDIDO ou ENCONTRADO."))
                    return@post
                }

                val novoId = transaction {
                    Itens.insert {
                        it[nome] = req.nome.trim()
                        it[descricao] = req.descricao.trim()
                        it[categoria] = req.categoria.trim()
                        it[local] = req.local.trim()
                        it[Itens.tipo] = tipo
                        it[contato] = req.contato.trim()
                    }[Itens.id]
                }

                val criado = transaction {
                    Itens.selectAll().where { Itens.id eq novoId }.single().paraResposta()
                }
                call.respond(HttpStatusCode.Created, criado)
            }

            // PATCH /itens/{id}/devolvido  (marca como devolvido)
            patch("/{id}/devolvido") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, Erro("Id inválido."))
                    return@patch
                }

                val alterados = transaction {
                    Itens.update({ Itens.id eq id }) { it[devolvido] = true }
                }

                if (alterados == 0) {
                    call.respond(HttpStatusCode.NotFound, Erro("Item não encontrado."))
                } else {
                    call.respond(HttpStatusCode.NoContent)
                }
            }
        }
    }
}
