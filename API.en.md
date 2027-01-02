# Elemental Conflux: API Integration

[简体中文](API.md) | English

This library provides elements, aura states, damage calculation, and reaction effects. The integrating mod decides how weapons, skills, equipment, and reaction unlock requirements work. Each call can specify Normal, Lunar, or Stellar mode; there is no global environment switch.

The examples below assume that `LivingEntity target` and the attack source `Entity attacker` already exist, and that the code runs on the server. See [Mechanics and Values](MECHANICS.en.md) for formulas and mechanics.

## Adding the Dependency

The current build targets Minecraft 1.21.1, NeoForge 21.1.265, and Java 21. Your project should use compatible game, loader, and Java versions.

You can place the built JAR in your project's `libs` directory and add a local dependency in its `build.gradle`:

```groovy
dependencies {
    implementation files('libs/elemental_conflux-1.0.0-mc1.21.1-neoforge.jar')
}
```

Declare the required dependency in your mod's `META-INF/neoforge.mods.toml`. Replace `yourmod` with your own mod ID; the following version range matches the current build:

```toml
[[dependencies.yourmod]]
modId="elemental_conflux"
type="required"
versionRange="[1.0.0-mc1.21.1-neoforge]"
ordering="AFTER"
side="BOTH"
```

The library must also be installed in the actual game and on multiplayer servers, on both the client and server. These instructions do not rely on a remote Maven repository. When releasing your mod, include a download source and compatible versions for this library in your setup instructions.

## Choosing an Entry Point

- `ElementAuras.apply`: applies an element to the target and automatically reacts with its existing aura. Suitable for applying Electro after a sword hit.
- `ElementalDamage.hitWithElement`: performs a complete elemental attack, handling damage, element application, and reactions, and returns detailed results.
- `ElementReactions.trigger`: explicitly executes a specified reaction. Suitable for skills that directly produce reaction effects.

Common imports:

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

The element registry must have finished initialization before you call an element getter. Calls from normal game events or skill logic are fine; do not cache results such as `Elements.electro()` during static field initialization.

## Applying Electro After a Sword Hit

After your code has confirmed that this is your weapon and that its normal physical attack hit successfully, call the element application entry point:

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

The sword hit remains the original physical attack. This call attempts to apply Electro and triggers reactions such as Overloaded, Electro-Charged, or Superconduct according to the target's existing elements. It does not add a separate instance of ordinary direct Electro damage.

The `1.0F` here is the triggering damage input retained by the compatibility interface. It does not change the fixed reaction base to 1 or deal an extra 1 point of damage by itself. Transformative damage uses the library's shared reaction base.

The returned `applied` indicates whether element application passed. It is `false` when blocked by ICD and does not tell you whether the original sword hit landed.

To find out which reaction the application triggered, use the detailed application entry point:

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

`application.applied()` indicates whether element application passed. `reaction()` is the resulting reaction or `null`. `amplifyingMultiplier()` is the base Vaporize or Melt multiplier, before Elemental Mastery and other factors. This entry point does not add ordinary attack damage either.

Applying an element after an attack has finished cannot retroactively change sword damage that has already been resolved. If Vaporize, Melt, or an additive reaction needs to participate in the damage calculation for that attack, use the complete attack entry point below.

## Resolving an Attack as Elemental Damage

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

`6.0F` is the base damage of this attack. The library calculates damage bonuses, critical hits, resistance, the defense multiplier, and any amplifying or additive reaction triggered by this hit, then passes the result into Minecraft's damage pipeline.

This method deals the attack damage itself. To replace sword damage with Electro damage, take over and replace the original damage before it reduces health. Do not add another elemental attack of the same value after the original sword damage has already been resolved. Also, do not set the damage to 0 and then continue to rely on an attack completion event to perform the replacement.

The detailed `HitResult` contains:

- `applied()`: whether element application passed. The attack itself may still deal damage even if application failed.
- `reaction()`: the reaction automatically resolved for this hit, or `null` if there was none.
- `calculatedDamage()`: the attack damage calculated by this library, before Minecraft's subsequent damage reduction. It excludes other targets hit by area reactions and later damage over time.
- `hurt()`: whether Minecraft's `hurt` call accepted this attack. This does not mean that the target lost exactly that amount of health.

The existing `hurtWithElement` methods remain available, and their boolean return value still means `applied()`. Older overloads without a mode parameter default to `ReactionMode.NORMAL`.

The lower-level `ElementalDamage.hurt` submits elemental damage that has already been calculated. It does not handle element application or the complete attack formula. Ordinary weapons and skills should use `hitWithElement`.

## Selecting Lunar or Stellar Mode for a Call

