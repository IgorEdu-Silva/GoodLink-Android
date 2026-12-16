# 1. Mapa de telas do GoodLink

Levantamento feito em 16/12/2026 em duas frentes:
- **Código:** 30 layouts XML, 106 classes Java, 7 menus e 1 grafo de navegação.
- **Aparelho:** Galaxy S23 com Android 16, tema escuro do sistema, conta de teste `teste.ux@goodlink.test`.

Cada print em `telas/` vem com um `.txt` de mesmo nome. O `.txt` lista os elementos da tela com ID, texto, se é tocável e a posição em pixels.

## Fluxo geral

```
LoginActivity (tela inicial do app)
 ├─ Registre-se ─────────► RegisterActivity ─┬─ termos ─► TermsAcitivity
 │                                           └─ política ► PolicyActivity
 ├─ Esqueceu a senha? ───► ResetPassActivity
 ├─ Entrar / Google / GitHub / Anônimo
 ▼
ForumActivity  (2 abas no rodapé: Início | Configurações)
 ├─ Aba Início ── FragmentPageRepository (feed)
 │    ├─ ☰ menu ─► Recarregar · Ordenar (Data, Alfabética) · Filtrar (Categoria, Favoritos)
 │    ├─ busca (SearchView)
 │    ├─ card ─┬─ título/canal ─► abre o link FORA do app (navegador)
 │    │        ├─ "Ver mais" ───► PopUpDescription (dialog)
 │    │        ├─ avaliação ────► Spinner (Péssimo…Excelente), grava no Firestore ao escolher
 │    │        └─ ⋮ ───────────► Favoritar · Copiar ▸ (3 opções) · Reportar ─► PopUpReport ✖ CRASH
 │    └─ FAB (lápis) ─► FragmentDialogForm (novo link)  ✖ botão Enviar sem ação
 └─ Aba Configurações ── FragmentPageUserSettings
      ├─ Conta ─────────► FragmentPageUserAccount ─┬─ Senha ─► FragmentPageUserAccountResetPassword
      │                                            └─ Deletar conta ─► AlertDialog de confirmação
      ├─ Privacidade ───► FragmentPageUserPrivacy ─► Termos / Política
      ├─ Aparência ─────► FragmentPageUserApparence (sincronizar tema, tamanho da fonte)
      ├─ Acessibilidade ► FragmentPageUserAcessibility (contraste, zoom)
      ├─ Linguagem ─────► FragmentPageUserLanguage
      ├─ Notificações ──► FragmentPageUserNotifications
      ├─ Suporte ───────► (só um Toast "Aba em desenvolvimento...")
      ├─ Novidades ─────► (só um Toast "Aba em desenvolvimento...")
      └─ Desconectar ───► volta para LoginActivity
```

## Telas encontradas no aparelho

