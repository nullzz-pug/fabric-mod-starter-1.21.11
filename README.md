# 凡尘仙途 · Xianxia Mod

以凡人流修仙小说、动画为灵感的 **Minecraft 双加载器** 模组，同时提供 **Fabric 1.21.11** 与 **Forge 1.20.1** 版本。从一介凡人开始打坐吐纳、炼丹服丹、参悟功法、猎取灵材，历经十一重境界，最终渡劫飞升。

所有 Java 代码、像素贴图、模型、数值与文本均为本项目原创；世界观与境界名称参考了《凡人修仙传》及通用修仙文化，未使用任何原作素材。

> 当前版本：**v1.2.0**（游戏内更新助手 + Forge 1.20.1 移植版）

![凡尘仙途 · 新版修炼面板与盘膝打坐](docs/screenshots/meditation_avatar.png)

## v1.2.0：游戏内更新助手

不用再去 GitHub 翻 Release。进入游戏主界面后，点击底部的 **「凡尘仙途 · 检查更新」**：

1. 模组按当前加载器与游戏版本选择更新通道（`fabric-1.21.11` 或 `forge-1.20.1`），后台读取 Release 中的 `update-manifest.json`，显示当前版本、最新版本、更新说明与更新包文件名。
2. 点击 **「一键更新并退出游戏」**，下载进度实时显示；下载完成后严格校验文件大小与 **SHA-256**，校验不通过会删除临时文件并留在错误页面，不会动当前可用的模组。
3. 校验通过后，助手自动退出游戏，由独立的小型更新进程等待 Minecraft 的 JAR 文件锁释放，再把新包原子替换到当前 mods 位置；旧包保存为 `previous.jar.backup`，可回滚。
4. 重新打开游戏，主界面会显示「已是最新版本」。**同加载器、同游戏版本**下，原有存档可直接继续，修为、功法、任务与背包数据保留。Fabric 1.21.11 的旧世界不能直接拿到 Forge 1.20.1 打开，请使用对应加载器的世界。

JAR 内已烧录已加载模组的类，JVM 不允许在不重启的情况下热替换它，所以最后的换包发生在游戏退出之后；玩家只需要点一次按钮，无需手动找文件、复制或改名。更新日志位于版本隔离目录的 `xianxia-updater/<通道>/helper.log`；开发调试可通过系统属性 `xianxia.update.feed` 或游戏目录 `config/xianxia-updater.properties` 的 `feedUrl=` 指定测试清单，正式版默认读取 GitHub 最新 Release。

![主界面上的检查更新按钮](docs/screenshots/updater_title.png)

| 发现新版本 | 换包重启后已是最新 |
| --- | --- |
| ![发现更新](docs/screenshots/updater_available.png) | ![已是最新](docs/screenshots/updater_latest.png) |

更新完成后，原来的 Fabric 1.21.11 世界正常载入：

![更新后载入旧存档](docs/screenshots/updater_old_world.png)

### Forge 1.20.1 移植版

`forge-1.20.1/` 是独立的 ForgeGradle 7 工程，目标为 **Minecraft 1.20.1 + Forge 47.4.32 + Java 17**。它与 Fabric 版并行维护，共用 `updater/` 下的纯 Java + Gson 更新核心和同一份发布清单；Forge 侧使用 DeferredRegister、Player PersistentData、SimpleChannel、Forge 事件总线和 Mixin refmap 重新实现加载器胶水。更新通道独立，Forge 客户端只会收到 `xianxia-forge-1.20.1-*.jar`，不会误装 Fabric 包。

![Forge 1.20.1 主界面与更新按钮](docs/screenshots/forge_title.png)

![Forge 1.20.1 进入世界，HUD 正常](docs/screenshots/forge_world.png)

![Forge 1.20.1 打坐与修为同步](docs/screenshots/forge_meditation.png)

## 已实现内容

- **双加载器**：Fabric 1.21.11（Fabric Loader 0.20.1 / Fabric API 0.141.7）与 Forge 1.20.1（Forge 47.4.32）；两版玩法规则、数值、物品、贴图与中文文本一致。
- **十一重境界、四十六次破境**：凡人 → 炼气期（十三层）→ 筑基期 → 结丹期 → 元婴期 → 化神期 → 炼虚期 → 合体期 → 大乘期 → 渡劫期 → 真仙（每境四阶：初期 / 中期 / 后期 / 圆满）。
- **破境动画**：客户端全屏破境演出（灵气光柱、旋转星环、光点、标题与字幕），区分大境界突破 / 小境界突破、成功 / 失败；服务端同步粒子与音效。大境界突破获得短暂发光、伤害吸收与回满生命。
- **越往后越难**：修为需求按指数增长，大境界突破基础成功率递减；破境失败损失当前修为的 15%（小阶段）或 25%（大境界）。
- **十九种丹药**：十种修为丹（新增炎髓丹、玄冰玉丹、九霄雷丹、森罗造化丹）、九种破境丹；右键服丹，破境丹在突破大境界时自动消耗。
- **三门功法**：长春功（加速打坐）、青元剑诀（按 R 释放追踪剑光）、大衍诀（提高破境率与丹药修为）；每门功法最高九层，随使用自动精进。
- **盘膝闭目的打坐动画**：按 G 后角色臀部落在地面，双腿向两侧铺开交叉、整条腿平贴地面，双臂内收、双手叠合于胸前，垂首闭目并随呼吸轻微起伏；第三人称下自己与其他玩家均可见，移动、入水、受击或圆满即恢复原姿态。
- **七种分群系生成的魔兽**：在原有噬灵妖狼、玄甲妖犀、幽焰妖狐之外，新增赤焰炎狮、幽林魔熊、玄冰巨猿、雷霆金雕四种体型更大、更具威胁的妖王；每种都有专属群系、模型、贴图、攻击特效与掉落。
- **任务书**：右键「任务书」打开四页卷宗 GUI，包含 13 项由浅入深的宗门任务；完成打坐、破境、斩妖、炼化丹药、修炼功法等目标后可领取黄龙丹、筑基丹、凝婴丹、化神丹乃至飞升丹，以及三门功法玉简和新的天材地宝。
- **完整中文界面**：物品名、提示文本、HUD、提示消息、实体名与按键分类全部中文。
- **可重复生成的资源管线**：`tools/generate_assets.py` 生成全部像素贴图、物品模型定义、合成配方与语言文件。

