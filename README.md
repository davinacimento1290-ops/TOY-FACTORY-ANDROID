# TOY FACTORY — Android Horror Game

Projeto original de terror em primeira pessoa para Android, com Unreal Engine 5.4 como alvo de integração. A identidade, personagens, cenários e modelos serão originais.

## Estado atual

- [x] Repositório criado e validado.
- [x] Pipeline procedural inicial do Blender.
- [ ] Primeiro modelo GrabPack revisado visualmente.
- [ ] Importação e integração no Unreal Engine 5.4.
- [ ] Gameplay, controles touch, áudio e progressão.
- [ ] Build Android e testes em dispositivo.

**Importante:** o GitHub-hosted runner Ubuntu não inclui Unreal Engine. O workflow inicial deste repositório executa o Blender e publica os modelos como artefatos; ele não afirma compilar o APK. A compilação UE5 exigirá acesso autorizado ao motor e às ferramentas Android compatíveis.

## Gerar o primeiro asset

O workflow `Blender Asset Build` pode ser executado manualmente em **Actions → Blender Asset Build → Run workflow**. Também roda em pushes que alterem `Blender/` ou o próprio workflow.

Ele gera:
- `ToyFactory_GrabPack.blend`
- `ToyFactory_GrabPack.glb`
- `ToyFactory_GrabPack.fbx`

Os arquivos são publicados como artefato do GitHub Actions.

## Execução local

Com Blender instalado:

```bash
blender --background --python Blender/Scripts/build_grabpack.py
```

Por padrão, os arquivos são gravados em `Exports/`. Defina `TOY_FACTORY_EXPORT_DIR` para mudar o destino.

## Estrutura

- `Blender/Scripts/`: geração procedural de assets.
- `Exports/`: saída local (não versionada).
- `.github/workflows/`: automação Ubuntu.
- `UnrealProject/`: destino planejado para integração UE5.4.
- `Android/Java/`: integrações Android nativas futuras; Kotlin não é requisito.
