# 3. Proposta de melhorias de interface

A proposta parte da [auditoria](02-auditoria.md) e da [pesquisa](referencias/pesquisa-ui-ux.md). A ideia é **manter a identidade do GoodLink** (escuro e ciano) e levá-la para o **Material Design 3**, corrigindo primeiro o que hoje impede o uso.

O app continua em Java com XML Views. Migrar para Compose seria outra decisão e não é necessário aqui.

---

## Fase 0: Corrigir o que está quebrado (antes de qualquer visual)

| # | Correção | Onde |
|---|----------|------|
| B3 | Mapear os nomes de campo do Firestore. O jeito mais simples é anotar `RepositoryDocument` com `@PropertyName("titulo")`, `@PropertyName("descricao")` etc., sem mexer nos dados. | `infrastructure/firebase/forum/dto/RepositoryDocument.java` |
| B1 | Tirar o `requireContext()` do construtor do `PopUpReport` e passar os argumentos por `Bundle` em `newInstance`. | `feature/forum/ui/popup/PopUpReport.java` |
| B2 | Ligar o ENVIAR do `FragmentDialogForm` à lógica de envio que hoje está em `FragmentPageForm`, com validação, e apagar o formulário duplicado. | `feature/user/ui/dialog/FragmentDialogForm.java` |
| B4 | Dar um caminho para os comentários: um botão "💬 N" no card. | `AdapterRepository` |
| B5 | Trocar o switch de tema por uma escolha Claro/Escuro/Sistema persistida, aplicada no `ApplicationClass` antes de criar as telas. | `FragmentPageUserApparence`, `ThemeUtil` |
| B6 | Não finalizar o Login ao abrir o Cadastro. | `LoginNavigator` |
| B8 | `inputType="textPassword"` nos campos de senha da conta. | `fragment_page_user_account_reset_password.xml` |
| B9 | Esconder "English, US" até existir `values-en`, ou criar a tradução. Marcar o idioma atual. | `FragmentPageUserLanguage` |

---

## Fase 1: Fundação (tema, plataforma e acessibilidade)