## 境界与破境

| 序号 | 境界 | 小境界 | 进入下一境界所需破境丹 |
| --- | --- | --- | --- |
| 0 | 凡人 | 凡人 | 无需（直接引气入体） |
| 1 | 炼气期 | 一层～十三层 | 筑基丹（+22%） |
| 2 | 筑基期 | 初期 / 中期 / 后期 / 圆满 | 降尘丹（+20%） |
| 3 | 结丹期 | 初期 / 中期 / 后期 / 圆满 | 凝婴丹（+18%） |
| 4 | 元婴期 | 初期 / 中期 / 后期 / 圆满 | 化神丹（+16%） |
| 5 | 化神期 | 初期 / 中期 / 后期 / 圆满 | 破虚丹（+15%） |
| 6 | 炼虚期 | 初期 / 中期 / 后期 / 圆满 | 合道丹（+14%） |
| 7 | 合体期 | 初期 / 中期 / 后期 / 圆满 | 大乘丹（+13%） |
| 8 | 大乘期 | 初期 / 中期 / 后期 / 圆满 | 渡劫丹（+12%） |
| 9 | 渡劫期 | 初期 / 中期 / 后期 / 圆满 | 飞升丹（+10%） |
| 10 | 真仙 | 真仙 | 仙途圆满 |

### 数值公式

设 `g` 为已跨越的阶层数（凡人 = 0，炼气一层 = 1，筑基初期 = 14，结丹初期 = 18，……，渡劫圆满 = 45）：

```text
当前阶段所需修为 = round(80 × 1.28^g × (1 + 0.12 × g))
打坐每 2 秒获得修为 = round(3 × (当前境界序号 + 1)^2 × 功法倍率)
```

| 阶段 | 所需修为 |
| --- | ---: |
| 凡人 | 80 |
| 炼气一层 | 115 |
| 炼气十三层 | 5,071 |
| 筑基初期 | 6,795 |
| 筑基圆满 | 16,163 |
| 结丹初期 | 21,506 |
| 结丹圆满 | 50,239 |
| 元婴初期 | 66,498 |
| 化神初期 | 202,044 |
| 炼虚初期 | 605,546 |
| 合体初期 | 1,795,117 |
| 大乘初期 | 5,274,043 |
| 渡劫初期 | 15,379,622 |
| 渡劫圆满 | 34,175,793 |

从凡人到渡劫圆满，单阶需求增长约 **42.7 万倍**。

### 破境成功率

- 小阶段基础成功率：`max(55, 94 - 当前境界序号 × 3)`
- 大境界基础成功率：`max(30, 82 - 当前境界序号 × 4)`
- 大衍诀（当前功法）：每层 +2%，最多 +18%
- 对应破境丹：+10% ～ +22%
- 总成功率上限 95%
- 失败：大境界损失当前修为的 25%，小阶段损失 15%；不跌境界、不毁功法。

## 操作

| 按键 | 功能 |
| --- | --- |
| **G** | 打坐 / 收功。打坐期间角色直接坐在地面：臀部与交叉盘起的双腿全部贴地，双手叠合于胸前、闭目垂首，上身随呼吸起伏（第三人称及联机可见）；每 2 秒获得修为与当前功法熟练度；移动、入水、骑乘、鞘翅飞行或受击会自动收功；修为圆满时自动停止并提示破境。 |
| **B** | 尝试破境。修为圆满后按下；若为大境界突破且背包中有对应破境丹，会自动消耗一枚。 |
| **R** | 施展当前功法的主动神通。当前仅《青元剑诀》有主动剑光：锁定前方 10 格内视角锥形中的敌对生物并造成伤害；冷却 3 秒。 |
| **右键「任务书」** | 打开任务卷宗 GUI。Enter 领取当前页第一个可领取奖励，←/→ 或 PageUp/PageDown 翻页，Esc 关闭；也可直接点击「领取奖励」按钮。 |
| **H** | 显示 / 隐藏左上角修炼面板（双层金边、四角包角的新版 HUD）；隐藏时突破全屏动画仍正常播放。 |
| **E** | 原版背包。创造模式下，模组物品不混入任何原版标签页：点击创造背包右上角「下一页」箭头翻到第 2/2 页，即可看到独立的「凡尘仙途」标签页，内含全部 32 种模组物品（9 种灵材、19 种丹药、3 枚功法玉简、1 本任务书）。 |

键位可在「选项 → 控制 → 按键绑定 → 凡尘仙途」中修改。

## 丹药一览

修为丹在修为圆满时不可继续服用，需先破境；适用境界以外的丹药会被拒绝且不消耗。

