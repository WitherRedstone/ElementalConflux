# Elemental Conflux: Mechanics and Values

[简体中文](MECHANICS.md) | English

This document describes the elemental reaction library's mechanics and values for testing, tuning, and extension. The standard reactions draw on Genshin Impact's Elemental Mastery curves, reaction multipliers, and resistance formulas, adapted to Minecraft combat; this is not a complete recreation of Genshin Impact's combat system. For integration and usage examples, see the [API Integration Guide](API.en.md).

Percentage attributes are stored as decimals: for example, `0.2` means 20%. There are 20 ticks in 1 second, and 1 point of damage is half a heart.

## Demo Item Parameters

- Elemental Staff: base elemental damage of 1, maximum cast range of 20 blocks, and a cast cooldown of 4 ticks; four application gauge tiers are available.
- By default, press `X` to cycle through Normal, Lunar, and Stellar modes. The mode is saved on each staff; changing the element or gauge does not reset it. New staves and older staves without a saved mode use Normal mode. The key can be changed in the controls settings.
- Press `G` to open the area wheel. The default is a single creature; 3×3, 5×5, and 7×7 areas are also available. Releasing `G` leaves the wheel open. Select with the mouse or scroll wheel, then click, press Enter, or press `G` again to confirm; Esc cancels. The area is saved on each staff and is not reset by changing the element, gauge, or mode. Older staves default to a single target.
- While holding the staff, press `V`: Lunar mode spends 1 Dew to prepare a Lunar Bloom attack; Stellar mode only demonstrates consuming the entire current Radiance state; Normal mode only displays a message that no corresponding resource is available. Messages indicate success, insufficient resources, or an already prepared attack.
- Once Lunar Bloom is ready, the next staff right-click cast replaces the ordinary elemental attack against the selected creature or creatures in the selected area with Lunar Bloom damage. It uses a base value of `1` with `LunarDamage.bloomDamage` and does not require Dendro or Hydro auras. It applies no additional element, creates no Dendro Core, and does not start Dew recovery. All targets in the same area cast share this single prepared effect, which is cleared once only after at least one creature accepts damage. Pressing `V` again does not spend more Dew. Dendro Cores still react to the selected Pyro or Electro element.
- The prepared effect is retained if no valid creature is hit, PvP is prohibited, or all targets reject damage. It belongs to the player and is retained when changing the element, mode, or staff. The Dew HUD row displays “Lunar Bloom ready” even when the Dew count is 0.

The value of 1 above is the base damage input to the formula; attributes, reactions, and the target's damage reduction change the actual damage.

Area casts are centered on the first entity or block hit by a ray within 20 blocks. The horizontal side length is 3, 5, or 7 blocks, and the area extends 1.5 blocks above and below the center. Targets are included when their bounding boxes intersect the area, which is marked by a square particle border. A complete miss produces no area effect. The caster is excluded, and PvP permission is checked for each other player individually. The caster must also have line of sight to targets that were not directly aimed at. Creatures and Dendro Cores in the area follow their respective elemental and reaction logic; subsequent reactions retain their own existing area rules.

Lunar mode can be used to test Lunar Charged with Hydro and Electro, Lunar Bloom with Dendro and Hydro, and Lunar Crystallize by applying Geo to an existing Hydro aura. Stellar mode can be used to test Stellar Swirl by applying Anemo to an existing Cryo aura, and Stellar Conduct with Cryo and Electro. When no Lunar Bloom attack is prepared, each cast simply passes the current mode to that elemental attack; combinations that do not qualify for a special reaction retain the standard reaction. Switching back to Normal mode does not immediately clear or downgrade ongoing states that have already been established.

## Damage System

### Common Multipliers

