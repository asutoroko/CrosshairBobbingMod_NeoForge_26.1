# Crosshair Bobbing (Unofficial NeoForge 26.1 Port)

An unofficial **Minecraft 26.1.x (NeoForge)** port of [Krash220/CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod), making the crosshair follow view bobbing and player actions (sneaking, item switching, bow/trident/crossbow aiming, eating, attacking, and breaking blocks).

本仓库是 [Krash220/CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod) 的 **Minecraft 26.1.x（NeoForge）非官方移植版**，让准星跟随视角摇晃与各类玩家动作（潜行、切换物品、弓/三叉戟/弩蓄力、进食、攻击、破坏方块等）。

## Compatibility / 兼容版本
- **Minecraft**: `26.1` – `26.1.2` (`[26.1, 26.2)`)
- **Mod Loader**: NeoForge `26.1+`
- **Side**: Client-only（纯客户端模组）

## Changes in this 26.1 Port / 26.1 移植改动
- Migrated project to NeoForge 26.1 (ModDevGradle 2.0.150, Gradle 9.2.1, Java 25).
- Adapted HUD rendering to `RenderGuiLayerEvent` (`VanillaGuiLayers.CROSSHAIR`), `GuiGraphicsExtractor`, and `Matrix3x2fStack`.
- Adapted camera projection, hurt/view bobbing, and portal/nausea distortion to 26.1 `CameraRenderState` and `GameRenderer`.
- Updated client attack/block-break hooks (`Entity#hurtOrSimulate`, `MultiPlayerGameMode#destroyBlock`) and `IConfigScreenFactory` config screen.

## Installation / 安装方法
1. Download the `.jar` file from [Releases](https://github.com/Inphenics/CrosshairBobbingMod-NeoForge-26.1/releases).
2. Drop it into your Minecraft `mods` folder.

## Build from Source / 从源码编译
Requires **Java 25**:

```bash
./gradlew build
```

The built JAR will be placed in `build/libs/`.

## License & Credits / 协议与致谢
- Original mod & author: [Krash220/CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod)
- 26.1 NeoForge port maintained by: [Inphenics](https://github.com/Inphenics)
- Licensed under **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).