| 丹药 | 类型 | 效果 | 适用境界（境界序号） |
| --- | --- | --- | --- |
| 黄龙丹 | 修为丹 | 修为 +75 | 凡人 ～ 炼气期（0–1） |
| 金髓丸 | 修为丹 | 修为 +160；回复 4 点生命并清除中毒 | 凡人 ～ 炼气期（0–1） |
| 合气丹 | 修为丹 | 修为 +900 | 筑基期 ～ 结丹期（2–3） |
| 昊元丹 | 修为丹 | 修为 +5,200 | 结丹期 ～ 元婴期（3–4） |
| 太乙丹 | 修为丹 | 修为 +30,000 | 元婴期 ～ 合体期（4–7） |
| 大罗仙丹 | 修为丹 | 修为 +180,000 | 化神期 ～ 真仙（5–10） |
| 炎髓丹 | 修为丹 | 修为 +50,000 | 元婴期 ～ 大乘期（4–8） |
| 玄冰玉丹 | 修为丹 | 修为 +140,000 | 化神期 ～ 渡劫期（5–9） |
| 九霄雷丹 | 修为丹 | 修为 +360,000 | 炼虚期 ～ 真仙（6–10） |
| 森罗造化丹 | 修为丹 | 修为 +750,000 | 合体期 ～ 真仙（7–10） |
| 筑基丹 | 破境丹 | 突破筑基期时自动消耗，成功率 +22% | 炼气十三层 → 筑基 |
| 降尘丹 | 破境丹 | 突破结丹期时自动消耗，成功率 +20% | 筑基圆满 → 结丹 |
| 凝婴丹 | 破境丹 | 突破元婴期时自动消耗，成功率 +18% | 结丹圆满 → 元婴 |
| 化神丹 | 破境丹 | 突破化神期时自动消耗，成功率 +16% | 元婴圆满 → 化神 |
| 破虚丹 | 破境丹 | 突破炼虚期时自动消耗，成功率 +15% | 化神圆满 → 炼虚 |
| 合道丹 | 破境丹 | 突破合体期时自动消耗，成功率 +14% | 炼虚圆满 → 合体 |
| 大乘丹 | 破境丹 | 突破大乘期时自动消耗，成功率 +13% | 合体圆满 → 大乘 |
| 渡劫丹 | 破境丹 | 突破渡劫期时自动消耗，成功率 +12% | 大乘圆满 → 渡劫 |
| 飞升丹 | 破境丹 | 飞升真仙时自动消耗，成功率 +10% | 渡劫圆满 → 真仙 |

## 功法一览

功法玉简**不会消耗**，右键即可参悟或切换当前功法；已学功法独立保留熟练度。

| 功法 | 参悟要求 | 效果 | 熟练度来源 |
| --- | --- | --- | --- |
| 长春功 | 凡人 | 每层使打坐修炼速度 +8%（九层 +72%） | 打坐 |
| 青元剑诀 | 炼气期 | 按 R 斩出追踪剑光；伤害 = 8 + 境界序号×4 + 层数×2.5，无视护甲（魔法伤害）；每层提高伤害 | 剑光命中、打坐 |
| 大衍诀 | 结丹期 | 每层破境成功率 +2%（上限 +18%）；每层使修为丹提供的修为 +4% | 打坐 |

每门功法由一层升至九层所需熟练度依次为：100、400、900、1,600、2,500、3,600、4,900、6,400（累计 20,400）。

## 魔兽与掉落

七种魔兽均会随主世界自然生成，沿用原版敌对生物规则（黑暗环境、和平难度不生成），也可通过 `/summon` 召唤。Fabric 版通过 BiomeModifications 按群系注入（47 条群系修改、覆盖 33 个主世界群系）；Forge 1.20.1 版使用数据驱动的 `data/xianxia/forge/biome_modifier/`（`forge:add_spawns`），并排除了 1.20.1 不存在的苍白之园。群系越深入、妖王体型越大，基础生命、攻击与护甲也越高。

### 入门与中立魔兽

| 魔兽 | 生命 / 攻击 / 速度 | 行为与生成群系 | 掉落 |
| --- | --- | --- | --- |
| **噬灵妖狼** `xianxia:spirit_wolf` | 28 / 4.5 / 0.32 | 主动敌视玩家；森林、桦木森林、针叶林、雪地针叶林、平原；权重 12，1–2 只 | 灵尘 ×1–2；妖狼灵牙 ×1–2；15% 概率妖丹 ×1 |
| **玄甲妖犀** `xianxia:ironhide_rhino` | 85 / 8 / 0.23，护甲 8，击退抗性 0.6 | 平时中立，受击才反击；平原、热带草原及高原、风袭热带草原、草甸；权重 5，1 只 | 灵尘 ×1–2；玄甲碎片 ×1–3；65% 概率妖丹 ×1 |
| **幽焰妖狐** `xianxia:phantom_fox` | 120 / 10 / 0.34，护甲 4 | 平时中立，受击才反击；黑森林、针叶林、原始松木/云杉针叶林、樱花树林、雪林、繁花森林；权重 3，1 只 | 灵尘 ×2–4；幽狐灵珠 ×1（25% 额外 +1）；妖丹 ×1（35% 额外 +1） |

### 四大妖王（体型更大、更凶猛）

四种妖王生成权重均为 1–2 只、稀有度低（权重 2–4），是探索各群系的目标；它们**主动敌视玩家**，近战命中附带特殊负面状态，建议备好丹药与功法再挑战。

