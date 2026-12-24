# 凡尘仙途 · Forge 1.20.1

本目录是凡尘仙途的 **Minecraft 1.20.1 + Forge 47.4.32** 移植工程，使用 ForgeGradle 7.0.42、Forge Renamer 1.1.8 与 Gradle 9.9.4。它和仓库根目录的 Fabric 1.21.11 工程并行维护，共用 `../updater` 中的游戏内更新助手核心。

## 安装

- Minecraft 1.20.1 + Forge 47.4.32（Java 17 运行客户端）。
- 将 `build/libs/xianxia-forge-1.20.1-1.2.0.jar` 放入该 Forge 实例隔离的 `mods` 目录；不要同时放入 Fabric 的 `xianxia-fabric-*.jar`。
- 打开主界面后底部会出现「凡尘仙途 · 检查更新」。Forge 使用独立的 `forge-1.20.1` 更新通道，默认从 GitHub 最新 Release 的 `update-manifest.json` 查找对应 JAR，校验大小与 SHA-256 后退出并在后台换包。
- 更新器没有提供把 Fabric 1.21.11 世界降级到 Forge 1.20.1 的功能；跨加载器请分别创建对应存档。

## 构建

需要 Gradle 运行在 Java 25（Gradle Wrapper 会读取已安装工具链），目标字节码 Java 17；Renamer 的 `renameJar` 需要 Java 8 工具链，Gradle 通过 settings.gradle 中的 foojay 插件自动发现/下载。离线环境可在 `gradle.properties` 添加：

```properties
org.gradle.java.installations.paths=<你的 JDK8 根目录>
```

```powershell
.\gradlew.bat build
```

最终生产包为 `build/libs/xianxia-forge-1.20.1-1.2.0.jar`；`*-dev-unobfuscated.jar` 只用于开发，不能直接装进生产 Forge。Gradle 配置会运行 Minecraft Mavenizer，首次需要联网下载并修补官方客户端/服务端与 Forge 资源；离线构建需已具备对应缓存。

## 移植要点

| 子系统 | Forge 1.20.1 实现 |
| --- | --- |
| 入口与注册 | `XianxiaForge` 的 `@Mod("xianxia")`，`DeferredRegister` 注册全部物品、创造标签页与七种实体，实体属性与生成放置由 Mod 总线事件处理 |
| 物品 | `PillItem`、`TechniqueManualItem`、`QuestBookItem` 的 `use` / `appendHoverText` 适配；所有物品在 supplier 内延迟构造，避免访问已冻结注册表 |
| 玩家数据 | 玩家 `getPersistentData()` 内的 `xianxia_cultivation_v1` 与 `xianxia_quests_v1`，死亡重生由 `PlayerEvent.Clone` 复制 |
| 网络 | `xianxia:main` 的 `SimpleChannel`，7 个 C2S/S2C 消息，服务端权威计算修为与任务，客户端 HUD/动画/打坐状态缓存由同步消息更新 |
| 客户端 | `RegisterKeyMappingsEvent`、`RegisterLayerDefinitions`、`RegisterRenderers`、`RegisterGuiOverlaysEvent`，任务书右键拦截与标题界面按钮通过 Forge 客户端事件注册 |
| 盘膝坐姿 | `PlayerModelMixin` 注入 Forge 1.20.1 的 `PlayerModel.setupAnim(LivingEntity;FFFFF)V`；Forge 模型没有统一根节点，移植版分别平移各顶层部件并在每帧还原/刷新外套、袖、裤与帽子叠层；Mixin AP 生成 `xianxia.refmap.json` 交由 Renamer 合并映射并打包 |
| 闭目图层 | `MeditationEyelidsModel` / `MeditationEyelidsLayer` 重写为 1.20.1 的 `EntityModel` / `RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>`，经 `EntityRenderersEvent.AddLayers` 加到默认与纤细皮肤渲染器 |
| 资源 | `assets/xianxia` 与 Fabric 版贴图、物品模型、中英文语言同步；23 个配方迁到 1.20.1 的 `data/xianxia/recipes/` 且有序配方的 pattern key 与 ingredients 均为对象格式；群系生成使用 7 个 `data/xianxia/forge/biome_modifier/` 的 `forge:add_spawns` |

## 验证范围（v1.2.0）

已在 Windows + PCL2 的独立 Forge 47.4.32 / Java 17 实例中验证：生产 JAR 被 Forge 识别并加载；Mixin refmap 正常应用；主界面出现更新按钮；可创建并重新进入单人世界；HUD、战利品/物品/实体注册初始化无异常；23 个配方在服务端配方管理器加载无解析错误；G 键与 `/xiuxian meditate` 能切换服务端打坐并同步至客户端 HUD 与模型，`/xiuxian status` 正常返回状态。离线测试账号的 Mojang 鉴权警告与模组无关。

Forge 版的物品逐项右键效果、任务书完整流程、破境动画与七种魔兽的实战渲染/掉落尚未逐项自动回归；这些系统的 Fabric 1.21.11 旧验证记录见仓库根 README，不能直接等同于 Forge 实测。

## 许可

代码与资源沿用仓库 CC0-1.0；Minecraft / Forge 为其各自权利人所有。本项目不包含 Mojang 或 Forge 的源码/二进制资产。
