# 元素汇流：API 接入

简体中文 | [English](API.en.md)

本库提供元素、附着状态、伤害结算和反应效果。武器、技能、装备和反应解锁条件由接入模组决定。调用时可以逐次指定普通、月曜或星烁模式，没有全局环境开关。

本文中的代码片段假定已有 `LivingEntity target` 和攻击来源 `Entity attacker`，并且正在服务端执行。数值和机制详见 [MECHANICS.md](MECHANICS.md)。

## 添加依赖

当前构建面向 Minecraft 1.21.1、NeoForge 21.1.265 和 Java 21。接入工程应使用兼容的游戏、加载器和 Java 版本。

可以将构建出的 JAR 放入接入工程的 `libs` 目录，并在该工程的 `build.gradle` 中添加本地依赖：

```groovy
dependencies {
    implementation files('libs/elemental_conflux-1.0.0-mc1.21.1-neoforge.jar')
}
```

在接入模组的 `META-INF/neoforge.mods.toml` 中声明必需依赖。把 `yourmod` 换成自己的模组 ID；下面的版本范围对应当前构建：

```toml
[[dependencies.yourmod]]
modId="elemental_conflux"
type="required"
versionRange="[1.0.0-mc1.21.1-neoforge]"
ordering="AFTER"
side="BOTH"
```

实际游戏和多人服务器也需要安装本库；客户端与服务端均需安装。当前文档不依赖远程 Maven 仓库，发布时应随接入说明提供本库的下载来源和兼容版本。

## 选择调用入口

- `ElementAuras.apply`：给目标施加元素，按已有附着自动反应，适合剑命中后附雷。
- `ElementalDamage.hitWithElement`：一次完整元素攻击，负责伤害、附着与反应，并返回详细结果。
- `ElementReactions.trigger`：显式执行指定反应，适合由技能直接产生反应效果。

常用类型的导入：

```java
import com.chinaex123.elemental_conflux.api.ElementAttachment;
import com.chinaex123.elemental_conflux.api.ElementAuras;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.ElementReactions;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.api.HitResult;
import com.chinaex123.elemental_conflux.api.ReactionMode;
import com.chinaex123.elemental_conflux.api.ReactionRequest;
import com.chinaex123.elemental_conflux.api.ReactionResult;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
```

调用元素 getter 时，元素注册表应已完成初始化；在正常游戏事件或技能逻辑中调用即可，不要在静态字段初始化阶段缓存 `Elements.electro()` 等结果。

## 剑命中后附雷

在调用方已经确认是自己的武器、普通物理攻击成功命中后，调用附着入口：

```java
boolean applied = ElementAuras.apply(
    target,
    Elements.electro(),
    ElementAttachment.WEAK,
    1.0F,
    attacker,
    "yourmod:lightning_sword",
    ReactionMode.NORMAL
);
```

这次剑伤仍是原来的物理攻击。调用会尝试附雷，并根据目标已有元素触发超载、感电、超导等反应；不会额外追加一笔普通雷元素直伤。

这里的 `1.0F` 是兼容接口中的触发伤害输入，不会把固定反应基数改成 1，也不会自行追加 1 点伤害。剧变伤害使用本库统一的反应基数。

返回的 `applied` 表示附着是否通过。被 ICD 拦截时为 `false`，不能据此判断原剑伤是否命中。

需要知道附着触发了哪种反应时，可以使用详细附着入口：

```java
ElementAuras.ApplyResult application = ElementAuras.applyResult(
    target,
    Elements.electro(),
    ElementAttachment.WEAK,
    1.0F,
    attacker,
    "yourmod:lightning_sword",
    ReactionMode.NORMAL
);
```

`application.applied()` 表示是否通过附着，`reaction()` 是本次反应或 `null`，`amplifyingMultiplier()` 是蒸发、融化的基础倍率，尚未包含精通等乘区。这个入口同样不会追加普通本体伤害。

