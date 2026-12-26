# Gunsmith (Fabric, Minecraft 1.21.1)

**Status: source code. It has not been compiled or tested in game.** Only syntax and asset references were checked.

## Build
Needs JDK 21 and an internet connection.

    ./gradlew build          (Windows: gradlew.bat build)

The mod jar appears in `build/libs/`. Put it in `mods/` together with Fabric Loader and Fabric API.
`./gradlew runClient` starts a test game. No JDK? Upload this folder to a GitHub repo and the included
workflow builds it (Actions tab, download the artifact).

## Get started
Craft the Gunsmith Table (crafting table = C, iron = I, any planks = P):

    I I I
    P C P
    P . P

## Controls (rebindable)
| Action | Key |
|---|---|
| Fire | Left click (hold for automatics) |
| Aim | Hold right click |
| Reload | R |
| Switch ammo type, then reload | V |
| Cycle reticle (needs a sight) | B |

## Guns
Pistols: P9, .50 Magnum. SMGs: Wasp, Viper. ARs: Ranger, Bulwark.
Shotguns: Breacher Pump, Riot Auto. LMGs: Hammer, Reaper.
New guns start empty, so craft ammo too.

## Attachments
Hold the gun, open the table, use the **Modify** tab. Click a part to install it, click again to remove it.
Slots: magazine, sight, barrel, grip, stock. Pistols take no grips, stocks, drum or scope; shotguns take no scope.

## Ammo
Standard, Fire (ignites), Armor-Piercing (ignores armor), Explosive (never breaks blocks, but can hurt you up close).

## Editing
Gun stats: `GunType.java`. Costs: `GunsmithRecipes.java`. Models and textures: edit
`tools/gen_assets.py`, then run it (needs Python and Pillow).
