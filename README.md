# Crosshair Bobbing (Unofficial NeoForge 26.1 Port)

[![Build](https://github.com/asutoroko/CrosshairBobbingMod_NeoForge_26.1/actions/workflows/build.yml/badge.svg)](https://github.com/asutoroko/CrosshairBobbingMod_NeoForge_26.1/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/asutoroko/CrosshairBobbingMod_NeoForge_26.1?include_prereleases)](https://github.com/asutoroko/CrosshairBobbingMod_NeoForge_26.1/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
![Minecraft](https://img.shields.io/badge/Minecraft-26.1--26.1.2-brightgreen)
![NeoForge](https://img.shields.io/badge/NeoForge-26.1%2B-orange)
![Side](https://img.shields.io/badge/Side-Client--only-informational)

An unofficial **Minecraft 26.1.x (NeoForge)** port of [Krash220/CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod), making the crosshair dynamically follow view bobbing and player actions.

本仓库是 [Krash220/CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod) 的 **Minecraft 26.1.x（NeoForge）非官方移植版**，让游戏准星跟随视角摇晃与各类玩家动作产生动态反馈（纯客户端模组）。

---

## Features / 功能特性

All animations are **enabled by default** and can be toggled individually in-game or via the config file:

以下动画效果**默认全部启用**，支持在游戏内或配置文件中独立开关：

| Feature / 功能 | Config Key | Description / 说明 |
| --- | --- | --- |
| **Following View-bobbing** / 跟随视角摇晃 | `bob` | Syncs crosshair with view bobbing, hurt bobbing, camera roll, portal/nausea distortion, and target depth projection. / 联动视角摇晃、受伤晃动、相机滚转、传送门与反胃扭曲，并按准星指向距离动态投影。 |
| **Sneaking Animation** / 潜行动画 | `sneak` | Smoothly rotates the crosshair during crouch/stand transitions. / 潜行与起身过渡时准星平滑旋转。 |
| **Changing Item Animation** / 物品切换动画 | `item` | Offsets the crosshair along with the main-hand swap animation. / 切换主手物品时准星随手部动作位移。 |
| **Aiming Animation** / 瞄准动画 | `aim` | Scales and compresses the crosshair while drawing a Bow or Trident. / 使用弓或三叉戟蓄力瞄准时准星收缩变形。 |
| **Trident Animation** / 三叉戟激流动画 | `spear` | Spins the crosshair during Riptide spin attacks. / 触发激流旋转冲刺时准星同步旋转。 |
| **Crossbow Animation** / 弩蓄力动画 | `xbow` | Rotates and pulses the crosshair while loading a Crossbow. / 弩装填蓄力期间准星旋转并脉冲缩放。 |
| **Eating Animation** / 食物使用动画 | `eat` | Adds rhythmic crosshair tilt while eating food or drinking potions. / 进食或饮用药水时准星随动作摆动。 |
| **Attacking Animation** / 攻击动画 | `atk` | Reacts to swinging, block breaking, hits, and plays a 360° spin on critical hits. / 挥手、攻击、破坏方块时触发缩放/旋转，暴击时附加 360° 旋转。 |

> Automatically skips transforming the crosshair when HUD is hidden or the 3D Debug Crosshair is active.  
> 隐藏 HUD 或开启 3D 调试准星时会自动保持原样，不干扰调试界面。

---

## Compatibility / 兼容版本

- **Minecraft**: `26.1` – `26.1.2` (`[26.1, 26.2)`)
- **Mod Loader**: NeoForge `26.1+` (tested with `26.1.2.130`)
- **Side**: Client-only（纯客户端模组，无需在服务端安装）
- **Languages / 内置语言**: English (`en_us`), 简体中文 (`zh_cn`), 繁體中文 (`zh_hk`, `zh_tw`)

---

## Installation / 安装方法

1. Make sure you have **NeoForge for Minecraft 26.1.x** installed.
2. Download the `.jar` file from [Releases](https://github.com/asutoroko/CrosshairBobbingMod_NeoForge_26.1/releases).
3. Place the `.jar` file into your `.minecraft/mods/` folder and launch the game.

1. 确保已安装对应 **Minecraft 26.1.x 的 NeoForge**。
2. 前往 [Releases](https://github.com/asutoroko/CrosshairBobbingMod_NeoForge_26.1/releases) 下载最新的 `.jar` 文件。
3. 将 `.jar` 放入 `.minecraft/mods/` 目录后启动游戏即可。

---

## Configuration / 配置说明

- **In-Game GUI / 游戏内配置**: Open **Mods -> Crosshair Bobbing -> Config** from the title screen or pause menu to toggle any animation on/off.  
  在主菜单或暂停菜单打开 **Mods（模组） -> Crosshair Bobbing -> Config（配置）**，即可直接可视化开关各项动画。
- **Config File / 配置文件**: Saved at `config/xbob.json` in your Minecraft instance directory.  
  配置文件保存在游戏目录的 `config/xbob.json`。

---

## Changes in this 26.1 Port / 26.1 移植改动

- Migrated project to NeoForge 26.1 (ModDevGradle `2.0.150`, Gradle `9.2.1`, Java `25`).
- Adapted HUD rendering to `RenderGuiLayerEvent` (`VanillaGuiLayers.CROSSHAIR`), `GuiGraphicsExtractor`, and `Matrix3x2fStack`.
- Adapted camera projection, hurt/view bobbing, and portal/nausea distortion to 26.1 `CameraRenderState` and `GameRenderer`.
- Updated client attack/block-break hooks (`Entity#hurtOrSimulate`, `MultiPlayerGameMode#destroyBlock`) and `IConfigScreenFactory` config screen.

---

## Build from Source / 从源码编译

Requires **Java 25** (JDK 25):

```bash
# Linux / macOS
./gradlew build
```

```powershell
# Windows PowerShell
.\gradlew.bat build
```

The built `.jar` will be output to `build/libs/`.

---

## License & Credits / 协议与致谢

- **Original Mod & Author / 原版模组与作者**: [Krash220/CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod)
- **26.1 NeoForge Port Maintainer / 26.1 移植维护**: [asutoroko](https://github.com/asutoroko)
- **Bug Reports / 问题反馈**: [GitHub Issues](https://github.com/asutoroko/CrosshairBobbingMod_NeoForge_26.1/issues)
- **License / 开源协议**: Licensed under **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).