| 魔兽 | 生命 / 攻击 / 速度 / 护甲 | 生成群系与特性 | 专属掉落 |
| --- | --- | --- | --- |
| **赤焰炎狮** `xianxia:blazing_lion` | 180 / 14 / 0.32 / 6，击退抗性 0.3 | 沙漠、恶地（含侵蚀/疏林）、热带草原（含高原/风袭）、丛林（含稀疏/竹林）；免疫火焰，命中使目标着火 5 秒；权重 4，1–2 只 | 炎狮鬃毛 ×1–2、灵尘 ×2–4、妖丹 ×1（45% 额外 +1）、烈焰粉 ×1–3 |
| **幽林魔熊** `xianxia:gloom_bear` | 230 / 16 / 0.27 / 8，击退抗性 0.7 | 黑森林、原始桦木林、原始松木/云杉针叶林、繁花森林（Fabric 1.21.11 另含苍白之园）；熊爪命中施加虚弱 4 秒；权重 3，1 只 | 幽林魔爪 ×1–2、灵尘 ×3–5、妖丹 ×1–3、玄甲碎片 ×0–2 |
| **玄冰巨猿** `xianxia:frost_ape` | 260 / 18 / 0.25 / 10，击退抗性 0.8 | 雪原、雪地针叶林、冰刺之地、积雪山峰、尖峭山峰、雪坡、雪林；巨掌命中施加缓慢 II 4 秒；权重 2，1 只 | 冰魄寒晶 ×1–2、灵尘 ×3–5、妖丹 ×2–3 |
| **雷霆金雕** `xianxia:thunder_roc` | 190 / 15 / 0.42 / 4，击退抗性 0.2 | 风袭丘陵（含砂砾丘陵/森林）、草甸、石峰、尖峭山峰、樱花树林；振翅滑翔，命中使目标发光 5 秒；权重 2，1 只 | 雷鹏翎羽 ×1–3、灵尘 ×3–5、妖丹 ×1–2 |

> 四大妖王使用独立的巨兽模型：炎狮与魔熊为放大版四足妖躯配鬃毛/圆耳；巨猿为长臂重拳的直立冰晶巨兽；金雕为展翅掠地的金色巨禽。它们的模型与生成群系均可在 `ModEntities.java` 与 `XianxiaModClient.java` 中调整。

## 任务书

「任务书」（`xianxia:quest_book`）是宗门发放的任务卷宗，右键打开。任务进度、领取状态与奖励全部由**服务端**权威计算并保存，客户端只发送领取请求与翻页；进度变化时自动同步卷宗，不能重复领取或跳过未完成目标。

### 任务一览（共 13 项，每页 4 项，共 4 页）

| 任务 | 目标 | 奖励 |
| --- | --- | --- |
| 初入仙途 | 打坐吐纳 8 次 | 黄龙丹 ×2、灵尘 ×4 |
| 引气入体 | 突破至 炼气期·一层 | 玉简·长春功 ×1、黄龙丹 ×2 |
| 猎妖试炼 | 击杀 4 只任意魔兽 | 玉简·青元剑诀 ×1、金髓丸 ×2 |
| 筑基之志 | 突破至 筑基期·初期 | 筑基丹 ×2、合气丹 ×2 |
| 剑心初成 | 将《青元剑诀》修炼至第 3 层 | 降尘丹 ×1、昊元丹 ×1、灵尘 ×8 |
| 丹道小成 | 服用 8 枚修为丹 | 玉简·大衍诀 ×1、合气丹 ×2、灵尘 ×6 |
| 金丹大道 | 突破至 结丹期·初期 | 凝婴丹 ×1、太乙丹 ×2、灵尘 ×10 |
| 妖王克星 | 击杀 6 只大型妖王（炎狮、魔熊、巨猿、金雕） | 凝婴丹 ×2、太乙丹 ×2、幽狐灵珠 ×4 |
| 元婴出世 | 突破至 元婴期·初期 | 化神丹 ×1、太乙丹 ×3 |
| 化神之境 | 突破至 化神期·初期 | 破虚丹 ×1、炎髓丹 ×2、玄冰玉丹 ×2 |
| 炼虚合道 | 突破至 炼虚期·初期 | 合道丹 ×1、九霄雷丹 ×2、玄冰玉丹 ×2 |
| 渡劫问仙 | 突破至 渡劫期·初期 | 飞升丹 ×2、森罗造化丹 ×2、大罗仙丹 ×2 |
| 渡劫圆满 | 达到 渡劫期·圆满 | 飞升丹 ×2、森罗造化丹 ×3、大罗仙丹 ×2 |

三门功法玉简都能通过早期任务免费获得（引气入体 → 长春功，猎妖试炼 → 青元剑诀，丹道小成 → 大衍诀），形成「打坐入门 → 斩妖得剑诀 → 服丹得大衍 → 高境破境丹」的完整成长循环。

## 合成配方

全部为原版工作台配方，共 23 个（19 个丹药 + 3 个玉简 + 1 本任务书）。

### 修为丹

- **黄龙丹 ×2**（无序）：小麦 ×3 + 灵尘 ×2 + 金粒 ×1
- **金髓丸**（无序）：金粒 ×3 + 灵尘 ×2 + 小麦 ×2
- **合气丹**（有序）：
  ```
  S S
  G D G
  S S
  ```
  `S=灵尘，G=发光浆果，D=妖丹`
