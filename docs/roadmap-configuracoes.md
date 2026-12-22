# Roadmap: tela de Configurações

Objetivo: deixar a aba de Configurações com opções que **agreguem de verdade** a um app de feed de
links, com base no que apps populares da Play Store oferecem e na documentação oficial.

Levantamento feito em 21/12/2026.

## Como o roadmap anda

1. Implemento **um item por vez**, na ordem da tabela.
2. Instalo no celular, testo e aviso o Igor.
3. O Igor confere:
   - **Aprovado:** o item fica e é marcado ✅.
   - **Recusado:** o item é retirado do código e marcado ❌.
4. Depois disso, passo para o próximo item.

Legenda de situação: ⏳ pendente · 🔧 em avaliação pelo Igor · ✅ aprovado · ❌ recusado (retirado) · ⏸️ aguardando outra etapa.

Situação atual das Configurações (base): Conta, Privacidade (Crashlytics, Termos, Política), Aparência
(sincronizar tema, tamanho da fonte), Acessibilidade (Contraste e Zoom **sem ação**), Linguagem (PT/EN),
Notificações (abre as do sistema), Suporte e Novidades (**"aba em desenvolvimento"**), Desconectar.
Para quem entrou sem conta (anônimo), todos os itens ficam desabilitados; essa regra continua.

## Regras de design usadas em todos os itens