### 1.1 Tema Material 3 com a cor da marca
- **Tema:** `Theme.GoodLink` passa a herdar de `Theme.Material3.DayNight.NoActionBar`, com um `values-night/themes.xml`. A dependência `com.google.android.material` vai para a versão atual (1.14.x, que pede compileSdk 36).
- **Cores:** o esquema de cores (claro e escuro) é gerado no [Material Theme Builder](https://material-foundation.github.io/material-theme-builder/) com a semente **`#0099DD`**, exportado como XML Views. Isso cria `colorPrimary`, `colorOnPrimary`, `colorSurface`, `colorSurfaceContainer*`, `colorError` etc. com o contraste já calculado. No escuro, o M3 usa um ciano mais claro com texto escuro por cima, o que resolve os botões com contraste de 3,18:1.
  - **Paliativo** enquanto a migração não acontece: usar `#0078BD`, que já está em `colors.xml`, como fundo dos botões cheios (4,75:1 com texto branco).
- **Cor dinâmica (Material You):** a recomendação é **não** ligar. O ciano é a identidade do app.
- **Remover:** `purple_*`, `teal_*` e as cores fixas nos layouts. Toda cor sai de `?attr/color…`. O vermelho passa a ser `?attr/colorError` (resolve o contraste de 2,65:1 do "Deletar conta").

### 1.2 Tipografia e forma
| Uso | Hoje | Proposta (M3) |
|-----|------|---------------|
| Título de tela | 20sp solto | `textAppearanceTitleLarge` (22sp) na `MaterialToolbar` |
| Título do card | 10sp ciano | `textAppearanceTitleMedium` (16sp), `colorOnSurface` |
| Canal / autor / data | 10–12sp | `textAppearanceLabelMedium` / `BodySmall` (12–14sp), `colorOnSurfaceVariant` |
| Descrição | 12sp | `textAppearanceBodyMedium` (14sp), até 2 linhas com "ver mais" |
| Rótulos de seção | 14sp | `textAppearanceLabelLarge`, cor primária |

Cantos: cards e campos com **12dp** (`shapeAppearanceCornerMedium`), botões em formato de pílula (padrão M3), bottom sheets com 28dp no topo.

### 1.3 Plataforma
- `targetSdk`/`compileSdk` **36**, exigido pela Play para publicar atualizações.
- **Edge-to-edge** em todas as telas: `EdgeToEdge.enable(this)` em cada activity, e insets tratados na app bar, na lista (`clipToPadding="false"` + padding inferior), no FAB, na barra inferior e nos campos com teclado (`WindowInsetsCompat.Type.ime()`).
- **Predictive back:** `android:enableOnBackInvokedCallback="true"` no manifest. Fragments e bottom sheets já trazem suporte.
- **Login Google** pelo Credential Manager (`androidx.credentials` + `googleid`), no lugar do `GoogleSignInClient`.

### 1.4 Acessibilidade (regras para todos os layouts)
- Todo elemento tocável com **48×48dp**: `minWidth`/`minHeight="48dp"` ou `Widget.Material3.Button.IconButton`. Isso corrige os 32 casos.
- `contentDescription` em todo ícone que tem ação ("Voltar", "Mais opções", "Entrar com Google"). Os ícones decorativos recebem `importantForAccessibility="no"`. Os "TODO" saem.
- Nada de largura fixa em texto (`130dp`, `250dp`, `340dp`…). Usar `0dp` com constraints ou `wrap_content` com `maxLines` e `ellipsize`.
- Remover os sliders próprios de **contraste e zoom** e respeitar a fonte e o contraste do sistema. Testar com fonte do sistema a 200% e com o TalkBack.
- Os textos fixos vão para `strings.xml`.

### 1.5 Feedback e estados (componentes novos)
- **Carregando:** `CircularProgressIndicator` dentro do botão Entrar (o botão fica desabilitado) e **skeleton** de 3 cards no feed.
- **Vazio:** ilustração simples, mais "Nenhum link encontrado" e o botão "Limpar filtros" ou "Publicar o primeiro link".
- **Erro:** "Não foi possível carregar" e o botão **Tentar novamente**.
- **Mensagens:** **Snackbar** no lugar de Toast, ancorada acima do FAB e da barra inferior. Os erros de campo vão no próprio `TextInputLayout` (`setError`).
- **Pull-to-refresh** no feed (`SwipeRefreshLayout`), que substitui o "Recarregar repositórios" do menu.

### 1.6 Movimento
- Entre telas da mesma hierarquia (Configurações → subpágina), usar **`MaterialSharedAxis(X)`** no lugar de `scale_in_center`. Isso elimina o quadro vazio e dá direção (avança → / volta ←).
- Na troca de aba (Início ↔ Configurações), usar `MaterialFadeThrough`.
- Do login para o feed, um fade curto depois do loading, e não um corte seco.

---

## Fase 2: Telas principais

### 2.1 Feed
```
┌──────────────────────────────────────┐
│ 🔍 Buscar links…                 (👤)│  ← SearchBar M3 (48dp+), avatar → Conta
│ [Todas][Programação][Matemática][…] ⇅│  ← chips de filtro roláveis + botão Ordenar
├──────────────────────────────────────┤
│ ┌──────────────────────────────────┐ │
│ │ PROGRAMAÇÃO               ⋮      │ │  ← chip/overline da categoria + menu (48dp)
│ │ Título do conteúdo em 16sp       │ │
│ │ Canal · por Usuário · 14/08/2024 │ │
│ │ Descrição em duas linhas, com    │ │
│ │ corte e "ver mais"…              │ │
│ │ ★★★★☆ 4,2 (12)   💬 5   ↗ Abrir  │ │  ← nota média + comentários + abrir link
│ └──────────────────────────────────┘ │
│              …                       │
│                     ╭─────────────╮  │
│                     │ ✎ Novo link │  │  ← Extended FAB (encolhe ao rolar)
│                     ╰─────────────╯  │
├──────────────────────────────────────┤
│   🏠 Início    ★ Favoritos    ⚙ Ajustes │  ← NavigationBarView com rótulos
└──────────────────────────────────────┘
```
- **Card:** `MaterialCardView` no estilo *Filled* (`colorSurfaceContainerHighest`), **sem a borda ciano**. O card inteiro é tocável e abre a **tela de detalhes** do link. "↗ Abrir" deixa explícito que o link sai do app.
- **Avaliação:** sai do Spinner. No card, aparece **só a média** (★ 4,2). Na tela de detalhes, o usuário avalia com 5 estrelas tocáveis de 48dp, ou com um `MaterialButtonToggleGroup` (Ruim · Regular · Bom · Excelente), e recebe uma Snackbar "Avaliação salva · Desfazer".
- **Filtros e ordenação visíveis:** as categorias viram **chips de filtro** em cima da lista. "Ordenar" vira um botão que abre um menu (Mais recentes · A–Z), e "Favoritos" ganha aba própria na barra inferior. O ☰ sai.

### 2.2 Detalhes do link (tela nova)
Ela concentra o que hoje está espalhado:
- título, categoria, canal (tocável) e autor;
- a descrição completa, que substitui o pop-up "Ver mais";
- o botão principal **"Abrir conteúdo"**;
- a avaliação;
- os **comentários**, o que resolve B4;
- o menu ⋮ com favoritar, copiar link e denunciar.

O conjunto de menus "Copiar" (3 opções) vira um único **Compartilhar**, pelo `Intent.ACTION_SEND` do Android, mais "Copiar link".

### 2.3 Novo link
Abre como **tela cheia**: dialog full-screen do M3 ou uma activity. A app bar tem "✕ Novo link" e a ação **"Publicar"**.
- Campos `TextInputLayout` *Outlined*, com rótulo dentro do campo, texto de apoio e contador:
  - Categoria: `ExposedDropdownMenu`;
  - Título: máximo 80 caracteres;
  - Descrição: multilinha, máximo 300;
  - Link do conteúdo: `textUri`, validado;
  - Nome do criador;
  - Link do criador: `textUri`.
- Validação ao sair de cada campo e ao publicar, com o erro no próprio campo.
- O aviso legal vai como texto de apoio no fim do formulário, perto de "Publicar".
- Ao publicar: loading no botão, depois Snackbar "Link publicado", e o feed rola até o novo item.

### 2.4 Denúncia e comentários
- A **denúncia** vira um **bottom sheet** M3 com alça de arrastar: a pergunta "Por que você está denunciando?", a lista de motivos (`RadioButton` com linha inteira tocável) e o botão de erro **"Denunciar"**, desabilitado até escolher um motivo, ao lado de "Cancelar" em texto. Ao confirmar, aparece uma Snackbar "Denúncia enviada. Obrigado."
- Os **comentários** ficam na tela de detalhes, ou num bottom sheet expansível. O campo fica fixo acima do teclado (insets IME), e o botão enviar tem 48dp. Like e dislike usam ícone e contagem com 48dp de toque, e o item tem altura livre.

---

## Fase 3: Autenticação

### 3.1 Login
```
┌──────────────────────────────────────┐
│               (logo)                 │
│              GoodLink                │  ← preenche o vazio do topo, diz onde estou
│   Conteúdo acadêmico, organizado.    │
│                                      │
│ ┌──────────────────────────────────┐ │
│ │ G  Continuar com Google          │ │  ← botão oficial de marca
│ └──────────────────────────────────┘ │
│ ┌──────────────────────────────────┐ │
│ │    Continuar com GitHub          │ │  ← outlined, mesmo tamanho
│ └──────────────────────────────────┘ │
│ ─────────────── ou ───────────────── │
│ ┌ E-mail ──────────────────────────┐ │  ← Outlined, autofillHints=emailAddress
│ └──────────────────────────────────┘ │
│ ┌ Senha ───────────────────────👁──┐ │  ← password_toggle
│ └──────────────────────────────────┘ │
│                    Esqueci a senha → │
│ ☑ Manter-me conectado                │
│ ┌──────────────────────────────────┐ │
│ │             Entrar          (⟳)  │ │  ← filled, com loading
│ └──────────────────────────────────┘ │
│ Não tem conta? Criar conta           │
│ Entrar sem conta                     │  ← text button, baixa ênfase (anônimo)
└──────────────────────────────────────┘
```
- Os erros aparecem nos campos: "E-mail ou senha incorretos" e "Confirme seu e-mail para entrar · Reenviar e-mail". Hoje o app mostra "Usuário não cadastrado" mesmo quando a senha está errada.
- A barra azul decorativa sai.
- Os mesmos padrões valem para o **Cadastro**: campos Nome, E-mail e Senha com requisitos visíveis; checkbox de termos com os links "Termos de uso" e "Política de privacidade" grandes e tocáveis; e, depois de criar a conta, uma **tela de confirmação** "Enviamos um link para seu e-mail" com "Abrir app de e-mail" e "Reenviar".
- **Recuperar senha:** app bar "Recuperar senha", o texto "Informe o e-mail da sua conta e enviaremos um link para criar uma nova senha", um campo, e a ação "Enviar link". Depois, uma confirmação neutra ("Se houver uma conta com esse e-mail, você receberá o link") e "Voltar ao login".

---

## Fase 4: Configurações

```
┌──────────────────────────────────────┐
│ Ajustes                              │  ← MaterialToolbar (TitleLarge)
│ ┌──────────────────────────────────┐ │
│ │ (TU)  Teste UX                   │ │  ← cabeçalho da conta (substitui "Conta")
│ │       teste.ux@goodlink.test   › │ │
│ └──────────────────────────────────┘ │
│ Aplicativo                           │
│ 🎨 Tema                 Sistema    › │  ← item 56dp+: ícone, título, valor atual
│ 🌐 Idioma               Português  › │
│ 🔔 Notificações         Ativadas   › │
│ Privacidade                          │
│ 📊 Compartilhar dados de uso    [●]  │  ← linha inteira tocável com MaterialSwitch
│ 📄 Termos de uso                   › │
│ 🔒 Política de privacidade         › │
│ Sobre                                │
│ ℹ  Sobre o GoodLink · versão 1.x   › │  ← substitui Suporte/Novidades vazios
│                                      │
│ ⎋  Sair da conta                     │  ← text button, baixa ênfase
└──────────────────────────────────────┘
```
- **Tema:** um diálogo com 3 opções (Claro, Escuro, Padrão do sistema), aplicado na hora, **sem mandar o usuário para o feed**.
- A **Aparência** fica só com o tema. O tamanho da fonte vem do sistema. Se quiser manter um ajuste próprio, use **um** slider com pré-visualização do texto e aplicação imediata, sem botões "Confirmar" ou "Restaurar" cheios.
- **Conta:** dados em lista (nome, e-mail sem quebra no meio) e "Alterar senha" como item com chevron. A tela de senha tem campos com 👁, requisitos e "Salvar".
- **Excluir conta** vai no fim da tela Conta, como item em `colorError`. O diálogo M3 explica as consequências e tem o botão de confirmação **em cor de erro**: "Excluir conta" com o texto completo, e não "EXCLUIR" roxo.
- **Suporte e Novidades:** escondidos até existirem, ou reunidos em "Sobre" (versão, contato por e-mail, link do repositório).
- **Idioma:** usar o seletor de idioma por app do Android 13+ (`AppCompatDelegate.setApplicationLocales` + `locales_config.xml`). Ele aparece também nas configurações do sistema.

---

## Ordem sugerida e esforço aproximado

| Fase | Conteúdo | Esforço* | Por quê nessa ordem |
|------|----------|----------|---------------------|
| 0 | 8 bugs | 1–2 dias | Sem isso, o feed fica vazio e não dá para publicar. |
| 1 | Tema M3, targetSdk 36, edge-to-edge, acessibilidade, estados | 3–5 dias | Exigência da Play e base visual para o resto. Uma boa parte melhora sozinha só com a troca de tema. |
| 2 | Feed, detalhes, novo link, denúncia/comentários | 4–6 dias | É onde o usuário passa o tempo. |
| 3 | Login, cadastro, recuperar senha, Credential Manager | 2–3 dias | Primeira impressão. |
| 4 | Configurações | 2–3 dias | Simplificação e limpeza. |
| — | Limpeza de código morto (onboarding, `UserAccount`, `FragmentPageLogin`, `PopUpCreateRepository`, grafo não usado) | 0,5 dia | Junto da fase correspondente. |

\* Estimativa grosseira para uma pessoa, já contando os testes no aparelho.

**Uma decisão é sua:** o onboarding de 3 páginas que existe no código (Sobre, Tamanho da fonte, Tema) não é usado. A recomendação é **apagar**. O M3 desencoraja tours de apresentação, e tema e fonte já ficam em Ajustes. Se quiser manter, ele precisa ser ligado ao primeiro acesso.

## Como vamos validar cada mudança
1. Compilar e instalar no S23 (`./gradlew installDebug`).
2. Repetir a captura da tela (`scripts/cap.sh <nome>`) e comparar com o print "antes" desta pasta.
3. Repassar a checklist da pesquisa para a tela alterada: 48dp, contraste e TalkBack lendo tudo.
4. Testar com fonte do sistema a 200% e nos temas claro e escuro. **Isso exige mudar configurações do celular**, então só farei com a sua autorização.