- **昊元丹**：`S G S / D O D / S G S`（S=灵尘，G=金锭，D=妖丹，O=幽狐灵珠）
- **太乙丹**：`S O S / D K D / S O S`（O=幽狐灵珠，D=妖丹，K=钻石，S=灵尘）
- **大罗仙丹**：`O P O / P N P / O P O`（O=幽狐灵珠，P=玄甲碎片，N=下界之星）
- **炎髓丹**：`B D B / G O G / B D B`（B=炎狮鬃毛，D=妖丹，G=发光浆果，O=金锭）
- **玄冰玉丹**：`C F C / D K D / C F C`（C=冰魄寒晶，F=灵尘，D=妖丹，K=钻石）
- **九霄雷丹**：`T F T / D A D / T F T`（T=雷鹏翎羽，F=灵尘，D=妖丹，A=紫水晶簇）
- **森罗造化丹**：`G C G / D N D / G C G`（G=幽林魔爪，C=灵尘，D=妖丹，N=下界之星）

### 破境丹

| 丹药 | 配方（3×3 有序） | 材料 |
| --- | --- | --- |
| 筑基丹 | `S A S / G D G / S A S` | S=灵尘，A=紫水晶碎片，G=发光浆果，D=妖丹 |
| 降尘丹 | `S B S / D O D / S B S` | S=灵尘，B=烈焰粉，D=妖丹，O=幽狐灵珠 |
| 凝婴丹 | `D O D / G T G / D O D` | D=妖丹，O=幽狐灵珠，G=钻石，T=恶魂之泪 |
| 化神丹 | `S O S / A D A / S O S` | S=灵尘，O=幽狐灵珠，A=紫水晶簇，D=妖丹 |
| 破虚丹 | `P O P / E D E / P D P` | P=玄甲碎片，O=幽狐灵珠，E=末影珍珠，D=妖丹 |
| 合道丹 | `O P O / P E P / O E O` | O=幽狐灵珠，P=玄甲碎片，E=末影之眼 |
| 大乘丹 | `S P S / O N O / S O S` | S=灵尘，P=玄甲碎片，O=幽狐灵珠，N=下界之星 |
| 渡劫丹 | `D O D / P A P / D O D` | D=妖丹，O=幽狐灵珠，P=玄甲碎片，A=紫水晶簇 |
| 飞升丹 | `S O S / P N P / T O T` | S=灵尘，O=幽狐灵珠，P=玄甲碎片，N=下界之星，T=恶魂之泪 |

### 功法玉简（无序）

- **玉简·长春功**：书 ×1 + 橡树树苗 ×2 + 灵尘 ×2
- **玉简·青元剑诀**：书 ×1 + 铁锭 ×2 + 妖狼灵牙 ×2 + 灵尘 ×2
- **玉简·大衍诀**：书 ×1 + 紫水晶碎片 ×3 + 幽狐灵珠 ×1 + 灵尘 ×2
- **任务书**（无序）：书 ×1 + 金粒 ×2 + 灵尘 ×2

## 命令

需要玩家执行；`admin` 子命令需要管理员权限（权限等级 2 / `COMMANDS_GAMEMASTER`）。

| 命令 | 说明 |
| --- | --- |
| `/xiuxian status` | 查看当前境界、修为进度、功法、破境成功率与丹药准备情况 |
| `/xiuxian meditate` | 等同于按 G |
| `/xiuxian breakthrough` | 等同于按 B |
| `/xiuxian technique` | 等同于按 R |
| `/xiuxian admin addqi <数量>` | 注入修为（不会超过当前阶段上限） |
| `/xiuxian admin setrealm <境界序号 0–10> <小境界 1–13>` | 直接设置境界并清空当前修为；`setrealm 10 1` 为真仙 |

示例：`/xiuxian admin setrealm 2 4` = 筑基期·圆满；再执行 `/xiuxian admin addqi 16163` 即可准备突破结丹。

## 玩家数据与联机

- Fabric 版使用 Data Attachment API（`copyOnDeath`）；Forge 版使用玩家 `getPersistentData()` 下的 `xianxia_cultivation_v1` / `xianxia_quests_v1` NBT，在 `PlayerEvent.Clone` 时复制。两版均把修炼与任务数据存在玩家身上，**死亡重生保留**。旧数据字段按缺省值读取，同加载器同游戏版本升级时不要求重建世界。
- 数据包含：境界、小境界、当前修为、当前功法、已学功法掩码、三门功法各自熟练度、打坐状态。
- 任务进度保存在独立的 `QuestData` 附件（`claimed_mask` 已领取位掩码、打坐循环次数、服用修为丹数、成功破境次数、总击杀数与大型妖王击杀数），所有字段带默认值，**兼容更新前的旧存档**。
- 状态由服务端计算并通过自定义 S2C 载荷同步；HUD 与破境动画由 S2C 载荷驱动。Fabric 版使用 `ClientPlayNetworking`/`PayloadTypeRegistry`，Forge 版使用 `SimpleChannel` 与 7 个消息类；均支持专用服务器与 LAN。
- 打坐状态改变时向同维度所有玩家广播 `MeditationS2CPayload(entityId, meditating)`；新玩家加入时补发全员打坐状态，断线/重生时重建。客户端以实体 id 映射缓存，`PlayerModelMixin` 与 `MeditationEyelidsLayer` 据此驱动第三人称坐姿与闭目图层。
- 服务端事件入口：`CultivationManager`、`QuestManager`；网络载荷：`com.xianxia.network`（`ActionC2S`、`QuestClaimC2S`、`QuestRequestC2S`、`SyncS2C`、`MeditationS2C`、`QuestSyncS2C`、`BreakthroughS2C`）。

## 工程结构

