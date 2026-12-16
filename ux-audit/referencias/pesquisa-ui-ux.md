# Pesquisa de referência UI/UX: GoodLink (Android, XML Views)

Data da pesquisa: 16/12/2026. Fontes primárias: developer.android.com, documentação oficial do MDC-Android (GitHub `material-components/material-components-android`), m3.material.io, W3C/WCAG 2.2 e Nielsen Norman Group.
Quando uma informação **não estiver confirmada por fonte**, ela vem marcada com **[não confirmado]**.

Situação atual do app: `Theme.MaterialComponents.DayNight` (Material 2), Java com XML Views, minSdk 28, targetSdk 34, tema escuro com destaque ciano (#0099DD aprox.), testado em Galaxy S23 com Android 16.

---

## 0. Alertas de plataforma que afetam o redesign (ler primeiro)

| Fato | Impacto no GoodLink | Fonte |
|---|---|---|
| A partir de **31/08/2026**, apps novos e atualizações no Google Play precisam ter **targetSdk 36 (Android 16)** ou maior. Apps existentes que ficarem em targetSdk 34 ou menor **não aparecem para usuários novos** em Android mais recente que o target (é possível pedir prorrogação até 01/11/2026). | O targetSdk 34 atual **impede publicar atualizações**. Subir para 36 é pré-requisito, e isso traz edge-to-edge obrigatório e predictive back (ver seção 5). | https://developer.android.com/google/play/requirements/target-sdk |
| Com targetSdk 35+ em Android 15+, o app fica **edge-to-edge obrigatoriamente**. Com targetSdk 36 em Android 16, o opt-out `windowOptOutEdgeToEdgeEnforcement` fica **desativado**. | O layout vai desenhar atrás da status bar e da barra de navegação. É preciso tratar insets em todas as telas. | https://developer.android.com/about/versions/16/behavior-changes-16 |
| Com targetSdk 36 em Android 16, `onBackPressed()` **não é chamado** e `KEYCODE_BACK` não é despachado. | Qualquer `onBackPressed` sobrescrito (por exemplo, para fechar popups ou confirmar saída) deixa de funcionar. | https://developer.android.com/about/versions/16/behavior-changes-16 |
| O MDC-Android (Views) está **em modo de manutenção**: não há novas features planejadas para Views. O Google recomenda migrar para Jetpack Compose. | Migrar para M3 em Views continua viável e suportado. Para longo prazo, vale considerar Compose (fora do escopo desta auditoria). | https://github.com/material-components/material-components-android/blob/master/docs/getting-started.md |

---

## 1. Material Design 3 (Material You) vs Material 2

Fontes:
- https://github.com/material-components/material-components-android/blob/master/docs/getting-started.md
- https://github.com/material-components/material-components-android/blob/master/docs/theming/Color.md
- https://github.com/material-components/material-components-android/blob/master/docs/theming/Shape.md
- https://github.com/material-components/material-components-android/releases
- https://m3.material.io/styles/color/roles

### 1.1 Versão atual da biblioteca
- `com.google.android.material:material`: a última **estável é 1.14.0**, lançada em 13/05 (ano não exibido na página de releases; pelo histórico, 2026 **[não confirmado]**). Antes dela vieram 1.14.0-rc01 (29/04) e beta01 (09/04).
- A 1.14.0 traz os estilos **Material 3 Expressive** (`Theme.Material3Expressive.*`) para listas, botões, button groups, FAB, top app bar, navigation bar, search, progress indicators, sliders e a escala tipográfica "Emphasized".
- Requisitos da 1.14: **compileSdk 36.1 ou maior**, minSdk 24 ou maior e Java 8. Os temas Material3 exigem a 1.5.0 ou maior.

### 1.2 O que muda do M2 para o M3
| Aspecto | M2 (`Theme.MaterialComponents`) | M3 (`Theme.Material3`) |
|---|---|---|
| Cor | `colorPrimary`, `colorPrimaryVariant`, `colorSecondary`, `colorSurface` | ~29 papéis de cor (color roles): `colorPrimary`/`colorOnPrimary`, `colorPrimaryContainer`/`colorOnPrimaryContainer`, `secondary*`, `tertiary*`, `error*`, `colorSurface`, `colorOnSurface`, `colorSurfaceVariant`, `colorOnSurfaceVariant`, `colorOutline`, `colorOutlineVariant`, `colorSurfaceInverse` etc. |
| Elevação | Sombra; no escuro, overlay branco semitransparente (0% a 16%) | **Superfícies tonais**: `colorSurfaceContainerLowest`, `…Low`, `colorSurfaceContainer`, `…High`, `…Highest`, `colorSurfaceDim`, `colorSurfaceBright`. Os componentes M3 usam esses papéis por padrão desde a 1.11.0-alpha02, no lugar do overlay de elevação. |
| Cor dinâmica | Não existe | Android 12+: `DynamicColors.applyToActivitiesIfAvailable(this)` no `Application.onCreate()`, ou temas `Theme.Material3.DynamicColors.DayNight[.NoActionBar]` |
| Tipografia | h1–h6, subtitle, body1/2, button, caption, overline | 15 estilos: Display/Headline/Title/Body/Label × Large/Medium/Small (`textAppearanceBodyLarge`, `TextAppearance.Material3.TitleMedium` etc.) |
| Forma | small/medium/large component | 5 níveis de canto: ExtraSmall **4dp**, Small **8dp**, Medium **12dp**, Large **16dp**, ExtraLarge **28dp** (`shapeAppearanceCornerSmall` etc.) |
| Botões | contained/outlined/text | filled, filled tonal, elevated, outlined, text (ver seção 2) |

### 1.3 Escala tipográfica M3 (valores base)
Fontes: https://m3.material.io/styles/typography/type-scale-tokens e https://developer.android.com/reference/kotlin/androidx/compose/material3/Typography. Os valores abaixo vieram da busca, conferidos em fontes secundárias. Valide no token oficial **[parcialmente confirmado]**.

| Estilo | Tamanho | Uso no GoodLink |
|---|---|---|
| Headline Small | 24sp | Título de tela/onboarding |
| Title Large | 22sp | Título da top app bar |
| Title Medium | 16sp, medium | Título do card de link |
| Body Large | 16sp | Descrição do link, texto de comentário |
| Body Medium | 14sp | Texto secundário |
| Label Large | 14sp, medium | Texto de botão |
| Label Medium/Small | 12sp/11sp | Data, metadados, chips |

### 1.4 Caminho de migração em XML Views (recomendado)
1. Atualizar `compileSdk` para 36 (36.1 se usar a 1.14), `targetSdk` para 36 e `com.google.android.material:material` para 1.14.0.
2. Trocar o tema pai: `Theme.MaterialComponents.DayNight.NoActionBar` vira `Theme.Material3.DayNight.NoActionBar` (o mapeamento oficial está no getting-started).
   - Migração gradual: manter o pai MaterialComponents e adicionar os atributos M3 (`colorPrimaryContainer`, `colorOnPrimaryContainer`, `colorTertiary*`, `colorSurfaceVariant`, `colorOutline`, `colorErrorContainer`, `textAppearanceDisplayLarge…LabelSmall`, `shapeAppearance*Component`). Isso evita erros de `ThemeEnforcement` ao usar widgets M3.
3. Gerar o esquema de cores a partir da cor-semente ciano #0099DD com o **Material Theme Builder** (https://material-foundation.github.io/material-theme-builder/), exportando `values/colors.xml`, `values-night/colors.xml` e `themes.xml` (o MTB não é citado no doc de Color.md **[não confirmado no doc MDC]**).
4. Decidir sobre a cor dinâmica: ativá-la segue a paleta do papel de parede e perde o ciano da marca. Alternativas: ativar com `MaterialColors.harmonizeWithPrimary` nas cores semânticas (avaliações), ou manter as cores da marca. **Decisão de produto.**
5. Remover cores hardcoded nos layouts (`#FFFFFF`, `@color/black`) e usar `?attr/colorSurface`, `?attr/colorOnSurface`, `?attr/colorOnSurfaceVariant`, `?attr/colorPrimary`.
6. Contraste: `ColorContrast.applyToActivitiesIfAvailable` com overlays de contraste médio e alto (Android 14+) para respeitar a configuração do sistema.
7. Testar todas as telas, porque a aparência e o comportamento dos componentes mudam (o doc oficial alerta para isso).

---

## 2. Componentes relevantes e recomendação M3

Fontes gerais: https://developer.android.com/design/ui/mobile/guides/components/material-overview · https://m3.material.io/components · docs de componentes em https://github.com/material-components/material-components-android/tree/master/docs/components

### 2.1 Top app bar e busca
- Usar `MaterialToolbar` dentro de `AppBarLayout` (CoordinatorLayout), com `app:liftOnScroll="true"`. O `AppBarLayout` **não trata insets sozinho**: use `android:fitsSystemWindows="true"` nele (https://developer.android.com/develop/ui/views/layout/edge-to-edge).
- **Busca** (https://github.com/material-components/material-components-android/blob/master/docs/components/Search.md):
  - `com.google.android.material.search.SearchBar` (persistente; herda de Toolbar; aceita navigation icon e menu) dentro de `AppBarLayout`, mais `SearchView` (modal de tela cheia para resultados, sugestões e histórico) no mesmo `CoordinatorLayout`, com `app:layout_anchor="@id/search_bar"`.
  - Use `windowSoftInputMode="adjustNothing"` e coloque `contentDescription` nos dois componentes.
  - O predictive back funciona automaticamente quando o SearchView está ligado a um SearchBar.
  - Na 1.14 o estilo padrão Expressive é `Widget.Material3Expressive.SearchBar`.
  - Para o GoodLink: a lista principal com SearchBar no topo no lugar de uma tela separada de busca, ou com o ícone de busca abrindo o SearchView.

### 2.2 Cards (itens da lista de links)
- `MaterialCardView` com um dos três estilos: `Widget.Material3.CardView.Elevated`, `.Filled` ou `.Outlined`. Em lista densa, o recomendado é Filled ou Outlined. O raio de canto padrão do card M3 é 12dp (Medium) **[não confirmado no doc MDC]**.
- Hierarquia interna sugerida: título (TitleMedium), linha de metadados "canal · usuário · data" (LabelMedium em `colorOnSurfaceVariant`), descrição (BodyMedium, `maxLines` com elipse), barra de ações (avaliar, comentar, compartilhar, mais opções) com ícones de 48dp.
- O card inteiro deve ser clicável (abre o link ou os detalhes). Ações secundárias como "denunciar" vão para o menu overflow (⋮).

### 2.3 Listas
- `RecyclerView` com `clipToPadding="false"` e padding de insets na parte inferior (o último item não pode ficar sob a barra de navegação).
- Na 1.14 há estilos Expressive para listas (`MaterialListItem` / list items) **[detalhes de API não confirmados]**.
- Use divisores (`MaterialDivider`) **ou** espaçamento entre cards, nunca os dois juntos.

### 2.4 FAB / Extended FAB
- A ação primária da tela (no GoodLink: "Compartilhar link" ou "Novo link") deve ser um **FAB** (`FloatingActionButton`, 56dp) ou um **Extended FAB** (`ExtendedFloatingActionButton` com ícone e rótulo, que encolhe para ícone ao rolar com `shrink()`/`extend()`).
- Aplicar o inset inferior de systemBars como margem (é o exemplo oficial do guia de edge-to-edge).
- Um FAB por tela.

### 2.5 Navigation bar (inferior) vs tabs
- **Navigation bar** (`BottomNavigationView`, estilo `Widget.Material3.BottomNavigationView`): para **3 a 5 destinos de nível superior** (exemplo: Início, Buscar, Meus links, Perfil/Configurações). Ela trata insets automaticamente.
- **Tabs** (`TabLayout`): para alternar visões **do mesmo conteúdo** (exemplo: "Recentes | Mais bem avaliados | Seguindo").
- Não use tabs como navegação principal entre seções diferentes. Fonte: https://m3.material.io/components/navigation-bar e https://m3.material.io/components/tabs.

### 2.6 Avaliação (substituir o Spinner "Péssimo…Ótimo")
- O catálogo M3 **não tem componente de rating** (a lista oficial de componentes não inclui avaliação: https://developer.android.com/design/ui/mobile/guides/components/material-overview).
- Um Spinner (dropdown) esconde as opções e exige 2 toques. Para escala curta e fixa (5 níveis), o padrão de seleção recomendado é **mostrar todas as opções**.
- Opções, em ordem de preferência:
  1. **`MaterialButtonToggleGroup`** com `app:singleSelection="true"`: 5 botões com ícone ou rótulo curto. Observação: no M3 Expressive, o *segmented button* está sendo substituído pelo **connected button group** (https://github.com/material-components/material-components-android/blob/master/docs/components/ToggleButtonGroup.md).
  2. **Chips de escolha** (`Widget.Material3.Chip.Filter` em `ChipGroup` com `app:singleSelection="true"`), com rolagem horizontal se não couberem.
  3. **`RatingBar`** (estrelas), que é familiar mas pequeno por padrão. Exige toque mínimo de 48dp e anúncio no TalkBack. Fontes externas (Fluent) recomendam contraste de 3:1 entre estrelas selecionadas e não selecionadas.
  4. Se mantiver o dropdown: use o **exposed dropdown menu** M3 (`TextInputLayout` com estilo `Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu` + `MaterialAutoCompleteTextView`) no lugar do `Spinner` nativo.
- Exibição da média: texto e ícone ("4,2 ★ · 37 avaliações"), não só cor.

### 2.7 Menus
- Menu overflow (⋮) na toolbar e nos cards, com `PopupMenu` e tema M3. Ações destrutivas ou raras (Denunciar, Excluir) ficam no menu, e ações frequentes ficam visíveis.

### 2.8 Dialogs e bottom sheets (popups de comentário e denúncia)
- **Dialog**: `MaterialAlertDialogBuilder` (Java) com tema `ThemeOverlay.Material3.MaterialAlertDialog`. Use para **confirmações curtas e bloqueantes** (exemplo: "Excluir link?"), com o botão de ação nomeado pelo verbo ("Excluir", "Cancelar", nunca só "OK").
- **Bottom sheet modal** (https://github.com/material-components/material-components-android/blob/master/docs/components/BottomSheet.md): `BottomSheetDialogFragment`, estilos `Widget.Material3.BottomSheet.Modal` e `ThemeOverlay.Material3.BottomSheetDialog`.
  - Inclua `BottomSheetDragHandleView` (48dp, acessível ao TalkBack e ao Switch Access).
  - É edge-to-edge e tem predictive back automático.
  - **Recomendado para "Comentários"** (lista mais campo de texto) e **"Denunciar"** (lista de motivos em RadioButtons mais um campo opcional).
- Denúncia: confirme o envio com Snackbar ("Denúncia enviada"), sem outro dialog.

### 2.9 Text fields
Fonte: https://github.com/material-components/material-components-android/blob/master/docs/components/TextField.md
- Use `TextInputLayout` com filho `TextInputEditText`. Estilos: `Widget.Material3.TextInputLayout.OutlinedBox` (padrão; bom para formulários densos como login e cadastro) ou `.FilledBox` (mais ênfase).
- `android:hint` vai no **TextInputLayout**, não no EditText. O rótulo flutua e continua visível (não use só placeholder).
- Helper text: `app:helperTextEnabled` com `app:helperText` (exemplo: "Mínimo 8 caracteres").
- Erro: `setError("…")` e `setError(null)`; o erro substitui o helper. Mensagem específica e acionável.
- Contador: `app:counterEnabled` com `app:counterMaxLength` (para comentário ou descrição).
- Ícones de fim: `app:endIconMode="password_toggle"` (senha) e `"clear_text"` (busca).
- Largura padrão recomendada: 245dp, com min/max width.

### 2.10 Botões (hierarquia)
Fonte: https://github.com/material-components/material-components-android/blob/master/docs/components/CommonButton.md

| Ênfase | Estilo XML | Uso no GoodLink |
|---|---|---|
| Alta | `Widget.Material3.Button` (filled) | "Entrar", "Cadastrar", "Publicar link", "Enviar". **Um por tela ou grupo.** |
| Média | `Widget.Material3.Button.TonalButton` | "Próximo", ações de destaque secundário |
| Média/baixa | `Widget.Material3.Button.OutlinedButton` | "Criar conta" ao lado de "Entrar", "Ver todos" |
| Baixa | `Widget.Material3.Button.TextButton` | "Esqueci minha senha", "Termos", "Cancelar" |
| Especial | `Widget.Material3.Button.ElevatedButton` | Só quando precisa separar do fundo (evitar) |
| Ícone | `Widget.Material3.Button.IconButton` | Ações nos cards (com `contentDescription`) |

Altura visual do botão M3: 40dp, com área de toque de 48dp garantida por `minTouchTargetSize` **[valor de altura não confirmado no doc lido]**.

### 2.11 Chips
- `Chip` com `Widget.Material3.Chip.Filter` para filtrar por canal ou área acadêmica, `.Assist` para ações contextuais e `.Input` para tags inseridas pelo usuário. Agrupe em `ChipGroup`. Fonte: https://m3.material.io/components/chips.

### 2.12 Snackbars
- `Snackbar.make(…)` para feedback breve de ações ("Link publicado", "Avaliação salva"), com ação opcional ("Desfazer"). Um por vez, acima do FAB e da navigation bar (`setAnchorView`).
- Não use Toast para feedback dentro do app. Fonte: https://m3.material.io/components/snackbar.

### 2.13 Estados vazios
- O M3 não tem componente específico. O NN/g recomenda que o estado vazio **explique o motivo, ensine o próximo passo e ofereça uma ação direta**. Exemplos: "Nenhum link ainda. Compartilhe o primeiro" com botão; "Nenhum resultado para 'x'. Tente outro termo". Fonte: https://www.nngroup.com/articles/empty-state-interface-design/
- Diferencie vazio, erro de rede (com "Tentar novamente") e sem permissão ou sem login.

### 2.14 Carregamento
- **Progress indicators M3**: `CircularProgressIndicator` e `LinearProgressIndicator` (`com.google.android.material.progressindicator`), indeterminados para esperas curtas. Linear sob a toolbar para recarregar a lista. Fonte: https://m3.material.io/components/progress-indicators
- **Skeleton/shimmer**: não é componente M3 **[não confirmado como recomendação oficial M3]**. O NN/g indica skeleton screens para carregamentos de 2 a 10s em páginas com estrutura conhecida. Fonte: https://www.nngroup.com/articles/skeleton-screens/
- Evite telas totalmente em branco e bloqueios de UI sem indicador.

### 2.15 Pull-to-refresh
- `androidx.swiperefreshlayout.widget.SwipeRefreshLayout` envolvendo o RecyclerView, com o indicador colorido via `setColorSchemeColors(?attr/colorPrimary)` e `setProgressBackgroundColorSchemeColor(?attr/colorSurfaceContainerHigh)`. Fonte: https://developer.android.com/develop/ui/views/touch-and-input/swipe/add-swipe-interface
- O MDC Views não tem um pull-to-refresh próprio **[não confirmado]**.

---

## 3. Telas de autenticação

Fontes:
- https://developer.android.com/identity/sign-in/credential-manager
- https://developer.android.com/identity/sign-in/credential-manager-siwg
- https://firebase.google.com/docs/auth/android/google-signin
- https://developer.android.com/identity/autofill/autofill-optimize
- https://developers.google.com/identity/branding-guidelines

### 3.1 APIs atuais
- **Credential Manager** (Jetpack `androidx.credentials`) é a API recomendada. Ele substitui as APIs legadas **Google Sign-In (GoogleSignInClient)**, **One Tap**, **Smart Lock for Passwords** e FIDO2.
  - Suporta **passkeys**, **senhas** e **Sign in with Google** em um bottom sheet unificado do sistema.
  - Integra com o Google Password Manager e com o autofill.
- Sign in with Google via Credential Manager funciona a partir do Android 4.4. O Google recomenda implementar **as duas interfaces**:
  1. o **bottom sheet** (`GetGoogleIdOption`), que permite login automático de quem já autorizou o app;
  2. um **botão "Fazer login com o Google"** persistente (`GetSignInWithGoogleOption`), porque o bottom sheet pode ser dispensado, não mostra contas que exigem reautenticação e não aparece se não houver conta no aparelho.
- Firebase Auth tem guia próprio de Google Sign-In com Credential Manager (link acima). Se o app ainda usa `GoogleSignInClient`, ele está em API legada.
- Dependências usuais: `androidx.credentials:credentials`, `androidx.credentials:credentials-play-services-auth` e `com.google.android.libraries.identity.googleid:googleid` **[nomes não citados na página lida; conferir no guia de implementação]**.
- Ao sair (logout), chame `CredentialManager.clearCredentialState()` para não fazer login automático de novo **[não confirmado na página lida]**.

### 3.2 Layout e ordem
- **Ordem sugerida**:
  1. Login com o Google (provedor mais provável no Android);
  2. GitHub (relevante para público acadêmico e técnico);
  3. separador "ou";
  4. e-mail e senha;
  5. "Continuar sem conta" (anônimo) como **TextButton** de baixa ênfase.
  Isso é sugestão de prática de mercado **[não confirmado em fonte oficial]**.
- O botão do Google deve seguir as **diretrizes de marca** (logo "G" oficial, texto "Fazer login com o Google", sem alterar cores ou logo): https://developers.google.com/identity/branding-guidelines. O GitHub tem seu próprio logo (https://github.com/logos).
- Botões sociais com a mesma largura e altura e ícone mais texto. Nada de ícone sozinho sem rótulo.
- Uma única ação primária (filled) por tela. "Criar conta" fica como outlined ou text.
- Deixe claro o que acontece no modo anônimo (exemplo: "Você poderá ler, mas não avaliar"), se for o caso.

### 3.3 Campos
| Campo | `android:inputType` | `android:autofillHints` | Outros |
|---|---|---|---|
| E-mail | `textEmailAddress` | `emailAddress` | `imeOptions="actionNext"` |
| Senha (login) | `textPassword` | `password` | `endIconMode="password_toggle"`, `imeOptions="actionDone"` (o Done submete) |
| Nova senha (cadastro) | `textPassword` | `newPassword` | helper com os requisitos; sem campo "confirmar senha" se houver mostrar/ocultar **[recomendação NN/g, ver abaixo]** |
| Nome | `textPersonName\|textCapWords` | `name` / `personName` | |

- Autofill: declare `autofillHints` e evite `importantForAutofill="no"` em credenciais (https://developer.android.com/identity/autofill/autofill-optimize).
- **Mostrar senha**: o NN/g recomenda permitir ver a senha para reduzir erros e abandono (https://www.nngroup.com/articles/stop-password-masking/).
- **"Manter-me conectado"**: no Firebase Auth a sessão já persiste por padrão. Um checkbox costuma ser desnecessário em app mobile pessoal **[não confirmado em fonte oficial; prática]**.

### 3.4 Erros e recuperação
- Valide no envio ou ao perder o foco, não a cada tecla. O erro aparece no próprio campo (`setError`) com instrução clara. Exemplos: "Digite um e-mail válido, como nome@exemplo.com"; "Senha deve ter ao menos 8 caracteres".
- Não exiba códigos crus do Firebase (`ERROR_INVALID_CREDENTIAL`). Traduza para linguagem humana.
- Recuperar senha:
  - um único campo de e-mail, já preenchido se o usuário digitou na tela anterior;
  - confirmação neutra ("Se houver uma conta com este e-mail, enviaremos um link"), que evita enumerar contas **[prática de segurança; não confirmado em fonte desta pesquisa]**;
  - botão "Voltar ao login".
- Termos e Política: links legíveis (TextButton ou links sublinhados com área de toque de 48dp). Para aceite obrigatório, use checkbox desmarcado com texto clicável.

---

## 4. Acessibilidade Android

Fontes:
- https://developer.android.com/guide/topics/ui/accessibility/apps
- https://developer.android.com/guide/topics/ui/accessibility/views/apps-views
- https://www.w3.org/TR/WCAG22/
- https://m3.material.io/foundations/designing/color-contrast

| Tema | Regra concreta |
|---|---|
| Alvo de toque | Mínimo **48dp × 48dp** para todo elemento interativo (Android). O WCAG 2.2 SC 2.5.8 (AA) exige no mínimo 24×24 CSS px. O Android é mais rígido, então use 48dp. Ícones de 24dp precisam de padding ou `minWidth`/`minHeight` de 48dp. |
| Contraste de texto | **4.5:1** para texto < 18sp (ou negrito < 14sp). **3:1** para texto maior (Android, mais WCAG 1.4.3 AA). |
| Contraste não textual | **3:1** para bordas de campos, ícones informativos e estados de componentes (WCAG 1.4.11). |
| Descrições | `contentDescription` em todo `ImageView`/`ImageButton` interativo ou informativo. Descreva a **ação**, não a aparência ("Denunciar link", não "ícone bandeira"). Não inclua "botão" no texto. Em itens de lista, descrições únicas (exemplo: "Comentar em: <título>"). Elementos decorativos: `android:importantForAccessibility="no"` ou `contentDescription="@null"`. |
| Rótulos de campo | Hint no `TextInputLayout`. Para TextView rotulando outro view: `android:labelFor`. |
| Fonte | Tamanhos de texto **sempre em `sp`** (nunca `dp`/`px`). Teste com fonte e tela grandes (Configurações > Tamanho da fonte, até 200% no Android 14+). Use `wrap_content` e `minHeight` em vez de alturas fixas para o texto não cortar. Evite `maxLines=1` em títulos importantes sem elipse. |
| TalkBack | Agrupe o conteúdo do card para leitura única (`android:screenReaderFocusable="true"` no container, ou `focusable` no card com filhos não focáveis). Ações extras (avaliar, denunciar) via `ViewCompat.addAccessibilityAction`. Anuncie mudanças com `announceForAccessibility` ou live regions (`accessibilityLiveRegion="polite"`) para erros. |
| Cor | Não dependa só de cor (WCAG 1.4.1). Avaliação, erro e estado selecionado precisam de texto, ícone ou forma além da cor. |
| Foco | Ordem lógica (`android:nextFocusDown`, `accessibilityTraversalBefore`/`After` quando preciso). Foco visível em navegação por teclado. Ao abrir um dialog ou bottom sheet, o foco vai para ele; ao fechar, volta ao gatilho. |
| Ferramentas | Accessibility Scanner (Play Store), Lint de acessibilidade e Layout Inspector. |

---

## 5. Edge-to-edge, insets, predictive back e barras do sistema

Fontes:
- https://developer.android.com/develop/ui/views/layout/edge-to-edge
- https://developer.android.com/about/versions/16/behavior-changes-16
- https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture
- https://developer.android.com/design/ui/mobile/guides/layout-and-content/edge-to-edge

### 5.1 Edge-to-edge
- **Obrigatório** com targetSdk 35+ em Android 15+. Com targetSdk 36 em Android 16, o opt-out deixa de funcionar.
- Para consistência em Android 9 a 14 (minSdk 28), chame `WindowCompat.enableEdgeToEdge(getWindow())` no `onCreate` de cada Activity (ou numa BaseActivity).
- Insets em Views (Java): `ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> { Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()); … })`.
  - FAB e botões fixos no rodapé recebem **margem** inferior.
  - Listas recebem **padding** com `clipToPadding="false"`.
- Componentes que tratam insets sozinhos: `BottomNavigationView`, `BottomAppBar`, `NavigationRailView` e `NavigationView`. O `AppBarLayout` **não**: use `android:fitsSystemWindows="true"`.
- Chame `ViewGroupCompat.installCompatInsetsDispatch(root)` (androidx.core 1.16+) para que os insets cheguem aos irmãos no Android ≤ 10.
- Gestos: use `WindowInsetsCompat.Type.systemGestures()` para afastar elementos arrastáveis das bordas.
- Teclado: `WindowInsetsCompat.Type.ime()` para formulários (login, comentário) não ficarem sob o teclado.
- Dialogs de tela cheia: chame `WindowCompat.enableEdgeToEdge` na window do dialog.

### 5.2 Barras do sistema
- A status bar e a barra de gestos ficam transparentes. A navegação em 3 botões recebe uma camada (scrim) translúcida.
- Ícones das barras: `WindowCompat.getInsetsController(window, decorView).setAppearanceLightStatusBars(boolean)`. O `enableEdgeToEdge` já ajusta isso ao tema claro ou escuro.
- A top app bar deve se estender por trás da status bar, e a navigation bar inferior por trás da barra de navegação.
- Para proteção translúcida, use `androidx.core.view.insets.ProtectionLayout` com `GradientProtection` (core 1.16+).

### 5.3 Predictive back
- Com targetSdk 36 em Android 16, as animações predictive back (voltar para a home, entre tarefas e entre activities) vêm ativas, e **`onBackPressed()` não é chamado**.
- Migração: use `getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(enabled) { … })` e ative o callback **só quando** houver algo a interceptar (exemplo: SearchView aberto, formulário com alterações não salvas).
- Opt-out temporário: `android:enableOnBackInvokedCallback="false"` em `<application>` ou `<activity>`.
- BottomSheetDialog modal e SearchView ligado a SearchBar suportam predictive back automaticamente.

### 5.4 Telas grandes (Android 16)
- Com targetSdk 36, em telas com sw ≥ 600dp (tablets, dobráveis abertos), **`screenOrientation`, `resizableActivity` e as restrições de aspect ratio são ignorados**. O app precisa funcionar em paisagem e em larguras maiores (limite a largura do conteúdo, por exemplo, `maxWidth` de cerca de 600 a 840dp nos formulários) **[valores de maxWidth: prática, não confirmados]**.

---

## 6. Tema escuro

Fontes:
- https://m2.material.io/design/color/dark-theme
- https://developer.android.com/develop/ui/views/theming/darktheme
- https://github.com/material-components/material-components-android/blob/master/docs/theming/Color.md

- **Cinza-escuro em vez de preto puro**: o M2 recomenda **#121212** como superfície base. No M3, a superfície escura do esquema gerado é um cinza tonal com leve matiz da cor-semente (gerado pelo Material Theme Builder) **[valor exato depende da semente]**. Preto puro (#000000) aumenta o contraste extremo e o "smearing" em OLED.
- **Elevação por tonalidade**:
  - M2: overlay branco de 0% a 16% conforme a elevação (o atributo `elevationOverlayEnabled` vem ligado nos temas escuros).
  - M3: use os papéis `colorSurfaceContainerLowest…Highest`. Exemplos: card em `colorSurfaceContainerLow`, bottom sheet ou dialog em `colorSurfaceContainerHigh`, campo filled em `colorSurfaceContainerHighest`.
- **Cores dessaturadas**: no escuro, use tons mais claros e menos saturados da cor de marca. O M2 usa o tom 200, que passa AA (4.5:1) em todas as elevações. Um ciano muito saturado como #0099DD sobre fundo escuro pode vibrar e falhar contraste em texto pequeno. No M3, o `colorPrimary` escuro é o tom 80 da paleta (o MTB gera isso) **[tom 80: conhecimento do sistema de cores M3, não confirmado na página lida]**.
- **Texto no escuro**: use `colorOnSurface` (alta ênfase) e `colorOnSurfaceVariant` (média ênfase). Evite branco puro com opacidades arbitrárias.
- **Claro e escuro**:
  - herde de `Theme.Material3.DayNight.*`;
  - coloque as cores em `values/` e `values-night/`;
  - **nunca hardcode cores** em layouts, drawables ou código (use `?attr/colorSurface`, `?attr/colorOnSurface`, `?attr/colorControlNormal` para ícones);
  - ofereça nas Configurações a escolha **Claro / Escuro / Padrão do sistema** (o padrão recomendado é o do sistema). Use `AppCompatDelegate.setDefaultNightMode(MODE_NIGHT_NO / MODE_NIGHT_YES / MODE_NIGHT_FOLLOW_SYSTEM)`, ou `UiModeManager#setApplicationNightMode` no API 31+ para a splash acompanhar o tema.
- Splash e launcher: não deixe fundo branco fixo. Use `?android:attr/colorBackground`.

---

## 7. Heurísticas de Nielsen aplicadas ao GoodLink

Fonte: https://www.nngroup.com/articles/ten-usability-heuristics/

| # | Heurística | Exemplo no app |
|---|---|---|
| 1 | Visibilidade do status do sistema | Indicador ao carregar a lista; Snackbar "Avaliação salva"; contagem de comentários atualizada na hora. |
| 2 | Correspondência com o mundo real | Linguagem do estudante ("Compartilhar link", "Canal/Disciplina"), datas relativas ("há 2 h"), escala de avaliação compreensível. |
| 3 | Controle e liberdade | "Desfazer" após excluir; fechar bottom sheet por gesto e voltar; editar ou remover a própria avaliação. |
| 4 | Consistência e padrões | Mesmos ícones e posições em todas as telas; seguir padrões Android (voltar, menu ⋮, FAB); um só estilo de botão primário. |
| 5 | Prevenção de erros | Validar a URL antes de publicar (prévia do link); confirmar a denúncia; desabilitar "Enviar" com campo vazio. |
| 6 | Reconhecer em vez de lembrar | Avaliação com todas as opções visíveis (não Spinner); histórico de busca no SearchView; chips de filtro visíveis. |
| 7 | Flexibilidade e eficiência | Pull-to-refresh; compartilhar para o app via share sheet do Android (intent `ACTION_SEND`); login automático via Credential Manager. |
| 8 | Estética e design minimalista | Card com hierarquia clara; ações raras no overflow; menos bordas e cores concorrendo. |
| 9 | Ajudar a reconhecer, diagnosticar e recuperar erros | "Sem conexão. Tentar novamente" com botão; erros de login em português claro. |
| 10 | Ajuda e documentação | Estados vazios que ensinam; texto de ajuda nos campos; FAQ ou "Como funciona a avaliação" nas Configurações. |

---

## 8. Checklist de auditoria por tela

Marque cada item como OK, Falha ou N/A. Cada item pode ser conferido olhando a tela (T) ou o XML/código (X).

**Tema e estilo**
- [ ] (X) O tema herda de `Theme.Material3.DayNight.*` (não de `MaterialComponents`/`AppCompat`).
- [ ] (X) Nenhuma cor hexadecimal hardcoded no layout. Cores vêm de `?attr/color*` ou `@color` com variante `values-night`.
- [ ] (X) Textos usam `android:textAppearance="?attr/textAppearance…"` (escala M3), não `textSize` solto.
- [ ] (X) Todo `textSize` está em **sp**, e dimensões em **dp**.
- [ ] (T) A tela funciona e fica legível nos temas claro **e** escuro.
- [ ] (T) No escuro, o fundo é cinza-escuro (não #000000), e as superfícies elevadas são mais claras que o fundo.

**Layout e sistema**
- [ ] (T) Nada fica sob a status bar ou a barra de navegação (toolbar, FAB, último item da lista, botões de rodapé), tanto com gestos quanto com 3 botões.
- [ ] (X) Há tratamento de insets (`setOnApplyWindowInsetsListener`/`fitsSystemWindows`) e `clipToPadding="false"` em listas.
- [ ] (T) O teclado não cobre o campo ativo nem o botão de envio.
- [ ] (T) Girar a tela e usar o modo de janela dividida não quebra o layout nem perde dados digitados.
- [ ] (X) Não há `onBackPressed()` sobrescrito: usa `OnBackPressedCallback`.

**Componentes**
- [ ] (T) Existe **uma** ação primária clara (filled ou FAB) por tela.
- [ ] (X) Os botões usam estilos `Widget.Material3.Button*` coerentes com a hierarquia.
- [ ] (X) Campos usam `TextInputLayout` + `TextInputEditText`, com hint no layout.
- [ ] (X) Campos têm `inputType` correto e `autofillHints` (e-mail, senha, nome).
- [ ] (T) O campo de senha tem botão mostrar/ocultar.
- [ ] (T) Erros aparecem no próprio campo, em português claro, sem códigos técnicos.
- [ ] (T) A avaliação mostra as opções visíveis (toggle group, chips ou estrelas), não Spinner.
- [ ] (T) Os popups (comentário, denúncia) são bottom sheets ou dialogs M3, com fechamento por voltar e por gesto.
- [ ] (T) O feedback de ações usa Snackbar (não Toast) e não cobre o FAB nem a nav bar.
- [ ] (T) Há estado de carregamento (progress ou skeleton), estado vazio com ação e estado de erro com "Tentar novamente".
- [ ] (T) A lista tem pull-to-refresh.
- [ ] (T) A navegação principal (se houver mais de 2 seções) usa navigation bar inferior com 3 a 5 itens e rótulos.

**Acessibilidade**
- [ ] (T/X) Todo elemento tocável tem pelo menos **48×48dp** (`minHeight`/`minWidth` ou padding).
- [ ] (T) O contraste de texto é de pelo menos **4.5:1** (ou 3:1 para texto ≥ 18sp / ≥ 14sp negrito). Confira com o Accessibility Scanner.
- [ ] (T) Ícones, bordas de campos e estados têm contraste de pelo menos **3:1**.
- [ ] (X) Todo `ImageView`/`ImageButton` interativo tem `contentDescription` descrevendo a ação. Os decorativos estão marcados como ignorados.
- [ ] (T) A informação não depende só de cor (avaliação, erro, selecionado).
- [ ] (T) Com a fonte em 200%, nenhum texto é cortado ou sobreposto.
- [ ] (T) Com o TalkBack, o card é lido como unidade, a ordem faz sentido e as ações são alcançáveis.

**Autenticação (telas de login, cadastro e recuperar senha)**
- [ ] (X) O login com Google usa Credential Manager (não `GoogleSignInClient` legado).
- [ ] (T) O botão do Google segue as diretrizes de marca. Os botões sociais têm o mesmo tamanho, com ícone e texto.
- [ ] (T) A ordem é social primeiro, "ou", e-mail/senha, e o anônimo fica com baixa ênfase.
- [ ] (T) "Esqueci minha senha" fica visível perto do campo de senha.
- [ ] (T) Recuperar senha tem um campo, confirmação neutra e retorno ao login.
- [ ] (T) Os links de Termos e Política são legíveis e tocáveis (48dp).

**Conteúdo (Nielsen)**
- [ ] (T) O título da tela diz onde o usuário está.
- [ ] (T) Os rótulos estão em linguagem do usuário e os verbos de ação são específicos ("Publicar", "Denunciar").
- [ ] (T) Ações destrutivas pedem confirmação ou oferecem "Desfazer".
