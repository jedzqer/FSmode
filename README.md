# Skill Mod

这是一个基于 Fabric `1.21.11` 的技能模组，目标是为玩家提供永久技能系统。当前已经支持被动技能、事件触发型保命技能与主动技能，并支持通过技能书切换当前唯一技能。

## 安装要求

- 本模组当前为双端模组，服务端和客户端都必须安装相同版本
- 不支持仅服务端安装，也不支持仅房主安装后让原版客户端加入
- 原因是模组新增了技能书物品、语言资源和相关注册内容，未安装模组的客户端无法正确识别这些内容

## 当前状态

- 已实现唯一技能限制：同一玩家同时只能拥有一个技能
- 已实现被动技能：`永久跳跃提升 I`、`永久跳跃提升 II`
- 已实现事件触发技能：`肾上腺素`、`神佑`
- 已实现主动技能：`狂暴`、`嗜血`
- 已实现技能书系统：每个技能对应一本技能书
- 已实现技能书战利品注入：可在下界要塞与下界堡垒宝箱中刷新
- 已实现中英文语言文件
- 已实现基础命令用于调试和授予技能

## 当前技能实现

### 技能数据

技能当前通过玩家实体的 `tag` 持久化保存。

- 技能 tag 格式：`modid.skill.<skill_id>`
- 读取位置：[SkillManager.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillManager.java)
- 枚举定义位置：[SkillType.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillType.java)

当前设计的优点：

- 实现简单，便于快速迭代
- 玩家重进服务器后技能仍然保留
- 后续新增技能时只需要扩展枚举和效果逻辑

当前设计的限制：

- 技能系统还没有独立存档结构
- 主动技能冷却仍然是 `SkillManager` 中的内存实现，重启服务器不会保留
- 技能等级、技能树、可配置按键同步等复杂数据暂未支持

## 当前技能书实现

技能书通过 `SkillBookItem` 实现。

- 物品基类位置：[SkillBookItem.java](C:/Users/jed/FSmode/src/main/java/com/example/item/SkillBookItem.java)
- 注册位置：[ModItems.java](C:/Users/jed/FSmode/src/main/java/com/example/item/ModItems.java)

当前行为：

- 每个 `SkillType` 会自动生成对应的技能书
- 技能书沿用附魔书模型
- 玩家右键使用技能书后：
- 清空当前已有技能
- 赋予技能书对应技能
- 非创造模式下消耗一本书

当前已存在的技能书：

- `modid:permanent_jump_boost_1_skill_book`
- `modid:permanent_jump_boost_2_skill_book`
- `modid:adrenaline_skill_book`
- `modid:berserk_skill_book`
- `modid:bloodlust_skill_book`
- `modid:divine_protection_skill_book`

### 宝箱刷新

技能书当前会额外注入到以下原版战利品表：

- 下界要塞宝箱：`minecraft:chests/nether_bridge`
- 下界堡垒桥梁宝箱：`minecraft:chests/bastion_bridge`
- 下界堡垒疣猪兽马厩宝箱：`minecraft:chests/bastion_hoglin_stable`
- 下界堡垒通用宝箱：`minecraft:chests/bastion_other`
- 下界堡垒珍藏宝箱：`minecraft:chests/bastion_treasure`

当前采用“额外增加一个技能书池”的方式，不会覆盖原版战利品。

技能书相对概率：

- `永久跳跃提升 I`：最高
- `永久跳跃提升 II`：高于肾上腺素 / 狂暴
- `肾上腺素`：与狂暴相同
- `狂暴`：与肾上腺素相同
- `嗜血`：略低于肾上腺素 / 狂暴
- `神佑`：最低

## 当前命令

命令注册位置：[SkillCommands.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillCommands.java)

可用命令：

- `/skill set_jump_boost_1 <targets>`
- `/skill set_jump_boost_2 <targets>`
- `/skill set_adrenaline <targets>`
- `/skill set_berserk <targets>`
- `/skill set_bloodlust <targets>`
- `/skill set_divine_protection <targets>`
- `/skill clear <targets>`
- `/skill query <target>`

说明：

- 这些命令主要用于开发调试
- 以后如果技能变多，建议改为统一参数式命令，而不是每个技能单独一个子命令

## 代码结构

### 主入口

- 服务端主入口：[SkillMod.java](C:/Users/jed/FSmode/src/main/java/com/example/SkillMod.java)
- 客户端入口：[SkillModClient.java](C:/Users/jed/FSmode/src/client/java/com/example/SkillModClient.java)