The mode parameter applies only to the current application or attack. It does not change a global switch and has no time or dimension restrictions.

- `NORMAL`: normal reactions.
- `LUNAR`: converts matching combinations to Lunar Charged, Lunar Bloom, or Lunar Crystallize. Other reactions follow normal rules.
- `STELLAR`: Anemo applied to a Cryo aura triggers Stellar Swirl, and Cryo meeting Electro triggers Stellar Conduct. Other reactions follow normal rules.

For example, if the target already has a Hydro aura, this Electro attack can trigger Lunar Charged:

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

If the target already has a Cryo aura, this Anemo attack can trigger Stellar Swirl:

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

Element application without damage can also take a mode parameter; special reactions do not require using the damage interface. The mode selects an eligible reaction and does not create one when the required paired element is absent.

An established ongoing reaction continues to follow its own state rules and is not automatically downgraded by a later Normal-mode call. Refreshing ordinary Electro-Charged with Hydro or Electro in `LUNAR` mode can upgrade it to Lunar Charged, preserving both elements' gauges, decay, and sources, and spawning a Lunar Storm Cloud. Mode selection does not require the source to be a player; a mode can also be explicitly selected when `source` is `null`.

See the mechanics document for current limitations of Hydro/Electro coexistence, attribution to different sources, and compound reactions.

## Directly Executing a Specified Reaction

The natural reaction entry points are for applying an element and letting the library decide what happens. Use `ElementReactions.trigger` when the caller has already chosen the reaction type.

```java
ReactionResult reaction = ElementReactions.trigger(
    target,
    ElementReaction.OVERLOADED,
    attacker
);
```

You can also explicitly specify the element direction, gauges, and base attack damage:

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

`incoming` is the triggering element, and `aura` is the aura element supplied for this reaction. `attachment` and `auraAttachment` describe the respective gauge tiers. These are reaction materials provided by the explicit request; you do not need to apply the two elements to the target in sequence beforehand.

Both gauge tiers default to Weak, and `baseDamage` defaults to 1. Vaporize defaults to Hydro applied to Pyro; Melt defaults to Pyro applied to Cryo. Explicitly specify both elements if you need the reverse multiplier. Select Lunar and Stellar reactions through the specific reaction type in the request; no separate mode parameter is needed.

`.source(attacker)` specifies the triggering entity and, unless separately set, also serves as the source of the simulated aura. Use `.auraSource(otherEntity)` to specify a different aura source, for example to provide two contributors for Lunar Charged.

**Direct triggering forcibly executes the reaction.** Once the request passes validation, it replaces the target's existing ordinary aura, ongoing reaction state, and ice shell, then establishes the states required by the request. It does not preserve existing aura according to natural reaction consumption ratios, and it neither checks nor changes natural element application ICD counters. Do not use it to replace the element application logic for every ordinary weapon hit.

The explicit entry point covers the reaction types in `ElementReaction`, including normal reactions, Lunar reactions, Stellar reactions, and Shattered:

- Vaporize, Melt, Aggravate, and Spread: include one attack using `baseDamage` and apply the corresponding amplifying or additive reaction.
- Electro-Charged, Lunar Charged, Burning, Quicken, and Frozen: establish the full state. The library continues to update subsequent damage over time or entity behavior.
- Bloom and Lunar Bloom: spawn a Dendro Core and run the corresponding follow-up mechanics.
- Hyperbloom and Burgeon: directly create the corresponding explosion near the target. They do not require an existing Dendro Core and do not count toward the Dendro Core limit. Explicit Hyperbloom does not simulate a core's homing flight.
- Swirl, Crystallize, and other reactions: execute their corresponding damage, state, or entity effects without adding another ordinary attack.

In natural gameplay, Hyperbloom and Burgeon are still triggered by hitting a Dendro Core. For an existing core, call `core.reactWithElement(Elements.electro(), attacker)` or pass Pyro to preserve the natural core transformation and homing behavior.

Ordinary Swirl and Crystallize need to know which element is being swirled or crystallized. Always explicitly providing `.aura(...)` is recommended. If omitted, it can only be inferred from the target's current ordinary aura; the library does not guess an element color.

When building a request, a negative, NaN, or infinite `baseDamage` throws `IllegalArgumentException`; a required parameter set to `null` throws `NullPointerException`. `baseDamage = 0` is allowed: additive reactions can deal only their additive damage, while amplifying reactions have no underlying attack damage to amplify. An element direction that does not match the specified reaction returns `INVALID_REQUEST` when triggered. Failed validation does not clear the target's state first.

Use `ReactionResult` to determine whether the request was executed:

