# Roadmap: achados novos (A1–A6)

Problemas encontrados durante o roadmap de bugs ([roadmap-bugs.md](roadmap-bugs.md)) e que não foram corrigidos.
As correções abaixo são **propostas**: só serão aplicadas depois da aprovação do Igor.

## Ciclo de cada item
1. **Ver o erro:** reproduzir no S23 e registrar com print, vídeo e logcat (status 👁️).
2. **Conferir a privacidade da gravação:** checar quadro a quadro. Se aparecer notificação, tela inicial, gaveta/recentes ou outro app, **apagar e refazer** (regras 7–9 do `CLAUDE.local.md`).
3. **Corrigir:** só o que foi aprovado para o item.
4. **Verificar:** instalar, repetir o mesmo caminho, fazer o print/vídeo "depois" (com a mesma conferência de privacidade) e checar o logcat.
5. **Registrar** na tabela. Só depois passar ao próximo item.

## Ordem e propostas

| # | Achado | Como ver o erro | Causa (no código) | Correção proposta | Status |
|---|--------|-----------------|-------------------|-------------------|--------|
| A3 | **Crash** ao copiar link pelo menu do card | Card › ⋮ › Copiar › qualquer opção → o app fecha | `FireStoreDataManager.getLinksRepositories` faz `toObject(RepositoryItem.class)`. `RepositoryItem` é um `record` sem getters/setters, e o Firestore não consegue montá-lo | Ler como `RepositoryDocument` (que já tem os nomes em português) e converter com `RepositoryMapper.toDomain(...)`, como o feed já faz. Arquivo: `FireStoreDataManager.java` | ⏳ |
| A4 | Camada vazia por cima das Configurações depois do "Voltar" da Aparência | Configurações › Aparência › ← → tocar em "Desconectar" (não responde) | Corrida: o "Voltar" esconde o container 300 ms depois, mas o `onDestroyView` da Aparência roda depois disso e mostra o container de novo | Confirmar a causa com log ao reproduzir. Proposta: no `onDestroyView` da Aparência, não mostrar o container quando a página que entrou for a lista de Configurações (tag `UserSettings`). Arquivo: `FragmentPageUserApparence.java` | ⏳ |
| A5 | Tamanho da fonte pode não ser salvo | Aparência › mudar a fonte › Confirmar → depois de reiniciar, conferir se o tamanho ficou | `saveFontSize` usa `apply()` (gravação em segundo plano) e logo depois `restartApp()` chama `Runtime.exit(0)`, que pode matar o processo antes de gravar. É a mesma causa do B5 | Trocar `apply()` por `commit()` em `saveFontSize` (gravação imediata antes de reiniciar). Arquivo: `FragmentPageUserApparence.java` | ⏳ |
| A6 | A avaliação "Péssimo" não é salva | Card › avaliação › "Péssimo" → conferir `userRatings` no Firestore | `AdapterRepository` só grava `if (position > 0)`. O Spinner dispara a posição 0 sozinho ao montar cada card, e o `> 0` evita gravar "Péssimo" em todos os cards, mas também bloqueia quem escolhe "Péssimo" de verdade | Gravar só quando o usuário tocou no Spinner (flag ligada no `onTouch`, que já existe e hoje não faz nada) e aceitar a posição 0. Arquivo: `AdapterRepository.java`. *Observação a confirmar ao reproduzir:* o Spinner sempre abre em "Péssimo", sem mostrar a nota já dada | ⏳ |
| A1 | Ícone de denúncia do comentário não faz nada | Comentários › ícone de denúncia de um comentário → nada acontece | `PopUpComment`: `onReport` está vazio (`/* TODO */`). Já existe `CommentActionHandler`, que abre o `PopUpReport`, mas ele não é usado | Ligar `onReport` ao `CommentActionHandler` (abre a mesma tela de denúncia do card). **Decisão necessária:** o `PopUpReport` grava só o `repositoryId`, então a denúncia fica registrada na **publicação**, sem dizer qual comentário foi. (a) aceitar assim, ou (b) gravar também o id do comentário, o que muda o `PopUpReport` e o documento em `reports`. Arquivo: `PopUpComment.java` (+ `PopUpReport.java` se for a opção b) | ⏳ |
| A2 | Usuário anônimo não consegue sair | Entrar como anônimo › aba Configurações bloqueada → não há "Desconectar" | `ForumAccessPolicy.canAccessTab` bloqueia a aba 1 para anônimo. Com o B7 a sessão fica salva, então ele fica preso | **Decisão necessária (escolher uma):** (a) deixar o anônimo abrir Configurações só para usar o "Desconectar", com os outros itens desabilitados (o `FragmentPageUserSettings` já desabilita os itens para anônimo); (b) colocar "Sair" no menu ⋮ do feed, visível só para anônimo; (c) não salvar a sessão do anônimo (desfaz parte do B7) | ⏳ |

Legenda: ⏳ pendente · 👁️ erro visto e registrado · 🔧 corrigindo · ✅ corrigido e verificado · ❌ falhou na verificação

## Dados de teste
- A6 grava uma avaliação "Péssimo" da conta de teste numa publicação de teste.
- A1 grava 1 denúncia em `reports`.
- A2 cria 1 usuário anônimo no Auth.
- Seguindo o padrão do roadmap anterior, ficam mantidos.
