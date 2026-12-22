# TOY FACTORY — Android First-Person Horror

Jogo original de exploração e suspense em primeira pessoa para Android. A implementação principal usa **Java 17 + Android SDK + OpenGL ES 3.0**, sem Kotlin e sem engine externa.

## Arquitetura atual

- app/: aplicativo Android nativo.
- app/src/main/java/com/toyfactory/android/: Activity, entrada touch, renderer OpenGL ES 3.0 e HUD.
- Blender/Scripts/: ferramentas para gerar modelos e cenários 3D.
- .github/workflows/android-build.yml: compilação Android Debug APK no GitHub Actions.
- .github/workflows/blender-build.yml: geração e publicação de assets 3D.

A pasta UnrealProject/ é apenas documentação histórica do plano anterior; não faz parte da compilação atual.

## Primeiro corte jogável em desenvolvimento

- Cena 3D inicial: quarto médico.
- Câmera em primeira pessoa com movimento e olhar por toque.
- Transmissão de TV apresentada por legendas, sem voz.
- Objetivo inicial temporário: “ENCONTRE UMA MANEIRA DE SE CURAR”.
- HUD discreto, sem setas ou GPS.
- Interação contextual inicial.

## Compilar pelo GitHub

1. Abra **Actions** no repositório.
2. Selecione **Android Java OpenGL Build**.
3. Execute **Run workflow** ou aguarde o workflow após um push.
4. Quando o job terminar com sucesso, baixe o artefato `toy-factory-java-opengles-debug`.

O workflow verifica se o APK foi gerado. A instalação e o teste de desempenho em aparelho físico ainda precisam ser feitos separadamente.

## Requisitos

- Android 8.0 (API 26) ou superior.
- Dispositivo compatível com OpenGL ES 3.0.
- Java 17 para desenvolvimento/compilação.

## Estado

O primeiro conjunto de código nativo foi adicionado ao branch main. A compilação automatizada é a próxima validação; ainda não declarar o APK como compilado ou testado até o Actions terminar com sucesso.
