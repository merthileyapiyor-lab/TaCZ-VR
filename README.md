# TaCZ VR

Hold [TaCZ](https://modrinth.com/mod/timeless-and-classics-zero) guns in [Vivecraft](https://modrinth.com/mod/vivecraft) VR: real 3D guns in your hands, aim down the barrel, two-handed grip, hand reloads and working scopes.

Minecraft **1.20.1**, **Fabric** (this branch is the port of the 1.20.1 Forge version, see [PORTING.md](PORTING.md)). A **1.19.2** version is on the [`1.19.2` branch](https://github.com/merthileyapiyor-lab/TaCZ-VR/tree/1.19.2), its jar is in the same releases.

## Install

Put these in your `mods` folder:

1. `taczvr-1.20.1-fabric-<version>.jar` (this mod, from [TaCZ-VR-releases](https://github.com/merthileyapiyor-lab/TaCZ-VR-releases/releases))
2. [TaCZ: Refabricated](https://modrinth.com/mod/tacz-refabricated) 1.20.1, 1.0.2 or newer
3. [Fabric API](https://modrinth.com/mod/fabric-api) and [Forge Config API Port](https://modrinth.com/mod/forge-config-api-port) 8.0.3 for 1.20.1
4. [Vivecraft](https://modrinth.com/mod/vivecraft) 1.20.1 Fabric (built with 1.3.15)
5. Optional: [Simple Voice Chat](https://modrinth.com/plugin/simple-voice-chat) 1.20.1, for the radio

**Updates:** new versions come out on CurseForge and on [TaCZ-VR-releases](https://github.com/merthileyapiyor-lab/TaCZ-VR-releases/releases). The mod doesn't update itself.

On a server the mod goes **on the server too**, because bullet direction, magazines, attachments and handing guns over are done there. The server and every player need the **same version**. Flat-screen players can join and play with VR players; they see VR players holding their guns in 3D. Shots always leave the barrel, even on a server without Vivecraft.

## Controls (Quest default buttons)

| What | How |
|---|---|
| Shoot | Right trigger |
| Aim | Bring the sights or the scope to your eye |
| Reload | **A** (TaCZ's normal animated reload, works on every gun) |
| Drop the magazine | **A**, or empty left hand to the gun's magazine, **grip** (the rounds go back to your inventory) |
| Take a new magazine | Left hand to the pocket on your hip, hold **grip** |
| Insert the magazine | Touch it to the magazine well, it clicks in |
| Chamber a round | Grab the slide/charging handle with **grip**, pull back, let go |
| Two-handed grip | Left hand to the handguard |
| Buttstroke / bayonet | Push the gun forward fast |
| Attach a part | Hold the part in your left hand; a green marker shows where it goes. Bring it close and it snaps on. Red means it doesn't fit |
| Remove a part | Empty left hand to the part (yellow marker), hold **grip** for about a second |
| Hand a gun over | Hold it out to a friend's hand, **grip** |

## Features

- **3D gun in hand:** the grip sits in the controller and the barrel points where the controller points. Reload, shooting and slide animations play.
- **Bullets from the barrel:** shots leave the muzzle in the direction the gun points. The sights are zeroed at 25 blocks (`zeroDistance`).
- **Working scopes:** magnifying scopes show a truly zoomed picture and reticle inside the lens, at the scope's own magnification. Red dots and holo sights work as normal.
- **Hands on the gun:** your own hands are drawn gripping the gun, and the left hand carries the magazine during TaCZ's reload animation.
- **Other players see it:** VR players' arms reach from the shoulder to the grip, with muzzle flash, slide and reload animations.
- **Hit feedback:** your arm buzzes on a hit, stronger on headshots, long on kills (`hitFeedback`).
- **VR comfort:** no camera-turning recoil and no walking sway. The gun kicks up and buzzes instead. No HUD crosshair.
- **Which part fits which gun:** in VR, a small label above your hand shows whether the part you're holding fits the gun in your hand, and which guns in your inventory it fits (`attachmentHints`).
- **By hand or automatic?** The first time you start in VR the mod asks how you want to reload; `/taczvr reload` asks again. **By hand** is all by hand: the reload button (A) only drops the magazine, the new one comes out of the pocket on your belt (on the side of the hand that doesn't hold the gun, you can see it there while your gun needs it and your inventory has the ammo), you put it in and rack the gun if its chamber is empty. **Automatic** reloads by itself when the gun is empty.
- **Rounds by hand:** guns with no magazine to change (revolvers, tube shotguns, bolt actions) take loose rounds from the same pocket: hold grip and touch the gun, one round or a handful per touch. `handRounds = false` turns it off.
- **AK magazines rock in:** guns of the AK family (`ak47`, `ak74m`, `rpk`, `svd`, gun packs' AKs too) take their magazine like the real thing. Bring it to the well with its bottom tilted forward so it hooks in, then rock it back until it clicks. To take it out, grip it and rock it forward. `/taczvr config tiltMagazines` lists the guns; `none` makes every magazine go straight in.
- **Two knives in your hand?** If a player body or resource pack already draws LesRaisins / DeltaForce items in your VR hand, `/taczvr config lrItemsInHand off` hides ours.
- **Gun on your back:** with no gun in your gun hand, reach over your shoulder with it and press grip: the gun you held last comes into your hand with a buzz, selected in the hotbar or swapped in from the rest of the inventory. The gun hand is your main hand (the left one when left-handed). Vivecraft's backpack switch for that hand waits meanwhile; `backDraw = false` turns it off.
- **Dual pistols:** a gun in each hand; the left one fires with the left trigger and **A** reloads both (`dualWield`).
- **Left-handed players:** with Main Hand: Left, the flat-screen first-person gun is mirrored, others see the gun in your left hand, and in VR the arms swap (`leftHandedGuns`).
- **Riot shields** stop bullets while you hold them in front of you, and **lasers** are visible to everyone.
- **Atmosphere:** gunshot echo in caves (`gunEcho`), bullet whiz past your head, muzzle flash lighting up the dark (`muzzleLight`), and VR high fives (`highFive`).

## TaCZ VR items

All in their own **TaCZ VR** creative tab, all craftable, and all except the goggles are real 3D models in hand and in the world.

- **Hand grenade:** press **A** to pull the pin (4 s fuse), swing your arm and let go. It flies with your throw.
- **Flashbang:** whites out the screen of whoever looks at it, with ringing ears. Less if you look away, almost nothing behind a wall. Mobs nearby are stunned.
- **Smoke grenade:** a big cloud for 20 seconds that mobs can't see through.
- **Combat knife:** stab forward in VR. From behind it does 2.5× damage.
- **Medical syringe:** heals 4 hearts. In VR, push it into your other forearm or a friend. It also gets a downed friend back up.
- **Night vision goggles:** worn as a helmet. Toggle with **B**, or touch them in VR and press grip.
- **Blood vision goggles:** worn as a helmet. In VR, hold your gun hand at the side of your head (flat screen: hold **K**). The world turns dark red, and every living thing within your render distance glows red, even through walls. Pull the hand away and it fades. The idea comes from Vampirism's blood vision; the code is this mod's own.
- **Grappling hook while carrying (Carry On):** carrying something empties both hands, so then the hook works from the inventory. Use (A) aimed far fires it and pulls you along with what you carry, use again lets go; use at a nearby block still puts down what you carry.
- **Dual vision goggles:** both goggles in one. Wear one pair and drop the other onto it in the inventory, or craft the two together. In VR, the right side of your head (+ grip) switches night vision (**B**), and a hand held at the left side shows blood vision (**K**). Both can be on at once.
- **Grappling hook:** grabs where your hand points, as far as your render distance reaches (anywhere you can see), the moment you click. It pulls you there and you hang with no fall damage. Click again to let go.
- **Radio:** hold use (in VR, hold it to your mouth) and everyone with a radio hears you, however far away, with a crackly radio sound. In team matches only your team hears you. Needs Simple Voice Chat on everyone.

## Game menu

A **⚔ Game** button appears at the top left of the Esc menu for ops, the world host, and the player UUIDs under `[trusted] players` in `config/taczvr-common.toml`. By default that list holds the TaCZ VR author's account (avcibora), which also gets the assist menu; remove it to take that away. Nobody really dies: at 0 health you fall and lose nothing, and everyone gets their game mode back at the end.

- **First to fall loses**
- **Last one standing**
- **Team match:** random red and blue teams, no friendly fire
- **Three lives**
- **Zombie waves:** survive together, no friendly fire
  - Downed players crawl and can be revived by a friend crouching next to them for 3 seconds, or with a syringe.
  - Points for kills, revives and waves, and a shop between waves (**J**). Everything bought with points is taken back when the round ends.
  - A giant boss zombie every 5 waves.

## With LesRaisins Tactical Equipments

Its knives, grenades and medkits draw nothing in first person outside its own hand animation, so in VR TaCZ VR draws them gripped in your VR fist, pointing where your hand points. Melee packs built on it work the same, for example the **DeltaForce Melee Pack** (its 0.2.0 knives were tested). LesRaisins isn't changed or bundled.

**VR melee:** with one of its weapons in hand, swing your arm and LesRaisins' own attack runs: the pack's damage factor, combos, cooldown and sounds, aimed where your hand points. A quick thrust along the blade is the pack's **special attack** (x1.5 damage on DeltaForce knives), and the trigger does a normal attack. Your arm buzzes on a hit. Vivecraft's plain punch-style hit is off with these weapons, so nothing hits twice. The pack's lunge forward is off in VR to avoid motion sickness, and snap turns or teleports don't count as swings. `lrMeleeSwing = false` turns it off.

## With EnhancedVisuals

EnhancedVisuals paints blood, blast blur and faded colors over the whole screen. In VR that screen is Vivecraft's HUD panel at your hand, which turned solid black with the blood on it. TaCZ VR keeps EnhancedVisuals' picture off while you're in VR; its sounds (heartbeat, ringing after a blast) stay, and flat screen play is unchanged. EnhancedVisuals itself isn't changed or bundled.

## Gun packs

TaCZ gun packs work without any setup: TaCZ VR has no list of guns, it reads each gun's model bones (grip, muzzle, sights, magazine) the way TaCZ's own first person does. Tested in VR with Cold War Guns, Classics Reborn, World War 2 and the Fallout fix (218 guns): every gun sits in the hand, aims down the barrel and fires from its muzzle, and all but two also take hand magazine swaps (those two reload with **A**).

If a pack's gun is too big or too small in your hand, give it its own size in `scaleOverrides` in `config/taczvr-client.toml`, for example `"ww2:kar98k=1.2"`.

The World War 2 pack's zip (1.0.4) has three files with broken names that TaCZ can't open; unzip it into the `tacz` folder and it loads.

## Settings

| Command | What it does |
|---|---|
| `/taczvr` | Shows the current values |
| `/taczvr scale 0.3` | Gun size |
| `/taczvr grip 0 -0.01 0.03` | Where the grip sits relative to the controller, in metres |
| `/taczvr pitch 10` | Tilts the barrel up or down, in degrees |
| `/taczvr aimline` | Draws the bullet path as a red line |
| `/taczvr config` | Lists every client setting. `/taczvr config <setting>` shows one and what it does, `/taczvr config <setting> <value>` changes it (on/off, a number, or a comma separated list) |
| `/taczvr server` | The same for the server's settings: everyone can look, only ops can change them |
| `/taczvr hands` | Which hands show while holding a gun: on the gun (default), Vivecraft's own hands, or none (for player bodies or packs with their own arms, no third arm). With Vivecraft's "Show Player Hands" off, no hand is drawn on the gun either |
| `/taczvr reset` | Back to defaults |

Everything else is in `config/taczvr-client.toml` and `config/taczvr-common.toml`; each feature can be turned off there.

## Known limits

- Shaders (Oculus/Iris): the scope picture is drawn after the pack is done, so it no longer goes dark or white; the gun in hand and the scope were tested with Complementary Reimagined. Other packs may still break them.
- Other players don't see a VR player's manual magazine changes.

## Building

Built for Java 17; Gradle itself runs on Java 25 and fetches it if needed. Gradle downloads TaCZ, Vivecraft and Simple Voice Chat from Modrinth's maven.

```
./gradlew build
```

The jar is `build/libs/taczvr-1.20.1-fabric-<version>.jar`.

`./gradlew runClient` starts a dev client. `./gradlew runClient -Pselftest` runs the built-in self-test: it fakes VR poses and checks shooting, reloading, attachments, the items and the game modes, then closes the client. `-Ptestonly=hook` (also `models`, `deagle`, `zombie`, `hint`, `lr`, `backdraw`) runs only one part. `-Ptestonly=gunpacks -Prundir=run-gunpacks` holds, aims and fires every gun of the gun packs in `run-gunpacks/tacz` (`-Ppacks=ccrp,ww2` for only some), in a game folder of its own so the packs don't change the other checks. `-Pnovoice` starts without Simple Voice Chat. `-Pshaders -Ptestonly=shaders -Prundir=run-shaders` adds Oculus and Embeddium from `libs/` and saves VR eye pictures of a gun and a scope with a shader pack (the same without `-Pshaders` in `run-nullvr`, to compare).

## Licence

[MIT](LICENSE). TaCZ, Vivecraft and Simple Voice Chat are separate mods under their own licences and are not included.
