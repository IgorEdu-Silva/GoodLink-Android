# Requisitos mínimos para publicar na Google Play

Situação do GoodLink frente aos requisitos globais da Google Play, pesquisados em 21/12/2026.
Situação atualizada em 22/12/2026 com o que já foi implementado.
As regras da Play mudam todo ano: confirme no Play Console (Política > Conteúdo do app) antes de enviar.

Legenda: ✅ atende · ⚠️ parcial / verificar · ❌ não atende · 🔗 item do [roadmap](roadmap-seguranca-testes.md).

---

## 1. Conta de desenvolvedor

| Requisito | Situação | Observação |
|---|---|---|
| Conta no Play Console com identidade verificada | ⚠️ | Taxa única; verificação de identidade obrigatória |
| **Conta pessoal criada após 13/11/2023: teste fechado com no mínimo 12 testadores, inscritos sem parar por 14 dias**, antes de pedir acesso à produção | ❌ | Contas de organização têm regra diferente. Planejar ~3 semanas |
| E-mail de contato público do desenvolvedor | ⚠️ | Definido: igoreduardodev@gmail.com (já no app, nos Termos e na Política); falta informar no Console |

## 2. Requisitos técnicos

| Requisito | Situação | Observação |
|---|---|---|
| **Target API 36 (Android 16)** para apps novos e atualizações (celulares) | ✅ | `compileSdk`/`targetSdk` 36 · 🔗 R4 |
| Formato **Android App Bundle (.aab)** | ✅ | `app-release.aab` gerado · 🔗 R3 |
| **Play App Signing** e chave de upload própria | ⚠️ | Chave de upload fora do Git e `bundleRelease` assinado; o Play App Signing é ativado no Console · 🔗 R2 |
| `applicationId` definitivo (a Play recusa `com.example.*`) | ✅ | `io.github.igoredusilva.goodlink`, registrado no Firebase · 🔗 R1 |
| `versionCode` crescente a cada envio | ✅ | Hoje `4` |
| Suporte a 64 bits nas libs nativas | ✅ | A única lib nativa tem `arm64-v8a` |
| Suporte a páginas de memória de 16 KB (prazo final informado pela documentação do Android: 01/02/2027) | ✅ | `.so` alinhadas em 16 KB; conferir no App Bundle Explorer ao subir · 🔗 R6 |
| Só as permissões necessárias | ⚠️ | `GET_ACCOUNTS` e `USE_CREDENTIALS` removidas (manifest do app só com `INTERNET` e `ACCESS_NETWORK_STATE`); as permissões que o SDK do App Distribution traz ficam para a etapa da Play Store · 🔗 S5 |

## 3. Conteúdo do app (Política > Conteúdo do app)

| Requisito | Situação | Observação |
|---|---|---|
| **Política de privacidade em URL pública (web)**, citando o app e os dados coletados | ⚠️ | Reescrita (12 seções) e pronta como página do GitHub Pages: `site/privacidade.html` e `site/en/privacy.html`. Entra no ar com o commit e o push (`.github/workflows/pages.yml`) |
| **Formulário de Segurança dos dados (Data safety)**: o que é coletado (nome, e-mail, ID, conteúdo, falhas/Crashlytics, desempenho, token FCM), por quê, se é criptografado em trânsito e como pedir exclusão | ❌ | Preencher no Console |
| **Exclusão de conta**: dentro do app **e** por um link web (sem precisar reinstalar o app) | ⚠️ | No app: ✅ ("Deletar conta"). Link web: pronto em `site/excluir-conta.html` e `site/en/delete-account.html`; entra no ar com o commit e o push |
| **Questionário de classificação indicativa (IARC)** | ❌ | Preencher no Console; app com conteúdo de usuários |
| **Público-alvo e conteúdo** (faixa etária; não direcionado a crianças) | ⚠️ | Decidido: idade mínima de 13 anos (13 a 17 com autorização dos responsáveis), já nos Termos e na Política; falta declarar no Console |
| **Declaração de anúncios** | ❌ | O app não tem anúncios: declarar "não" |
| **Acesso ao app para a revisão**: login de teste para o revisor da Google | ⚠️ | A conta de teste já existe; falta informar no Console |