```text
EM = source entity's Elemental Mastery
DMG Bonus Multiplier = max(0, 1 + general DMG Bonus + corresponding elemental/Physical DMG Bonus)
CRIT Rate = clamp(crit_rate, 0, 1)
CRIT Multiplier = 1 for a noncritical hit; 1 + crit_dmg for a critical hit
DEF Multiplier = max(0, target def_multiplier), default 1

Effective resistance R = target's corresponding resistance - source res_reduction
R < 0:        RES Multiplier = 1 - R / 2
0 ≤ R < 0.75: RES Multiplier = 1 - R
R ≥ 0.75:    RES Multiplier = 1 / (4R + 1)
```

Elemental resistance is the sum of `elemental_res` and the corresponding element's resistance; Physical resistance reads only `physical_res`. Defense uses an adjustable multiplier. A level-based formula involving character or creature levels, DEF reduction, and DEF ignore has not been implemented.

### Ordinary Attacks and Direct Elemental Damage

```text
Attack damage = Base attack damage × DMG Bonus Multiplier × CRIT Multiplier × RES Multiplier × DEF Multiplier
```

Ordinary melee attacks, sweeping attacks, arrows, and tridents are treated as Physical damage and read `physical_dmg_bonus` and `physical_res`. This does not classify environmental fire, falling, magic, or explosions as ordinary Physical attacks.

Elemental attacks read the damage bonus and resistance for their element. These attributes still apply even when no reaction occurs or elemental application is blocked by ICD.

The mod's formulas are applied before Minecraft's armor and other damage reduction. Vanilla rules such as attack charging, weapons, enchantments, and vanilla critical hits are retained. `atk` does not directly replace vanilla weapon attack damage, and `max_hp` and `def` do not directly modify vanilla maximum health or armor.

### Vaporize and Melt

```text
Amplifying EM factor = 1 + 2.78 × EM / (EM + 1400)
Amplified attack damage = Base attack damage × Reaction multiplier × Amplifying EM factor
                        × DMG Bonus Multiplier × CRIT Multiplier × RES Multiplier × DEF Multiplier
```

- Hydro applied to Pyro triggers Vaporize: a reaction multiplier of 2.0; each 1U of Hydro consumes 2U of Pyro.
- Pyro applied to Hydro triggers Vaporize: a reaction multiplier of 1.5; each 1U of Pyro consumes 0.5U of Hydro.
- Pyro applied to Cryo triggers Melt: a reaction multiplier of 2.0; each 1U of Pyro consumes 2U of Cryo.
- Cryo applied to Pyro triggers Melt: a reaction multiplier of 1.5; each 1U of Cryo consumes 0.5U of Pyro.

Any remaining target aura is retained. The reaction does not leave an additional aura of the triggering element.

### Additive Quicken Damage

Minecraft has no equivalent character level, so the mod consistently uses a fixed reaction base of **2.0** in place of Genshin Impact's level-based reaction base. It does not use the player's experience level. Increasing the triggering attack's base damage does not increase the additive Quicken damage itself.

```text
Quicken EM factor = 1 + 5 × EM / (EM + 1200)
Additive Quicken damage = 2.0 × Reaction multiplier × Quicken EM factor
Quicken attack damage = (Base attack damage + Additive Quicken damage)
                      × DMG Bonus Multiplier × CRIT Multiplier × RES Multiplier × DEF Multiplier

Aggravate multiplier = 1.15; Spread multiplier = 1.25
```

The additive damage is included in the triggering attack, and the entire attack shares a single critical-hit result.

### Transformative Reactions

```text
Transformative EM factor = max(0, 1 + 16 × EM / (EM + 2000) + transformative_reaction_bonus)
Transformative damage = 2.0 × Reaction multiplier × Transformative EM factor × RES Multiplier
```

Transformative and Quicken reactions use the same fixed reaction base of 2.0, independent of the triggering attack's damage multiplier. Transformative reactions cannot critically hit by default and do not use the ordinary DMG Bonus Multiplier or custom DEF Multiplier.

