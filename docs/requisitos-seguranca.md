# Requisitos de segurança do GoodLink

Complementa o [roadmap de segurança e testes](roadmap-seguranca-testes.md) e os
[requisitos da Google Play](requisitos-play-store.md). Levantado em 21/12/2026.

Cada requisito tem um ID (`SEC-xx`), a referência de onde veio, a situação atual do GoodLink e
como provar que foi cumprido (de preferência com teste automatizado).

Legenda: ✅ atende · ⚠️ parcial · ❌ não atende · ⏳ aguardando a etapa da Play Store · ➖ não se aplica hoje · 🔗 item do roadmap.

---

## Referências usadas

**Padrões abertos (comunidade OWASP, mantidos no GitHub)**
- **OWASP MASVS v2** — padrão de verificação de segurança de apps móveis, dividido em 8 grupos:
  STORAGE, CRYPTO, AUTH, NETWORK, PLATFORM, CODE, RESILIENCE e PRIVACY. É a base deste documento.
  [github.com/OWASP/owasp-masvs](https://github.com/OWASP/owasp-masvs)
- **OWASP MASTG** — o guia de testes que mostra como verificar cada requisito do MASVS.
  [github.com/OWASP/owasp-mastg](https://github.com/OWASP/owasp-mastg)
- **OWASP Mobile Top 10 (2024)** — os 10 riscos mais comuns em apps móveis (M1 uso indevido de
  credenciais, M2 cadeia de suprimentos, M3 autenticação/autorização, …).
  [owasp.org/www-project-mobile-top-10](https://owasp.org/www-project-mobile-top-10/)

**Documentação oficial das plataformas**
- **Android — Melhore a segurança do seu app** (intents, componentes exportados, WebView, rede).
  [developer.android.com/privacy-and-security/security-best-practices](https://developer.android.com/privacy-and-security/security-best-practices)
- **Firebase — Checklist de segurança** (regras negando tudo por padrão, testes das regras no
  emulador e no CI, App Check, chaves de API).
  [firebase.google.com/support/guides/security-checklist](https://firebase.google.com/support/guides/security-checklist?hl=pt-BR)

**Empresas de segurança**
- **Cloudflare** — segurança de APIs: validação de esquema, limite de requisições (rate limiting),
  descoberta de endpoints escondidos. Para o GoodLink, o "servidor" é o Firestore, então essas ideias
  viram regras com validação de dados e limite de abuso.
  [cloudflare.com/learning/security/api/what-is-api-security](https://www.cloudflare.com/learning/security/api/what-is-api-security/)
- **Oversecured** — checklists públicos de segurança Android (ex.: WebView e intents).
  [blog.oversecured.com/Android-security-checklist-webview](https://blog.oversecured.com/Android-security-checklist-webview)

**Checklists da comunidade no GitHub (baseados no MASVS/MASTG)**
- [Protector47/mobile-app-security-guide](https://github.com/Protector47/mobile-app-security-guide) — 48 controles com passo de verificação, mapeados ao MASVS v2.
- [muellerberndt/android_app_security_checklist](https://github.com/muellerberndt/android_app_security_checklist) — checklist de design, teste e release (de um dos autores do MASTG).
- [SnollyG0st3r/android_app_security_checklist](https://github.com/SnollyG0st3r/android_app_security_checklist)

---

## 1. Acesso aos dados no servidor (Firestore) — MASVS-AUTH / Mobile Top 10 M3

O item mais importante: no Firebase, **quem protege os dados são as regras**, não o app.

| ID | Requisito | Situação | Como provar |
|---|---|---|---|
| SEC-01 | Regras começam **negando tudo** e liberam só o necessário, coleção por coleção | ✅ Regras negam tudo e liberam coleção por coleção (publicadas) · 🔗 S1 | Testes de regras no emulador |
| SEC-02 | Regras **versionadas no repositório** e publicadas a partir dele | ✅ `firebase/firestore.rules` no Git, publicado pelo `firebase deploy` · 🔗 P1 | `firestore.rules` no Git |
| SEC-03 | **Testes automatizados das regras** rodando no emulador e no CI (permitido × negado) | ✅ 43 testes no emulador, rodando no CI · 🔗 S2, T3 | `@firebase/rules-unit-testing` verde |
| SEC-04 | Cada usuário só edita/apaga **o que é dele** (posts, comentários, perfil, favoritos) | ✅ Testado nas regras | Teste: usuário B editando post do A → negado |
| SEC-05 | Ações de outros usuários limitadas ao mínimo (curtir = só ±1 com o próprio uid) | ✅ Curtida e comentário só ±1 com o próprio uid; testado | Teste: somar +10 curtidas → negado |
| SEC-06 | **Validação de dados nas regras** (tipos, campos permitidos, tamanho máximo de título, descrição, comentário; URL começando com `https://` ou `http://`) — o equivalente à "validação de esquema" da Cloudflare | ✅ Tipos, campos e tamanhos validados nas regras; testado | Teste: comentário com 100 mil caracteres → negado |
| SEC-07 | Usuário anônimo **só lê** | ✅ Testado nas regras e no teste instrumentado `anonimo_soLe` | Teste: anônimo criando post/comentário → negado |
| SEC-08 | `reports` (denúncias): só criar; ninguém lê nem apaga pelo app | ✅ Criar pelo app; ler/apagar só o próprio autor (para excluir a conta, SEC-40); testado | Teste: ler `reports` → negado |
| SEC-09 | **App Check com enforcement** no Firestore (só o app verdadeiro acessa o servidor) | ⏳ Instalado; enforcement fica para a etapa da Play Store · 🔗 S6 | Requisição sem token → recusada |
| SEC-10 | Limite de abuso (spam de comentários/curtidas): ao menos tamanho máximo + exigir conta não anônima; avaliar limite por tempo nas regras | ✅ no código: 1 comentário a cada 10 s por usuário (`rateLimits`), testado nas regras | Teste de regras |

## 2. Autenticação e sessão — MASVS-AUTH / M1 / M3

| ID | Requisito | Situação | Como provar |
|---|---|---|---|
| SEC-11 | Autenticação feita pelo **Firebase Auth** (sem senha própria guardada no app) | ✅ | Revisão de código |
| SEC-12 | **Política de senha** forte ativada no Firebase Auth (tamanho mínimo, letras e números) | ✅ Política ativada (modo exigir): 12 a 64 caracteres, maiúscula, minúscula, número e símbolo; o app confere as mesmas regras no cadastro e na troca de senha (`PasswordPolicy`); contas antigas continuam entrando | Console do Firebase |
| SEC-13 | Proteção contra enumeração de e-mail ativada no Firebase Auth | ✅ Já estava ativada no Firebase Auth | Console do Firebase |
| SEC-14 | Ações sensíveis (excluir conta, trocar senha) pedem **login recente** | ✅ Excluir conta confere login recente (senão pede reautenticação antes de apagar); trocar senha pede a senha atual | Teste instrumentado |
| SEC-15 | Sair da conta encerra a sessão e limpa os dados locais do usuário | ✅ Sair limpa a sessão, a marca de login e o cache do Firestore; teste instrumentado `sair_voltaParaOLoginSemSessao` | Teste instrumentado |

## 3. Dados no aparelho — MASVS-STORAGE / M9

| ID | Requisito | Situação | Como provar |
|---|---|---|---|
| SEC-16 | **Nada sensível no logcat** (e-mail, nome, token FCM, IDs) e `Log.d` removido do release | ✅ Logs sem dados pessoais; `Log.d` removido no release · 🔗 S3 | `adb logcat` no release sem dados pessoais |
| SEC-17 | Preferências locais (`SharedPreferences`) sem segredos; token FCM tratado como dado sensível | ✅ O token FCM não vai para o Firestore; fica só em prefs privadas, fora do backup e dos logs (está duplicado em `FCM_PREFS` e `"_"`) | Revisão de código |
| SEC-18 | **Backup** (`allowBackup`) sem tokens/sessão — revisar `backup_rules.xml` e `data_extraction_rules.xml` | ✅ Regras de backup excluem prefs de sessão e token · 🔗 S7 | `adb shell bmgr` / revisão |
| SEC-19 | Área de transferência: copiar só dado público (link do post) | ✅ | Revisão de código |

## 4. Rede — MASVS-NETWORK / M5

| ID | Requisito | Situação | Como provar |
|---|---|---|---|
| SEC-20 | Todo tráfego do app por **HTTPS** (sem `usesCleartextTraffic`) | ✅ Padrão do Android 9+ e SDKs do Firebase | Manifest sem cleartext |
| SEC-21 | Sem desligar validação de certificado em nenhum lugar | ✅ | Busca no código |

## 5. Plataforma Android — MASVS-PLATFORM / M4 / M8

| ID | Requisito | Situação | Como provar |
|---|---|---|---|
| SEC-22 | Só a tela de entrada exportada (`exported="true"` apenas no launcher) | ✅ Só `LoginActivity` | Manifest |
| SEC-23 | Dados vindos de intents (extras) tratados como não confiáveis | ✅ Telas internas não exportadas | Revisão |
| SEC-24 | Links de usuários: abrir **só `http`/`https`** (bloquear `intent://`, `javascript:`, `file:` etc.) | ✅ Só `http`/`https`, com teste unitário · 🔗 S4 | Teste unitário do validador |
| SEC-25 | **Permissões mínimas** | ✅ `GET_ACCOUNTS` e `USE_CREDENTIALS` removidas · 🔗 S5 (permissões do App Distribution ficam para a etapa da Play Store) | Manifest final |
| SEC-26 | WebView seguro (allowlist, sem JavaScript desnecessário) | ➖ O app não usa WebView | — |
| SEC-27 | Proteção contra tapjacking em botões críticos (excluir conta) com `filterTouchesWhenObscured` | ✅ `filterTouchesWhenObscured` no botão de excluir conta e no "Excluir" da confirmação | Revisão |

## 6. Código e dependências — MASVS-CODE / M2 (cadeia de suprimentos)

| ID | Requisito | Situação | Como provar |
|---|---|---|---|
| SEC-28 | **Dependências atualizadas** e monitoradas (Dependabot no GitHub) | ✅ no código: `.github/dependabot.yml` (Gradle, npm dos testes, GitHub Actions) | Dependabot ativo |
| SEC-29 | **Análise estática** no CI: Android Lint + CodeQL (GitHub) para Java | ✅ no código: Lint no CI + `.github/workflows/codeql.yml` (Java) | Workflow verde |
| SEC-30 | **Sem segredos no Git** (keystore, senhas, chaves de conta de serviço); secret scanning do GitHub ligado | ✅ Nenhum segredo no histórico; secret scanning e proteção no push ligados no GitHub · 🔗 R2 | GitHub secret scanning |
| SEC-31 | `google-services.json` fora do Git | ✅ Nunca foi versionado | `git log` |
| SEC-32 | Chave de API do Firebase **restrita** no Google Cloud (só o app Android com a assinatura dele + só APIs do Firebase) | ✅ Chave do Android restrita ao app `io.github.igoredusilva.goodlink` (certificados de debug, de upload e um terceiro já cadastrado); falta o certificado da Play (etapa da Play Store); lista de APIs ainda ampla | Google Cloud Console |
| SEC-33 | Validação de entrada no app (tamanho de campos, formato de URL) — a real fica nas regras (SEC-06) | ✅ Limites de tamanho em todos os campos de texto do app (URLs 500, comentário 1000, nome 100) + validador de URL | Testes unitários |
| SEC-34 | `targetSdk` atual para receber as proteções novas do Android | ✅ targetSdk 36 · 🔗 R4 | `build.gradle.kts` |

## 7. Proteção do binário — MASVS-RESILIENCE / M7

| ID | Requisito | Situação | Como provar |
|---|---|---|---|
| SEC-35 | **R8** ligado no release (encolhe e ofusca o código) | ✅ R8 ligado no release · 🔗 R5 | `isMinifyEnabled = true` |
| SEC-36 | Integridade do app pelo **Play Integrity** (via App Check) | ⏳ Instalado; enforcement fica para a etapa da Play Store (SEC-09) | — |
| SEC-37 | Detecção de root/depuração | ➖ Não exigido para o perfil de risco do app (sem pagamentos nem dados financeiros) | — |

## 8. Privacidade — MASVS-PRIVACY / M6 / LGPD

| ID | Requisito | Situação | Como provar |
|---|---|---|---|
| SEC-38 | Coletar só o necessário e declarar no **Data safety** | ⏳ Etapa da Play Store | Play Console |
| SEC-39 | Usuário pode desligar coleta de falhas (Crashlytics) | ✅ Opção em Privacidade | — |
| SEC-40 | **Excluir conta** no app e por link web, apagando os dados no Firestore | ✅ no app: apaga posts (com os comentários deles), comentários, curtidas, denúncias, favoritos e perfil; teste instrumentado `excluirConta_apagaOsDadosEALogin`; regras publicadas; link web fica para a etapa da Play Store | Teste + página web |
| SEC-41 | Política de privacidade pública cobrindo LGPD (finalidade, direitos, contato) | ⏳ Política reescrita (finalidade, bases legais, direitos, contato) e pronta como página em `site/privacidade.html`; entra no ar com o commit e o push (GitHub Pages) | Página web |

---

## Testes automatizados de segurança previstos

| Teste | Onde roda | Cobre |
|---|---|---|
| Testes das regras do Firestore (`@firebase/rules-unit-testing`) | Computador + emulador do Firebase, e no CI | SEC-01 a SEC-08, SEC-10 |
| Testes unitários (JUnit) do validador de URL e das entradas | Computador e CI | SEC-24, SEC-33 |
| Testes instrumentados (Espresso) de sessão, exclusão de conta e anônimo só lendo | Celular (depuração sem fio) | SEC-07, SEC-14, SEC-15 |
| Checagem de logcat no build de release | Celular | SEC-16 |
| Varredura estática: Android Lint, CodeQL, **MobSF** (scanner open source de apps móveis) sobre o APK/AAB | Computador e CI | SEC-22, SEC-25, SEC-28 a SEC-35 |
| Dependabot + secret scanning | GitHub | SEC-28, SEC-30 |

## Resumo

- **41 requisitos** · ✅ 35 · ⏳ 4 · ➖ 2 (atualizado em 22/12/2026).
- **Faltam só os da etapa da Play Store:** SEC-09 e SEC-36 (enforcement do App Check / Play Integrity),
  SEC-38 (Data safety no Console) e SEC-41 (política no ar pelo GitHub Pages).
