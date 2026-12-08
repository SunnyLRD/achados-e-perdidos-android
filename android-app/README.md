# Achados e Perdidos (app Android)

Aplicativo Android para registrar e buscar itens perdidos ou encontrados no campus.
Feito em **Kotlin** com **Jetpack Compose** e banco de dados local **Room (SQLite)**,
seguindo o diagrama de casos de uso e o protótipo de telas da pasta `docs/`.

## Funcionalidades (casos de uso do diagrama)

| Caso de uso | Quem | Onde no app |
| --- | --- | --- |
| Fazer login / criar conta | Usuário e Administrador | Botão **Entrar** na tela inicial |
| Registrar item | Usuário | Botão **Cadastrar item** (exige login) |
| Buscar itens | Usuário | Campo de busca e filtros Todos / Perdidos / Encontrados |
| Ver detalhes | Usuário | Toque em um item da lista |
| Marcar como devolvido | Usuário | Botão na tela de detalhes (exige login) |
| Remover registro | Administrador | Botão na tela de detalhes (só aparece para admin) |

**Administrador de teste:** `admin@campus.com` / `admin123`

## Telas

1. Lista de itens (busca, filtros, etiquetas Perdido / Encontrado / Devolvido)
2. Cadastrar item (Perdi algo / Achei algo)
3. Detalhes do item
4. Login e criação de conta

## Tecnologias

- Kotlin 1.9 + Jetpack Compose (Material 3)
- Navigation Compose
- ViewModel + StateFlow
- Room (SQLite local; os dados ficam no próprio celular)

## Como rodar

1. Instale o [Android Studio](https://developer.android.com/studio) (versão recente).
2. `File > Open` e escolha esta pasta. Aguarde o **Gradle Sync** terminar.
3. No celular: ative **Opções do desenvolvedor > Depuração USB**, conecte o cabo e aceite a autorização.
   (Ou crie um emulador em `Device Manager`.)
4. Escolha o aparelho no topo do Android Studio e clique em **Run ▶**.

## Estrutura

```
app/src/main/kotlin/com/achados/
├── MainActivity.kt          navegação entre as telas
├── AchadosViewModel.kt      regras: login, busca, filtros, salvar, devolver, remover
├── data/                    banco de dados (Entidades, Daos, AppDatabase)
└── ui/                      telas (Lista, Cadastro, Detalhes, Login) e tema
docs/                        diagrama de casos de uso e protótipo
```