- Overloaded: multiplier 2.75, dealing Pyro damage.
- Superconduct: multiplier 1.5, dealing Cryo damage.
- Shattered: multiplier 3.0, dealing Physical damage.
- Electro-Charged: multiplier 2.0 per damage tick, dealing Electro damage.
- Swirl: multiplier 0.6, dealing damage of the swirled element.
- Burning: multiplier 0.25 per damage tick, dealing Pyro damage.
- Bloom: multiplier 2.0, dealing Dendro damage.
- Hyperbloom: multiplier 3.0, dealing Dendro damage.
- Burgeon: multiplier 3.0, dealing Dendro damage.

The Electro and Pyro colors of Hyperbloom and Burgeon distinguish their visuals; both deal Dendro damage. Bloom-family damage against players has an additional `0.1` multiplier.

All reactions calculate the mod's formulas first, then pass through Minecraft's armor, Resistance effect, enchantments, absorption health, and elemental shield processing. These are part of the Minecraft adaptation, so the final health loss does not directly match Genshin Impact's displayed values.

Simple examples for checking the formulas: with source EM, damage bonuses, and reaction bonuses all at 0, target resistance at 0, a DEF Multiplier of 1, and no critical hit, an ordinary attack with 1 base damage still deals 1 damage; a reverse Vaporize attack with 1 base damage deals 1.5 damage; Overloaded deals 5.5 damage regardless of the triggering attack's damage; and an attack with 1 base damage that triggers Aggravate deals `1 + 2 × 1.15 = 3.3` damage. All of these values are before Minecraft's subsequent damage reduction.

## Elemental Application

Pyro, Hydro, Electro, Dendro, and Cryo can persist as auras. Anemo and Geo only trigger reactions and do not establish persistent auras.

- Weak application: base gauge 1U, initial actual gauge 0.8U, base duration 9.5 seconds, and natural decay of 0.0842U/second.
- Medium application: base gauge 1.5U, initial actual gauge 1.2U, base duration 10.75 seconds, and natural decay of 0.1116U/second.
- Strong application: base gauge 2U, initial actual gauge 1.6U, base duration 12 seconds, and natural decay of 0.1333U/second.
- Extreme application: base gauge 4U, initial actual gauge 3.2U, base duration 17 seconds, and natural decay of 0.1882U/second.

Calls use Weak application by default. Refreshing the same element takes the larger gauge rather than adding them together. Refreshing retains the original decay rate except for Pyro, which uses the rate of the new tier. As a result, the total duration after a refresh may exceed the base duration listed above.

### Internal Cooldown (ICD)

The first hit can apply an element. After that, application is allowed again once **2.5 seconds have elapsed or 3 hits have accumulated**, and the counter is reset. ICD is separated by target, source, element, and application group. Callers can provide different application groups for different skills.

Environmental Hydro and Pyro application use independent time-based cooldowns and do not count toward player attack hit counters. Environmental application, natural decay, and ongoing reaction timers run separately. Being in water or rain does not pause Electro-Charged.

Splash potions retain the thrower as their source and use a separate potion group. Lingering potion clouds retain their source and use purely time-based cooldowns, without counting each tick as a hit.

When ICD blocks application, the gauge is unchanged and no reaction is triggered; the attack itself still deals damage normally. Same-element attacks from the same source that do not specify an application group share the default group.

### Call Modes and Explicit Reactions

Natural application and elemental attacks can specify `ReactionMode.NORMAL`, `LUNAR`, or `STELLAR` for each call. Normal mode is used when none is specified. Special modes only convert applicable combinations; other combinations continue to use standard reactions. Established ongoing states are not automatically downgraded by a later Normal call.

Refreshing ordinary Electro-Charged with Hydro or Electro in Lunar mode can upgrade it to Lunar Charged, retaining both elements' gauges, natural decay, and sources. Special modes no longer depend on the time, dimension, or a global test switch.

`ElementReactions.trigger` directly executes a reaction specified by the caller. It validates the request first, then replaces the target's existing ordinary auras, ongoing reaction states, and ice shell, using the simulated ingredients supplied by the request to establish the corresponding effect. It neither retains existing auras according to natural reaction consumption ratios nor checks or modifies natural ICD. Direct Vaporize, Melt, Aggravate, and Spread include a primary attack; other direct reactions only execute the reaction's own effects. For signatures, return values, and special cases such as Hyperbloom, see the [API Integration Guide](API.en.md).

