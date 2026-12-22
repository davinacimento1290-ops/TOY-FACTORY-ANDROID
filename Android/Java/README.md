# Android Java + OpenGL ES 3.0

Este é o caminho principal do jogo. Não usamos Kotlin nem engine externa.

## Stack

- Java 17
- Android Gradle Plugin 8.7.3
- Android compile SDK 35 / min SDK 26
- GLSurfaceView com contexto OpenGL ES 3.0
- Renderização 3D com shaders GLSL ES 3.00
- Entrada touch em duas zonas: movimento e câmera

## Pacote

com.toyfactory.android

## Classes

- MainActivity: ciclo de vida e composição da tela.
- GameSurfaceView: contexto OpenGL ES e leitura de gestos.
- GameRenderer: câmera, cena 3D e shaders.
- HudOverlay: legendas, objetivo temporário e dicas discretas.

## Princípios

- Toda lógica de jogo deve ser Java real, testável e integrada.
- Renderização deve permanecer no thread GL.
- Entrada do jogador deve ser transferida de forma segura para o renderer.
- Não adicionar dependências de engine ou Kotlin.
- Validar cada etapa com compilação Android e, quando possível, teste em dispositivo físico.
