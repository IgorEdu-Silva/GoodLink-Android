# Auditoria de UI/UX do GoodLink (dezembro de 2026)

Leia nesta ordem:

1. **[01-mapa-de-telas.md](01-mapa-de-telas.md)**: todas as telas, como chegar em cada uma e o que existe no código mas não é usado.
2. **[02-auditoria.md](02-auditoria.md)**: problemas encontrados, tela a tela, com print, medição e causa no código.
3. **[03-proposta.md](03-proposta.md)**: o que mudar, como fica, e em que ordem.
4. **[referencias/pesquisa-ui-ux.md](referencias/pesquisa-ui-ux.md)**: as normas de Material 3, acessibilidade e Android 16 usadas como base, com as fontes.

## Conteúdo da pasta
| Pasta | O que tem |
|-------|-----------|
| `telas/` | Print de cada tela (`.png`) e lista dos elementos dela (`.txt`: ID, texto, se é tocável e posição em px) |
| `videos/` | Gravações do celular: login → feed, troca de tema, navegação nas Configurações |
| `logs/` | Log do crash ao tocar em "Reportar" |
| `scripts/` | Ferramentas usadas na captura (precisam do celular conectado por `adb`) |

## Scripts
- `scripts/cap.sh <nome>`: salva o print e os elementos da tela atual em `telas/<nome>`.
- `scripts/tap.sh <x> <y>` ou `scripts/tap.sh back`: toca na tela **somente se o GoodLink estiver em primeiro plano**.
- `scripts/tapel.sh "<texto>"` ou `scripts/tapel.sh id=<id>`: toca no elemento pelo texto ou pelo ID.

## Ambiente do teste
- **Aparelho:** Galaxy S23 (SM-S911B), Android 16, 1080×2340, densidade 420 (1dp = 2,625px), tema escuro do sistema.
- **Conta de teste:** `teste.ux@goodlink.test`, nome "Teste UX". Criada no Firebase Auth com o e-mail já verificado, mais o documento em `users/`. A senha fica fora do repositório, em `~/.config/goodlink-usuario-teste.txt`.