## Standard Reaction States

### Overloaded and Superconduct

- Overloaded: Pyro meets Electro, causing Pyro area damage and knockback within a radius of 2.5 blocks at the target's position.
- Superconduct: Cryo meets Electro, causing Cryo area damage within a radius of 2.5 blocks and reducing the target's **Physical resistance by 40% for 12 seconds**. Ordinary attacks use this resistance reduction.
- Both consume the existing aura according to the triggering gauge. Strong auras can have gauge left over.
- Within 0.5 seconds, Overloaded currently allows each target to take damage at most 2 times. Visuals and knockback still occur beyond this limit.
- Superconduct resistance reduction is a runtime state and is not persisted in saves.

### Electro-Charged

Hydro and Electro enter a coexistence state, each retaining its gauge and decay rate. Further Hydro or Electro application refreshes the corresponding side. Every 1 second, the state attempts to deal Electro-Charged damage and consumes 0.4U of both Hydro and Electro. When the state ends, any element with remaining gauge returns to an ordinary aura.

Ordinary Electro-Charged also conducts to nearby wet targets. Compound reactions between Electro-Charged and a third element are not yet fully implemented: Anemo and Geo do not trigger Swirl or Crystallize against the coexistence state; other elements are processed after ending coexistence through a simplified procedure.

### Frozen and Shattered

Hydro and Cryo use the smaller of their actual gauges as the consumed amount `c`, retaining any excess on the other side. Frozen does not directly deal damage; it creates an ice shell fitted to the target.

```text
c ≤ 0.8:        70 ticks (3.5 seconds)
0.8 < c ≤ 1.6: round(70 + (c - 0.8) / 0.8 × 46) ticks
1.6 < c ≤ 3.2: round(116 + (c - 1.6) / 1.6 × 70) ticks
c > 3.2:        186 ticks (9.3 seconds)
```

Frozen uses Minecraft control effects with a piecewise approximation for its duration; a complete hidden-aura model has not been implemented. Ordinary melee and Geo attacks break the ice shell after dealing damage and add Physical transformative damage with a multiplier of 3.0. This approximates blunt attacks because Minecraft lacks a unified blunt-attack tag. Ordinary projectiles such as arrows and other elemental damage do not universally break Frozen. Pyro damage can remove the ice shell without dealing additional Shattered damage.

The ice shell currently has no separate reactive element slot. Whether a Pyro attack can benefit from Melt amplification still depends on the target's ordinary Cryo aura; this does not reproduce Genshin Impact's complete Frozen aura model.

### Swirl and Crystallize

- Anemo contacting Pyro, Hydro, Cryo, or Electro triggers Swirl, consuming `0.5U × Anemo base gauge` of the target's aura and spreading the corresponding element.
- Hydro Swirl spreads Hydro application to nearby targets; other elemental Swirls can deal area damage.
- Elements spread by Swirl can trigger subsequent reactions. When a secondary Swirl triggers Vaporize or Melt, it uses the amplifying reaction multiplier and amplifying EM factor, but still does not receive ordinary damage bonuses, CRIT Rate or CRIT DMG, or the custom DEF Multiplier.
- Geo contacting Pyro, Hydro, Cryo, or Electro triggers Crystallize, consuming aura at the same ratio and creating a collectible shard.
- Ordinary Crystallize has a cooldown of 1 second per target. Shards last for 17 seconds.

### Crystallize Shields

Crystallize snapshots the trigger's EM when the shard is created and reads the collector's Shield Strength when it is picked up:

```text
EM shield bonus = 40 × EM / (9 × (EM + 1400))
Shield amount = 30 × (1 + EM shield bonus) × (1 + collector shield_strength)
Shield duration = 300 ticks (15 seconds)
Shield consumed by damage of the same element = Damage / 2.5
Shield consumed by other damage = Damage
```

If the shield is insufficient, the overflow damage applies normally. The fixed base shield amount of 30 adapts the values to Minecraft. Shield Strength only increases the shield's capacity, not its duration.

