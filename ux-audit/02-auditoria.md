# 2. Auditoria de UI/UX

As telas e o código foram conferidos com a checklist da [pesquisa](referencias/pesquisa-ui-ux.md#8-checklist-de-auditoria-por-tela) (Material Design 3, acessibilidade Android/WCAG 2.2, edge-to-edge, heurísticas de Nielsen). As medições foram feitas em pixels reais (densidade 2,625 px/dp) e com as cores reais da tela.

Severidade: **🔴 bloqueia** (a função não funciona) · **🟠 alta** (atrapalha muito ou fere uma norma obrigatória) · **🟡 média** · **⚪ baixa**.

---

## 2.1 Bugs que afetam diretamente a experiência

Não são questões visuais, mas nenhum redesign vai parecer bom enquanto eles existirem. Por isso, vêm primeiro.

| # | Sev. | O que acontece | Evidência | Causa no código |
|---|------|----------------|-----------|-----------------|
| B1 | 🔴 | **Reportar fecha o app** | [log](logs/crash-reportar.txt) | [PopUpReport.java:36](../app/src/main/java/com/example/goodlink/feature/forum/ui/popup/PopUpReport.java#L36) chama `requireContext()` no construtor, antes de o fragment estar anexado. |
| B2 | 🔴 | **Não dá para publicar um link.** O botão ENVIAR não faz nada. | [09d](telas/09d-formulario-validacao-vazio.png) | `FragmentDialogForm` não registra clique no `btnSend_Form`. A lógica de envio está em `FragmentPageForm`, que não é usado. |
| B3 | 🔴 | **Os cards do feed aparecem vazios** (sem título, canal, autor, data nem descrição) | [03](telas/03-feed-repositorios.png) | O Firestore guarda `titulo`, `descricao`, `nomeCanal`, `urlCanal`, `categoria`, `nomeUsuario`, `dataPub`. Depois da refatoração, `RepositoryDocument` lê `title`, `description`, `channelName`, `channelUrl`, `category`, `userId`, `publishedAt`. Só `iframe` bate. |
| B4 | 🟠 | Comentários sem nenhum caminho de acesso | (só código) | `showPopUpCommentActivity()` nunca é chamado. |
| B5 | 🟠 | Não dá para usar o tema claro: desligar "Sincronizar tema" recarrega o app, joga o usuário no feed e o switch volta a ligar sozinho | [vídeo 02](videos/02-desligar-sincronia-tema.mp4) | `FragmentPageUserApparence` aplica `setDefaultNightMode`, a activity é recriada e o estado salvo não é respeitado. |
| B6 | 🟠 | Voltar no Cadastro **fecha o app** em vez de voltar ao Login | teste no aparelho | O Login é finalizado ao abrir o Cadastro. |
| B7 | 🟡 | Ao reabrir o app, a sessão caiu uma vez mesmo com "Manter-me logado" marcado. Na segunda vez, ficou. | teste no aparelho | A investigar (`LoginStateStorage`). |
| B8 | 🟡 | Os campos de "Alterar senha" mostram a senha em texto aberto | [12b](telas/12b-config-conta-alterar-senha.png) | `inputType="text"` em `inputCurrentPassword` e `inputNewPassword`. |
| B9 | 🟡 | "Linguagem" oferece English, US, mas não existe tradução. Nenhuma opção aparece marcada. | [16](telas/16-config-linguagem.png) | Não há `values-en/strings.xml`. |

---

## 2.2 Problemas globais (aparecem em todas as telas)

### Tema e identidade visual
- 🟠 **O tema é Material 2** (`Theme.MaterialComponents.DayNight.DarkActionBar`) e não tem `values-night`. As cores são aplicadas à mão: há 22 usos de `@color/black|white|red|light_blue` nos layouts, além de `setTextColor(...)` no Java (por exemplo, o `FragmentDialogForm` pinta o Spinner de preto).
- 🟠 **Cores inconsistentes:** os botões do diálogo de exclusão aparecem **roxos** ([12c](telas/12c-config-conta-excluir-dialogo.png)), resto do `purple_*` padrão do template. O ícone ☰ às vezes é ciano e às vezes cinza quase invisível ([03 antes do login](telas/03-feed-repositorios.png)). Na tela de recuperar senha, a barra de status fica azul, e no resto do app, escura.
- 🟡 **Sem escala tipográfica:** o app usa `textSize` fixo de 10, 12, 14, 16, 18 e 20sp sem critério. Títulos de card com 10sp e descrições com 12sp ficam abaixo do mínimo confortável do M3 (`bodyMedium` = 14sp).
- 🟡 **Sem forma (shape) definida:** os cards usam `@drawable/border_blue`, uma borda ciano de 2dp em tudo. Isso dá peso visual igual a todos os cards e não segue a elevação tonal do M3.

### Contraste (WCAG 2.2, medido)
| Par | Contraste | Mínimo | Situação |
|-----|-----------|--------|----------|
| Texto branco nos botões ciano (`#FFF` sobre `#0099DD`): ENTRAR, CONFIRMAR, Desconectar… | **3,18:1** | 4,5:1 | 🟠 reprova |
| "Deletar conta" (`#AEFF0000` sobre `#121212`) | **2,65:1** | 4,5:1 | 🟠 reprova |
| Botões "Confirmar"/"Cancelar" do pop-up de denúncia (`@color/black` fixo) sobre o fundo escuro | **1,12:1** | 4,5:1 | 🔴 invisível no tema escuro |
| Azul `#0099DD` (links e rótulos) sobre `#121212` | 5,89:1 | 4,5:1 | ✅ |
| Cinza `#9D9898` sobre `#121212` | 6,58:1 | 4,5:1 | ✅ |
| Alternativa: branco sobre `#0078BD` (o `light_blue_holo` que já existe) | 4,75:1 | 4,5:1 | ✅ |

O fundo já é `#121212`, e não preto puro, o que está correto para o tema escuro.

### Área de toque (mínimo 48×48dp)
**32 elementos estão abaixo do mínimo.** Os principais:
- **Voltar** em quase todas as telas: 35×35dp. No formulário, o botão de voltar tem **24×24dp**.
- **Botões − / +** de fonte, contraste e zoom: 24×50dp.
- **⋮ do card:** 30×50dp. **☰ do feed:** 30×40dp. **Avaliação:** 135×30dp.
- **Linhas tocáveis** de Conta, Privacidade e Termos: 40dp de altura. **Switches:** 40dp.
- **Campo de busca:** 36dp de altura.

A lista completa sai rodando a análise sobre os `.txt` em `telas/`.

### Leitores de tela (TalkBack)
- 🟠 Os ícones de Acessibilidade e Linguagem têm `contentDescription="TODO"`, e o TalkBack lê **"TODO"** ([11.txt](telas/11-configuracoes.txt)).
- 🟡 Os botões de login social (anônimo, Google, GitHub) são só ícone e não têm descrição.
- 🟡 Os botões de voltar, o ☰ e os botões −/+ também não têm `contentDescription`.

### Feedback e estados
- 🟠 **Não existe nenhum indicador de carregamento no app** (zero `ProgressBar`, skeleton ou `SwipeRefreshLayout`). O login fica **~5 s parado** sem resposta depois de tocar em Entrar ([vídeo 01](videos/01-login-para-feed.mp4)), e o feed aparece vazio antes de os cards chegarem.
- 🟠 **Não existe estado vazio:** uma busca sem resultado mostra uma tela preta ([10](telas/10-busca.png)), sem "Nenhum link encontrado".
- 🟡 **40 Toasts e nenhuma Snackbar.** Os erros de formulário aparecem como Toast ("Por favor, preencha todos os campos" em [01c](telas/01c-login-validacao-vazio.png)), em vez de aparecer no próprio campo. O Toast "Aba em desenvolvimento…" cobre o botão Desconectar ([18](telas/18-config-suporte.png)).

### Plataforma (normas obrigatórias)
- 🟠 **targetSdk 34.** Desde **31/08/2026**, a Google Play só aceita apps novos e atualizações com **targetSdk 36**. Há prorrogação possível até 01/11/2026. ([fonte](https://support.google.com/googleplay/android-developer/answer/11926878))
- 🟠 Com o targetSdk 36, o **edge-to-edge passa a ser obrigatório**. Hoje só 6 activities tratam insets. Os fragments e dialogs (formulário, pop-ups) não tratam. O formulário, por exemplo, abre deixando a barra do feed visível por cima ([09](telas/09-formulario-novo-link.png)).
- 🟡 O **Google Sign-In legado** (`GoogleSignInClient`) é usado em 3 arquivos. A API atual é o **Credential Manager**.
- 🟡 Há **25 textos fixos** nos layouts, sem `@string`, o que impede a tradução.

### Movimento e transições
- 🟡 As subpáginas das Configurações entram com um **zoom a partir do centro** (`scale_in_center`), precedido de um **quadro totalmente vazio** ([vídeo 03](videos/03-navegacao-configuracoes.mp4)). Isso dá a sensação de "piscar". Para navegação hierárquica, o M3 indica **shared axis X** (deslizar lateral com fade).
- 🟡 Do login para o feed há um corte seco, sem transição. Antes do corte, o app fica 5 s parado.

---

## 2.3 Auditoria tela a tela

### Login ([01](telas/01-login.png))
| Sev. | Problema |
|------|----------|
| 🟠 | O terço superior fica **vazio**, sem logo nem nome do app. O usuário não sabe em que app está. |
| 🟠 | Não há loading no Entrar (5 s sem resposta, o que convida a tocar de novo). |
| 🟠 | O texto do botão ENTRAR tem contraste de 3,18:1. |
| 🟡 | Os campos são `EditText` simples com rótulo de 12sp, sem `TextInputLayout`, sem **mostrar senha** e com erros por Toast. |
| 🟡 | A hierarquia está invertida: "Conectar-se com o email" é a ação principal, e os provedores sociais são três ícones soltos sem texto. "Anônimo" tem o mesmo peso de Google e GitHub. |
| 🟡 | A barra azul de 4dp abaixo de "Esqueceu a senha?" parece um campo ou um erro. É só decorativa. |
| ⚪ | O autofill funciona (o Proton Pass ofereceu preencher), mas falta `autofillHints` explícito. |

### Cadastro ([02a](telas/02a-cadastro.png))
- 🟠 Voltar fecha o app (B6).
- 🟡 O checkbox "Li e aceito os termos e política" tem links de 1 palavra dentro do texto, difíceis de tocar.
- 🟡 Não mostra requisitos de senha. Não há confirmação de que o e-mail de verificação foi enviado, além de um Toast.
- 🟡 O mesmo topo vazio e os mesmos campos simples do login.

### Recuperar senha ([02b](telas/02b-recuperar-senha.png))
- 🟠 Não tem **título nem explicação** ("Informe seu e-mail e enviaremos um link…"). Mostra só um campo e "CONFIRMAR".
- 🟡 A barra de status fica **azul**, diferente do resto do app. O campo tem um estilo (contorno arredondado) diferente do login (sublinhado).

### Termos e Política ([02c](telas/02c-termos.png), [02d](telas/02d-politica.png))
- 🟡 O título é pequeno e fica centralizado longe da seta. Não há app bar.
- 🟡 Na Política, a seção "4" aparece **duplicada** (`fourthTitle` e `fifthTitle` usam a mesma string `_4_armazenamento...`), e depois o texto pula para 5.x.
- ⚪ O texto corrido tem bom contraste. Falta espaçamento entre as seções.

### Feed ([03](telas/03-feed-repositorios.png))
| Sev. | Problema |
|------|----------|
| 🔴 | Os cards aparecem vazios (B3). |
| 🟠 | Os **Filtros e a Ordenação ficam escondidos** num ☰ (ícone que, por convenção, significa menu de navegação). As categorias, que são o principal recorte do conteúdo, só aparecem dentro de um submenu. |
| 🟠 | **Avaliação por Spinner:** todos os cards mostram "Péssimo" como valor padrão. Parece que todo conteúdo foi avaliado como péssimo. Não dá para ver a média nem a própria nota. Escolher uma opção já grava, sem confirmação. |
| 🟠 | Não há loading, estado vazio, pull-to-refresh nem erro com "Tentar novamente". |
| 🟡 | No card, o título tem 10sp, o canal 10sp e a descrição 12sp, com larguras fixas (`130dp`, `250dp`, `152dp`). Em telas menores ou com fonte maior, o texto vai cortar. |
| 🟡 | Tocar no título ou no canal **sai do app** sem aviso. Não existe uma tela de detalhes do link. |
| 🟡 | Os cards têm borda ciano de 2dp, todos com o mesmo peso. A lista fica "pesada". |
| 🟡 | O FAB é um lápis sem rótulo. Para a ação principal do app, o M3 indica um **Extended FAB** ("Novo link"). |
| ⚪ | A navegação inferior tem 2 abas só com ícone, sem rótulo, usando `TabLayout` em vez de `NavigationBarView`. |

### Menu do card e Denúncia ([05](telas/05-card-menu-opcoes.png))
- 🔴 Reportar fecha o app (B1).
- 🟡 Pelo XML, o pop-up de denúncia usa texto preto fixo (contraste 1,12:1 no escuro), botões de 10sp e uma largura fixa de `298dp`.
- 🟡 "Copiar" abre um submenu com 3 variações de link. "Copiar" sozinho não faz nada (`return true` vazio).

### Novo link ([09](telas/09-formulario-novo-link.png))
| Sev. | Problema |
|------|----------|
| 🔴 | ENVIAR não faz nada (B2). Também não há validação nem mensagem de erro. |
| 🟠 | O formulário abre como dialog sem tratar insets: a barra de busca do feed aparece por cima. |
| 🟡 | Os rótulos são `TextView` de 18sp ciano **fora** dos `TextInputLayout`, e os campos são invisíveis (`backgroundTint=transparent`), só com uma linha. O `TextInputLayout` está lá, mas sem estilo nem função. |
| 🟡 | O link do conteúdo não usa `inputType="textUri"`, e o teclado não mostra ".com" nem "/". |
| 🟡 | O aviso legal (12sp) ocupa o topo, antes do formulário. Funcionaria melhor como texto de apoio perto do ENVIAR. |
| ⚪ | O botão de voltar tem 24dp. O ENVIAR tem 70dp de altura, com texto de 12sp. |

### Busca ([10](telas/10-busca.png))
- 🟠 Sem resultado, mostra uma tela vazia sem mensagem.
- 🟡 A busca não procura acentuado/sem acento de forma equivalente ("matematica" não encontrou nada, mas a base atual também não tem esse conteúdo). **Não confirmado.**

### Configurações ([11](telas/11-configuracoes.png))
- 🟠 O TalkBack lê "TODO" em dois ícones.
- 🟠 **Suporte e Novidades** aparecem como itens normais, mas só mostram um Toast. Ou devem ficar escondidos, ou marcados como "Em breve".
- 🟡 **Desconectar** é um botão grande ciano, com o mesmo destaque de uma ação principal, logo acima da navegação. Sair deveria ter **baixa** ênfase.
- 🟡 Os itens não têm texto de apoio (por exemplo, "Aparência — Tema escuro, fonte"). Os títulos de seção têm 14sp, sem contraste de hierarquia.

### Conta ([12](telas/12-config-conta.png)), Alterar senha ([12b](telas/12b-config-conta-alterar-senha.png)) e Excluir ([12c](telas/12c-config-conta-excluir-dialogo.png))
- 🟠 "Deletar conta" tem contraste de 2,65:1. No diálogo, o botão "EXCLUIR" aparece roxo, sem a cor de ação destrutiva.
- 🟠 Os campos de senha mostram o texto aberto (B8). O "Confirmar" desabilitado é cinza, sem explicar o motivo.
- 🟡 O e-mail longo quebra no meio (`teste.ux@goodlink` / `.test`) porque o rótulo tem largura fixa de 200dp.
- 🟡 O rótulo "Senha" parece um campo, mas é um link para alterar a senha.

### Privacidade ([13](telas/13-config-privacidade.png))
- 🟡 O texto do switch quebra em 2 linhas encostado no switch. O texto explicativo tem **10sp** e um erro de digitação ("patchs").
- 🟡 Só o switch é tocável. A linha inteira deveria ser.

### Aparência ([14](telas/14-config-aparencia.png)) e Acessibilidade ([15](telas/15-config-acessibilidade.png))
- 🟠 Não há a escolha **Claro / Escuro / Sistema**. O switch não funciona (B5).
- 🟠 **Contraste e Zoom** próprios do app duplicam recursos do Android (fonte, contraste e zoom do sistema) e confundem: o slider de contraste não mostra nenhum efeito visível. O correto é respeitar as configurações do sistema e testar com fonte a 200%.
- 🟡 Há **3 botões cheios ciano** empilhados (Restaurar, Confirmar, Restaurar). Fica sem hierarquia, e não se sabe qual é a ação principal.
- 🟡 O slider de fonte não tem pré-visualização do texto nem mostra o valor atual.

### Linguagem ([16](telas/16-config-linguagem.png)) e Notificações ([17](telas/17-config-notificacoes.png))
- 🟡 Na Linguagem, nenhuma opção aparece selecionada e o inglês não existe (B9). A bandeira é um `ImageButton` separado do RadioButton.
- 🟡 Notificações tem um único item, "Gerenciar notificações", sem switch nem indicação do estado atual.

### Comentários (só pelo XML: `activity_pop_up_comment.xml`, `items_comments_activity.xml`)
- 🟠 Não é alcançável (B4).
- 🟡 O campo de comentário tem largura fixa de 340dp, e o botão de enviar 40dp. Os botões de like e dislike têm **20×20dp**, e o de denunciar 25dp. O item tem altura fixa de 150dp, então comentários longos vão cortar.
- 🟡 Não trata o teclado nem os insets, e o campo vai ficar sob o teclado ou sob a barra de gestos.

---

## 2.4 Resumo da checklist

| Grupo | OK | Falha | Observação |
|-------|----|-------|------------|
| Tema e estilo (6) | 1 (fundo `#121212`) | 5 | M2, sem `values-night`, cores fixas, sem escala tipográfica |
| Layout e sistema (5) | 1 (sem `onBackPressed`) | 4 | insets parciais, teclado cobre "Esqueceu a senha?", larguras fixas |
| Componentes (11) | 1 (2 abas, ok em quantidade) | 10 | Spinner de nota, sem estados, Toast, campos sem TextInputLayout funcional |
| Acessibilidade (7) | 1 (textos em sp) | 6 | 32 alvos < 48dp, contraste, "TODO", sem descrições |
| Autenticação (6) | 1 (link "Esqueceu a senha?" visível) | 5 | Google legado, ícones sem texto, sem loading |
| Conteúdo / Nielsen (3) | 1 (excluir pede confirmação) | 2 | telas sem título claro, Suporte/Novidades "em desenvolvimento" |
