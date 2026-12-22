# Unreal Engine 5.4 integration target

This directory is reserved for the playable UE5.4 project. The first automated pipeline currently generates and validates Blender assets only.

Import the generated FBX or GLB into UE5.4, then configure:
- Android platform support for the exact UE5.4 toolchain.
- ARM64 packaging and mobile rendering settings.
- First-person player controller and touch input.
- GrabPack interaction traces, cable simulation and puzzle interfaces.

Do not treat this folder as a compilable Unreal project until the actual .uproject, C++ modules, required engine plugins and project assets have been added and validated with UE5.4.
