# Referências de apps e padrões para o redesign visual

Complementa a [pesquisa de normas](pesquisa-ui-ux.md). O foco aqui é **muita informação na tela sem ficar confuso**, em apps parecidos com o GoodLink: feed de links, busca, cards e configurações.

## 1. Densidade de feed: como apps parecidos resolvem

| App | O que faz | O que levamos para o GoodLink |
|-----|-----------|-------------------------------|
| **Reddit** | Três modos de feed: **Card** (mídia grande), **Classic** (título e linha de detalhes) e **Compact** (só manchetes, para quem precisa escanear rápido). Depois do lançamento, o padrão voltou a ser o *Classic* por causa das reclamações do card grande. Mais tarde, a versão mobile reduziu o padding entre posts e o tamanho da fonte. | Um **card denso único**, perto do *Classic*: título forte, uma linha de detalhes, descrição curta e ações. Pouco padding entre cards. |
| **Feedly** | Opções de densidade **Compact / Comfortable** junto com os estilos de visualização. | O espaçamento é o que mais pesa na densidade; o conteúdo do card não muda. |
| **daily.dev** | Densidades **Eco / Roomy / Cozy**, modo **Grid** (cards com imagem) e modo **List** (compacto, focado em texto). | O GoodLink não tem imagem, então vale o modo de texto: lista de cards baixos. |
| **Raindrop.io** (favoritos/links) | Modos **List / Headlines / Cards / Moodboard**. Os usuários pedem uma versão "ainda mais compacta": favicon, título e domínio. | Num app de links, **título + origem (canal) + data** é o mínimo útil. Esses três sempre visíveis. |
| **Harmonic** e **Materialistic** (Hacker News) | Clientes Android em Material 3 para um feed só de texto. Título em destaque e uma linha de metadados em cor secundária. | Hierarquia por **tipografia e cor**, não por bordas: título em `onSurface`, metadados em `onSurfaceVariant` e só o que é link em `primary`. |

## 2. Padrões Material 3 aplicados

- **Feed:** é um layout canônico do Android, uma lista de elementos equivalentes para ver muito conteúdo rápido. No celular, é uma coluna de cards feita com `RecyclerView` e `CardView`.
- **Densidade:** listas mais densas deixam a informação mais fácil de escanear e comparar. A diretriz M3 de densidade ainda está em beta.
- **Card *Filled*:** superfície em tom de container, sem borda e com canto médio (12dp). Ele substitui a borda ciano grossa, que competia com o conteúdo.
- **Search bar:** pílula com altura M3 (56dp). Os chips de filtro podem ficar logo abaixo da busca, mas isso **não** entra agora: seria uma mudança de comportamento, e o pedido é só visual.
- **Configurações:** no Android 16 (Material 3 Expressive), cada item fica num card de um grupo, com seta (›) quando abre uma subpágina e switches M3.
- **Cor da marca:** a paleta M3 foi gerada a partir do ciano `#0099DD` com o esquema *Fidelity*, que preserva a cor da marca (no escuro, o container primário fica exatamente `#0199DD`). Os contrastes saem calculados para claro e escuro.

## 3. Regras de responsividade adotadas
- Nenhum texto com largura ou altura fixa. Os textos usam `0dp` com constraints ou `wrap_content`, com `maxLines` e `ellipsize`.
- A altura do card acompanha o conteúdo. Assim, a fonte do app (de 10 a 30, achado A7) não corta nem sobrepõe nada.
- Área de toque de pelo menos 48dp no ⋮, em "Comentários", na avaliação e no menu da busca.
- A lista tem um espaço no fim para o FAB não cobrir o último card.

## Fontes
- [Android: layouts canônicos (feed)](https://developer.android.com/design/ui/mobile/guides/layout-and-content/canonical-layouts)
- [Android: layouts comuns](https://developer.android.com/design/ui/mobile/guides/layout-and-content/common-layouts)
- [Material: aplicando densidade](https://material.io/design/layout/applying-density.html)
- [Material Components Android: Search (SearchBar/SearchView)](https://github.com/material-components/material-components-android/blob/1.9.0/docs/components/Search.md)
- [Material 2: chips de filtro abaixo da busca](https://m2.material.io/components/chips)
- [Fast Company: 3 lições do redesign do Reddit](https://www.fastcompany.com/90166641/3-insights-from-reddits-big-redesign)
- [Inquirer: os 3 modos de visualização do Reddit](https://technology.inquirer.net/74492/reddit-redesign-comes-3-viewing-options-something-everyone)
- [UX Planet: padrões de design e arquitetura do Reddit](https://uxplanet.org/a-deeper-dive-into-reddits-design-patterns-and-information-architecture-634eae96a6)
- [Feedly: como mudar a visualização dos feeds](https://docs.feedly.com/article/276-how-do-i-change-the-views-of-my-feeds-and-source)
- [daily.dev: layout](https://docs.daily.dev/layout/) · [daily.dev: densidade](https://docs.daily.dev/density/)
- [Raindrop.io: pedido de lista mais compacta](https://better.raindrop.io/feature-requests/p/more-compact-bookmark-list)
- [Harmonic HN (GitHub)](https://github.com/Tukajo/Harmonic-HN) · [Materialistic (F-Droid)](https://f-droid.org/en/packages/com.growse.android.io.github.hidroh.materialistic)
- [Android Authority: Configurações do Android em Material 3 Expressive](https://www.androidauthority.com/android-expressive-settings-3533796)
- [Google: Material 3 Expressive no Android 16](https://blog.google/products/android/material-3-expressive-android-wearos-launch/)