`SkillMod` 当前负责：

- 注册技能书物品
- 注册技能书战利品注入
- 注册主动技能网络包
- 注册调试命令
- 在服务器 tick 中同步被动技能效果与主动技能触发逻辑
- 在玩家加入时重新同步技能效果

### 技能相关

- [SkillType.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillType.java)
  定义技能枚举、技能 id、tag、显示名、技能书物品 id
- [SkillManager.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillManager.java)
  负责技能读取、设置、清理、被动效果同步，以及肾上腺素 / 狂暴 / 嗜血 / 神佑的冷却、触发与死亡后临时状态清理
- [ActiveSkillFeedback.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/ActiveSkillFeedback.java)
  负责主动技能激活提示和冷却提示的公用反馈
- [SkillCommands.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillCommands.java)
  负责开发期命令
- [SkillLootInjector.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillLootInjector.java)
  负责向下界要塞和下界堡垒宝箱注入技能书战利品
- [LivingEntityMixin.java](C:/Users/jed/FSmode/src/main/java/com/example/mixin/LivingEntityMixin.java)
  负责在实体实际受伤后处理嗜血的吸血结算

### 网络与输入

- [SkillModClient.java](C:/Users/jed/FSmode/src/client/java/com/example/SkillModClient.java)
  注册默认按键 `G`，并在客户端按下时发送主动技能激活请求
- [BerserkUsePayload.java](C:/Users/jed/FSmode/src/main/java/com/example/network/BerserkUsePayload.java)
  定义客户端到服务端的主动技能激活数据包，目前由狂暴和嗜血共用

### 物品相关

- [SkillBookItem.java](C:/Users/jed/FSmode/src/main/java/com/example/item/SkillBookItem.java)
  负责技能书右键使用逻辑
- [ModItems.java](C:/Users/jed/FSmode/src/main/java/com/example/item/ModItems.java)
  负责注册所有技能书，并加入创造标签页

### 资源文件

- 英文语言文件：[en_us.json](C:/Users/jed/FSmode/src/main/resources/assets/modid/lang/en_us.json)
- 中文语言文件：[zh_cn.json](C:/Users/jed/FSmode/src/main/resources/assets/modid/lang/zh_cn.json)
- 模组入口配置：[fabric.mod.json](C:/Users/jed/FSmode/src/main/resources/fabric.mod.json)

## 当前技能机制

当前技能逻辑统一由服务器每 tick 维护。

### 被动技能：永久跳跃提升

当前有两个等级：

- `永久跳跃提升 I` 对应游戏内 `Jump Boost II`
- `永久跳跃提升 II` 对应游戏内 `Jump Boost III`

实现方式：

- `SkillManager.tick()` 每 tick 遍历在线玩家
- 如果玩家拥有对应跳跃技能，则持续补发对应等级的 `Jump Boost`
- 如果玩家处于 `NONE` 状态，则移除这类被动跳跃效果

### 事件触发技能：肾上腺素

`肾上腺素` 也在 `SkillManager.tick()` 中检查，但行为不是常驻补发：

- 仅当玩家当前技能是 `ADRENALINE` 时参与检查
- 当玩家生命值低于等于 `4` 点时触发，也就是 `2` 颗心及以下
- 触发后持续 `60` 秒
- 提供 `Resistance III`、`Speed II`、`Strength II`、`Jump Boost II`
- 单次触发后进入 `10` 分钟冷却
- 冷却数据当前保存在服务端内存 `Map<UUID, Long>` 中
- 玩家真正死亡后，会清除此技能附加的临时状态效果
- 触发成功后会通过公用提示工具提示当前已激活技能

### 事件触发技能：神佑

`神佑` 不是每 tick 检测，而是在玩家真正死亡前拦截死亡流程：

- 仅当玩家当前技能是 `DIVINE_PROTECTION` 时参与检查
- 玩家将要死亡时中断死亡
- 触发后将玩家生命值恢复到 `1`
- 清除当前状态效果并清除着火
- 优先传送到玩家个人重生点
- 如果个人重生点不存在或不可用，则回到世界出生点
- 单次触发后进入 `30` 分钟冷却
- 冷却数据当前保存在服务端内存 `Map<UUID, Long>` 中

实现说明：

- 触发入口位于服务端 mixin：[ServerPlayerMixin.java](C:/Users/jed/FSmode/src/main/java/com/example/mixin/ServerPlayerMixin.java)
- 具体冷却与传送逻辑位于 [SkillManager.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillManager.java)

