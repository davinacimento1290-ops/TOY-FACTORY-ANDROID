# TOY FACTORY — Campanha, puzzles e sistemas

## Originalidade
Projeto de fã. Usar somente padrões gerais do gênero como referência; não copiar mapas, salas, soluções exatas, falas, modelos, texturas, áudio, personagens ou identidade visual de Poppy Playtime. Todos os bairros, pistas e sequências deste projeto devem ser originais.

## Campanha (meta de duração: 2 a 3 horas; ainda não testada)
1. Despertar médico (10–15 min): câmera em primeira pessoa acorda lentamente; visão inicialmente desfocada e levemente avermelhada que melhora após estabilização; Doutor ensina apenas a localização geral por TV e legendas.
2. Complexo médico e serviços (20–25 min): enfermarias, arquivos, docas, manutenção e anexos.
3. Bairro de energia (15–20 min): restaurar subestações com roteamento de energia e limites de alcance.
4. Produção (15–20 min): reconfigurar esteiras, buscar peças e calibrar inspeção.
5. Pesquisa (15–20 min): observação, sequência de memória, resposta temporizada e mecanismos de pressão.
6. Arquivo e transporte (15–20 min): cruzar pistas, liberar trilhos e controlar o trem.
7. Laboratório de cura (10–15 min): sequência de tratamento em várias salas; cura só depois da exploração.
8. Perseguição do protótipo e trem (10–15 min): fuga com trechos de mira 3D integrados à câmera e dispositivos fictícios de brinquedo.
9. Resgate de Giblet e fuga final (10–15 min): Giblet ajuda o jogador; localizar uma carga de demolição fictícia de cenário, escapar, ver a fábrica colapsar, descobrir que o protótipo sobreviveu e chegar ao confronto final. Ação estilizada, sem detalhes gráficos.

## Bairros e assets Blender
- Médico: enfermarias, vidro de observação, cápsulas de tratamento e monitores.
- Energia: transformadores, painéis de disjuntores, pontes de cabos e gerador.
- Produção: três esteiras, roletes, prensas e racks de moldes.
- Pesquisa: tanques de contenção, consoles e passarela de observação.
- Transporte: duas linhas férreas, plataforma, vagão e sinais.
- Arquivo: estantes altas, caixas e mesa central de registros.

Os GLBs são cenário estático. Não implementam colisão, portas interativas, puzzles, IA ou controles.

## Tipos de puzzles originais
A. Roteamento de energia: levar carga entre nós; alcance do cabo e obstáculos importam; rota alternativa recompensa exploração.
B. Balanceamento: ligar disjuntores conforme pistas de medidores e etiquetas; erro causa reinício curto.
C. Memória: observar/ouvir sequência curta e reproduzi-la em botões 3D.
D. Reflexo: tocar conectores que acendem em ordem variável antes de apagarem.
E. Pressão e contrapeso: manter uma plataforma ativa enquanto move um peso ou aciona outro mecanismo.
F. Lógica de esteiras: alternar desvios para entregar a caixa correta ao scanner.
G. Observação: comparar pistas em duas salas e configurar painel físico.
H. Travessia furtiva: ler estados de luz e ruído para atravessar em janelas seguras.
I. Roteamento ferroviário: alinhar desvios e sinais para levar o trem à plataforma certa.
J. Tratamento em etapas: estabilizar energia, pressão e calibração antes do procedimento final.

## Sistemas de runtime a implementar em Java/OpenGL ES 3.0
1. Controle FPS: joystick, câmera, correr, agachar, pular e interação por raycast.
2. Registro de interações: alvo, distância, foco e prompts breves que desaparecem.
3. GrabPack original: disparo visual, recolher, puxar/empurrar, agarrar pontos, conduzir energia e limite de cabo.
4. Framework de puzzles: estados bloqueado/ativo/resolvido/reiniciado, pré-requisitos e checkpoints.
5. Rede elétrica: nós, conexões, fonte, limite de alcance, disjuntores e sobrecarga.
6. Portas e máquinas: animações, travas e estados persistentes.
7. Diretor de objetivos: objetivo aparece por instantes e some; pistas ambientais guiam o jogador.
8. TVs/VHS: telas 3D no mundo, Doutor somente por legendas.
9. IA: patrulha, investigar som/visão, perseguição, busca e cenas roteirizadas.
10. Trem: movimento, câmera, interação de precisão 3D e estados de tropeço/queda/retorno do protótipo.
11. Giblet: seguir, esperar, ajudar em contexto e falas legendadas.
12. Tratamento: progresso por etapas e recuperação gradual da câmera.
13. Diretor cinematográfico: trilhos de câmera, animações e retorno suave ao controle.
14. Salvamento: bairro, puzzles, inventário, flags narrativas e respawn.
15. Desempenho: batching, LOD, frustum/occlusion culling, streaming por bairro e orçamento de memória Android.

## Critérios de validação
- Cada script Blender termina com código 0 e exporta .blend/.glb não vazios.
- Conferir escala, normais, materiais e enquadramento dos seis GLBs.
- Verificar dimensões e passagens livres.
- Integrar no renderer Java e medir memória, draw calls e frame pacing no Android.
- Testar puzzles, reinícios, checkpoints e save/load dentro do jogo. Props estáticos não provam gameplay funcional.
