# Redesign visual: Material 3 com a cor da marca

**Escopo:** só visual. As telas, os caminhos e as funções são os mesmos. Os IDs e os tipos das views usadas pelo Java foram mantidos.

**Base:**
- Tema `Theme.Material3.DayNight.NoActionBar`.
- Paleta M3 gerada a partir de `#0099DD`, em claro e escuro, sem cor dinâmica.

**Referências:** ver `referencias/referencias-apps.md`.

## Etapa 1: tema, feed e busca

**Tema e estilos**
- `values/colors.xml`: paleta `md_*` clara.
- Novo `values-night/colors.xml`: paleta `md_*` escura.
- `values/themes.xml`: tema M3 e cores das barras do sistema.
- Novo `values-night/themes.xml`.
- `values/styles.xml`: estilos `GoodLink.*`.

**Telas**
- `fragment_page_repository.xml`: busca em pílula de 56dp ("Buscar links…"), botão ☰ de 48dp e lista com respiro no fim.
- `items_repository_fragment.xml`: card denso único.
  - Título com até 2 linhas e ⋮ de 48dp.
  - Linha "canal · autor · data".
  - Descrição com até 3 linhas.
  - Linha "Comentários / Avaliar" de 48dp.
- `activity_forum.xml`: barra inferior M3 e FAB nas cores do tema.
- Novo `color/tab_icon_tint.xml`.

**Java:** `AdapterRepository.java` pinta o "Ver mais" com `colorPrimary` do tema.

**Strings:** `buscar_links` (PT/EN).

## Etapa 2: Configurações e subpáginas

**Configurações** (`fragment_page_user_settings.xml`)
- Seções com rótulo.
- Itens de 56dp (ícone, texto e seta) agrupados em cards.
- "Desconectar" como botão tonal.
- No anônimo, os itens continuam desabilitados (A2): ícone, texto e seta ficam apagados.

**Subpáginas**
- Arquivos: `fragment_page_user_account`, `_account_reset_password`, `_privacy`, `_apparence`, `_acessibility`, `_language`, `_notifications`.
- Topo padrão: ← de 48dp + título.
- Campos de senha Outlined com olho (B8).

**Termos e Política** (`activity_termos.xml`, `activity_policy.xml`): só a tipografia e os espaçamentos.

**Arquivos novos**
- `drawable/ic_chevron_right.xml`.
- `color/settings_item_text.xml`, `settings_item_icon.xml`, `settings_item_chevron.xml`, `switch_thumb.xml`, `switch_track.xml`.

**Strings:** `diminuir`, `aumentar` (PT/EN).

## Etapa 3: Login, Cadastro e Recuperar senha

**Layouts:** `activity_login.xml`, `activity_register.xml`, `activity_reset_pass.xml`.
- Campos Outlined com os mesmos IDs.
- Botão principal filled.
- Botões Google, GitHub e Anônimo com 64dp e descrição para leitor de tela.
- Links com 48dp.

**Java:** `LoginActivity.java` e `RegisterActivity.java` pintam o link com `colorPrimary` do tema.

**Strings:** `entrar_sem_conta`, `entrar_com_google`, `entrar_com_github` (PT/EN).

## Etapa 4: pop-ups e formulários

**Diálogos**
- `styles.xml`: diálogos com `ThemeOverlay.Material3` e fundo novo `drawable/dialog_background.xml` (canto de 28dp). O alerta "Excluir conta" e a lista de "Avaliar" estão nas cores do tema.

**Denúncia e Descrição**
- `fragment_pop_up_report.xml`: título, radios e botões de texto M3.
- `fragment_pop_up_description.xml`: botão fechar de 48dp e texto rolável.
- **Java:** `PopUpReport.java` e `PopUpDescription.java` tiveram as cores fixas por tema removidas. A lógica do "Confirmar" habilitar continua igual.

**Comentários**
- `activity_pop_up_comment.xml`: topo ← + título + ☰ (48dp), campo Outlined fixo embaixo e enviar de 48dp.
- `items_comments_activity.xml`: comentário em card e denúncia de 48dp.

**Novo link**
- `fragment_page_form.xml`: campos Outlined com contador (mesmos limites) e categoria em caixa contornada.
- **Java:** `FragmentDialogForm.java` pega a cor do texto da categoria do tema, sem a cor fixa no botão.