### 主动释放技能：狂暴

`狂暴` 通过默认按键 `G` 主动释放，客户端会向服务端发送一次技能激活请求：

- 仅当玩家当前技能是 `BERSERK` 时可以成功释放
- 激活后持续 `60` 秒
- 提供 `Strength II`、`Resistance I`
- 结束后附加 `Weakness I` `60` 秒
- 同时附加 `Slowness I`、`Mining Fatigue I` 各 `15` 秒
- 使用后进入 `5` 分钟冷却
- 玩家真正死亡后，会清除狂暴持续状态与狂暴后遗症，但保留冷却
- 如果冷却未结束，服务端会通过公用提示工具返回剩余秒数
- 激活成功时也会通过公用提示工具提示当前已激活技能

### 主动释放技能：嗜血

`嗜血` 也通过默认按键 `G` 主动释放，和狂暴共用同一个客户端按键与 C2S 激活请求：

- 仅当玩家当前技能是 `BLOODLUST` 时可以成功释放
- 激活后持续 `60` 秒
- 使用后进入 `2` 分钟冷却
- 激活瞬间就会先扣除 `1` 点生命值
- 激活期间每 `3` 秒额外扣除 `1` 点生命值
- 激活期间玩家造成的实际伤害会回复自身一半生命值
- 玩家真正死亡后，会清除嗜血的激活中状态与后续自伤节奏，但保留冷却
- 如果冷却未结束，服务端会通过公用提示工具返回剩余秒数
- 激活成功时也会通过公用提示工具提示当前已激活技能

实现说明：

- 技能持续时间、冷却和自伤节奏都由 `SkillManager.tick()` 维护
- 吸血效果通过 [LivingEntityMixin.java](C:/Users/jed/FSmode/src/main/java/com/example/mixin/LivingEntityMixin.java) 在目标实体实际受伤后结算
- 当前吸血数值直接使用目标最终受到的实际伤害，而不是武器面板伤害

当前实现分层：

- 常驻被动与肾上腺素仍由服务器 tick 维护
- 狂暴和嗜血通过客户端按键 + 服务端校验触发
- 神佑通过 mixin 在死亡点直接拦截
- 玩家真正死亡后，也通过 `ServerPlayerMixin` 通知 `SkillManager` 清理临时技能状态

后续如果技能种类增多，需要注意：

- 每 tick 全量遍历的成本会增加
- 某些效果更适合用 attribute modifier 而不是药水效果
- 主动技能冷却和状态不应长期继续堆在同一个管理类里
- 主动技能按键、客户端提示和服务端校验会逐步增加网络层复杂度
- 直接修改死亡流程的技能需要更谨慎地评估与其他模组的兼容性

## 新增一个技能的推荐流程

### 新增被动技能

1. 在 [SkillType.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillType.java) 中加入新的枚举值
2. 在 [SkillManager.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillManager.java) 中补充该技能的同步逻辑
3. 在语言文件中加入技能名和技能书文本
4. 如需调试命令，在 [SkillCommands.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillCommands.java) 中添加对应命令
5. 运行 `./gradlew.bat build` 验证

### 新增主动技能

当前项目已经有 `狂暴`、`嗜血` 两个主动技能示例，但不建议继续把更多主动技能直接塞进 `SkillManager`。更合理的下一步是拆出新的模块，例如：

- `ActiveSkillManager`
- `SkillCooldownManager`
- `SkillCastContext`

原因：

- 主动技能通常需要冷却、输入事件、服务器校验、客户端反馈
- 这些逻辑和当前被动技能常驻同步不是一类问题
- 当前 `SkillManager` 已经同时承担被动同步、主动技能状态、冷却和部分数值逻辑，后续会很快变乱
- 当前狂暴和嗜血已经共用按键与网络包，这部分后续更适合单独拆层

## 后续开发建议

### 短期建议

- 把 `modid` 改成正式模组 id
- 把包名 `com.example` 改成正式包名
- 将命令改为更通用的技能参数形式

### 中期建议

- 将技能数据从实体 tag 迁移到更明确的数据结构
- 加入技能分类：主动 / 被动
- 加入技能获取方式，例如 GUI、任务、掉落、升级
- 将主动技能冷却改为可持久化并补充同步网络包

### 长期建议

- 技能树或职业系统
- 技能等级和升级
- 存档兼容和数据迁移
- 服务端配置化技能参数

## 已知问题与注意事项