After collecting a Crystallize shard, the player's lower-left HUD displays the shield type in its element's color and its remaining seconds, rounded up, on a separate row from Dew and Radiance. The server synchronizes the countdown every second. Collecting another shard refreshes the shield and timer; the display hides when the shield breaks, is cleared, or expires.

### Burning

When Pyro meets Dendro, Dendro gauge becomes fuel consumed at **0.4U/second**, dealing a tick of Pyro transformative damage every **0.25 seconds**. Further Dendro application replenishes the fuel, and further Pyro application no longer interrupts Burning. Vanilla periodic fire damage is not additionally stacked during Burning.

A separate fixed Burning element and hidden Pyro slot have not been implemented. Interactions with other elements still use simplified rules.

### Quicken

When Electro meets Dendro, the smaller actual gauge `a` establishes a Quicken state lasting `(5a + 6)` seconds. Quicken itself deals no damage. Subsequent Electro and Dendro applications trigger Aggravate and Spread respectively, without consuming or refreshing the Quicken duration.

Quicken's coexistence with ordinary auras, hidden auras, and compound reactions remain simplified implementations.

### Dendro Cores

Hydro meeting Dendro creates a Dendro Core. 1U of Dendro consumes 2U of Hydro, while 1U of Hydro consumes 0.5U of Dendro. Any remaining existing aura is retained.

- Dendro Cores Bloom after 6 seconds by default, with a Bloom radius of 2.5 blocks.
- Within 32 blocks of the spawn point, there is a limit of 5 Dendro Cores. Exceeding this limit detonates the oldest core in that area. Separate distant battles do not share the limit.
- Electro hitting a Dendro Core triggers Hyperbloom. The core flies toward an enemy, then explodes with a radius of about 1 block.
- Pyro hitting a Dendro Core triggers Burgeon, with an explosion radius of 5 blocks.
- Contact with a fire-source block, a burning creature, or a creature with a Pyro or Electro aura can also trigger a Dendro Core.
- Applying Pyro or Electro to a creature itself is not equivalent to hitting a nearby Dendro Core.
- All three Bloom-family reactions share a per-target damage limit: every 0.5 seconds, each target can take damage at most 2 times.
- Automatic Bloom reads the creator's attributes. Hyperbloom and Burgeon read the actual trigger's attributes. With no source, EM and reaction damage bonuses are treated as 0.

## Lunar Reactions

By selecting `ReactionMode.LUNAR` for an application or elemental attack, the caller can convert qualifying ordinary Electro-Charged, Bloom, and Crystallize triggered by Geo on Hydro into Lunar Charged, Lunar Bloom, and Lunar Crystallize respectively. The mode affects only that call and does not change the modes of other players' or skills' calls. Older interfaces without a mode parameter default to standard reactions.

### Lunar Damage Formula

```text
Lunar EM factor = 6 × EM / (EM + 2000)
Expected CRIT multiplier = 1 + clamp(crit_rate, 0, 1) × crit_dmg
Base term = Base value × Reaction multiplier × (1 + base_dmg_bonus)
          × (1 + Lunar EM factor + corresponding Lunar reaction DMG Bonus) + additional_damage
Component damage = Base term × Expected CRIT multiplier × RES Multiplier × (1 + lunar_dmg_bonus)
```

Lunar Charged and Lunar Crystallize use the shared reaction base of 2.0, with multipliers of 3.0 and 1.6 respectively. Lunar Bloom has a multiplier of 1.0, and its core base value is supplied by the skill or API. Lunar Charged and Lunar Crystallize calculate one component per unique source and sort the components from highest to lowest:

```text
Reaction damage = Highest component × 0.6 + Second component × 0.3 + Each remaining component × 0.05
```

Lunar damage currently uses an expected critical-hit value rather than rolling a critical hit for each strike. It does not use ordinary damage bonuses or the custom DEF Multiplier, but still passes through vanilla Minecraft damage reduction.