## 4. Política de Conteúdo gerado pelo usuário (UGC)

O GoodLink é um app de UGC (publicações e comentários), então precisa de:

| Requisito | Situação | Observação |
|---|---|---|
| **Termos de uso aceitos antes de publicar**, sem como pular, separados da política de privacidade | ⚠️ | Cadastro por e-mail tem o aceite obrigatório. Login com Google, GitHub e anônimo **não** pedem o aceite (conferido no código) |
| **Denunciar conteúdo** (publicações e comentários) | ✅ | "Reportar" no ⋮ do card, na tela da publicação e nos comentários |
| **Denunciar usuários** | ⚠️ | A denúncia é feita sobre a publicação ou o comentário; não há denúncia do usuário em si. O "Reportar" do comentário grava o id da publicação |
| **Bloquear usuários** (deixar de ver o conteúdo de alguém) | ✅ | Pelo menu da publicação ou do comentário; lista de bloqueados em Configurações > Privacidade |
| **Sistema de moderação contínuo** (alguém analisa as denúncias e remove conteúdo) | ⚠️ | As denúncias vão para a coleção `reports` e os Termos (seção 6) descrevem a moderação e o contato; não há painel nem fluxo de análise, a análise é manual no console do Firebase |
| Proteção contra assédio | ⚠️ | Bloqueio ✅; depende da moderação |

## 5. Página da loja (Store listing)

| Requisito | Situação | Observação |
|---|---|---|
| Nome do app (até 30 caracteres) | ⚠️ | "GoodLink" |
| Descrição curta (até 80) e completa (até 4.000) | ❌ | Escrever (PT e EN) |
| Ícone 512×512 PNG | ❌ | Gerar a partir do ícone atual |
| Imagem de destaque 1024×500 | ❌ | Criar |
| Mínimo de 2 capturas de tela de celular | ⚠️ | Há prints em `ux-audit/telas` — refazer limpos (só o app) |
| Categoria e tags | ❌ | Ex.: Educação |

## 6. Qualidade (Android vitals)

| Requisito | Situação | Observação |
|---|---|---|
| Taxa de travamentos percebida pelo usuário abaixo do limite de "mau comportamento" da Play | ⚠️ | Crashlytics ativo; medir no teste fechado |
| Taxa de ANR abaixo do limite da Play | ⚠️ | Medir no teste fechado |
| App funcional, sem telas quebradas, para o revisor | ✅ | 🔗 S1 e T2 concluídos: 7 fluxos críticos testados no celular |

## 7. Legislação brasileira (fora da Play, mas obrigatória)

| Requisito | Situação | Observação |
|---|---|---|
| **LGPD**: base legal, finalidade, direitos do titular (acesso, correção, exclusão), contato do controlador | ✅ | Política com controlador e contato, dados coletados, finalidade, bases legais, compartilhamento, retenção, direitos do titular e exclusão |

---

## Fontes

- [Requisitos de nível de API alvo — Play Console Help](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en-GB)
- [Requisitos de teste para contas pessoais novas — Play Console Help](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Política de Conteúdo gerado pelo usuário — Play Console Help](https://support.google.com/googleplay/android-developer/answer/9876937)
- [Requisitos de exclusão de conta — Play Console Help](https://support.google.com/googleplay/android-developer/answer/13327111)
- [Suporte a páginas de 16 KB — Android Developers](https://developer.android.com/guide/practices/page-sizes)
- [Preparar apps para páginas de 16 KB — Android Developers Blog](https://android-developers.googleblog.com/2025/05/prepare-play-apps-for-devices-with-16kb-page-size.html)