```text
src/main/java/com/xianxia/
  XianxiaMod.java            模组入口
  Realm.java                 十一重境界定义
  Technique.java             功法枚举与熟练度曲线
  PillType.java              十九种丹药定义
  CultivationData.java       玩家数据 record + Codec
  QuestData.java             任务进度 record + Codec
  QuestDefinition.java       13 项任务目标与奖励定义
  QuestManager.java          击杀/打坐/服丹/破境统计、领取与同步
  CultivationRules.java      纯数值公式（境界需求、成功率、剑光伤害）
  CultivationManager.java    打坐、服丹、破境、剑技与同步
  ModAttachments.java        持久化附件
  ModItems.java              物品与创造模式标签页
  ModEntities.java           实体、属性、群系生成规则
  item/                      PillItem、TechniqueManualItem、QuestBookItem
  entity/                    SpiritBeast 及七种魔兽（含 BlazingLion、GloomBear、FrostApe、ThunderRoc）
  network/                   C2S/S2C 载荷与注册
  command/                   /xiuxian 命令
src/client/java/com/xianxia/client/
  XianxiaModClient.java      按键、渲染器、闭目图层、任务界面入口、网络接收
  XianxiaHud.java            修炼 HUD
  BreakthroughAnimation.java 破境全屏动画
  QuestBookScreen.java       可翻页任务卷宗界面（鼠标点击 + Enter 领取 + ←/→ 翻页）
  ClientQuestState.java      客户端任务进度缓存
  ClientMeditationState.java 客户端打坐实体状态表
  SpiritBeastModel.java      四足魔兽模型（含炎狮鬃毛/魔熊熊耳）与行走动画
  FrostApeModel.java         玄冰巨猿直立模型与重臂摆动
  ThunderRocModel.java       雷霆金雕展翅模型与振翅动画
  MeditationEyelidsModel.java / MeditationEyelidsLayer.java  闭目像素条带图层
  mixin/PlayerModelMixin.java / ModelAccessor.java            第三人称盘膝坐姿（客户端 Mixin）
  SpiritBeastRenderer.java   四足魔兽渲染器
  GenericBeastRenderer.java  巨猿/金雕通用渲染器
  ClientCultivationState.java 客户端状态缓存
src/main/resources/
  assets/xianxia/            贴图、模型定义、语言文件
  data/xianxia/recipe/       23 个合成配方
src/client/resources/
  xianxia.client.mixins.json 客户端 Mixin 配置（仅环境 client）
tools/generate_assets.py     像素贴图与 JSON 资源生成脚本
docs/screenshots/            实机验证截图

updater/src/main/java/com/xianxia/updater/   共享更新核心（纯 Java + Gson）
  UpdateEntry.java / UpdateManifest.java     清理通道、版本、下载地址、SHA-256、发布说明
  UpdateService.java                         GitHub Release 清单获取、版本比较、测试 feed 解析
  UpdateInstaller.java                       下载、进度、校验、暂存、启动独立换包进程
  helper/UpdateHelper.java                   仅依赖 JDK 的退出后换包器，保留旧包备份
updater/src/client/java/com/xianxia/updater/client/
  UpdateClientContext.java                   当前加载器通道、版本与游戏目录
  UpdateScreen.java                          跨版本游戏内更新界面（Fabric 与 Forge 共用）

forge-1.20.1/               独立 ForgeGradle 7 工程（Minecraft 1.20.1 / Forge 47.4.32）
  src/main/java/com/xianxia/
    XianxiaForge.java / ForgeEvents.java     Forge 入口、事件总线、命令与玩家生命周期
    ModItems.java / ModAttachments.java      DeferredRegister、创造标签页、PersistentData
    CultivationManager.java / QuestManager.java / ModEntities.java  服务端规则与注册适配
    client/                                  HUD、按键、菜单、实体模型与渲染、闭眼图层
    client/mixin/PlayerModelMixin.java       Forge 1.20.1 盘膝姿势 Mixin（带 refmap）
    network/XianxiaNetworking.java           SimpleChannel 网络同步
  src/main/resources/
    META-INF/mods.toml                       Forge 元数据
    xianxia.mixins.json                      Mixin 配置
    data/xianxia/recipes/                    Forge 1.20.1 格式的 23 个配方
    data/xianxia/forge/biome_modifier/       forge:add_spawns 群系生成
```

## 构建与运行

### Fabric 1.21.11

环境：Minecraft 1.21.11、Fabric Loader 0.20.1、Fabric API 0.141.7+1.21.11、Fabric Loom 1.20.2、Gradle Wrapper 9.9.4、Java 21 目标字节码；Gradle 守护进程需要 Java 25。

```powershell
# 构建（产物：build/libs/xianxia-1.2.0.jar 与源码包）
.\gradlew.bat build

# 仅编译
.\gradlew.bat compileJava compileClientJava

# 开发客户端 / 专用服务端
.\gradlew.bat runClient
.\gradlew.bat runServer

# 重新生成全部贴图、模型、配方和语言文件（需要 Python + Pillow）
python tools/generate_assets.py
```

首次运行 `runClient` 时，`run/` 下是本地测试环境。修改代码后可用 `./gradlew runClient --args="--quickPlaySingleplayer <存档名>"` 快速进入测试存档。

### Forge 1.20.1

环境：Minecraft 1.20.1、Forge 47.4.32、ForgeGradle 7.0.42、Forge Renamer 1.1.8、Gradle Wrapper 9.9.4。Gradle 运行在 Java 25，模组目标字节码 Java 17；Forge 的正式重混淆任务（`renameJar`）需要 Java 8 工具链，Gradle 通过 foojay 自动发现/下载，或可在本机用 `org.gradle.java.installations.paths` 指向已安装的 JDK 8。