### The Three Lunar Reactions

**Lunar Charged**: Hydro and Electro coexistence creates or refreshes a Lunar Storm Cloud. The cloud lasts 6 seconds and starts attacking after about 0.3 seconds, with a range of 8 blocks and an attack interval of 2 seconds per target. Each attack consumes 0.4U of both Hydro and Electro.

Each cloud attack synchronizes a purple-white branching lightning strike connecting the cloud's underside to the target. It briefly flashes again before fading, with an expanding halo at the impact point and a cloud that lights up as it discharges. The lightning entity is visual only; it deals no extra damage and does not ignite blocks.

**Lunar Bloom**: Retains the Dendro Core and grants Dew recovery to the source living entity. If there is no living source, it selects the nearest player within 8 blocks. The state lasts 2.5 seconds and grants one Dew every 2.5 seconds, up to a maximum of 3 Dew. Triggering it again refreshes the state.

**Lunar Crystallize**: Geo attacks on an existing Hydro aura consume Hydro and create up to 3 Lunar Cages. After the initial creation, every 3 accumulated triggers cause a resonance in which up to 3 nearby Lunar Cages each attack.

Lunar Storm Clouds are restricted to moving within 5 blocks of their spawn position. Lunar Cages last 9 seconds, and resonance refreshes their lifetime. Lunar text and numbers use a two-color effect from the corresponding element's color to white.

Each Hydro/Electro coexistence state currently records only one Hydro source and one Electro source, rather than a complete history of multiple sources for the same element. Cloud movement and targeting, as well as Lunar Cage placement, are approximations. Dew is available for API extensions, and the staff can spend Dew to prepare a Lunar Bloom attack. The basic consumption interface only deducts resources; expiration of the recovery state does not clear existing Dew or the prepared effect. Lunar Cages apply resonance damage directly, without separate projectiles.

Dew count, remaining recovery time, progress toward granting the next Dew, and the prepared Lunar Bloom effect are all saved with the entity. Leaving and rejoining resumes the existing progress; time does not advance while offline. Player death clears Dew and the prepared effect.

## Stellar Reactions

By selecting `ReactionMode.STELLAR` for an application or elemental attack, the caller can convert Swirl triggered by Anemo on Cryo and Superconduct between Cryo and Electro into Stellar Swirl and Stellar Conduct respectively. Other elemental combinations continue to use standard reactions. Stellar is currently an independent extension of the mod, rather than a complete recreation of Genshin Impact.

```text
Stellar EM bonus = 6 × EM / (EM + 2000)
Stellar damage = Reaction coefficient × atk × Reaction multiplier
               × (1 + Stellar EM bonus + stellar_reaction_bonus)
               × (1 + stellar_base_dmg_bonus)
               × (1 + clamp(crit_rate, 0, 1) × crit_dmg)
               × RES Multiplier × (1 + stellar_dmg_bonus)
```

This does not use ordinary damage bonuses or the custom DEF Multiplier. It uses an expected critical-hit value and retains Minecraft's subsequent vanilla damage reduction.

