# Roadmap: segurança, testes e build de publicação

Objetivo: deixar o GoodLink **minimamente estável e seguro** para começar a cumprir os
requisitos da Google Play (ver [requisitos-play-store.md](requisitos-play-store.md)).

Base da avaliação (21/12/2026): OWASP MASVS (segurança mobile), Core App Quality do Android,
ISO/IEC 25010 (qualidade/testabilidade), Lint e regras do Firestore publicadas no Firebase.

Legenda de prioridade: 🔴 bloqueia publicação · 🟠 importante · 🟡 melhoria.

---

## Fase 0 — Preparação (base para os testes automatizados)

| # | Item | Prioridade | Como verificar |
|---|---|---|---|
| P1 | Trazer as regras do Firestore para o repositório (`firestore.rules` + `firebase.json`) | 🔴 | Arquivo versionado; `firebase deploy --only firestore:rules` publica a mesma versão |
| P2 | Configurar o **Firebase Emulator Suite** (Firestore + Auth) para testar sem mexer nos dados reais | 🔴 | `firebase emulators:start` sobe Firestore e Auth localmente |
| P3 | Fazer o app apontar para o emulador só no build de debug/teste (flag) | 🟠 | Testes instrumentados rodam contra o emulador |

## Fase 1 — Segurança (MASVS)

| # | Item | Prioridade | Situação hoje | Como verificar |
|---|---|---|---|---|
| S1 | **Fechar as regras do Firestore por coleção** (`repository`, `userComments`, `users`, `userFavorites`, `userRatings`, `userRepositories`, `reports`, `repositories`) | 🔴 | Qualquer usuário logado — inclusive anônimo — lê e escreve **tudo** | Testes de regras (S2) |
| | • `repository`: criar só logado e não anônimo, com dono = quem criou; editar/apagar só o dono; outros só alteram `likesCount`/`likedBy` em ±1 e só com o próprio uid | | | |
| | • `userComments`: criar com o próprio uid; editar texto/apagar só o autor; outros só mexem em like/dislike com o próprio uid | | | |
| | • `users/{uid}` e subcoleções: só o próprio usuário | | | |
| | • `reports`: só criar (ninguém lê pelo app) | | | |
| | • Anônimo: só leitura do feed e dos comentários | | | |
| S2 | **Testes automatizados das regras** com `@firebase/rules-unit-testing` no emulador: para cada coleção, o que deve ser permitido e o que deve ser negado (ex.: usuário B editando post do A → negado) | 🔴 | Não existe | `npm test` na pasta das regras, tudo verde |
| S3 | Remover dos logs o token FCM, nome e e-mail (`FCMMessagingService`, `FCMTokens`, `FragmentPageUserAccount`) e tirar `Log.d` do release via R8 | 🟠 | Dados sensíveis no logcat | `adb logcat` sem e-mail/token no build de release |
| S4 | Aceitar só links `http`/`https` ao publicar e ao abrir ("Abrir link") | 🟠 | Abre qualquer esquema | Teste unitário do validador de URL |
| S5 | Remover permissões obsoletas `GET_ACCOUNTS` e `USE_CREDENTIALS` | 🟠 | Declaradas no manifest | Manifest final sem elas |
| S6 | Ativar a **aplicação (enforcement) do App Check** no Firestore (provedor de debug para desenvolvimento) | 🟠 | App Check instalado, sem enforcement | Requisição sem token do app é recusada |
| S7 | Revisar regras de backup (`backup_rules.xml`/`data_extraction_rules.xml`) para não levar tokens/sessão | 🟡 | Modelo padrão | Arquivos revisados |
| S8 | Contagem de comentários em campo `commentsCount` atualizado de forma segura (hoje o app lê a coleção inteira para contar) | 🟡 | Lê tudo a cada abertura do feed | Feed lê só os posts |

## Fase 2 — Testabilidade

| # | Item | Prioridade | Situação hoje | Como verificar |
|---|---|---|---|---|
| T1 | **Testes unitários** (JUnit + Mockito) do que tem regra: `CommentPresenter`, casos de uso, mappers, validador de URL, ordenação/filtros do feed | 🔴 | Só o `ExampleUnitTest` (2+2) | `./gradlew testDebugUnitTest` verde |
| T2 | **Testes instrumentados** (Espresso) dos fluxos críticos contra o emulador: login, publicar, comentar, curtir, denunciar, anônimo só lê | 🟠 | Nenhum | `./gradlew connectedDebugAndroidTest` verde no celular/emulador |
| T3 | **CI no GitHub Actions**: build + Lint + testes unitários + testes de regras a cada push | 🟠 | Não existe | Badge/execução verde no GitHub |
| T4 | Zerar os **3 erros do Lint** e criar baseline para os 367 avisos | 🟠 | Lint falha o build | `./gradlew lintDebug` passa |
| T5 | Meta mínima de cobertura nas camadas `core` e `presentation` (ex.: 50%) com JaCoCo | 🟡 | 0% | Relatório JaCoCo |

## Fase 3 — Viabilidade do build de publicação

| # | Item | Prioridade | Situação hoje | Como verificar |
|---|---|---|---|---|
| R1 | Trocar o `applicationId` **`com.example.goodlink`** por um definitivo (ex.: `br.com.<seu-dominio>.goodlink`). A Play **recusa** pacotes `com.example`, e depois de publicado não muda mais | 🔴 | `com.example.goodlink` | Novo id no `build.gradle.kts` + app Firebase registrado com ele |
| R2 | Assinatura de release: keystore fora do Git, senhas em `~/.gradle/gradle.properties` ou variáveis de ambiente; ativar **Play App Signing** | 🔴 | Senhas de exemplo e keystore inexistente | `./gradlew bundleRelease` gera o `.aab` assinado |
| R3 | Gerar **AAB** (Android App Bundle) em vez de APK | 🔴 | Só APK debug | `app-release.aab` gerado |
| R4 | `compileSdk`/`targetSdk` **36** + atualizar AGP e dependências. Atenção: a partir do target 35 o Android força **edge-to-edge** — revisar as telas (barras de status/navegação) | 🔴 | 34 | App roda no target 36 sem conteúdo atrás das barras |
| R5 | Ativar **R8** (`isMinifyEnabled = true`, `isShrinkResources = true`) com regras para Firebase/modelos | 🟠 | Desligado | Release funciona igual ao debug (testes T2 no release) |
| R6 | Conferir **páginas de 16 KB**: o app tem uma lib nativa (`libdatastore_shared_counter.so`, do DataStore) — atualizar o DataStore e checar no App Bundle Explorer | 🟠 | Não verificado | Play Console sem aviso de 16 KB |
| R7 | Limpeza: recursos não usados (145), `PopUpComment`/`PopUpDescription`/botão ☰ que ficaram sem uso, `goodlink.sql` | 🟡 | Pendente | Lint sem `UnusedResources` |

## Ordem sugerida

1. **P1 → P2 → S1 → S2** (regras fechadas e provadas por teste — o item mais grave).
2. **S3 → S4 → S5 → T4** (correções pequenas de segurança e Lint).
3. **T1 → T3** (testes unitários e CI).
4. **R1 → R2 → R3 → R4 → R5 → R6** (build de publicação).
5. **T2, S6, S7, S8, T5, R7** (reforço).

Cada item só é marcado como feito com a verificação da coluna "Como verificar" passando.