**Strings:** `fechar`, `like`, `dislike` (PT/EN).

## Conferência no S23

**Prints**
- Claro, Etapas 1 a 4: `telas/visual/etapa1` … `etapa4`.
- Escuro, fonte 20, anônimo e EN: `telas/visual/escuro`.

**Vídeo:** `videos/redesign-visual.mp4`, conferido quadro a quadro. Só aparece o GoodLink.

**Regressões conferidas**

| Item | O que foi conferido |
|---|---|
| B1/A1 | Reportar pelo card e pelo comentário: "Confirmar" habilita ao escolher a opção. Cancelei, nada foi enviado. |
| B2 | Novo link vazio mostra "Por favor, preencha todos os campos". |
| B4 | Comentários abrem e listam. |
| A3 | Copiar ambos os links mostra a mensagem certa. |
| A6/A8 | A avaliação aparece e grava no Firestore. Testei com Excelente e voltei para Bom. |
| A2 | No anônimo, os itens ficam desabilitados e o Desconectar funciona. |
| B8 | A senha fica oculta. |
| B9 | O app troca para EN e volta para PT. |
| A7 | Fonte 20 no feed e nas Configurações sem corte. Voltei para 14. |

- Tema: escuro e claro. No fim, o "Sincronizar tema" ficou ligado.
- `logcat`: 0 `FATAL EXCEPTION`.
- `./gradlew clean assembleDebug`: OK.

## Ajustes pedidos depois da entrega

- **Curtir / não curtir (comentários)**: botões de ícone M3 com toque de 48dp; o ícone fica cheio quando curtido (`items_comments_activity.xml`, `AdapterComment.java` troca o ícone em vez do fundo). Sem contagem, como decidido.
- **"Ver mais"**: o realce do toque passou de roxo para o azul primário do tema (`AdapterRepository.java`).
- **Pop-up da descrição**: altura acompanha o texto até 60% da tela e rola se passar; botão ao lado do fechar alterna para tela cheia e volta (`fragment_pop_up_description.xml`, `PopUpDescription.java`, ícones `ic_open_in_full` / `ic_close_fullscreen`, strings `tela_cheia` / `sair_da_tela_cheia`).
- **Links**: "Créditos ao criador" passou a ser opcional (texto de ajuda "Opcional"; `FragmentDialogForm.java`). Sem link, o nome do criador no card vira texto comum, sem toque. O menu ⋮ ficou só com "Copiar link do repositório" (concordância corrigida), escondido se a publicação não tiver esse link (`menu_options_items_repository.xml`, `AdapterRepository.java`).
- **Categoria no card**: etiqueta antes da descrição, no idioma do app (`items_repository_fragment.xml`, `drawable/bg_category_tag.xml`, `AdapterRepository.java`).
- **Voltar após trocar o tema**: a recriação da tela fechava a subpágina (o ViewPager reenviava a aba e esvaziava a pilha), e o Voltar então saía do app. Agora a Aparência continua aberta e o Voltar volta a Configurações (`ForumUiBinder.java`). Sem crash (logcat limpo antes e depois).
- **Prévia da Aparência**: cada texto escala na proporção do tamanho escolhido, mantendo título maior que o resto (`FragmentPageUserApparence.java`).
- Prints em `telas/visual/ajustes/`. Publicação de teste criada: "Teste link opcional" (sem link do criador).
- **"Link do conteúdo" opcional**: texto de ajuda "Opcional" (`fragment_page_form.xml`) e fora da validação (`FragmentDialogForm.java`). Sem esse link, o título do card não abre nada e o menu ⋮ não mostra "Copiar link do repositório" (`AdapterRepository.java`). Testado pelo app com "Teste com link" (opção aparece) e "Teste sem link" (opção some); as duas ficaram no Firebase.
- **Formulário saindo da tela com o teclado**: o estilo `FullScreenDialog` usava `windowFullscreen`, que faz o Android ignorar o redimensionamento e empurrar a janela inteira para cima. Agora `windowFullscreen=false` + `adjustResize`: o formulário ocupa a tela, rola por dentro com o teclado aberto e volta ao lugar quando ele fecha (`values/styles.xml`).
