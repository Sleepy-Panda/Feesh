# Custom Sounds

This guide allows you to set custom sounds for the alerts when you catch a rare sea creature, or drop a rare item. Sounds are played for the sea creatures and drops which are enabled in the Alerts settings.

> [!NOTE]
> The setup depends on your mod version:
> - **1.21.0 and newer**: sounds are configured via mod settings, see [Mod version 1.21.0+](#mod-version-1210).
> - **1.20.0 and older**: sounds are configured via JSON files, see [Mod version 1.20.0 and below](#mod-version-1200-and-below).

## Table of Contents

- [Sound Files](#sound-files)
- [Mod version 1.21.0+](#mod-version-1210)
- [Mod version 1.20.0 and below](#mod-version-1200-and-below)
  - [Quick Start](#quick-start)
  - [Reset to default](#reset-to-default)

## Sound Files

The folder `<MC>/config/feesh/sounds/` is created the first time the mod launches. Put your custom `.ogg` files there. You can add more files while game is open, no need to exit/restart.

Default built-in game sounds (`feesh_*.ogg`) are already inside the mod. They do not need to be copied into this folder.

## Mod version 1.21.0+

1. Make sure `Meme` sound mode is selected in the mod settings.
1. Prepare your custom sounds converted to the **`.ogg`** format.
    - Convert them using online tools, just renaming `.mp3` to `.ogg` will not work!
1. Copy `.ogg` files into the sounds folder. There's an `Open sounds folder` button in the sound settings.
1. Test sounds in-game using command `/feeshPlayTestSound filename.ogg`.
1. Open the mod settings -> `Alerts` -> `Sea creature sounds` / `Rare drop sounds`, and set the sound file name for the sea creature / drop.
   - You can do it for sea creatures / drops you have alerts enabled for, and ignore the rest.
   - Changes are applied on closing settings GUI; no game restart is needed.

> [!NOTE]
> If you used custom sounds in mod version 1.20.0 or older, your `userCatchSounds.json` / `userDropSounds.json` files are automatically migrated into the settings on the first launch of 1.21.0+. The old files named `*.json.backup` can be safely deleted.

## Mod version 1.20.0 and below

**This is legacy guide no more applicable for 1.21.0 and above!**

### Quick Start

1. Make sure `Meme` sound mode is selected in the module settings.
1. Prepare your custom sounds converted to the `.ogg` format.
1. Copy them into `<MC>/config/feesh/sounds/` (the folder is created on MC launch).
1. Test files in-game using command `/feeshPlayTestSound filename.ogg`.
1. Update `<MC>/config/feesh/userCatchSounds.json` or `<MC>/config/feesh/userDropSounds.json` to select which custom sound to use for specific alerts (see [Alert Configuration Files](#alert-configuration-files)). Changes are applied on file save; no game restart is needed.

### Reset to default

- Close the game.
- Navigate to the mod's config folder - `<MC>/config/feesh/`.
- Remove `userCatchSounds.json` and/or `userDropSounds.json` files.
- Restart your game, it will regenerate the files with default embedded sounds.

### Alert Configuration Files

The alert configuration files are located at:

```
<MC>/config/feesh/userCatchSounds.json
```

and

```
<MC>/config/feesh/userDropSounds.json
```

Those files define which sound should be played for each rare catch / rare drop alert. They contain default embedded sound names, which can be replaced with the custom files you have in the folder.

Both json files are automatically created on game launch. Then you can edit them while the game is open, changes are applied on save.

#### userCatchSounds.json File Structure

The file has the following structure:

```json
{
    "YETI": {
        "source": "feesh_notification.ogg"
    },
    "REINDRAKE": {
        "source": "feesh_notification.ogg"
    },
    "THE LOCH EMPEROR": {
        "source": "custom-sound.ogg"
    },
}
```

Each key is the name of a sea creature in uppercase (e.g., "YETI", "REINDRAKE", "THE LOCH EMPEROR").

The `source` field contains the sound file name:

- For custom sounds: use the file name from `config/feesh/sounds` (e.g., `"my-custom-emperor-sound.ogg"`)
- For embedded mod sounds: keep the built-in file name (e.g., `"feesh_notification.ogg"`)

#### userDropSounds.json File Structure

The file has the following structure:

```json
{
    "PET_ITEM_LUCKY_CLOVER_DROP": {
        "source": "feesh_oh-my-god.ogg"
    },
    "RADIOACTIVE_VIAL": {
        "source": "feesh_minecraft-challenge-completed.ogg"
    },
    "DYE_MIDNIGHT": {
        "source": "feesh_giga-chad.ogg"
    },
}
```

Each key is the ID of a rare drop in uppercase.
For pet IDs, `;4` suffix means Legendary, `;3` - Epic, `;2` - Rare, `;2` - Uncommon, `;1` - Common. E.g. `FLYING_FISH;4` is a Legendary Flying Fish.

The `source` field contains the sound file name:

- For custom sounds: use the file name from `config/feesh/sounds` (e.g., `"my-custom-dye-sound.ogg"`)
- For embedded mod sounds: keep the built-in file name (e.g., `"feesh_notification.ogg"`)
