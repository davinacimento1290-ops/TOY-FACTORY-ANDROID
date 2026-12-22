# Mapa contínuo da fábrica — plano de implementação

Status: especificação aprovada para orientar a implementação; não representa conteúdo já integrado ao APK.

## Objetivo de design

Construir uma fábrica de brinquedos contínua, explorável e legível, dividida em complexos industriais com identidade visual e função próprias. A progressão deve acontecer por exploração, coleta de baterias/componentes, puzzles físicos com as três mãos do GrabPack e eventos narrativos. Não usar salas vazias repetidas, corredores longos sem propósito ou portas que abrem apenas por distância.

## Princípios obrigatórios

- Um único espaço de jogo contínuo, com streaming por setores e sem tela de carregamento entre complexos.
- Cada complexo possui uma silhueta, paleta, maquinário, iluminação, áudio e objetivo ambiental distintos.
- O caminho principal é compreensível pelo cenário; objetivos na HUD aparecem brevemente e desaparecem.
- Rotas opcionais oferecem baterias sobressalentes, registros, atalhos ou recursos, sem criar soft-lock.
- Toda porta de progressão tem pré-requisitos explícitos, feedback físico e estado salvo.
- Baterias são itens persistentes de inventário: podem ser carregadas, instaladas em sockets e recuperadas quando o puzzle permitir. Não desaparecer por falha de interação.
- O jogador nunca fica preso por uma bateria gasta: cada puzzle crítico tem fonte alternativa, bateria de reserva ou retorno acessível.
- Colisão, navegação, esconderijos e áreas de perseguição são projetados junto com a geometria, não adicionados depois.
- O mapa deve ser validado em escala real e em dispositivo Android; tamanho de mapa não é sinônimo de área vazia.

## Percurso macro do Capítulo 1

A coordenada Z negativa representa avanço para dentro da fábrica. Os intervalos são zonas de planejamento, não dimensões finais.

1. **Ala médica e sala de transmissão (Z 0 a -35):** abertura com The Doctor, visão temporariamente avermelhada/desfocada e aparição cinematográfica do Prototype. Primeira perseguição roteirizada. A rota de fuga leva ao corredor de serviço.
2. **Corredor de serviço e produção de entrada (Z -35 a -95):** espaço de transição com maquinário ativo, esteiras, plataformas e desvios. O jogador aprende leitura ambiental, portas manuais e interação sem HUD permanente.
3. **Depósito de ferramentas industriais (Z -95 a -155):** primeiro grande objetivo explorável. Oficina com bancadas, armários, prateleiras, elevador de carga, área de peças e bancada de montagem. O jogador encontra a estrutura do GrabPack e monta o equipamento com componentes espalhados pelo depósito.
4. **Subestação e distribuição de energia (Z -155 a -245):** transformadores, passarelas, painéis, cabos e gerador. Primeiro puzzle de bateria e roteamento elétrico; a energia liberada abre acessos físicos para produção.
5. **Complexo de montagem de brinquedos (Z -245 a -355):** prensas, esteiras, braços mecânicos, controle de qualidade e estoque intermediário. Puzzles de sequência de fabricação, desviadores e contrapesos. Introduz a mão de pressão em mecanismos compatíveis.
6. **Pesquisa e contenção (Z -355 a -475):** laboratórios, observação, salas técnicas e arquivos ambientais. Encontro roteirizado com Lily ou pistas que preparam seu confronto; puzzles combinam energia, alcance e pressão.
7. **Logística, armazenamento e transporte (Z -475 em diante):** docas, trilhos, elevadores de carga, depósitos altos e acessos a complexos posteriores. Área adequada para perseguições em etapas e atalhos que conectam regiões já visitadas.

## Identidade e conteúdo por complexo

### Depósito de ferramentas
- Bancada central de montagem com animação em primeira pessoa.
- Peças identificáveis visualmente e por silhueta: estrutura dorsal, carretéis/cabos, conectores e módulos das mãos.
- Primeira mão disponível após a montagem: azul, para agarrar pontos e transportar componentes leves.
- Mão amarela e mão de pressão são instaladas/desbloqueadas em etapas narrativas posteriores; não entregar as três no início.
- Pequena rota opcional superior com componentes extras e um registro de funcionário.

### Subestação
- Baterias removíveis e sockets claramente diferenciados.
- Painéis com estados físicos: sem energia, alimentação parcial, circuito concluído.
- Puzzle de roteamento exige conectar nós dentro do alcance do cabo e contornar obstáculos.
- Bateria crítica nunca pode ser perdida permanentemente; se cair fora da área jogável, retorna ao último suporte seguro.

