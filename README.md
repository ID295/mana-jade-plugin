# Mana Jade (1.21.1 NeoForge)

在 **Jade** 的方块提示框里显示植物魔法（Botania）魔力池的**当前魔力 / 容量 / 百分比**，附一条字符进度条。

NeoForge 1.21.1 的独立实现。前作是 [Mana Jade for Forge 1.20.x](https://github.com/AquentisAXY/Mana-Jade)（作者 AquentisAXY，同样是 CC BY-NC-SA 4.0），本项目没有包含它的任何代码或素材。

![preview](docs/preview.png)

> 非官方附属插件。Botania 由 Vazkii 制作，Jade 由 Snownee 制作，本项目与二者无隶属关系。

## 功能

- 准星对准任意 Botania 魔力池（普通 / 稀释 / 神化 / 16 种染色变体）
- 提示框内显示：
  - `魔力 620,000 / 1.00M   62.0%`
  - 20 格进度条 `▰▰▰▰▰▰▰▰▰▰▰▰▱▱▱▱▱▱▱▱`（颜色随剩余比例变化）
- 只读取数据，不改变游戏平衡

## 环境要求

| 依赖 | 版本 |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x |
| Jade | 15.x+（必需）|
| Botania | 440+（必需，457 已验证）|

## 安装

1. 下载 `dist/mana_jade_neoforge-1.1.1.jar`
2. 放进 `mods/`
3. 启动游戏，准星对着魔力池看提示框

## 构建

不依赖 Gradle，直接 javac 编译，详见 [BUILD.md](BUILD.md)。

## 实现

```
服务端  IServerDataProvider<BlockAccessor>
        读 ManaReceiver#getCurrentMana() / ManaPool#getMaxMana()
        写入 Jade serverData: mana_jade_mana / mana_jade_cap
客户端  IBlockComponentProvider ×2
        读 serverData，输出文字行 + ▰▱ 进度条
入口    @WailaPlugin("manajade_neoforge") + IWailaPlugin
```

方块匹配按注册名（`botania:*mana_pool*`），不引用实现类；数据只通过 `vazkii.botania.api.mana` 公开接口获取。

## 授权

- 本项目以 **CC BY-NC-SA 4.0** 发布（见 [LICENSE](LICENSE)）
- 不含 Botania / Jade 的任何代码或素材
- 禁止商业用途；修改后需以相同许可分发
- 前作署名：Mana Jade (Forge 1.20.x) by AquentisAXY — https://github.com/AquentisAXY/Mana-Jade