| # | Tela | Classe / layout | Como chegar | Print |
|---|------|-----------------|-------------|-------|
| 1 | Login | `LoginActivity` / `activity_login.xml` | abre o app | [01](telas/01-login.png), [teclado](telas/01b-login-teclado.png), [campos vazios](telas/01c-login-validacao-vazio.png) |
| 2 | Cadastro | `RegisterActivity` / `activity_register.xml` | Login → "Registre-se" | [02a](telas/02a-cadastro.png) |
| 3 | Recuperar senha | `ResetPassActivity` / `activity_reset_pass.xml` | Login → "Esqueceu a senha?" | [02b](telas/02b-recuperar-senha.png) |
| 4 | Termos de uso | `TermsAcitivity` / `activity_termos.xml` | Cadastro → "termos"; Privacidade | [02c](telas/02c-termos.png) |
| 5 | Política de privacidade | `PolicyActivity` / `activity_policy.xml` | Cadastro → "política"; Privacidade | [02d](telas/02d-politica.png) |
| 6 | Feed de links | `ForumActivity` + `FragmentPageRepository` / `fragment_page_repository.xml` + `items_repository_fragment.xml` | depois do login | [03](telas/03-feed-repositorios.png) |
| 7 | Menu do feed (☰) | `menu_options_main.xml` | Feed → ☰ | [04](telas/04-feed-menu-opcoes.png), [ordenar](telas/04b-feed-menu-ordenar.png), [filtrar](telas/04c-feed-menu-filtrar.png) |
| 8 | Menu do card (⋮) | `menu_options_items_repository.xml` | Card → ⋮ | [05](telas/05-card-menu-opcoes.png) |
| 9 | Avaliação | Spinner em `items_repository_fragment.xml` | Card → "Péssimo ▾" | [06](telas/06-card-avaliacao-dropdown.png) |
| 10 | Denúncia | `PopUpReport` / `fragment_pop_up_report.xml` | Card → ⋮ → Reportar | **o app fecha** ([log](logs/crash-reportar.txt)) |
| 11 | Novo link (formulário) | `FragmentDialogForm` / `fragment_page_form.xml` | Feed → FAB (lápis) | [09](telas/09-formulario-novo-link.png), [rolado](telas/09b-formulario-rolado.png), [categorias](telas/09c-formulario-categorias.png), [enviar vazio](telas/09d-formulario-validacao-vazio.png) |
| 12 | Busca | SearchView do feed | Feed → lupa | [10](telas/10-busca.png) |
| 13 | Configurações | `FragmentPageUserSettings` / `fragment_page_user_settings.xml` | aba ⚙ | [11](telas/11-configuracoes.png) |
| 14 | Conta | `FragmentPageUserAccount` / `fragment_page_user_account.xml` | Config → Conta | [12](telas/12-config-conta.png) |
| 15 | Alterar senha | `FragmentPageUserAccountResetPassword` | Conta → Senha | [12b](telas/12b-config-conta-alterar-senha.png) |
| 16 | Excluir conta | AlertDialog | Conta → Deletar conta | [12c](telas/12c-config-conta-excluir-dialogo.png) (cancelado) |
| 17 | Privacidade | `FragmentPageUserPrivacy` | Config → Privacidade | [13](telas/13-config-privacidade.png) |
| 18 | Aparência | `FragmentPageUserApparence` | Config → Aparência | [14](telas/14-config-aparencia.png) |
| 19 | Acessibilidade | `FragmentPageUserAcessibility` | Config → Acessibilidade | [15](telas/15-config-acessibilidade.png) |
| 20 | Linguagem | `FragmentPageUserLanguage` | Config → Linguagem | [16](telas/16-config-linguagem.png) |
| 21 | Notificações | `FragmentPageUserNotifications` | Config → Notificações | [17](telas/17-config-notificacoes.png) |
| 22 | Suporte / Novidades | (sem tela) | Config → Suporte / Novidades | [18](telas/18-config-suporte.png), [19](telas/19-config-novidades.png) |

**Vídeos** em `videos/`:
- `01-login-para-feed.mp4`: toque em Entrar até o feed carregar.
- `02-desligar-sincronia-tema.mp4`: desligar a sincronia de tema.
- `03-navegacao-configuracoes.mp4`: passagem por todas as subpáginas das Configurações.

## Telas que existem no código, mas não são alcançáveis

| Tela | Arquivos | Situação |
|------|----------|----------|
| Comentários | `PopUpComment` / `activity_pop_up_comment.xml`, `items_comments_activity.xml` | O método `showPopUpCommentActivity()` existe em `AdapterRepository`, mas **nunca é chamado**. Auditada só pelo XML. |
| Descrição completa | `PopUpDescription` / `fragment_pop_up_description.xml` | Só abre com descrições de mais de 40 caracteres. Os dados atuais têm 1 letra e, além disso, chegam vazios (ver bug B3). |
| Introdução (onboarding) | `IntroductionContainerFragment`, `AboutProjectFragment`, `FontSizeFragment`, `ThemeChoiceFragment` | Pager de 3 páginas (sobre, tamanho da fonte, tema). Nenhuma classe abre esse pager. |
| Formulário com envio | `FragmentPageForm` | Tem a lógica de envio, mas não é usado. O FAB abre `FragmentDialogForm`, que não envia nada. |
| Conta (activity antiga) | `UserAccount` / `activity_user_account.xml` | Substituída por `FragmentPageUserAccount`. |
| Login (fragment) | `FragmentPageLogin` / `fragment_page_login.xml` | Layout vazio. |
| Criar repositório | `PopUpCreateRepository` / `fragment_pop_up_create_repository.xml` | Não é usado, e os botões estão com os textos trocados ("Salvar" no Cancelar e vice-versa). |
| Grafo de navegação | `res/navigation/navigationusersettings.xml` | Não é usado: as Configurações trocam fragments manualmente (`HelperNavigateToFragment`). |