攻击完成后再附着，不能回头修改已经结算的剑伤。蒸发、融化和激化需要参与本次攻击的伤害计算时，应使用下面的完整攻击入口。

## 把本次攻击作为元素伤害结算

```java
HitResult result = ElementalDamage.hitWithElement(
    target,
    Elements.electro(),
    6.0F,
    ElementAttachment.WEAK,
    attacker,
    "yourmod:lightning_sword",
    ReactionMode.NORMAL
);
```

`6.0F` 是本次攻击的基础伤害。本库为它计算增伤、暴击、抗性、防御倍率，以及本次发生的增幅或激化，再进入 Minecraft 受伤流程。

这个方法会自己造成攻击伤害。若用于将剑伤替换为雷伤，应在原攻击扣血之前接管并替换原伤害，不要在原剑伤已经结算后再补一次相同数值的元素攻击。也不要先将伤害设为 0 后继续依赖攻击完成事件来执行替换。

详细返回值 `HitResult` 的含义：

- `applied()`：本次附着是否通过；附着失败时，攻击本身仍可能造成伤害。
- `reaction()`：本次自动解析的反应，没有反应时为 `null`。
- `calculatedDamage()`：本库计算后、MC 后续减伤前的本体攻击数值，不包含范围反应命中的其他目标或后续持续伤害。
- `hurt()`：MC 的 `hurt` 调用是否接受本次攻击，不等于目标实际损失了相同数值的生命。

原有 `hurtWithElement` 方法继续可用，其布尔返回值仍表示 `applied()`。未指定模式的旧重载默认使用 `ReactionMode.NORMAL`。

低层 `ElementalDamage.hurt` 用于提交已经计算好的元素伤害，不负责附着和完整攻击公式。一般武器或技能应使用 `hitWithElement`。

## 为一次调用选择月曜或星烁

模式参数只作用于本次附着或攻击，不修改全局开关，也不限制时间或维度。

- `NORMAL`：普通反应。
- `LUNAR`：符合组合时转换为月感电、月绽放、月结晶；其他反应按普通规则处理。
- `STELLAR`：冰底风触发星扩散，冰雷相遇触发星超导；其他反应按普通规则处理。

例如，目标已经有水附着时，让本次雷攻击触发月感电：

```java
HitResult lunarHit = ElementalDamage.hitWithElement(
    target,
    Elements.electro(),
    6.0F,
    ElementAttachment.WEAK,
    attacker,
    "yourmod:lunar_skill",
    ReactionMode.LUNAR
);
```

目标已经有冰附着时，让本次风攻击触发星扩散：

```java
HitResult stellarHit = ElementalDamage.hitWithElement(
    target,
    Elements.anemo(),
    6.0F,
    ElementAttachment.WEAK,
    attacker,
    "yourmod:stellar_skill",
    ReactionMode.STELLAR
);
```

单纯附着同样可以传入模式，无需通过伤害接口启用特殊反应。模式会选择满足条件的反应，不会在缺少配对元素时凭空生成它。

已经建立的持续反应会继续执行自己的状态规则，不会因为之后一次普通调用而自动降级。普通感电状态被 `LUNAR` 模式的水或雷刷新时，可以升级为月感电，保留两侧元素量、衰减和来源，并生成雷暴云。模式选择不要求来源必须为玩家；`source` 为 `null` 时也可以显式选择。

当前水雷共存、不同来源归属和复合反应的实现边界见机制文档。

## 直接执行指定反应

自然反应入口适合“施加元素，让库判断会发生什么”。`ElementReactions.trigger` 则用于调用方已经决定反应类型的场景。

```java
ReactionResult reaction = ElementReactions.trigger(
    target,
    ElementReaction.OVERLOADED,
    attacker
);
```

也可以明确指定方向、元素量和本体基础伤害：