```powershell
cd forge-1.20.1
# 构建（产物：build/libs/xianxia-forge-1.20.1-1.2.0.jar）
.\gradlew.bat build

# 开发客户端（首次会运行 Forge 的 mavenizer，下载并修补官方依赖）
.\gradlew.bat runClient
```

Forge 工程通过 `../updater` 直接编译共享更新代码，因此构建时请保持仓库目录结构不变。Forge 的 Mixin 注解处理器根据官方映射生成 `xianxia.refmap.json`，再由 Renamer 将类名、方法名与 refmap 一并映射为生产环境 SRG 名；缺失该文件会导致游戏启动时 Mixin 准备失败。

## 验证记录

### 2026-12-24 v1.2.0 更新助手与 Forge 移植

- **构建**：Fabric `gradlew build --offline` 成功，产物 `build/libs/xianxia-1.2.0.jar`（240,612 字节）；Forge 工程 `gradlew build` 成功，产物 `xianxia-forge-1.20.1-1.2.0.jar`（238,622 字节），包含已重映射的类、`xianxia.mixins.json`、`xianxia.refmap.json`、更新助手类与 UTF-8 元数据。
- **Fabric 更新全流程（PCL2 实机）**：临时安装内容标记为 v1.1.9 的测试包，指向本地清单启动后，主界面出现「凡尘仙途 · 检查更新」；界面发现 v1.2.0、展示说明，点击一键更新后自动退出。独立助手等待旧进程释放 JAR 锁，将下载且校验通过的 1.2.0 包替换进版本隔离 mods 目录并保留备份；重新打开游戏显示「已是最新版本 v1.2.0」，随后直接载入更新前的「凡尘仙途·初入修仙」世界，HUD、境界与修为数据正常。见上方更新截图。
- **Forge 启动与注册**：PCL2 使用 Java 17 启动 Minecraft 1.20.1 / Forge 47.4.32；首次移植测试发现的延迟注册（物品必须在 supplier 内构造）、模型抽象方法、1.20.1 映射名与配方 ingredients/key 格式问题均已修复。最终日志无 Mixin 失败、无模组加载异常、无配方解析错误（仅离线测试账号的 Mojang 身份验证 401/令牌警告，与模组无关）。
- **Forge 世界内实测**：主界面出现更新检查按钮；创建并进入新世界后 HUD 正常显示凡人/炼气修为；退出并换入重新构建的包后，同一 Forge 世界可继续进入，修为值保留。按 G 与执行 `/xiuxian meditate` 均由服务端进入打坐、同步状态并让 HUD 显示修为增长；`/xiuxian status` 输出境界、修为、功法与破境信息。物品、魔兽与任务书的 Forge 端完整回归尚未逐项实测，不能把 Fabric 旧版的逐项验证结果套用于 Forge 版。

### 2026-12-23 体验优化（PCL2 生产构建实测）

- **打坐坐姿定稿：直接坐地、双腿全贴地**：`PlayerModelMixin` 将根节点固定下沉 12 像素，使臀部与躯干下沿落在地面；呼吸只带动上身与双手，不再抬动根节点。双腿旋转到完全水平（竖直分量约为 0），向身体两侧铺开后交叉平放，再由腿轴高度补偿方块厚度，使双腿下沿与臀部一同贴地；左右腿略微错开形成自然交叠，膝盖与鞋从手臂两侧露出，清晰可见盘坐轮廓。
- **HUD 升级与快捷键**：左上角修炼面板整体缩放为 0.84 倍，新增深铜外框、双层金边、四角亮金包角、标题分隔线与阴影；默认按 **H** 显示/隐藏面板，动作栏提示「修炼面板已显示 / 已隐藏」，隐藏时突破全屏动画仍正常播放。
- **创造背包独立页**：已撤销原版「原材料」标签页的物品注入，全部 32 种模组物品（9 种灵材、19 种丹药、3 枚功法玉简、任务书）只显示在独立的「凡尘仙途」创造标签页中。Fabric 将该页排在创造背包第 2/2 页，点击背包右上角的翻页箭头即可切换，页面标题为「凡尘仙途」，图标为灵尘。
- **PCL2 实测环境**：Minecraft 1.21.11 + Fabric API 0.141.7 + 本模组构建产物，`Fabric Loader 0.20.1` 启动无报错；在 `凡尘仙途·初入修仙` 存档中验证直接坐地、双腿平铺贴地的盘坐姿势、H 键切换 HUD 与创造背包第 2/2 页独立物品页展示，均正常。

### 2026-12-23 扩展验证

- `gradlew build` 成功；产物 `build/libs/xianxia-1.0.0.jar` 与源码包已更新。
- 专用服务端启动成功，Mixin 环境检查正常；日志确认隔离加载 51 个模组、应用 **47 条群系修改到 33 个群系**、装载全部 23 个本模组配方（服务端总配方 1493）。
- RCON 实测新增实体注册、属性与掉落：
  - `xianxia:blazing_lion` 生命 180、`xianxia:gloom_bear` 生命 230、`xianxia:frost_ape` 生命 260、`xianxia:thunder_roc` 生命 190；
  - 击杀四只妖王共产生 13 个掉落物实体，含新灵材炎狮鬃毛、幽林魔爪、冰魄寒晶、雷鹏翎羽与妖丹。
