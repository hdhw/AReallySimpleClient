# AReallySimpleClient

A free, open source Minecraft 1.8.9 PvP client with its own menus, HUD and cosmetics. It was called Whisker up to 0.6.0. Every cosmetic is free, and there's nothing to buy.

![Throwing yourself across the menu, then a small you across the snow](docs/throw.gif)
![Outfits with ears and tails, next to Mini You](docs/outfits.png)
![Waypoints with a compass, and twenty HUD parts](docs/waypoints.png)
![Comic hits, color moods, footprints and a hat of light](docs/more.png)
![Menu](docs/menu.png)
![Before, then the same player after adding a PNG: with armor, with a cape and in first person](docs/skins.png)
![Skin page](docs/skin-page.png)
![Wardrobe](docs/cosmetics.png)
![Emotes](docs/emotes.png)
![Lyrics in the air, a painted sky, emotes and trails](docs/visuals.png)
![Title screen](docs/title.png)

## Install

You need Windows and [Prism Launcher](https://prismlauncher.org) with your Microsoft account signed in.

**Without building**
1. Get `areallysimpleclient-prism-*.zip` from the [latest release](https://github.com/hdhw/AReallySimpleClient/releases/latest).
2. In Prism, choose **Add Instance > Import** and pick the zip.
3. For the high FPS, download these four and put them in the instance's `mods` folder (**Edit > Mods > Add file**): [Argentum 1.3.2](https://modrinth.com/mod/argentum/version/1.3.2), [Pylon 0.3.3](https://modrinth.com/mod/pylon/version/0.3.3), [Sarcio 1.2.1](https://modrinth.com/mod/sarcio/version/1.2.1) and [OSL 0.22.2](https://modrinth.com/mod/osl/version/0.22.2). AReallySimpleClient runs without them, only slower. They aren't in the zip because Argentum doesn't allow copies.

To update, swap `areallysimpleclient-*.jar` in the `mods` folder for the new one. Coming from 0.6.0 or older, take out `whisker-client-*.jar`; your settings, skins and capes move over by themselves. Other 1.8.9 setups with [Ornithe](https://ornithemc.net) may work too, but only this one is tested.

**From source**

With Java 25 installed:

```powershell
git clone https://github.com/hdhw/AReallySimpleClient
cd AReallySimpleClient
.\gradlew.bat install
```

This builds AReallySimpleClient, makes an `AReallySimpleClient` folder in Prism with all five mods, and puts a shortcut on your desktop. Your other Prism folders are left alone. The first launch downloads Java 25 and the game files. Run the last line again to update; worlds, settings and profiles stay.

## Use

**Right Shift** opens the menu. You can also get there from the title screen or the pause menu.

| | |
|---|---|
| HUD | FPS, CPS, ping, reach, combo, coordinates, potions, clock, keystrokes, armor, speed, direction, server, play time, memory, healing, held item count, saturation, session stats, stopwatch, day, biome, lyrics, compass, inventory view, FPS graph, lowest FPS, mouse strokes, arrows, blocks, pearls, resources, bow charge, food info, movement, server speed (TPS), players online, block info, XP, distance walked, view angles, portal coordinates, light, weather, date, texture packs, session bests, countdown, your own text. The arrows at the top right (**Move HUD**) let you drag to move, scroll to resize and right-click to edit |
| PvP | Toggle sprint and sneak, 1.7 block hitting, hit delay fix, hurt camera strength, custom crosshair, hit marker, hit color, hit particles, kill effects, hit sound, click pulse, low fire, hitboxes, steady FOV, low health glow, kill sound, steady camera, no stuck arrows, durability warning |
| Chat | Kill Say, Auto GG, name ping, chat time, stacked repeats, 2000 lines of history, ping as numbers in the player list, chat filter, highlighted words, a star for friends, three quick messages on keys, chat faces (`:shrug:`), right click to copy, keep chat, smooth chat, chat background |
| Fun | Mini You (hold G to grab, let go to throw), lyrics in the air, 24 emotes (hold B, scroll for more), player trail, shot trails, jump rings, sparkles, painted skies with shooting stars, a pet that talks and has a name, comic hits, fireworks when a game ends, footprints, hat of light, tiny, giant or upside down you |
| Visual | Waypoints (N), zoom (C, scroll to go further), freelook (Left Alt), fullbright, scoreboard, block outline, time changer, clear weather, hand view, item physics, motion blur, stretched view, boss bar, own name tag, TNT timer, enchant color, color moods, cinematic bars, nick hider, clean name tags, item labels, item details, clear inventory, smooth hotbar, no pumpkin blur, hide your armor, chunk borders |
| Speed | Max FPS mode, entity distance, no fog, 30 FPS in the background, fast world switch, fewer particles, hide things, menu FPS |
| Tools | Key notes, reconnect button, confirm disconnect, copy screenshots, skip front view, break reminder |
| Wardrobe | 140 cosmetics: 34 capes, 38 hats (10 are ears), 14 face pieces, 12 wings, 10 tails, 11 auras, 21 pets. Point at one to try it on, click to wear it, pick a colour below yourself. Drag beside yourself to spin, or grab yourself and throw |
| Skin | Wear any skin PNG right away, on you or on everyone. Classic or slim arms |
| Waypoints | Every place you marked in this world. Click a dot to change its color |
| Profiles | Separate setups that you can copy and paste as text |

For your own cape, put a PNG in the folder that **Wardrobe > Capes > Your own** opens.

**Change your skin in-game**

1. Open **Skin** in the menu and press **Add PNG**, or drop files in the folder that **Folder** opens.
2. Pick a 64x64 or 64x32 skin. You wear it right away, without leaving the server.

Only you see it. Other players and your Minecraft account keep your real skin; to change that one, use the Minecraft launcher or website. AReallySimpleClient keeps a copy of each PNG in `config/areallysimpleclient/skins`. **Auto** picks slim arms when the picture has no pixels where classic arms would be. **On everyone** puts it on all players on your screen.

**Good to know**
- **Mini You** is off until you turn it on. It wears what you wear, bounces off blocks, sees stars after a hard hit, then gets up and runs back. It is only a picture: it can't hit, block or push anything, and other players can't see it.
- Click a mod's name for its settings. Its switch turns it on or off. Start typing to search.
- **Kill Say** is off by default because some servers mute people for it. Split messages with `|`, and `{victim}` becomes the name. It counts a kill when the server's kill message names you as the killer.
- **Auto GG** is on. It says gg once when a "Victory", "Game over" or "Winner:" title or message shows up, but not when a player types one. If your server words it differently, add its words under **Also when chat says**.
- Both leave at least 3 seconds between messages, and can't run commands, so pasting someone's profile is safe.
- **Lyrics** work with the Spotify desktop app on Windows, without signing in anywhere. Windows says which song is playing, and the song's title, artist, album and length go to [lrclib.net](https://lrclib.net) to find the words. That is a free database written by its users, so some songs are missing or slightly off. You then see the song's name instead, and **Earlier (seconds)** fixes the timing. Both lyrics mods are off until you turn them on.
- Shot trails only follow your own pearls, arrows and snowballs. The game doesn't say who threw what, so it goes by things that appear next to you right after you used an item.
- **Waypoints** are saved per server and world, in `config/areallysimpleclient/waypoints.json`. The one for your last death adds itself. They only know places you marked yourself.
- **Nick Hider** changes your name on your screen only, for videos. Everyone else still sees the real one.
- **Quick Messages** can't run commands, for the same reason as Kill Say.
- **Item Labels** and the inventory view only show what you could see anyway, and walls hide the labels.
- **Hitboxes** are the same boxes as F3+B, and walls still hide them.
- **TNT Timer** counts the normal 4 second fuse. The server doesn't send the real one, so it is off where a server changes it.
- Only you can see your skin, cosmetics, emotes and effects. There is no server behind them, and none of them send anything to the server you play on.
- Freelook and the hit delay fix are off by default because some servers ban them. Hypixel does not allow freelook. Check the rules first.

## FPS

Measured with version 0.4.0 on a laptop with an i5-13420H and RTX 2050 at 1280x720, 12 chunks, fancy graphics, same world, spot and view, with no other game open.

| Median FPS | Looking ahead | 1% low | Looking at the sky | Third person | 40 zombies |
|---|---|---|---|---|---|
| Vanilla 1.8.9 | 299 | 176 | 459 | 271 | 248 |
| AReallySimpleClient | 981 | 284 | 1268 | 699, wearing one of each | 739 |
| AReallySimpleClient, Max FPS mode (6 chunks, fast graphics) | 1192 | 392 | 1345 | 945, wearing one of each | 893 |

Every number is the average of two runs, taken in turns. 0.6.0 took as much time per frame as 0.5.0 when both were tested in turns. One run of 0.8.0 got 958, 1364, 724 and 775 FPS in the same four views, so it is about as fast.

- **1000 FPS:** Max FPS mode gets there while looking at the world. The normal setup got 955 and 1006.
- **With every visual on at once** (lyrics, sky, sparkles, trails, blur and the rest) it was 729 FPS against 978 without, or 806 against 1082 in Max FPS mode. The painted sky costs the most.
- **With everything new in 0.8.0 on at once** (all 26 new HUD parts, waypoints, mood, footprints and more) it was 685 FPS against 918 without, which is 0.21 ms more per frame. One HUD part costs about 0.006 ms.
- **A hot laptop or a second game** can cut these in half.
- **Cosmetics** cost about 0.2 ms per frame when you wear one of each. The open menu costs about 0.4 ms (0.6.0), and nothing when closed.
- The speed comes mostly from Argentum and Sarcio.

Measure it yourself, with other games closed:

```powershell
.\gradlew.bat runSmoke -Pbench=vanilla
.\gradlew.bat runSmoke -Pbench=client
.\gradlew.bat runSmoke -Pbench=boost
```

Each takes about a minute and writes `run/smoke-report.txt`. The test window ignores your mouse and keyboard. Compare several runs, because two runs of the same build can differ by 20% or more.

## Develop

```powershell
.\gradlew.bat build
.\gradlew.bat runSmoke
```

`build` runs the unit tests. `runSmoke` opens the real game, walks through every screen, and saves screenshots in `run/screenshots`.

**Add a feature:** add a line to `Modules.java`, then check it where it matters. It gets a menu entry, a key and saving for free.

```java
public static final Module FULLBRIGHT = module("fullbright", "Fullbright", "Lights up caves and nights", Category.VISUAL, true);
```

**Add a cosmetic:** draw it in `Hats`, `Ears`, `Tails`, `Faces`, `Auras`, `WingArt`, `PetArt` or `CapeArt`, then add a line to `Cosmetics.java`. Models are made of coloured cells with `Voxels`, and `Shape` moves the pieces. The number is its own colour; the menu passes in another when you recolour it.

```java
hat("crown", "Crown", 0xFFC23D, Hats::crown);
```

**Add something to the world:** draw it from `WorldFx.render`. `runSmoke -Pjvm=-Dsimpleclient.fx=true` takes pictures of all of these in about a minute and a half, `-Dsimpleclient.throw=true` does it for throwing, `-Dsimpleclient.skin=true` for skins, `-Dsimpleclient.extras=true` for the mods added in 0.6, `-Dsimpleclient.more=true` for the ones added in 0.8, and `-Dsimpleclient.gallery=true` for every cosmetic.

The code uses [Feather](https://github.com/OrnitheMC/feather-mappings) mappings (build 2) through [Ploceus](https://github.com/OrnitheMC/ploceus) and Fabric Loom. Want to send something in? See [CONTRIBUTING.md](CONTRIBUTING.md).

## Known issues

- After joining a world, far terrain can stay hidden until you move the camera. That is how Argentum checks what is visible.

## Not there yet

Ideas that other clients have and AReallySimpleClient doesn't. Want to build one? Open an issue first.

- A skin for one certain player, or by username
- Skins with more pixels than 64x64
- Tab list and chat that you can move or resize
- Texture pack switcher with previews
- Replays
- Linux and macOS

## Credits

AReallySimpleClient is [MIT licensed](LICENSE): do what you like with it, keep the notice, no warranty. These are downloaded at install and are not part of this project: [Argentum](https://modrinth.com/mod/argentum) (all rights reserved, so don't share a packed-up copy of the install folder), [Sarcio](https://modrinth.com/mod/sarcio) and [Pylon](https://modrinth.com/mod/pylon) (LGPL-3.0), [Ornithe Standard Libraries](https://modrinth.com/mod/osl) (Apache-2.0).

All art, icons and models here are drawn by the code or made for AReallySimpleClient. No game files are in this repo.

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
