# Elemental Conflux

[简体中文](README.md) | English

This mod is inspired by the elemental reactions in Genshin Impact. Its damage and reaction formulas follow Genshin Impact's elemental reaction rules.

* Elemental Conflux is an elemental reaction library for other mods. It provides seven elements—Pyro, Hydro, Anemo, Electro, Dendro, Cryo, and Geo—along with elemental application, damage calculation, reactions, shields, and visual effects.
* Weapon, skill, equipment, and other gameplay mods can use the API to apply elements to attacks or execute a specific reaction directly. The caller selects Normal, Lunar, or Stellar mode for each call.
* The library includes an Elemental Staff for development and testing. Element icons, damage numbers, and reaction names support Simplified Chinese and English.

## Integration

* Add this mod as a dependency to access elemental application, elemental attacks, and direct reaction APIs.
* See the [API integration guide](API.en.md) for examples of applying Electro after a sword hit, converting an attack to elemental damage, and enabling Lunar or Stellar reactions.
* See the [mechanics and values guide](MECHANICS.en.md) for damage formulas, elemental gauges, application cooldowns, and implementation coverage.

## Using the demo tool

Get the **Elemental Staff** from the **Tools & Utilities** tab in Creative mode.

While holding the staff:

- Right-click to cast the selected element toward the crosshair.
- Hold `Z` to open the element wheel, move to the desired element, then release the key.
- Sneak + right-click to open the gauge wheel and choose Weak, Medium, Strong, or Extreme application.
- Press `G` to open the cast area wheel and choose a single creature, a 3×3 area, a 5×5 area, or a 7×7 area. Single target is the default.
- Press `X` to cycle through Normal, Lunar, and Stellar reaction modes.
- Press `V` in Lunar mode to spend 1 Dew and make the next staff cast deal Lunar Bloom damage to the creatures it hits. In Stellar mode, it consumes the current Radiance and displays the result.

The gauge wheel supports mouse selection and scrolling; click or release the right mouse button to confirm. The area wheel stays open after releasing `G`. Select with the mouse or scroll wheel, then click, press Enter, or press `G` again to confirm; press Esc to cancel. Each staff saves its own reaction mode and cast area, which are shown in its tooltip and the wheel. Changing the element, gauge, or mode does not reset the area.

Area casts are centered on the entity or block hit by the crosshair. They apply the selected element to visible creatures and Dendro Cores within the square area, marked by a particle border. Casting into empty air produces no area effect. The cast does not directly hit the caster, and attacks against other players still follow PvP settings.

When Lunar Bloom is ready, the next staff right-click cast replaces the normal elemental attack against creatures in the selected single target or area with Lunar Bloom damage. Prior Dendro and Hydro application is not required. The prepared effect is consumed only after at least one creature accepts damage. It is retained if no valid creature is hit, and pressing `V` again does not spend more Dew. This damage does not create Dendro Cores or restore Dew; existing Dendro Cores still react to the selected Pyro or Electro element.

The prepared effect belongs to the player and is retained when changing elements, modes, or staffs. A message appears if the required resource is unavailable. Pressing `V` in Normal mode consumes no resources; in Stellar mode, it only demonstrates Radiance consumption.

The Dew count appears in the lower-left HUD with a translucent dark background and a Dendro-green accent bar. Preparing an attack adds “Lunar Bloom ready” to the display. It automatically hides when the count is 0, recovery has ended, and no attack is prepared.

Radiance also appears in the lower-left HUD. A pale purple display shows its Stellar Swirl or Stellar Conduct type and remaining seconds. It uses a separate row when Dew is also present and hides when consumed or expired.

After picking up a Crystallize crystal, the lower-left HUD also shows the Crystallize shield and its remaining seconds (15 seconds by default) in the corresponding element color, on a separate row from Dew and Radiance. Picking up another crystal refreshes the display; it hides when the shield breaks or expires.

The Dew count, recovery progress, prepared Lunar Bloom effect, and Radiance type and remaining duration are saved with the entity. Their HUD displays return after leaving and rejoining. These timers pause while offline, and rejoining does not reset their durations. Resources and the prepared effect are cleared on player death.

Icons above creatures show their current elemental auras. Reaction names and damage numbers appear when reactions occur.

## Combinations to try

- Pyro + Hydro / Pyro + Cryo: Vaporize / Melt, increasing the triggering attack's damage.
- Hydro + Electro: Electro-Charged, dealing periodic Electro damage.
- Hydro + Cryo: Frozen, freezing the target.
- Pyro + Electro / Cryo + Electro: Overloaded / Superconduct. Superconduct reduces Physical RES.
- Dendro + Electro, followed by Dendro or Electro: Quicken, then Spread or Aggravate.
- Dendro + Hydro: creates a Dendro Core. Hit the core with Electro or Pyro to trigger Hyperbloom or Burgeon.
- Anemo + Pyro, Hydro, Cryo, or Electro: Swirl.
- Geo + Pyro, Hydro, Cryo, or Electro: creates a collectible Crystallize shield crystal.

Normal melee attacks, sweep attacks, arrows, and tridents deal Physical damage and are affected by Physical DMG Bonus and Physical RES. Entering water, standing in rain, and being on fire also apply the corresponding elements. Repeated attacks are subject to elemental application cooldowns.

The staff uses Normal mode by default. Press `X` to switch to Lunar mode: Hydro + Electro triggers Lunar Charged, Dendro + Hydro triggers Lunar Bloom, and applying Geo to an existing Hydro aura triggers Lunar Crystallize. In Stellar mode, applying Anemo to an existing Cryo aura triggers Stellar Swirl, while Cryo + Electro triggers Stellar Conduct. To test a reaction, choose and cast the aura element first, then switch to and cast the triggering element.

Special modes only convert their matching combinations; other combinations follow normal reaction rules. Ongoing reactions that have already been established are not immediately downgraded when switching back to Normal mode. Wait for the state to end or use another target to test normal reactions. Other mods can also select the reaction mode for each API call.

The Elemental Staff currently has no Survival crafting recipe. Mods using this library provide their own weapons, skills, and unlock conditions.
