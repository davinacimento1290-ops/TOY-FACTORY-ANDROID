# Padrão obrigatório de apresentação 3D e câmera imersiva

Este padrão define a qualidade visual e de apresentação do jogo Android nativo Java/OpenGL ES 3.0.

## Regra de apresentação

- A câmera de jogo é primeira pessoa e ocupa a tela inteira.
- Não mostrar HUD permanente, crosshair, nomes de ferramentas, rótulos de controles, setas, minimapa ou ícones de navegação.
- O jogador aprende os controles pelo menu de configurações/treinamento e pelo comportamento diegético dos objetos, não por textos permanentes na tela.
- Objetivos aparecem em tipografia grande por aproximadamente 4,2 segundos e desaparecem.
- Falas e legendas aparecem temporariamente em cenas narrativas; não manter painéis durante exploração normal.
- Painéis de puzzle devem existir fisicamente no cenário em 3D, com luzes, botões, displays e feedback espacial. Uma interface de puzzle 2D só pode existir quando for uma representação diegética justificada e aprovada.

## Personagens feitos no Blender

The Prototype, Huggy Wuggy, Lily Lovebraids, Mommy Long Legs, The Doctor e personagens secundários precisam de:
- malha 3D real, silhueta reconhecível em todos os ângulos e materiais próprios;
- topologia adequada a deformação e orçamento de polígonos mobile;
- armature com hierarquia nomeada e pesos de pele revisados;
- rig facial ou shape keys quando a atuação exigir;
- animações separadas para idle, locomoção, corrida, busca, reação, interação e transições de cena;
- colisores de gameplay separados da malha renderizada;
- LODs, culling e texturas compactadas para Android.

Não usar sprites, cards planos, imagens de personagem coladas na câmera ou modelos estáticos como substituto da animação.

## Objetos e cenários

Máquinas, portas, painéis receptores, elevadores, brinquedos, móveis, cabos, válvulas, ferramentas, itens coletáveis e elementos de decoração devem ser geometria 3D com volume, material, iluminação e colisão coerentes. Texturas podem existir como acabamento de superfície, mas não substituir geometria importante (silhueta, relevo, mecanismo ou parte móvel).

## Pipeline de conteúdo

1. Modelar, UV unwrap, texturizar e otimizar no Blender.
2. Rigging/weight painting para objetos articulados e personagens.
3. Criar ações nomeadas na Action Editor/NLA: Idle, Walk, Run, Search, Chase, Reveal, Interact, HitReact, Recover.
4. Exportar GLB/glTF 2.0 com skinning, animações e materiais suportados.
5. Validar o arquivo exportado com verificação de nós, malhas, skins, animações, materiais, escala e orientação.
6. Integrar no runtime Android com carregador glTF 2.0 que suporte buffers, índices, normais, UVs, materiais, joints/weights, skinning e animações.
7. Executar animações por estado da IA e sincronizar com deslocamento real do personagem.
8. Usar colliders simples e estáveis para gameplay; não depender de colisão triângulo-a-triângulo de malha de alta densidade.
9. Testar no aparelho Android alvo, incluindo memória, frame pacing, carregamento por setor e cenas com vários personagens.

## Estado do projeto

- MainActivity já usa modo imersivo Android para esconder barras do sistema.
- HudOverlay foi alterado para remover HUD permanente e mostrar apenas texto temporário de narrativa/objetivo e cartela.
- GameRenderer passou a limitar a apresentação de objetivos a uma janela curta quando o texto muda.
- O runtime atual ainda precisa substituir o carregador OBJ estático por uma implementação glTF com skinning e animação.
- Não declarar personagens animados ou conteúdo Blender final até que os arquivos GLB, rig, clips e runtime estejam integrados e testados.
- A mudança de HUD ainda precisa de build Android e teste visual no aparelho.
