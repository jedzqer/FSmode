# Skill Mod

基于 Fabric `1.21.11` 的技能模组，提供常驻被动、触发型技能与主动技能，并支持通过技能书获取技能。

## 安装要求

- 这是一个双端模组，服务端和客户端都需要安装相同版本
- 不支持纯服务端安装，也不支持仅房主安装后让原版客户端加入
- 默认包含客户端按键与自定义物品内容，技能释放与查询由客户端发包、服务端校验执行

## 当前已实现内容

### 技能分类与并存规则

- **被动技能**：可与触发型技能、主动技能并存
- **触发型技能**：可多个并存
- **主动技能**：同一时间只保留一个
- 技能数据当前通过玩家实体 `tag` 保存，格式为 `modid.skill.<skill_id>`
- 为兼容旧数据，仍会识别旧 tag：`modid.skill.permanent_jump_boost`
- 冷却与临时运行状态当前保存在服务端内存中，服务器重启后不会保留

### 已实现技能

| 分类 | 技能 | 获取方式 | 触发 / 使用方式 | 冷却 | 说明 |
| --- | --- | --- | --- | --- | --- |
| 被动 | 永久跳跃提升 | 技能书 / 命令 | 持续生效 | 无 | 持续补发 `Jump Boost III` |
| 触发型 | 肾上腺素 | 技能书 / 命令 | 生命值 `<= 4` 时自动触发 | 10 分钟 | 持续 60 秒，提供 `Resistance III`、`Speed II`、`Strength II`、`Jump Boost II` |
| 触发型 | 神佑 | 技能书 / 命令 | 玩家即将死亡时触发 | 15 分钟 | 中断死亡，生命恢复到 `1`，清除效果与燃烧，补满氧气，重置摔落与速度，并优先传送到个人重生点，否则回世界出生点 |
| 主动 | 狂暴 | 技能书 / 命令 | 默认按键 `G` | 5 分钟 | 持续 60 秒，提供 `Strength II`、`Resistance I`；结束后附加 `Weakness I` 60 秒、`Slowness I` 15 秒、`Mining Fatigue I` 15 秒 |
| 主动 | 嗜血 | 技能书 / 命令 | 默认按键 `G` | 5 分钟 | 持续 60 秒，激活时先扣 `1` 点生命值，期间每 3 秒再扣 `1` 点；造成实际伤害时回复该伤害一半的生命值 |

## 技能书系统

- 每个 `SkillType` 都会自动注册一本对应技能书
- 技能书统一为不可堆叠、`UNCOMMON` 稀有度，并带附魔光效
- 技能书会加入创造模式 `Tools and Utilities` 标签页
- 技能书右键使用逻辑由服务端执行：
  - 若玩家尚未拥有该技能，则授予该技能
  - 若玩家已拥有该技能，则使用失败且不会消耗技能书
  - 非创造模式下成功使用后消耗一本
- 主动技能书会替换当前主动技能；替换时会清除旧主动技能的运行状态与冷却

### 当前已注册的技能书

- `modid:permanent_jump_boost_2_skill_book`
- `modid:adrenaline_skill_book`
- `modid:berserk_skill_book`
- `modid:bloodlust_skill_book`
- `modid:divine_protection_skill_book`

## 战利品注入

技能书会以**额外战利品池**的形式注入以下原版战利品表，不会覆盖原版内容：

- `minecraft:chests/nether_bridge`
- `minecraft:chests/bastion_bridge`
- `minecraft:chests/bastion_hoglin_stable`
- `minecraft:chests/bastion_other`
- `minecraft:chests/bastion_treasure`

### 当前权重

- `永久跳跃提升`：`20`
- `肾上腺素`：`5`
- `狂暴`：`5`
- `嗜血`：`4`
- `神佑`：`2`
- 空项：`42`

## 输入与网络

- 默认按键：
  - `G`：尝试释放当前主动技能
  - `T`：查询自己当前所有**非主动技能**的状态
