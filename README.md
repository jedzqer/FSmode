# Skill Mod

这是一个基于 Fabric `1.21.11` 的技能模组，目标是为玩家提供永久技能系统。当前已经完成被动技能的最小实现，并支持通过技能书切换技能。

## 当前状态

- 已实现唯一技能限制：同一玩家同时只能拥有一个技能
- 已实现被动技能：`永久跳跃提升`
- 已实现技能书系统：每个技能对应一本技能书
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
- 主动技能冷却、等级、技能树等复杂数据暂未支持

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

- `modid:permanent_jump_boost_skill_book`

## 当前命令

命令注册位置：[SkillCommands.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillCommands.java)

可用命令：

- `/skill set_jump_boost <targets>`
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
- 注册调试命令
- 在服务器 tick 中同步被动技能效果
- 在玩家加入时重新同步技能效果

### 技能相关

- [SkillType.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillType.java)
  定义技能枚举、技能 id、tag、显示名、技能书物品 id
- [SkillManager.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillManager.java)
  负责技能读取、设置、清理和被动效果同步
- [SkillCommands.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillCommands.java)
  负责开发期命令

### 物品相关

- [SkillBookItem.java](C:/Users/jed/FSmode/src/main/java/com/example/item/SkillBookItem.java)
  负责技能书右键使用逻辑
- [ModItems.java](C:/Users/jed/FSmode/src/main/java/com/example/item/ModItems.java)
  负责注册所有技能书，并加入创造标签页

### 资源文件

- 英文语言文件：[en_us.json](C:/Users/jed/FSmode/src/main/resources/assets/modid/lang/en_us.json)
- 中文语言文件：[zh_cn.json](C:/Users/jed/FSmode/src/main/resources/assets/modid/lang/zh_cn.json)
- 模组入口配置：[fabric.mod.json](C:/Users/jed/FSmode/src/main/resources/fabric.mod.json)

## 当前被动技能机制

当前被动技能通过服务器每 tick 维护效果。

以“永久跳跃提升”为例：

- `SkillManager.tick()` 每 tick 遍历在线玩家
- 如果玩家拥有 `PERMANENT_JUMP_BOOST`
- 则持续补发 `Jump Boost I`
- 如果玩家没有该技能，则移除对应效果

这样做的原因：

- 简单稳定
- 不依赖复杂 attribute/mixin 注入
- 适合当前仅有少量被动技能的阶段

后续如果被动技能种类增多，需要注意：

- 每 tick 全量遍历的成本会增加
- 某些效果更适合用 attribute modifier 而不是药水效果
- 某些技能需要事件触发，而不是 tick 常驻维护

## 新增一个技能的推荐流程

### 新增被动技能

1. 在 [SkillType.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillType.java) 中加入新的枚举值
2. 在 [SkillManager.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillManager.java) 中补充该技能的同步逻辑
3. 在语言文件中加入技能名和技能书文本
4. 如需调试命令，在 [SkillCommands.java](C:/Users/jed/FSmode/src/main/java/com/example/skill/SkillCommands.java) 中添加对应命令
5. 运行 `./gradlew.bat build` 验证

### 新增主动技能

推荐先不要直接塞进 `SkillManager`，而是先拆出新的模块，例如：

- `ActiveSkillManager`
- `SkillCooldownManager`
- `SkillCastContext`

原因：

- 主动技能通常需要冷却、输入事件、服务器校验、客户端反馈
- 这些逻辑和当前被动技能常驻同步不是一类问题

## 后续开发建议

### 短期建议

- 把 `modid` 改成正式模组 id
- 把包名 `com.example` 改成正式包名
- 为技能书添加配方和战利品来源
- 将命令改为更通用的技能参数形式

### 中期建议

- 将技能数据从实体 tag 迁移到更明确的数据结构
- 加入技能分类：主动 / 被动
- 加入技能获取方式，例如 GUI、任务、掉落、升级
- 加入技能冷却和同步网络包

### 长期建议

- 技能树或职业系统
- 技能等级和升级
- 存档兼容和数据迁移
- 服务端配置化技能参数

## 已知问题与注意事项

- 当前 README 中的路径和代码一致，但 IDE 标签页里如果还显示旧的 `ExampleMod.java`，那是旧缓存，不是当前真实文件
- 当前 `modid.mixins.json` 基本为空，后续只有在确实需要修改原版行为时再引入 mixin
- `com.example` 和 `modid` 仍然是模板遗留，建议尽早改掉，避免后续资源路径和网络包命名混乱

## 构建

在项目根目录执行：

```powershell
./gradlew.bat build
```

当前文档对应的实现已经通过构建。
