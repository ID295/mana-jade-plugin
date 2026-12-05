# 构建说明

无 Gradle，纯 javac。以下为 Windows 示例。

## 需要的 classpath

- `client-1.21.1-official.jar`（Minecraft）
- `neoforge-21.1.265-client.jar` / `neoforge-21.1.265-universal.jar`
- `loader-4.0.45.jar`、`bus-8.0.5.jar`、`coremods-7.0.3.jar`、`mergetool-2.0.7-api.jar`
- `brigadier-1.3.10.jar`、`gson-2.10.1.jar`、`slf4j-api-2.0.1.jar`
- `datafixerupper-*.jar`（`BuiltInRegistries.BLOCK.getKey()` 需要）
- `Jade-*.jar`
- `botania-*.jar`

## 编译

```bat
javac -encoding UTF-8 -nowarn -proc:none -source 21 -target 21 ^
  -d out ^
  -classpath "<上面的 jar 用 ; 连接>" ^
  src/com/twinrails/manajade/ManaJadePlugin.java
```

## 打包

```bat
jar --create --file dist/mana_jade-1.1.0.jar -C out . -C src META-INF -C . LICENSE
```