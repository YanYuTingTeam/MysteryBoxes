# MysteryBoxes

本工程从 xeRicker 的 MysteryBoxes v380 发行 JAR 恢复 Java 源码。项目根目录的 `MysteryBoxes.jar` 是还原输入，其 SHA-256 为 `dc37aac99680f7dd109df9551a3c1d12ed7fcc715e8bbc250739342279608e92`。

## 经典玩家界面

本分支按 v3.4.1 同期演示还原宝库、确认页、开箱和即时合成。构建命令为 `mvn clean verify`，产物为 `target/MysteryBoxes-380-classic341.jar`。[版本演进与配置说明](docs/changes-341-380.md)

## 1.12.2 适配

- 玩家通过 `/mb help` 查看普通文本命令和权限说明。
- 玩家头使用 `SKULL_ITEM` 数据值 3。彩色混凝土和染料使用旧版材质加数据值。开箱音效与粒子使用旧版接口。
- 第一次加载已有 v380 配置时，插件检查 `mystery-boxes` 和 `menus` 中的 YAML，转换物品字段内的彩色混凝土，以及战利品音效中的末影龙吼声。受影响文件的原始字节保存在数据目录的 `legacy-backup` 下。自定义配置请使用 1.12.2 的 Bukkit 材质和音效名称。
- 服务端版本超过 1.12.2 时，插件在初始化前停用。`/mb version` 显示本地版本及目标版本。