- 客户端只负责发送请求，实际判定、冷却和效果全部由服务端处理
- `T` 查询会遍历玩家已拥有的非主动技能：
  - 无冷却的技能显示“已就绪”
  - 有冷却的技能显示剩余秒数
  - 若没有可查询技能，则返回对应提示

## 调试命令

当前注册的命令如下：

- `/skill set_jump_boost <targets>`
- `/skill set_adrenaline <targets>`
- `/skill set_berserk <targets>`
- `/skill set_bloodlust <targets>`
- `/skill set_divine_protection <targets>`
- `/skill clear <targets>`
- `/skill query <targets>`

说明：

- 这些命令主要用于开发调试
- `clear` 会移除所有技能 tag、清空所有运行时状态与冷却，并移除当前由模组维持的被动/临时效果

## 核心实现位置

### 入口与初始化

- 服务端入口：[`src/main/java/com/example/SkillMod.java`](src/main/java/com/example/SkillMod.java)
- 客户端入口：[`src/client/java/com/example/SkillModClient.java`](src/client/java/com/example/SkillModClient.java)
- 模组配置：[`src/main/resources/fabric.mod.json`](src/main/resources/fabric.mod.json)

### 技能与状态管理

- 技能枚举：[`src/main/java/com/example/skill/SkillType.java`](src/main/java/com/example/skill/SkillType.java)
- 技能管理：[`src/main/java/com/example/skill/SkillManager.java`](src/main/java/com/example/skill/SkillManager.java)
- 激活 / 冷却提示：[`src/main/java/com/example/skill/ActiveSkillFeedback.java`](src/main/java/com/example/skill/ActiveSkillFeedback.java)
- 调试命令：[`src/main/java/com/example/skill/SkillCommands.java`](src/main/java/com/example/skill/SkillCommands.java)
- 战利品注入：[`src/main/java/com/example/skill/SkillLootInjector.java`](src/main/java/com/example/skill/SkillLootInjector.java)

### 物品与网络

- 技能书物品：[`src/main/java/com/example/item/SkillBookItem.java`](src/main/java/com/example/item/SkillBookItem.java)
- 物品注册：[`src/main/java/com/example/item/ModItems.java`](src/main/java/com/example/item/ModItems.java)
- 主动技能请求包：[`src/main/java/com/example/network/BerserkUsePayload.java`](src/main/java/com/example/network/BerserkUsePayload.java)
- 非主动技能查询包：[`src/main/java/com/example/network/QueryPassiveCooldownsPayload.java`](src/main/java/com/example/network/QueryPassiveCooldownsPayload.java)

### Mixin

- 嗜血吸血结算：[`src/main/java/com/example/mixin/LivingEntityMixin.java`](src/main/java/com/example/mixin/LivingEntityMixin.java)
- 神佑死亡拦截：[`src/main/java/com/example/mixin/ServerPlayerMixin.java`](src/main/java/com/example/mixin/ServerPlayerMixin.java)
- Mixin 配置：[`src/main/resources/modid.mixins.json`](src/main/resources/modid.mixins.json)

### 语言资源

- 中文：[`src/main/resources/assets/modid/lang/zh_cn.json`](src/main/resources/assets/modid/lang/zh_cn.json)
- 英文：[`src/main/resources/assets/modid/lang/en_us.json`](src/main/resources/assets/modid/lang/en_us.json)

## 当前实现限制

- `modid`、`com.example` 仍是模板占位值，尚未替换为正式模组 ID 与包名
- 技能数据虽可随玩家 `tag` 保留，但冷却和部分临时状态仅存于内存中
- 当前大部分技能逻辑集中在 `SkillManager` 中，后续技能增多后建议拆分主动技能、冷却与状态管理
- 当前主动技能共用同一个按键和同一个 C2S 请求包

## 构建

在项目根目录执行：

```powershell
.\gradlew.bat build
```

如需本地验证客户端行为，可执行：

```powershell
.\gradlew.bat runClient
```