### Montagem
- Esteiras com desvios físicos, prensas animadas com zonas de segurança visíveis e linhas de inspeção.
- Puzzle de sequência: observar indicadores e configurar os desviadores para encaminhar uma peça específica.
- Puzzle de pressão: manter uma placa/mecanismo ativo enquanto outro componente é reposicionado.
- Máquinas desligadas não se movem; máquinas energizadas têm animação, som e colisão coerentes.

### Pesquisa
- Puzzles de observação e comparação de pistas, sem sequência aleatória impossível.
- Painéis e mecanismos reutilizam linguagem visual já ensinada.
- Encontros de personagem interrompem o fluxo de exploração em momentos roteirizados; esconderijo e busca fazem parte da cena.

### Logística e transporte
- Trilhos e docas com rotas legíveis e caminhos laterais.
- Elevadores e portões exigem alimentação, contrapeso ou combinação de mãos.
- Atalhos abrem retornos entre complexos para evitar backtracking excessivo.

## Regras das três mãos

- **Azul:** agarrar pontos e objetos compatíveis, puxar alavancas distantes e transportar componentes. Cabo com alcance máximo, linha de visão e retração.
- **Amarela:** conduzir energia entre conectores compatíveis e ativar receptores; não substitui bateria nem cria energia.
- **Pressão:** operar válvulas, placas pneumáticas e mecanismos que exigem força/pressão contínua ou temporizada.
- Cada mão tem feedback visual/sonoro, animação de disparo/retração e estado de disponibilidade. Puzzles indicam compatibilidade por forma/cor do conector no próprio cenário, sem setas flutuantes permanentes.

## Modelo de progressão e salvamento

Cada complexo possui um estado persistente: descoberto, energia parcial, puzzle ativo, acesso liberado e atalhos abertos. Salvar inventário de baterias, módulos do GrabPack, puzzles concluídos, portas e checkpoints. O carregamento de setor nunca deve apagar estados.

Um puzzle crítico só libera o portão quando todos os pré-requisitos forem satisfeitos. O bloqueio deve ser apresentado por mecanismo visível (trava, luz, painel, elevador sem energia), e não por barreira invisível.

## Requisitos de implementação técnica

- Separar dados do mapa, renderização, colisão, interações e progressão; não concentrar toda a lógica em GameRenderer.
- Criar módulos/setores com limites espaciais, pontos de entrada/saída e volumes de ativação.
- Streaming por proximidade: carregar setor atual e vizinhos; descarregar somente geometria/props sem estado persistente.
- Usar Blender para modelagem real de máquinas, prateleiras, painéis, cabos, portas, props e módulos arquitetônicos. Exportar assets otimizados para Android; não usar cubos repetidos como arte final.
- Renderização OpenGL ES 3.0 com frustum culling, LOD, batching e orçamento de draw calls/memória.
- Colisão simplificada separada da malha visual; portas móveis atualizam colisão e navegação.
- Interações por raycast com distância, linha de visão, tipo de mão e pré-requisitos.
- Evitar alocar buffers temporários por frame; reutilizar buffers e meshes.

## Critérios de aceite do mapa

1. Caminhar do início ao depósito sem atravessar paredes nem cair fora do cenário.
2. Encontrar e montar o GrabPack sem depender de instruções permanentes na tela.
3. Pegar, transportar, instalar e recuperar baterias conforme as regras.
4. Resolver cada puzzle crítico com feedback claro e liberar a passagem correspondente.
5. Não ser possível atravessar uma porta bloqueada nem ficar preso após gastar/soltar uma bateria.
6. Retornar a complexos anteriores sem perder portas, itens ou energia já conquistados.
7. Perseguições têm rota completa, esconderijos alcançáveis e retorno seguro ao fluxo da campanha.
8. Testar no Android real: estabilidade de FPS, memória, carregamento, colisão, salvamento e ausência de crashes.

## Sequência de trabalho

1. Corrigir a arquitetura de progressão e os estados de porta/bateria.
2. Modelar e integrar o primeiro trecho jogável: ala médica, fuga, corredor e depósito.
3. Implementar colisão e navegação desse trecho.
4. Implementar montagem e uso inicial do GrabPack.
5. Integrar o puzzle de energia e o primeiro portão.
6. Expandir para os demais complexos, validando cada trecho antes de adicionar o próximo.

Nenhum item acima deve ser marcado como implementado apenas porque o projeto compila.