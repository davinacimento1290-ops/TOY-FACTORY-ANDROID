# Pesquisa de modelos — The Prototype e Huggy Wuggy

Data da pesquisa: 22/12/2026.

Este documento registra referências com prévias públicas, especificações técnicas e limitações de licença. **Nenhum modelo externo foi baixado ou incorporado ao APK nesta etapa.** A prévia de uma página não equivale a autorização do titular da personagem.

## Huggy Wuggy — candidato técnico principal

**CGTrader — Huggy Wuggy, Ksem-Studio (listagem gratuita)**  
Página: https://www.cgtrader.com/free-3d-models/character/fantasy-character/huggy-wuggy-poppy-playtime-game-ready

- A página informa 7.823 polígonos e 4.050 vértices.
- Formatos listados: BLEND (1,59 MB), FBX (1,53 MB), OBJ, DAE, STL e Unity package.
- O anúncio declara rig, animações, UVs e texturas; o FBX passou pela verificação técnica da plataforma.
- A página declara uso pessoal e comercial sob a licença do vendedor. Isso não significa que o vendedor detenha os direitos da personagem Huggy Wuggy. A autorização do titular da propriedade intelectual precisa ser verificada antes de qualquer publicação comercial.

Prévia pública:
https://img-new.cgtrader.com/items/3477964/96ed04342e/huggy-wuggy-poppy-playtime-game-ready-3d-model-96ed04342e.webp

## The Prototype — referências visuais

**Sketchfab — Poppy Playtime Chapter 5 | The Prototype, Xoffly**  
Página: https://sketchfab.com/3d-models/poppy-playtime-chapter-5-the-prototype-98537aa0e2af4ff890f2d8aa46294e54

- A página informa aproximadamente 314,5 mil triângulos e 190,2 mil vértices.
- A listagem declara licença CC Attribution e menciona mapas ORM pré-calculados.
- A prévia mostra o conceito de personagem mecânico/jester com núcleo central e membros articulados.
- Não foi confirmada nesta pesquisa a compatibilidade de rig/animação com o renderizador Android atual.
- A quantidade de triângulos é alta para uso direto em vários dispositivos Android; exigiria LOD, redução de malha e testes de memória/desempenho.
- Por ser personagem de franquia protegida e modelo possivelmente derivado de material do jogo, a licença da página não resolve sozinha os direitos do titular.

Prévia pública:
https://media.sketchfab.com/models/98537aa0e2af4ff890f2d8aa46294e54/thumbnails/88fb2a7d1fbd41b1857a3ff8376bdf5d/37d0e5558770455eaf4675b46576cae6.jpeg

**Alternativa mais leve — The Prototype, XRX**  
Página: https://sketchfab.com/3d-models/the-prototype-poppy-playtime-chapter-5-9904821e02184efabcf26f6c7688ae34

- A página informa 42,8 mil triângulos e 22 mil vértices.
- Licença listada: CC Attribution.
- A página não confirma claramente um rig funcional; tratar como referência/mesh candidata até inspecionar o arquivo original.

## Outras referências avaliadas

- Huggy Wuggy 2.0, SpiderBight: https://sketchfab.com/3d-models/huggy-wuggy-20-656ba3cfd4a24061a4f94c0ea6b3b2c9 — 143,3 mil triângulos; CC BY-NC-SA. Não usar em publicação comercial.
- Huggy Wuggy, MG Rips: https://sketchfab.com/3d-models/poppy-playtime-chapter-1-huggy-wuggy-e1ede757563b4958b741df3e4e656914 — rigged, 131 mil triângulos; o próprio autor informa que é extraído do jogo e limita o uso a fan projects não comerciais.
- Prototype, Drawn out Rips: https://sketchfab.com/3d-models/poppy-playtime-chapter-5-prototype-1b5bfb4e980f4d8099a41b154b5a0eb8 — rigged, 314,5 mil triângulos; a página identifica o titular original e limita o uso a fan projects não comerciais.
- Prototype v4, Unschooling with Fin: https://sketchfab.com/3d-models/prototype-v4-prediction-rigged-440866939ccf468dad78549f8f721faa — rigged, cerca de 1,8 milhão de triângulos; excessivo para o orçamento atual de Android.

## Compatibilidade com o projeto atual

O renderizador Android atual usa `ObjMesh.java`, um carregador OBJ estático. Ele lê posições e faces, calcula normais por triângulo e aplica uma cor uniforme. Não lê armature, animações, UVs, texturas PBR, materiais ou morph targets.

Por isso, copiar um arquivo .blend/FBX para `app/src/main/assets` não basta. Para usar corretamente os modelos rigged, a integração precisa de:

1. Receber o arquivo original e conferir a licença, a origem e os créditos.
2. Abrir no Blender em modo background e inspecionar malha, escala, origem, armature, ações e materiais.
3. Corrigir orientação/eixos, escala, pesos e nomes de ossos; remover objetos/câmeras desnecessários.
4. Criar LODs e atlas/compactação de textura adequados ao Android.
5. Escolher uma rota de runtime: implementar carregamento glTF 2.0 com skinning/animação no OpenGL ES 3.0, ou exportar uma solução de animação pré-processada e medir seu custo. OBJ estático não preserva rig nem animação.
6. Integrar estados de animação: idle, caminhada, corrida, busca, entrada/saída de cena e transições.
7. Adicionar colisores separados da malha visual e validar perseguição, escala, culling e desempenho em dispositivo.

## Estado

- Pesquisa e prévias: concluídas.
- Fontes e limitações de licença registradas: concluídas.
- Arquivos originais baixados: não.
- Modelos integrados ao renderizador: não.
- Rig, animações, texturas e LODs testados no Android: não.

Não marcar Huggy ou The Prototype como modelos finais enquanto os arquivos originais não estiverem disponíveis e a pipeline de animação não estiver implementada e validada.
