# Requisitos mínimos para publicar na Google Play

Situação do GoodLink frente aos requisitos globais da Google Play, pesquisados em 21/12/2026.
As regras da Play mudam todo ano: confirme no Play Console (Política > Conteúdo do app) antes de enviar.

Legenda: ✅ atende · ⚠️ parcial / verificar · ❌ não atende · 🔗 item do [roadmap](roadmap-seguranca-testes.md).

---

## 1. Conta de desenvolvedor

| Requisito | Situação | Observação |
|---|---|---|
| Conta no Play Console com identidade verificada | ⚠️ | Taxa única; verificação de identidade obrigatória |
| **Conta pessoal criada após 13/11/2023: teste fechado com no mínimo 12 testadores, inscritos sem parar por 14 dias**, antes de pedir acesso à produção | ❌ | Contas de organização têm regra diferente. Planejar ~3 semanas |
| E-mail de contato público do desenvolvedor | ⚠️ | Aparece na página da loja |

## 2. Requisitos técnicos

| Requisito | Situação | Observação |
|---|---|---|
| **Target API 36 (Android 16)** para apps novos e atualizações (celulares) | ❌ | Hoje `targetSdk 34` · 🔗 R4 |
| Formato **Android App Bundle (.aab)** | ❌ | 🔗 R3 |
| **Play App Signing** e chave de upload própria | ❌ | 🔗 R2 |
| `applicationId` definitivo (a Play recusa `com.example.*`) | ❌ | Hoje `com.example.goodlink` · 🔗 R1 |
| `versionCode` crescente a cada envio | ✅ | Hoje `4` |
| Suporte a 64 bits nas libs nativas | ✅ | A única lib nativa tem `arm64-v8a` |
| Suporte a páginas de memória de 16 KB (prazo final informado pela documentação do Android: 01/02/2027) | ⚠️ | Lib nativa do DataStore · 🔗 R6 |
| Só as permissões necessárias | ❌ | Remover `GET_ACCOUNTS` e `USE_CREDENTIALS` · 🔗 S5 |

## 3. Conteúdo do app (Política > Conteúdo do app)

| Requisito | Situação | Observação |
|---|---|---|
| **Política de privacidade em URL pública (web)**, citando o app e os dados coletados | ⚠️ | Existe dentro do app; precisa de uma página web |
| **Formulário de Segurança dos dados (Data safety)**: o que é coletado (nome, e-mail, ID, conteúdo, falhas/Crashlytics, desempenho, token FCM), por quê, se é criptografado em trânsito e como pedir exclusão | ❌ | Preencher no Console |
| **Exclusão de conta**: dentro do app **e** por um link web (sem precisar reinstalar o app) | ⚠️ | No app: ✅ ("Deletar conta"). Link web: ❌ |
| **Questionário de classificação indicativa (IARC)** | ❌ | Preencher no Console; app com conteúdo de usuários |
| **Público-alvo e conteúdo** (faixa etária; não direcionado a crianças) | ❌ | Se incluir menores de 13, entram regras de Famílias |
| **Declaração de anúncios** | ❌ | O app não tem anúncios: declarar "não" |
| **Acesso ao app para a revisão**: login de teste para o revisor da Google | ❌ | Fornecer conta de teste no Console |

## 4. Política de Conteúdo gerado pelo usuário (UGC)

O GoodLink é um app de UGC (publicações e comentários), então precisa de:

| Requisito | Situação | Observação |
|---|---|---|
| **Termos de uso aceitos antes de publicar**, sem como pular, separados da política de privacidade | ⚠️ | Cadastro por e-mail tem o aceite; conferir login Google/GitHub/anônimo |
| **Denunciar conteúdo** (publicações e comentários) | ✅ | "Reportar" no ⋮ do card, na tela da publicação e nos comentários |
| **Denunciar usuários** | ❌ | Não existe |
| **Bloquear usuários** (deixar de ver o conteúdo de alguém) | ❌ | Não existe |
| **Sistema de moderação contínuo** (alguém analisa as denúncias e remove conteúdo) | ❌ | As denúncias vão para a coleção `reports`, mas não há fluxo de análise |
| Proteção contra assédio | ⚠️ | Depende de bloqueio + moderação |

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
| App funcional, sem telas quebradas, para o revisor | ⚠️ | Depende de 🔗 S1/T2 |

## 7. Legislação brasileira (fora da Play, mas obrigatória)

| Requisito | Situação | Observação |
|---|---|---|
| **LGPD**: base legal, finalidade, direitos do titular (acesso, correção, exclusão), contato do controlador | ⚠️ | Conferir a política de privacidade |

---

## Fontes

- [Requisitos de nível de API alvo — Play Console Help](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en-GB)
- [Requisitos de teste para contas pessoais novas — Play Console Help](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Política de Conteúdo gerado pelo usuário — Play Console Help](https://support.google.com/googleplay/android-developer/answer/9876937)
- [Requisitos de exclusão de conta — Play Console Help](https://support.google.com/googleplay/android-developer/answer/13327111)
- [Suporte a páginas de 16 KB — Android Developers](https://developer.android.com/guide/practices/page-sizes)
- [Preparar apps para páginas de 16 KB — Android Developers Blog](https://android-developers.googleblog.com/2025/05/prepare-play-apps-for-devices-with-16kb-page-size.html)