- 开发客户端实机验证（1.21.11 + Fabric API 0.141.7）：
  - **打坐动画**：按 G 后第三人称正面可见角色盘膝坐下、双臂前垂、垂首闭目；根节点下沉与呼吸起伏由 `PlayerModelMixin` 驱动，闭目条带由 `MeditationEyelidsLayer` 精确贴合头部坐标系；HUD 同时显示「打坐吐纳中」，自动收功后恢复站立与睁眼。旧存档载入、境界同步、修为增长均正常。
  - **任务书**：右键任务书打开四页卷宗；13 项任务中「初入仙途」「引气入体」已领取并正确显示置灰状态；领取后物品栏实际到账黄龙丹、灵尘与《长春功》玉简。「猎妖试炼」经玩家击杀 4 只噬灵妖狼后实时推进至 4/4 并显示「可领取」，点击/回车领取后到账《青元剑诀》玉简与金髓丸。
  - **任务界面**：每页 4 项适配 4 倍 GUI 缩放，中文奖励名、进度数字、图标、翻页与键盘快捷键（Enter 领取、←/→ 或 PageUp/PageDown 翻页、Esc 关闭）正常。
  - **新魔兽渲染**：赤焰炎狮（红金鬃毛）、幽林魔熊（暗紫圆耳）、玄冰巨猿（冰蓝直立长臂）、雷霆金雕（金白展翅）同屏显示，体型与旧三种魔兽明显区分；全部四足及巨猿/金雕模型脚底对齐地面。
  - 旧有功能回归：HUD、服丹、功法、破境动画、三种旧魔兽仍正常（见下）。

### 2026-12-22 基础验证

- `gradlew build` 成功，生成 `xianxia-1.0.0.jar` 与源码包。
- 专用服务端启动成功；RCON 实测 `/xiuxian` 命令树、三种旧魔兽召唤、生命值（28 / 85 / 120）、击杀掉落（灵尘、妖狼灵牙、玄甲碎片、幽狐灵珠、妖丹）以及基础 18 个配方载入。
- 开发客户端实机验证：
  - HUD 中文渲染、修为条与按键提示正常；
  - G 打坐获得修为，死亡重生后修为保留；
  - 炼丹服丹、功法玉简参悟与切换、青元剑诀剑光命中与熟练度增长正常；
  - 凡人 80/80 → 炼气期·一层，以及筑基期·圆满 + 降尘丹（94%）→ 结丹期·初期的完整破境流程与全屏动画正常；
  - 三种旧魔兽渲染正常，玄甲妖犀与幽焰妖狐自然靠近玩家时保持中立，不再主动扑杀未激怒它们的玩家。

### 实机截图

| 盘膝闭目打坐（HUD 与第三人称） | 打坐姿势与闭目近景 |
| --- | --- |
| ![打坐](docs/screenshots/meditation_avatar.png) | ![打坐近景](docs/screenshots/meditation_closeup.png) |
| **任务书：已领取 / 可领取状态** | **四大妖王：炎狮、魔熊、冰猿、雷雕** |
| ![任务书](docs/screenshots/quest_book.png) | ![妖王](docs/screenshots/giant_beasts.png) |
| **新版金边 HUD（H 键开关）** | **创造背包第 2/2 页：独立「凡尘仙途」标签页** |
| ![新版 HUD](docs/screenshots/hud_preview.png) | ![创造背包](docs/screenshots/creative_tab.png) |
| **筑基圆满，携降尘丹，94%** | **破境演出（灵气星环）** |
| ![破境前](docs/screenshots/breakthrough_ready.png) | ![破境中](docs/screenshots/breakthrough_rings_2.png) |

## 获取与支持

- **GitHub 仓库（源码 / Issue / 版本发布）**：<https://github.com/nullzz-pug/fabric-mod-starter-1.21.11>
- **v1.2.0 最新发布页（双加载器 JAR、Fabric 源码包与更新清单）**：<https://github.com/nullzz-pug/fabric-mod-starter-1.21.11/releases/tag/v1.2.0>
  - Fabric 1.21.11：`xianxia-fabric-1.21.11-1.2.0.jar`（安装到 Fabric 0.20.1 / Fabric API 0.141.7 对应的 mods 文件夹）
  - Forge 1.20.1：`xianxia-forge-1.20.1-1.2.0.jar`（安装到 Forge 47.4.32 对应实例的 mods 文件夹，使用 Java 17）
  - `update-manifest.json`：游戏内更新助手读取的发布清单，无需手动下载
- **v1.1.0 旧版发布页**：<https://github.com/nullzz-pug/fabric-mod-starter-1.21.11/releases/tag/v1.1.0>
- **v1.0.0 旧版发布页**：<https://github.com/nullzz-pug/fabric-mod-starter-1.21.11/releases/tag/v1.0.0>
- **爱发电（只发布创作与更新动态，不提供下载附件）**：<https://ifdian.net/a/zongxuan>
- 模组安装包、更新清单与全部源代码只在 GitHub Releases / 本仓库免费发布；愿意支持后续开发可通过爱发电赞助。

## 授权与致谢

- 代码与资源：CC0 1.0（沿用模板许可证；可自由修改、再分发与商用）。
- 灵感来源：《凡人修仙传》的境界体系及常见修仙文化中的丹药、功法名称；境界、黄龙丹、金髓丸、筑基丹、降尘丹、昊元丹、长春功、青元剑诀、大衍诀等术语属于公共创作语境，本模组对其机制与数值做了独立设计。
- 其他丹名、魔兽、模型、贴图、文案、代码均为本项目原创。