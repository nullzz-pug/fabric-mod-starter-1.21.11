# Fabric Mod Starter · Minecraft 1.21.11

一个已经配置好并能成功构建、启动开发客户端的 Fabric 1.21.x 模组起步项目，用来记录和分享我的 Minecraft 模组开发过程。

本项目基于 [FabricMC 的官方示例模板](https://github.com/FabricMC/fabric-example-mod)（`1.21.11` 分支，CC0），并在本机完成了构建验证。

## 当前版本

| 组件 | 版本 |
| --- | --- |
| Minecraft | 1.21.11 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.141.7+1.21.11 |
| Fabric Loom | 1.20.x |
| Gradle Wrapper | 9.9.4 |
| 模组字节码目标 | Java 21 |

> 当前模板的 Fabric Loom 需要 Java 25 运行 Gradle 守护进程，但编译出的模组仍以 Java 21 为目标。请在 `~/.gradle/gradle.properties` 中按自己的 JDK 安装位置设置 `org.gradle.java.home`，不要把本机绝对路径提交到仓库。

## 构建

Windows：

```powershell
.\gradlew.bat build
```

Linux / macOS：

```bash
./gradlew build
```

产物位于 `build/libs/`。`modid`、`com.example` 和示例代码目前仍是占位名称，开始制作自己的模组时应替换为正式命名空间。

## 本地开发运行

```powershell
.\gradlew.bat runClient
.\gradlew.bat runServer
```

在 IntelliJ IDEA 中导入项目并完成 Gradle 同步后，也可以直接运行生成的 `Minecraft Client` 与 `Minecraft Server` 配置。

## 目录

- `src/main/java`：服务端、客户端通用的模组入口与逻辑
- `src/main/resources/fabric.mod.json`：模组元数据
- `src/client/java`：仅客户端逻辑
- `src/main/resources`：语言、模型、数据与 Mixin 配置

## 许可

模板及本项目当前内容遵循 [CC0 1.0 Universal](LICENSE)。正式发布自己的模组时，请根据希望授予玩家的修改、再分发和商业使用权利选择适合自己的许可证。

## 支持我的创作

如果这些开发记录或起步项目对你有帮助，可以通过 [爱发电 · 宗玄先生](https://ifdian.net/a/zongxuan) 自愿赞助。

赞助用于持续学习、开发、测试与维护。所有模组及源码仍会免费公开，赞助不会解锁付费版或独占下载。

作者主页：[GitHub @nullzz-pug](https://github.com/nullzz-pug)