```java
ReactionRequest request = ReactionRequest.builder(ElementReaction.VAPORIZE)
    .incoming(Elements.hydro())
    .aura(Elements.pyro())
    .attachment(ElementAttachment.WEAK)
    .auraAttachment(ElementAttachment.STRONG)
    .baseDamage(6.0F)
    .source(attacker)
    .build();

ReactionResult reaction = ElementReactions.trigger(target, request);
```

`incoming` 是触发元素，`aura` 是用于本次反应的已有元素材料。`attachment` 和 `auraAttachment` 分别描述两侧的档位。它们作为本次显式请求提供的反应材料使用，不要求事先给目标连续施加两个元素。

两侧档位默认都是弱附着，`baseDamage` 默认 1。蒸发默认水打火，融化默认火打冰；需要反向倍率时应明确指定两个元素。月曜、星烁通过请求中的具体反应类型选择，不需要再传模式。

`.source(attacker)` 指定触发方，未额外设置时也作为模拟底元素的来源；可以通过 `.auraSource(otherEntity)` 指定另一来源，例如为月感电提供两名贡献者。

**直接触发是强制执行入口。** 请求通过验证后，会替换目标原来的普通附着、持续反应状态和冰壳，再按请求建立反应所需状态；不会按自然反应比例保留目标原有附着，也不检查或修改自然附着的 ICD 计数。因此不要用它替代每次普通武器命中的附着逻辑。

显式入口覆盖 `ElementReaction` 中的反应类型，包括普通反应、月曜反应、星烁反应和碎冰：

- 蒸发、融化、超激化、蔓激化：包含一次 `baseDamage` 本体攻击，并应用相应增幅或激化。
- 感电、月感电、燃烧、原激化、冻结：建立完整状态，后续持续伤害或实体行为继续由本库更新。
- 绽放、月绽放：生成草原核，并执行相应的后续机制。
- 超绽放、烈绽放：直接在目标附近执行对应爆炸，不要求已有草原核，不占用草原核数量上限。显式超绽放不会模拟草原核的寻敌飞行。
- 扩散、结晶和其他反应：执行对应伤害、状态或实体效果；不会另外追加一次普通本体攻击。

自然玩法中，超绽放和烈绽放仍通过命中草原核触发。对已经存在的草原核，可以调用 `core.reactWithElement(Elements.electro(), attacker)` 或传入火元素，保留自然的核心转化与寻敌行为。

普通扩散和结晶需要确定被扩散、结晶的元素，推荐始终明确提供 `.aura(...)`。未提供时只能从目标当前普通附着推导，库不会猜测元素颜色。

请求构建时，负数、NaN 或无穷的 `baseDamage` 会抛出 `IllegalArgumentException`；必要参数为 `null` 会抛出 `NullPointerException`。`baseDamage = 0` 允许，激化可以只造成加值，增幅则没有本体伤害。无法匹配指定反应的元素方向会在触发时返回 `INVALID_REQUEST`，验证失败不会先清空目标状态。

`ReactionResult` 用来判断请求是否执行：

- `executed()`：请求是否通过验证并执行。
- `status()`：`EXECUTED`、`CLIENT_SIDE`、`INVALID_REQUEST` 或 `INVALID_TARGET`。
- `reaction()`：请求的反应类型。
- `hitResult()`：有本体攻击时提供其详细结果，其他反应为 `null`。执行成功不代表目标一定受到伤害，例如冻结本身无伤害，结晶只产生晶片。

## 附着冷却与持续区域

ICD 按目标、来源 UUID、元素和附着组隔离。同来源的不同技能应使用稳定、不同的组名，例如 `yourmod:sword_normal` 和 `yourmod:skill`。同一种攻击的连续命中应复用同一组名，不要每次生成新组名绕过冷却。

持续区域使用 `ElementAuras.applyOverTime`，按时间冷却，不把每 tick 视为一次命中。模式与来源同样可以传入：

