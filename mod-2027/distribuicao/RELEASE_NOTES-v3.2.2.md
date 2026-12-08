# Brasfoot Remastered 2027 · 3.2.2 estável

Esta versão mantém as alterações das prévias RC1–RC5 consolidadas na 3.2.1. Não houve uma RC6 publicada. As mudanças desta versão estável são:

## 3.2.2 · patrocínios e calendário continental

- Reputação dos patrocinadores alinhada à escala nativa de 0 a 5: marcas nacionais exigem reputação 3; marcas globais e premium exigem reputação 4. Os demais requisitos dos contratos continuam valendo.
- Partidas pendentes da repescagem da Sul-Americana são recolocadas em uma data futura se a volta ficou para trás no calendário; a chave só avança depois das duas partidas.
- A Intercontinental retoma a fase pendente em uma data futura quando a partida ficou para trás ou o calendário anual mudou. A edição em andamento não é descartada ao preparar a temporada seguinte.
- Motor Java 25 e instalador completo atualizados a partir do instalador estável 3.2.1.

## RC1 · instalador retirado

A RC1 foi retirada porque saiu com um instalador antigo incompatível. Ela foi substituída pelo instalador atualizado da RC2.

## RC2 · instalador Java 25 e premiações

- Instalador completo atual, com motor Java 25, dados e manifesto íntegros.
- Copa do Brasil: cotas por etapa, usando a tabela de 2026 como referência até a CBF divulgar valores de 2027.
- Libertadores e Sul-Americana: cotas de participação, vitórias na fase de grupos, avanço por fase, campeão e vice, com base nas referências CONMEBOL de 2026.
- Premiações atualizadas da Recopa Sul-Americana e Supercopa Rei.
- Referências oficiais disponíveis para UEFA Champions League, AFC Champions League, CAF Champions League, Concacaf Champions Cup, Copa Intercontinental da FIFA e Mundial de Clubes 2029.
- Premiações estaduais e regionais documentadas, distinguindo valores publicados de estimativas. A Copa Sul-Sudeste não recebe prêmio porque foi suspensa pela CBF.
- Valores de 2026/2025 são referências, não tabelas confirmadas para 2027. Conversões fixas aproximadas: US$ 1 = R$ 5,15 e € 1 = R$ 6,00. Fontes e critérios: [`premiacao-internacionais.md`](https://github.com/SudoSudo2-2/Brasfoot-2027-Remastered/blob/main/mod-2027/premiacao-internacionais.md) e [`premiacao-estaduais-regionais.md`](https://github.com/SudoSudo2-2/Brasfoot-2027-Remastered/blob/main/mod-2027/premiacao-estaduais-regionais.md).

## RC3–RC4 · Calendário

- Avanços pelo calendário usam o simulador nativo completo para partidas anteriores à data escolhida, evitando resultados 0–0 causados pelo caminho de partida ao vivo da RC3.
- Quando a data escolhida é uma partida do clube controlado, o calendário para antes dela e deixa o jogo pendente para abrir na tela normal.
- Dias sem partida na data escolhida são processados de forma inclusiva.

## RC5 e ajustes finais · auto-substituição e interface

- Opção **Auto-substituição** no menu **Opções**, desligada por padrão e ativável/desativável livremente.
- A troca é acionada quando um jogador em campo chega a **70% de energia ou menos**.
- Procura um reserva disponível e apto da **mesma posição e do mesmo lado** (esquerdo/direito). Não exige que a reserva tenha energia 10 pontos maior; se não houver uma opção compatível, não faz a troca.
- Usa a operação nativa da partida e respeita o limite de substituições. A automação pausa enquanto a tela de substituições está aberta para permitir mudanças manuais.
- Clicar no valor do caixa abre as Finanças do patch; o acesso à janela financeira nativa foi removido.
- Botões da barra superior uniformizados em tamanho e alinhamento.

## Instalador estável 3.2.2

- Instalador completo Java 25: Instalar-Brasfoot-2027-Remastered.exe
- SHA-256 do instalador: 051C819ED8862F2B36FA2D04CBB12662E154E9EFB88C7F3A8953D251C90D940C
- SHA-256 do motor Java 25 interno: A0946BAD86EB785E00D209785105F5D54F8E438509D83EF4CAF29D4983E957D1