- 当前 README 中的路径和代码一致，但 IDE 标签页里如果还显示旧的 `ExampleMod.java`，那是旧缓存，不是当前真实文件
- 当前 `modid.mixins.json` 已用于神佑的死亡拦截和嗜血的吸血结算
- `com.example` 和 `modid` 仍然是模板遗留，建议尽早改掉，避免后续资源路径和网络包命名混乱
- 联机时必须保证服务端与所有客户端都安装相同版本；如果只有房主或只有服务端安装，不能视为受支持用法

## 已踩坑记录

### 1. 官方映射不是 Yarn 命名

这个项目当前使用的是 Mojang 官方映射，不是 Yarn。

直接影响：

- 很多类名和方法名不能按常见 Fabric 教程里的 Yarn 名字写
- 例如玩家、命令、文本、药水效果等 API 名称都不同

已经踩过的具体差异：

- `ServerPlayerEntity` 实际应为 `ServerPlayer`
- `Text` 实际应为 `Component`
- `StatusEffectInstance` / `StatusEffects` 实际应为 `MobEffectInstance` / `MobEffects`
- `CommandManager.literal` 风格需要改成 `Commands.literal`
- `EntityArgumentType` 实际使用 `EntityArgument`

开发建议：

- 写新功能前先确认当前工程用的是哪套映射
- 不确定时直接以本项目现有代码为准，不要照搬 Yarn 示例

### 2. 某些 Fabric 事件导入包和记忆中的位置不同

已经踩过：

- `ServerPlayConnectionEvents` 不能从 `event.lifecycle.v1` 导入
- 当前正确导入位置是 `net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents`

开发建议：

- 如果编译时报“找不到符号”，优先怀疑导入包变了，而不是逻辑写错

### 3. 1.21.11 下自定义 Item 需要先设置物品 id

这是本项目里最关键的一次运行时坑。

现象：

- `./gradlew runClient` 启动崩溃
- 报错：`NullPointerException: Item id not set`

原因：

- 在 1.21.11 这套物品构造逻辑里，自定义 `Item` 在构造时就会依赖 `Item.Properties` 中的 id
- 仅仅在 `Registry.register(...)` 里传 id 不够

当前正确写法见 [ModItems.java](C:/Users/jed/FSmode/src/main/java/com/example/item/ModItems.java)：

- 先创建 `Identifier itemId`
- 再在 `new Item.Properties()` 上调用
- `.setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), itemId))`

结论：

- 以后新增自定义物品时，优先沿用当前 `ModItems` 的注册写法
- 不要省略 `setId(...)`

### 4. `runClient` 能暴露出 `build` 不会报的错误

已经踩过：

- 技能书代码能 `build` 成功
- 但在 `runClient` 启动注册阶段才因为 `Item id not set` 崩溃

开发建议：

- 新增物品、方块、网络包、资源模型后，不要只跑 `build`
- 至少补一次 `./gradlew.bat runClient`

### 5. 旧模板文件名和 IDE 标签页可能不同步

已经踩过：

- 实际主入口已经改成 `SkillMod.java`
- 但 IDE 里可能还留着旧标签 `ExampleMod.java`

开发建议：

- 以磁盘中的真实文件为准
- 如果 IDE 仍显示旧文件名，刷新项目或关闭旧标签页即可

### 6. 当前技能系统是“最小可用”，不是最终架构

已经明确的现状：

- 技能数据靠玩家 tag 保存
- 被动技能和主动技能触发都靠服务器 tick 维护
- 神佑通过 mixin 在死亡时拦截
- 嗜血通过 `LivingEntityMixin` 在伤害结算后做吸血处理
- 肾上腺素、狂暴、嗜血、神佑冷却都靠内存 `Map` 保存
- 狂暴和嗜血通过客户端按键 + C2S 数据包触发
- 技能书已注入到下界要塞与下界堡垒战利品表
- 命令还是按单技能子命令写法组织

这套方案适合当前阶段，但后续扩展时要注意：

- 技能一多，tick 维护逻辑会变重
- 主动技能继续塞进 `SkillManager` 会很快变乱
- 服务器重启后，主动技能冷却不会保留
- 命令也需要改成更通用的参数式结构

结论：

- 当前实现优先保证“先跑起来”
- 后续进入多技能、多数据、多交互阶段时，要尽早拆层

## 构建

在项目根目录执行：

```powershell
./gradlew.bat build
```

当前文档对应的实现已经通过构建。