Fontes: [diretrizes de configurações do Android](https://source.android.com/docs/core/settings/settings-guidelines),
[padrão de settings do Android](https://developer.android.com/design/ui/mobile/guides/patterns/settings),
[Netguru](https://netguru.com/blog/how-to-improve-app-settings-ux), [Toptal](https://www.toptal.com/designers/ux/settings-ux).

- **Valores à vista:** o usuário vê o valor atual de cada opção sem precisar abrir.
- **Mais usado no topo.**
- **Tamanho:** no máximo 10 a 15 itens por tela.
- **Controles:**
  - switch, não checkbox;
  - radio ou diálogo, não dropdown.
- **Textos:** títulos curtos e claros, sem jargão técnico.
- **Ações destrutivas** (excluir, limpar) com estilo diferente, sempre visíveis e nunca escondidas.
- **Rodapé** explicando a opção quando precisar.
- **Item sem função não fica na tela:** ou funciona ou sai.

---

## Feed e links (item novo "Feed", primeiro do grupo "Configurações do aplicativo")

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-01 | **Ordenação padrão do feed** | Escolher com qual ordem o feed abre: Padrão, Data, Alfabética, Mais curtidos ou Mais comentados. Usa as mesmas ordenações do chip "Ordenar" | Configuração mais pedida em apps de feed; usuários reclamam de ordem imposta ([Reddit / Default Sort](https://addons.mozilla.org/en-US/firefox/addon/defaultsortforreddit/), [Redlib](https://docs.rs/crate/redlib/latest/source/templates/settings.html)) | ✅ |
| CFG-02 | **Abrir links no app ou no navegador** | Escolher entre abrir no app (Custom Tabs) ou no navegador padrão. Precisa da biblioteca `androidx.browser` | O GoodLink existe para abrir links ([Custom Tabs](https://developer.chrome.com/docs/android/custom-tabs/guide-get-started), [Raindrop](https://better.raindrop.io/bugs/p/raindrop-ios-app-doesnt-work-with-edge-browser)) | ✅ |
| CFG-03 | **Confirmar antes de abrir link** | Switch: mostra o domínio antes de sair do app | Segurança: o usuário vê para onde vai | ✅ |
| CFG-04 | **Modo compacto** | Switch: card mais baixo, sem descrição | Mais links por tela, como os modos compacto e clássico do Reddit e do daily.dev ([PopSci](https://www.popsci.com/?p=438246)) | ✅ |

## Aparência

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-05 | **Tema: Claro / Escuro / Seguir o sistema** | Radio no lugar do switch "Sincronizar tema" | Hoje não dá para escolher Escuro fixo; padrão dos apps Android | ✅ |
| CFG-06 | **Preto puro (AMOLED)** | Switch: fundo preto no tema escuro. Ligar com o app claro passa o tema para Escuro; escolher Claro desliga o preto puro | Muito usado em apps de leitura ([Harmonic HN](https://github.com/Tukajo/Harmonic-HN)) | ✅ |

## Acessibilidade

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-07 | **Alto contraste** (substitui o Contraste sem ação) | Switch: cores com mais contraste nos textos e bordas | Hoje o controle existe e não faz nada | ✅ |
| CFG-08 | **Reduzir animações** | Switch: desliga as animações de troca de tela e pop-ups | Reddit oferece "bloquear animações" ([PopSci](https://www.popsci.com/?p=438246)) | ✅ |
| CFG-09 | **Zoom** (o controle sem ação) | Retirar da Acessibilidade, porque o tamanho da fonte da Aparência já faz isso | Item sem função não fica na tela | ✅ |

## Linguagem

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-10 | **Idioma pelo sistema (Android 13+)** | O idioma do GoodLink também aparece em Configurações do Android → Apps → GoodLink → Idioma. Continua só PT/EN | Integração oficial ([idioma por app](https://developer.android.com/guide/topics/resources/app-languages)) | ✅ |

## Privacidade

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-11 | **Bloquear usuários + lista de bloqueados** | Bloquear pelo post ou comentário; posts e comentários do bloqueado somem; lista para desbloquear. Fica em `users/{uid}/blockedUsers` (a regra atual já cobre; não precisou publicar regras) | **Exigência da Play Store** para apps com conteúdo de usuário: denunciar **e bloquear** ([política UGC](https://support.google.com/googleplay/android-developer/answer/9876937)) | ✅ |
| CFG-12 | **Baixar meus dados** | Exporta perfil, posts e comentários num arquivo JSON | Direito de acesso e portabilidade da LGPD, art. 18 ([ANPD](https://www.gov.br/anpd/pt-br/assuntos/titular-de-dados), [Serpro](https://www.serpro.gov.br/lgpd/cidadao/quais-sao-os-seus-direitos-lgpd)) | ✅ |
| CFG-13 | **Limpar cache local** | Apaga o cache do Firestore no aparelho e recarrega | Resolve feed "travado" sem precisar desinstalar | ✅ |

## Notificações

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-14 | **Interruptores por tipo + chave geral** | Um switch para cada tipo de notificação, com uma chave geral no topo | [Diretrizes do Android](https://source.android.com/docs/core/settings/settings-guidelines) (chave geral). Escopo (a) escolhido: só no app, com chave geral + Lembretes + Avisos do GoodLink, cada um com o próprio canal no Android | ✅ |

## Suporte (substitui "aba em desenvolvimento")

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-15 | **Relatar problema / Sugerir melhoria** | Abre uma issue no GitHub do projeto, já preenchida com a versão do app, do Android e o modelo do aparelho | Canal de feedback ligado às issues do repositório | ✅ |
| CFG-16 | **Termos de uso e Política de privacidade no Suporte** | Os links também aparecem no Suporte | A [política UGC](https://support.google.com/googleplay/android-developer/answer/9876937) pede Termos acessíveis | ✅ |
| CFG-17 | **Sobre** | Versão do app e licenças de código aberto | Padrão nos apps da Play Store | ✅ |
| CFG-22 | **Contato por e-mail** | Abre o app de e-mail com um endereço de suporte, o assunto e os dados do aparelho já preenchidos | Canal para quem não tem conta no GitHub; a Play Store também exige um e-mail de contato. O endereço será definido pelo Igor | ✅ |
| CFG-23 | **Perguntas frequentes** | Lista curta dentro do app, sem internet: como publicar um link, denunciar ou bloquear alguém, excluir a conta e por que a notificação não chega | Resolve dúvidas comuns sem precisar abrir issue ou mandar e-mail | ✅ |
| CFG-24 | **Copiar informações do aparelho** | Um toque copia a versão do app, a do Android e o modelo do aparelho | Ajuda no debug e no rastreamento de erros | ✅ |
| CFG-25 | **Avaliar o app na Play Store** | Abre a página do GoodLink na Play Store | Só funciona depois que o app estiver publicado na loja | ⏸️ |

## Novidades (substitui "aba em desenvolvimento")

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-18 | **Changelog das Releases do GitHub** | Lista as versões com as notas de cada uma, no estilo Steam | Mostra o que mudou em cada versão. Hoje só existe a release v1.0 | ✅ |
| CFG-19 | **Aviso de nova versão** | Compara a versão instalada com a última release e avisa | Usuário sabe quando atualizar | ✅ |

## Conta

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-20 | **Contas conectadas** | Mostra se a conta entra por e-mail, Google ou GitHub | Agrega pouco; é opcional | ✅ |

## Lista principal das Configurações

| # | Item | O que faz | Por que agrega / fonte | Situação |
|---|---|---|---|---|
| CFG-21 | **Valor atual sob cada item** | Mostra o valor atual sob o nome do item (ex.: "Tema: Escuro", "Português (Brasil)") | Primeira regra das [diretrizes do Android](https://source.android.com/docs/core/settings/settings-guidelines) | ✅ |

---

## Fora do roadmap (não se aplica ao GoodLink)

Ficaram de fora: autoplay de vídeo, filtro NSFW, uso de dados móveis e backup. O GoodLink não tem as
funções a que esses itens se referem. As próprias diretrizes do Android lembram que
[nem todo app precisa de uma opção para tudo](https://source.android.com/docs/core/settings/settings-guidelines).

## Registro

| Item | Data | Resultado | Observação |
|---|---|---|---|
| CFG-01 | 21/12/2026 | ✅ aprovado | "Bem simples, da forma como eu queria" |
| CFG-02 | 21/12/2026 | ✅ aprovado | "Funcionou. Gostei" |
| CFG-03 | 21/12/2026 | ✅ aprovado | "Gostei" |
| CFG-04 | 21/12/2026 | ✅ aprovado | "Essa ideia foi da hora" |
| CFG-05 | 21/12/2026 | ✅ aprovado | "Gostei" |
| CFG-06 | 21/12/2026 | ✅ aprovado | Ajustes pedidos: ligar no claro passa para Escuro; escolher Claro desliga |
| CFG-07 | 21/12/2026 | ✅ aprovado | "Alto contraste está correto" |
| CFG-09 | 21/12/2026 | ✅ aprovado | Feito antes do CFG-08, a pedido do Igor ("Tirar da tela") |
| CFG-08 | 21/12/2026 | ✅ aprovado | "Gostei" |
| CFG-10 | 21/12/2026 | ✅ aprovado | Já existia (correção B9: `locales_config.xml` + `setApplicationLocales`); só conferido no celular |
| CFG-11 | 21/12/2026 | ✅ aprovado | "Funcionou tranquilo" |
| CFG-12 | 21/12/2026 | ✅ aprovado | "Gostei dessa. De acordo com a LGPD" |
| CFG-13 | 21/12/2026 | ✅ aprovado | "Tá funcionando" |
| CFG-14 | 22/12/2026 | ✅ aprovado | Escopo (a), só no app. Ajustes: "Gerenciar notificações" abre o Android, aviso de bloqueio e texto "Permissão geral" |
| CFG-15 | 22/12/2026 | ✅ aprovado | "Redireciona para o GitHub com o link… traz informações do aparelho" |
| CFG-16 | 22/12/2026 | ✅ aprovado | "Certinho. Tá bom" |
| CFG-17 | 22/12/2026 | ✅ aprovado | No build de debug a lista mostra só "Debug License Info"; a lista real (296 bibliotecas) é gerada no release |
| CFG-18 | 22/12/2026 | ✅ aprovado | Novidades deixa de ser "aba em desenvolvimento". Sem atualização direta pelo app, por causa da política da Play Store |
| CFG-19 | 22/12/2026 | ✅ aprovado | Aviso por notificação (canal "Avisos do GoodLink"), 1x por dia e 1x por versão; o toque abre Novidades |
| CFG-20 | 22/12/2026 | ✅ aprovado | Linha "Forma de entrada" em Conta > Informações da conta |
| CFG-21 | 22/12/2026 | ✅ aprovado | Valor sob Conta, Feed, Aparência, Acessibilidade, Linguagem, Notificações e Novidades |
| CFG-22 | 22/12/2026 | ✅ aprovado | igoreduardodev@gmail.com, assunto "[GoodLink] Suporte" |
| CFG-23 | 22/12/2026 | ✅ aprovado | 4 perguntas no topo do Suporte; a resposta abre ao tocar |
| CFG-24 | 22/12/2026 | ✅ aprovado | Item no cartão Sobre do Suporte; copia versão do app, do Android e modelo do aparelho |
