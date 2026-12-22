# Mapa contínuo da fábrica — roteiro canônico atualizado

Status: **roteiro e organização de mapa atualizados**. Este documento define a ordem narrativa aprovada e o destino de cada complexo. Não declara todos os ambientes como finalizados ou testados.

## Regra narrativa obrigatória

A abertura deve manter exatamente esta ordem:

1. O jogador desperta na ala médica e vê a transmissão de The Doctor.
2. The Doctor desaparece da transmissão; The Prototype surge na cena integrada ao mundo.
3. A primeira perseguição é de The Prototype, atravessando a ala médica, o corredor de serviço e mecanismos de atraso.
4. O jogador escapa e chega ao complexo escolar.
5. O jogador explora a escola e encontra o **primeiro GrabPack** na sala de equipamentos. A coleta exige interação no suporte; não pode acontecer só por atravessar uma coordenada.
6. **Somente depois da coleta do primeiro GrabPack**, Huggy Wuggy aparece e inicia a perseguição.
7. O jogador encontra painéis receptores de mão. O painel mostra claramente qual mão é exigida. O primeiro painel usa a mão amarela; a conexão correta inicia uma espera real de 2 segundos antes da abertura da porta.
8. O jogador corre até o elevador. O interior e a porta devem reagir à chegada de Huggy.
9. Um segundo receptor fica dentro do elevador. A mão correta precisa ser conectada e a trava aguarda 2 segundos.
10. Huggy retorna; o sistema elétrico do GrabPack é desativado, o elevador sofre falha e a sequência termina em tela preta.
11. Surge a cartela **POPPY PLAYTIME 6**.
12. O jogador desperta em uma câmara de recuperação diferente, sem GrabPack. A HUD mostra **ENCONTRE OUTRO GRABPACK**.
13. O segundo GrabPack fica em um suporte visível e só é coletado por interação. Depois disso, os controles do equipamento são restaurados e a exploração continua.

Nenhum encontro com Huggy pode ocorrer antes do primeiro GrabPack. The Prototype continua sendo o primeiro antagonista visto pelo jogador.

## Prólogo e coordenadas de referência

O eixo Z negativo representa avanço. As posições abaixo são referências atuais do código e devem ser refinadas durante a validação de colisão e escala.

| Região | Faixa aproximada | Função narrativa |
|---|---:|---|
| Ala médica | 0 a -15 | Despertar, transmissão do Doctor e aparição do Prototype |
| Corredor de serviço | -15 a -35 | Primeira fuga e leitura do ambiente |
| Produção de entrada | -35 a -80 | Esteiras, maquinário e rotas de atraso |
| Depósito/ligação industrial | -80 a -120 | Transição para os grandes complexos |
| Complexo escolar | -535 a -570 | Exploração, suporte e coleta do primeiro GrabPack |
| Corredor da perseguição | -570 a -615 | Painel receptor, trava de 2 segundos e fuga |
| Elevador | -615 a -660 | Segundo receptor, retorno de Huggy e falha elétrica |
| Câmara de recuperação | -695 a -740 | Despertar sem equipamento e coleta manual do segundo GrabPack |

A escola é uma ala própria de transição dentro do percurso, não um corredor genérico. Deve conter salas de aula, secretaria, oficina escolar, depósito de equipamentos, vestiário técnico, cartazes antigos, armários, mobiliário e uma ligação de serviço para o corredor da perseguição.

## Doze complexos industriais

Os doze complexos principais começam depois das áreas de prólogo e se conectam por uma espinha industrial contínua. A câmara de recuperação fica na borda do complexo logístico, antes da continuação da campanha.