- **Stellar Swirl**: Anemo contacts Cryo, dealing Anemo Stellar damage and creating a Stellar Vortex. Triggering it again within 8 blocks strengthens the existing vortex. The 2nd trigger upgrades it to level two; the 4th trigger, or the passage of 8 seconds, detonates it. The level-one/level-two explosion radii are 3/5 blocks, with Cryo damage multipliers of 1.0/1.5. The initial Anemo damage multiplier is 1.0.
- **Stellar Conduct**: Cryo contacts Electro, dealing Cryo Stellar damage and creating a Stellar Prism. If the target is already within an existing prism's 8-block field, the nearest prism is reused and its duration is refreshed to 10 seconds, preserving stored elemental energy, release progress, and any active release bonus. A new prism is not created under every target; reactions outside existing fields can still create a new one. The Polar Starlight Field has a radius of 8 blocks and lasts 10 seconds, granting 20% Cryo and Electro DMG Bonus and reducing non-player targets' Physical resistance by 20%. It releases frozen elemental energy every 4 seconds. Each unit grants an additional 4% bonus for 4 seconds and increases the Stellar Conduct reaction coefficient. Up to 8 units can be stored, so the current maximum additional bonus per release is 32% (with a separate protective cap of 50%).
- Both reactions grant an 8-second Radiance state for future skill extensions. No talents or skills currently consume this state; the staff can manually demonstrate consumption. Successful consumption clears the entire Radiance state, and an expired state cannot be consumed.
- The player's lower-left HUD displays the current Radiance type and remaining seconds, rounded up, on a separate row from Dew. Gaining, refreshing, consuming, or expiring the state immediately synchronizes it to that player. While it is active, the server updates the countdown every second. The display hides after consumption or expiration.
- Radiance type and remaining ticks are saved with the entity. Leaving and rejoining resumes the remaining duration and restores the display. Time does not advance while offline, and logging in does not grant a fresh full 8 seconds.
- Stellar Swirl text uses Cryo/Anemo colors, and Stellar Conduct text uses Cryo/Electro colors. Movement, targeting, and multi-target checks are approximations.

## Attributes and Extension Interfaces

Attributes are registered in `ModAttributes` and can be adjusted using the vanilla `/attribute` command and standard attribute modifiers. All use the `elemental_conflux` namespace.

- `elemental_mastery`: defaults to 0; used by amplifying, Quicken-family, transformative, Lunar, and Stellar reactions.
- `crit_rate`, `crit_dmg`: default to 0.05 and 0.5 respectively. CRIT Rate is capped at 1 during damage calculation.
- `dmg_bonus`, the seven elemental `*_dmg_bonus` attributes, and `physical_dmg_bonus`: all default to 0; used by ordinary attacks, direct elemental damage, and amplifying and Quicken-family attacks.
- `elemental_res`, the seven elemental `*_res` attributes, and `physical_res`: all default to 0; represent the target's resistances.
- `res_reduction`: defaults to 0; represents the source entity's resistance reduction.
- `def_multiplier`: defaults to 1; represents the target's DEF Multiplier.
- `transformative_reaction_bonus`: defaults to 0; an additive damage bonus in the transformative EM factor.
- `shield_strength`: defaults to 0; increases Crystallize shield amount at pickup.
- `max_hp`, `atk`, `def`: default to 20, 1, and 0 respectively. These are independent stat values, with `atk` used by Stellar reactions.
- `energy_recharge`, `healing_bonus`, `incoming_healing_bonus`, `cooldown_reduction`: registered, but not yet fully integrated into gameplay.

The Lunar attributes are `base_dmg_bonus`, `additional_damage`, `lunar_dmg_bonus`, `lunar_charged_dmg_bonus`, `lunar_bloom_dmg_bonus`, and `lunar_crystallize_dmg_bonus`. The Stellar attributes are `stellar_base_dmg_bonus`, `stellar_reaction_bonus`, and `stellar_dmg_bonus`. All default to 0.

Common interfaces:

- `ElementalDamage.hurtWithElement`: entry point for elemental attacks, application, reactions, and damage calculation.
- `ElementAuras.apply`: applies an element and triggers reaction mechanics; it does not automatically modify attack damage dealt separately by the caller.
- `ElementAuras.applyResult`: returns whether application succeeded, the reaction type, and the base amplifying multiplier.
- `ElementAuras.applyOverTime`: application entry point for persistent areas, using time-based cooldowns while retaining the source; a separate application group can be specified.
- `ElementalDamage.hitWithElement`: a complete elemental attack with detailed results, distinguishing application success, calculated damage, and whether Minecraft accepted the attack.
- `ElementReactions.trigger`: explicitly executes a specified reaction, with ingredients and sources supplied by the request.
- `ElementalStats`: reads stats, damage bonuses, and resistances.
- `ElementShields`: grants, queries, and clears elemental shields.
- `LunarDamage` / `StellarDamage`: dedicated damage formulas; Dew and Radiance are available for future skill-system extensions.