- `executed()`: whether the request passed validation and was executed.
- `status()`: `EXECUTED`, `CLIENT_SIDE`, `INVALID_REQUEST`, or `INVALID_TARGET`.
- `reaction()`: the requested reaction type.
- `hitResult()`: detailed results when the reaction includes an attack; `null` for other reactions. Successful execution does not guarantee that the target took damage. For example, Frozen itself deals no damage, and Crystallize only produces a shard.

## Application Cooldown and Persistent Areas

ICD is tracked separately by target, source UUID, element, and application group. Different skills from the same source should use distinct, stable group names, such as `yourmod:sword_normal` and `yourmod:skill`. Consecutive hits of the same attack should reuse the same group name; do not generate a new group on every hit to bypass the cooldown.

For persistent areas, use `ElementAuras.applyOverTime`, which uses a time-based cooldown instead of counting every tick as a hit. You can also pass the mode and source:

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

The source entity is used for attribution, Elemental Mastery, and related attribute calculations. Environmental calls without a source may pass `null`; the relevant attributes then use their default rules.

## Consuming Dew and Radiance

Dew and Radiance are resources held by the source living entity. A skill should first call the consumption method on the server, and execute the logic requiring that resource only if it returns `true`:

```java
import com.chinaex123.elemental_conflux.common.attachment.LunarBloomDew;
import com.chinaex123.elemental_conflux.common.attachment.StellarRadiance;

boolean consumedDew = LunarBloomDew.consumeDew(player, 1);
boolean consumedRadiance = StellarRadiance.consume(player);
```

These are two independent examples; choose the one your skill needs. Dew is deducted by the specified amount, returns `false` if insufficient, and automatically synchronizes the player's display on success. Radiance consumes the entire current valid state at once and returns `false` if it is absent or expired. Both methods only consume resources; the caller implements the actual skill effect.

Both resources are saved with the entity. Dew saves its quantity, recovery state, grant progress, and prepared Lunar Bloom effect; Radiance saves its type and remaining ticks. They are restored on rejoining and initially synchronized to the owning player, with timers paused while offline. Retention on death is not enabled: resources and the prepared effect are still cleared on player death according to the default attachment rules.

Pressing `V` with the Elemental Staff in Lunar mode calls `LunarBloomDew.prepareBloom(player)`: it deducts 1 Dew and prepares one Lunar Bloom attack. It returns `false` if an attack is already prepared or Dew is insufficient, without charging again. On the next right-click staff cast, the selected living target or living targets within the selected area receive dedicated Lunar Bloom damage calculated by `LunarDamage.bloomDamage` with a base value of `1`, replacing the ordinary elemental attack. This does not require Dendro/Hydro auras, apply additional elements, spawn a Dendro Core, or trigger Dew recovery. The entire cast shares one prepared effect; `LunarBloomDew.consumePreparedBloom(player)` is called once to clear it only after at least one living entity accepts damage.

The prepared effect belongs to the player and is retained when changing elements, modes, or staves, and when leaving and rejoining. It is also retained if no valid living target is hit, PvP is prohibited, or every target rejects damage. The Dew HUD shows "Lunar Bloom ready" even when the Dew count is already 0. This preparation and use sequence is part of the staff's attack implementation; the basic `consumeDew` interface still only deducts resources.

In Stellar mode, `V` still only demonstrates consuming the current Radiance. Normal mode consumes no resources, and the staff does not consume a different resource if the current mode's resource is unavailable.

Press `G` with the staff to open the area wheel and choose Single target (the default), 3×3, 5×5, or 7×7. Releasing the key leaves the wheel open. Select with the mouse or scroll wheel; click, press Enter, or press `G` again to confirm, or press Esc to cancel. Each staff saves its area independently. The area is centered on the entity or block hit by the crosshair and respects line-of-sight and PvP checks. This is a cast setting for the demonstration item; it does not change the target or area rules of the library interfaces above.

## Server and Event Integration

All calls that change auras, damage, or reaction states should run on the server. The client displays synchronized icons and effects. Network requests should reach the server game thread before making these calls.

When integrating with hit or damage events, first check your item, the attack type, and whether the hit is valid. If you only want to apply Electro to sword attacks, filter for ordinary melee sources. Do not feed reaction damage produced by this library, such as Overloaded or Electro-Charged, back into the same "apply Electro" handler, as this may cause repeated triggers or recursion.

Do not use both the "apply an element after the attack completes" and "complete elemental attack" paths for the same hit, or repeat the call for one hit in multiple event stages.

For queries and cleanup, use `ElementAuras.getElements`, `ElementAuras.getGauge`, `ElementReactions.getState`, `ElementReactions.getStateRemainingTicks`, and `ElementReactions.clearState`. `ReactionMechanics` and the individual reaction classes are internal implementations; integrating code should prefer the public entry points described here.