1. **Depósito industrial e montagem do GrabPack** — bancadas, carretéis, módulos de mão, peças sobressalentes, armários e uma rota elevada opcional.
2. **Subestação de energia** — transformadores, barramentos, cabos, baterias removíveis e salas de controle.
3. **Fabricação e montagem** — esteiras com desvios físicos, prensas protegidas, braços robóticos e controle de qualidade.
4. **Laboratório de testes** — câmaras de teste, observação, instrumentos, salas de falha e pistas ambientais.
5. **Recreação e brinquedos** — salão de atividades, brinquedos articulados, palco, depósitos de adereços e espaços de exploração.
6. **Complexo escolar** — salas de aula e oficina de equipamentos; primeiro GrabPack e começo da perseguição de Huggy.
7. **Complexo têxtil** — teares, bobinadeiras, linhas suspensas, rolos de tecido e mecanismos pneumáticos; introduz a mão de pressão.
8. **Logística e transporte** — docas, trilhos, armazéns, elevadores de carga e câmara de recuperação após a sequência do elevador.
9. **Pesquisa subterrânea** — laboratórios de contenção, arquivos, câmaras de observação e segredos de luz UV.
10. **Arquivo médico e experimentos** — registros de testes, enfermarias abandonadas e conexões com a ala médica inicial.
11. **Núcleo industrial** — máquinas de grande porte, controle central, passarelas e distribuição de energia em escala.
12. **Instalação do Prototype** — arquitetura assimétrica, áreas mecânicas, observação e encerramento da campanha.

Lily Lovebraids, Mommy Long Legs e The Doctor devem ser posicionados em encontros separados, com preparação ambiental e consequências na progressão. O posicionamento definitivo de Mommy ainda precisa de roteiro próprio. Não antecipar esses encontros na abertura.

## Ferramentas e segredos

- **Mão azul:** agarrar pontos e objetos compatíveis, puxar alavancas e transportar componentes leves.
- **Mão amarela:** conduzir energia entre receptores e ativar painéis compatíveis.
- **Mão de pressão:** operar válvulas, pistões e mecanismos pneumáticos.
- **Estrela de luz branca:** iluminação geral de áreas escuras.
- **Estrela UV roxa:** revelar símbolos, marcas e códigos ocultos. Os códigos precisam estar ligados a fechaduras ou puzzles reais; números decorativos não contam como puzzle implementado.

Os objetivos aparecem em texto grande por alguns segundos e desaparecem. O caminho deve ser compreendido por iluminação, arquitetura, sinalização diegética e composição do cenário, sem setas permanentes.

## Regras de implementação e aceite

- Separar estados narrativos, geometria, colisão, interação e persistência; não concentrar a campanha inteira no renderer.
- Toda coleta exige interação no objeto visível.
- Toda porta de progressão tem estado físico e pré-requisitos explícitos.
- A espera de 2 segundos dos receptores usa relógio monotônico e bloqueia a abertura prematura.
- O jogador não pode atravessar paredes, portas fechadas ou limites de perseguição.
- A câmara de recuperação precisa ser visualmente distinta do elevador e da escola.
- Os dois GrabPacks precisam ser objetos visíveis e colecionáveis, com inventário coerente.
- Os antagonistas precisam de rig, animações de idle/locomoção/perseguição, colisão e estados de busca; uma figura estática não é um inimigo funcional.
- Cada complexo deve ter silhueta, paleta, maquinário, áudio e composição próprios. Não repetir o mesmo salão com cores diferentes.
- Otimizar modelos para Android com LOD, orçamento de polígonos, texturas compactadas e carregamento por setor.
- Validar no Android real: rota completa, colisões, coleta, portas, perseguições, salvamento, memória e estabilidade.

## Estado de implementação conhecido

- O código atual contém a linha de fases do Prototype, escola, primeiro GrabPack, Huggy, dois painéis, elevador, cartela e segundo GrabPack.
- Foi corrigida a coleta automática por coordenada do segundo GrabPack; agora a intenção é exigir interação explícita.
- Foi adicionada a relocação para uma câmara de recuperação e sua geometria inicial.
- Os personagens ainda precisam de modelos externos efetivamente obtidos, convertidos e integrados ao renderizador. Os modelos de referência listados no documento de pesquisa não devem ser considerados instalados.
- O mapa ampliado ainda contém módulos procedurais repetidos e precisa de arte específica por complexo.
- Nada aqui substitui teste de compilação e execução no dispositivo.