```java
ElementAuras.applyOverTime(
    target,
    Elements.hydro(),
    ElementAttachment.WEAK,
    attacker,
    "yourmod:water_field",
    ReactionMode.LUNAR
);
```

来源实体用于归属、精通和相关属性计算；无来源的环境调用可以传 `null`，对应属性按默认规则处理。

## 草露与辉映消耗

草露和辉映是来源生物身上的资源。技能应在服务端先调用消耗方法，并只在返回 `true` 时执行需要该资源的后续逻辑：

```java
import com.chinaex123.elemental_conflux.common.attachment.LunarBloomDew;
import com.chinaex123.elemental_conflux.common.attachment.StellarRadiance;

boolean consumedDew = LunarBloomDew.consumeDew(player, 1);
boolean consumedRadiance = StellarRadiance.consume(player);
```

上面是两个独立的调用示例，按技能所需选择其一。草露按指定数量扣除，数量不足返回 `false`，成功后自动同步玩家显示；辉映一次消耗整份当前有效状态，没有状态或已经过期返回 `false`。这两个方法只消费资源，具体技能效果由调用方实现。

两种资源均随实体存档保存。草露保存数量、恢复状态、发放进度及月绽放待发效果，辉映保存类型及剩余 tick；退出重进后恢复并初始同步给玩家本人，离线期间暂停计时。未启用死亡保留，玩家死亡后资源和待发效果仍按默认附件规则清空。

元素法杖在月曜模式按 `V` 时调用 `LunarBloomDew.prepareBloom(player)`：扣除 1 枚草露并准备一次月绽放攻击，已有待发效果或草露不足时返回 `false`，不会重复扣费。下一次法杖右键施法时，对所选单体或范围内的生物以基础值 `1` 调用 `LunarDamage.bloomDamage`，使用月绽放专用伤害替换普通元素攻击；无需草水附着，不额外附着、不生成草原核，也不触发草露恢复。同次施法共享一次待发效果，至少一个生物接受伤害后才调用一次 `LunarBloomDew.consumePreparedBloom(player)` 清除。

待发效果属于玩家，切换元素、模式或法杖及退出重进均保留；没有有效生物命中、禁止 PvP 或所有目标拒绝伤害时也会保留。草露 HUD 会显示“月绽放待发”，即使草露数量已经为 0。上述准备和使用是法杖实现的攻击流程，基础 `consumeDew` 接口仍只扣资源。

星烁模式的 `V` 仍只演示消耗当前辉映，普通模式不消耗资源，也不会在当前模式没有资源时改扣另一种资源。

法杖按 `G` 可打开范围轮盘，选择默认单个生物或 3×3、5×5、7×7 范围；松键保持打开，鼠标或滚轮选择，点击、Enter 或再次按 `G` 确认，Esc 取消。范围独立保存在每根法杖上，以准星命中的实体或方块为中心，并遵守视线和 PvP 检查。这是演示物品的施法设置，不改变上述库接口的目标或范围规则。

## 服务端与事件接入

所有改变附着、伤害或反应状态的调用都应在服务端执行；客户端负责显示同步后的图标和效果。网络请求应进入服务端游戏线程后再调用。

在命中或受伤事件里接入时，应先检查自己的物品、攻击类型和有效命中。只想给剑攻击附雷时，应筛选普通近战来源，不要让本库产生的超载、感电等反应伤害再次进入同一个“附雷”处理，否则可能重复触发或递归。

不要对同一击同时使用“攻击完成后附着”和“完整元素攻击”两条路径，也不要在多个事件阶段对同一击重复调用。

查询与清理可使用 `ElementAuras.getElements`、`ElementAuras.getGauge`、`ElementReactions.getState`、`ElementReactions.getStateRemainingTicks` 和 `ElementReactions.clearState`。`ReactionMechanics` 与各个具体反应类属于内部实现，接入代码应优先使用本文的公共入口。
