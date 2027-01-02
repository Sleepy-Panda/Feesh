# 1.22.0

Released on: ???

## Features

- Added 26.4.x support.
- Added toggle to hide High Class Archfiend Helmet doubled/deleted messages [disabled by default].
  - Can be enabled for all messages, for specific item rarities or item names.
- Added toggle to hide all lootshare chat messages [disabled by default].
  - Same as existing toggle for Frozen Blaze armor, but new toggle hides messages always.
- Added party chat command `!feesh sc <name>` / `!feesh sctotal <name>` to query how many of the specific sea creature was caught.
- Added more aliases to different party chat commands (e.g. `profits` / `profit`, `totalprofit` / `profittotal`, etc.

## Bugfixes

- Fixed Enchanted Cooked Pufferfish not being counted by Fishing profit tracker.
- Changed the way how random message ID is created, to avoid generating random letters sequence that contains "prohibited" word. 
- Hopefully fixed issues with mod data reset when PC crashed/power outage happened.
- Fixed wrong rounding of "1B" number shown as "1000M".

# 1.21.0

Released on: 2026-12-18

## Features

- Added support of High Class Archfiend helmet:
  - Alerts have new toggle, templates and custom sound for DELETED rare drops
  - There is separate counter in alert/pchat message for DELETED drops (how many deleted)
  - Counter for normal and DOUBLED drops now shows how many items you actually gained in the session
  - Chat cleanup can hide DOUBLED/DELETED messages by item rarity or name, with item exceptions [disabled by default]
- Custom sounds for sea creature catch alerts and rare drop alerts are now configured in the mod settings (`Alerts` -> `Sea creature sounds` / `Rare drop sounds`).
  - No more editing `userCatchSounds.json` / `userDropSounds.json` files.
- Added Hub tracker with Hub Guardian/Water Hydra catch statistics [disabled by default].
- Added option to filter out useless hotspots by perk for "Hotspot spawned" alert/waypoint.
- Added `Mute Dolphin's stunned sound` setting to mute sound of Dolphin pet stunning sea creatures [disabled by default].
- Added integration with RFU pchat sea creature messages - they also trigger rare catch alert now.
- Added `!f` as an alias to `!feesh` party chat command.
- Added `!feesh dhc` party chat command (sends DH% from Sea creatures tracker [Session]).
- Added "Include max level pets" toggle to Fishing profit tracker.
- Added Frog Prince to "Share rare sea creatures location to the ALL chat" setting dropdown.
- Added toggle to disable sound played when new sea creature appears in the HP tracker: `Play sound on new sea creature`.

## Bugfixes

- Fixed NPC prices for new common pets.

# 1.20.0

Released on: 2026-12-09

## Features

- Added `{scRarityName}` variable for custom Sea creature alert templates. Insert it into a template to show mob rarity - Legendary, Mythic, etc.
- Adjusted drop tables after the Fishing Outpost update.
- Added Common fishing pets for alert/pchat settings, and removed non-Common pet rarities that are not dropping from sea creatures anymore.
- Removed "Wrong pets offered to Kat" because of pet drop changes.
- Added Golemheart Lantern to the deployables tracker/alert.

## Bugfixes

- Fixed fishing Dyes being counted in the Fishing profit tracker when clicking them in Vincent menu.
- Migrated outdated bait names in the Fishing profit tracker -> Costs.
- Ignore last bazaar order sent to sacks from counting in the Fishing profit tracker.

# 1.19.0

Released on: 2026-12-06

## Features

- Added new sea creatures and drops for upcoming Fishing Outpost update.
- Added settings to customize sea creature catch alert titles/subtitles (own/party, normal and double hook, cocoons).
- Added settings to customize rare drop alert titles/subtitles (own/party).
- Adjusted text shown for the default title/subtitle (e.g. hidden own IGN for own catch/drops).
- **For settings above, you may need to adjust the templates to hide excessive information that you don't want!** Some old settings toggles were dropped in favor of using templates.
- Added an alert when trying to fish with a rod-like tool (Grappling Hook, Zombie Commander Whip).
  - [disabled by default] might be useful for those who have items looking like a vanilla rod because of resource pack.

## Bugfixes

- Fixed setting toggle not being respected for Personal cap alert.
- (hopefully) Fixed Dye-related features not working for lootshared Dyes, because of them having new message.
- (hopefully) Fixed parsing of own player name shown in the alerts when conflicting with "New SB Level Colours" from NopoMod.

## Other

- Removed support of 26.1.
- Refactored Gradle build flow, and updated Gradle to the latest version (9.9.2).
- Replaced a couple of Regex usages with more lightweight checks.

# 1.18.3

Released on: 2026-11-24

## Bugfixes

- Fixed drops counted twice in Fishing profit tracker because of Compactor changing item type.
- Removed "Rare drop" chat message for Torn Cloth, as there is one from Hypixel now.
- Fixed double whitespace in Obfuscated trophies for Fishing profit tracker.

## Features

- Removed alert when sack fishing drops go into inventory. It seems not needed anymore with new Compactors system.

## Other

- Replaced Regex usage with more lightweight checks for sea creature catch messages.

# 1.18.2

Released on: 2026-11-19

## Bugfixes

- Fixed sacks drops counted in Fishing profit tracker after enabling compactor.
- Fixed lootshared shards to not appear in Fishing profit tracker.
- Fixed "Hide lootshare messages when in Frozen Blaze" not working for shards.
- Forcefully count Singed Powder in Fishing profit tracked based on RARE DROP message
  - This is shitty workaround; [Sacks] +X items Hypixel message does not list some valuable items because of too many items picked up.
  - Hoping this to be temporary...
- Adjusted Out of bait alert, to not show Supercraft chat button for not craftable baits.
- Fixed outdated sea creature rarities for Moonglade Marsh.

## Features

- Made party chat message for Carrot King disabled by default.
- Show old and new bait in the title for Bait changed alert.
- Added `/feeshPartyCommandsHelp` to see guide for available !feesh party chat commands.

## Known issues

- Compactors update brought an issue with double drops counting in Fishing profit tracker. Both original and compacted drops arrive as [Sacks] message and get counted. It needs more effort to investigate and fix carefully.

# 1.18.1

Released on: 2026-11-18

## Bugfixes

- Fixed Thunder in a Bottle appearing in Fishing profit tracker when you collect Thunder sparkles.
- Fixed Bottle charge progress slot rendering not working for Thunder bottles (after Hypixel changed bottle names).

# 1.18.0

Released on: 2026-11-17

## Features

- Added option to alert on a new Hotspot & draw a waypoint when nametag is loaded [disabled by default].
- Added new rare drops for alert/pchat feature.
- Added ability to move GUIs using arrow keys in `/feeshMoveAllGuis`.

## Bugfixes

- **Fixed features not working with new rare drop chat message format.**
- Fixed Shuriken not showing in "Sea creatures HP" tracker.
- Fixed "Hide Trophy Frog/Trophy Fish catch messages" feature not working after Hypixel changed chat message format.
- Adjusted alerts be played with a delay, when a few of them happen at the same time. Before, they were overlapping.
- Fixed double alert played for own Reindrake, when both "Alert on any Reindrake" and "Rare catch alert" enabled.
- Made all features consume original chat messages, to avoid conflicts when other mods cancel chat message before Feesh handles it.

# 1.17.0

Released on: 2026-11-01

## Features

- Added party chat commands `!feesh c/h` (`!feesh catches/h`) and `!feesh sc/h`.
- Simplified way of customizing sounds for catch/drop alerts. No resource pack is needed anymore!
  - Now .ogg sounds should be just copied directly to the `config/feesh/sounds` folder, instead of resource pack. No game restart needed.
  - Editing of `userCatchSounds.json` and `userDropSounds.json` also requires no game restart.
  - If you had resource pack, sounds from it should work for now, but you can remove it and migrate to new approach.
  - Updated guide: [Custom sounds guide](https://github.com/Sleepy-Panda/Feesh/blob/develop/docs/Custom%20sounds%20guide.md)
- Added new drops from Magic Find rework Alpha to be recognized by Fishing profit tracker.

## Bugfixes

- Fixed "supercraft" chat button not working when Raw Cod overflows into the inventory.
- Fixed broken Deployables tracker/alerts for Umberella that has a skin.
- Fixed hatched Dragon pet eggs (level 100) being added to the Profit tracker.
  - Basically they were counting twice, at level 100 and then 200.
- Slightly randomized achat messages to see if it helps with avoiding "you cannot send the same message twice" when sharing boss coords.

# 1.16.0

Released on: 2026-10-18

## Features

- Added option to replace lava with water and remove orange lava fog for Crimson Isle/CH [disabled by default].
  - You can also tint the water with any color.
- Added party chat commands to let your party explore mod data from the trackers. Responds in party chat when someone sends `!feesh` commands:
  - `!feesh profit` - shows the profit for Fishing profit tracker [Session]
  - `!feesh profittotal` - shows the profit for Fishing profit tracker [Total]
  - `!feesh profit top1` - shows the top profit item for Fishing profit tracker [Session]
  - `!feesh profittotal top1` - shows the top profit item for Fishing profit tracker [Total]
  - `!feesh profit <item name>` - first match by full/partial item name for Fishing profit tracker [Session]
  - `!feesh profittotal <item name>` - first match by full/partial item name for Fishing profit tracker [Total]
  - Planning to add more commands in the future; let me know what commands would be useful!
- Made sea creatures HP display more compact and colored sea creature names according to their rarity.
- Added % to catch types in Treasure fishing tracker.
- Added Pumpkin Guts to the Fishing profit tracker (new drop on alpha).

## Bugfixes

- Disabled Treasure/Golden Bait being counted in the profit tracker (until Hypixel fixes bug or I fugure out workaround).
  - It's intended to be counted as profit when bait is added by Seal pet, but in fact Hypixel sends both refunded baits and new baits in sacks pickup message, so I can't easily distinguish source.
- Fixed double counting of Treasure shards that go to the inventory instead of hunting box (e.g. Salmon Shard).

# 1.15.1

Released on: 2026-10-07

## Features

- Changed Nutcracker to not be enabled in alert/highlight/HP tracker by default for new users.

## Bugfixes

- Fixed shards caught as a Treasure not going into Fishing profit tracker.
- Fixed coins caught as a Treasure not going into Fishing profit tracker.

# 1.15.0

Released on: 2026-10-06

## Features

- Added Minecraft 26.3 support.
- Added option to toggle showing profit lines (Profit, Costs, Net profit) in Fishing profit tracker.
  - By default, Costs and Net profit is shown.
  - New settings replace previous "Track costs" setting! If you had Costs disabled, turn off Show Costs and Show Net profit.
- Added option to track Catches & Catches/hour in Fishing profit tracker. You can disable it in settings.
  - Hover over the Catches line while in inventory to see details such as profit per catch.
  - You can initialize your past [Total] counter, using the commands from [the guide](https://github.com/Sleepy-Panda/Feesh/blob/develop/docs/Editing%20profit%20tracker.md#editing-catches).
- Renamed command which resets data in the current fishing session - from `/feeshBulkResetTrackers` to `/feeshBulkResetFishingSession`.
- Added option to show fishing rod parts abbreviations (Hook, Line, Sinker) in the item slot [disabled by default].
- Added support of new Fishing Bait Sack for existing Alert when bait usage is disabled.
- Added alert on weather event starting soon [disabled by default]. Also now you can select weather types for starts soon/ends soon alerts.
- Personal Bests:
  - Adjusted output of `/feeshPersonalBests` command to show PB date and description when hovering.
  - Added Personal Best for Treasure catch streak (longest streak of treasure/junk catches in a row until a non-treasure catch).
  - Added Personal Bests for Great treasure streak and Outstanding treasure streak.
  - Made PB title stay a bit longer on the screen.
- Made Magma Pillar shown in "Only rare" sea creatures tracker view.
- Announce pickup of Hunk of Blue Ice into Fishing profit tracker (as they are somehow expensive), removed it for Walnut.
- Show 2 decimals instead of 1 for big profit numbers (billions).

## Bugfixes

- Fixed maxed T-Rex pet not triggering alert and not going into Fishing profit tracker.

## Other

- Added `/feeshDebugLogPartyChatMessages` command to toggle duplicating outgoing party chat message into local chat.

# 1.14.0

Released on: 2026-09-14

## Features

- Added option to track & show costs (spent bait, shurikens, Moby-Duck) in Fishing profit tracker. This also shows net profit after subtracting costs from total profit. You can disable it in settings.
  - Hover over the Costs line while in inventory to see details.
  - Not shown when NPC Price mode selected.
- Improved settings search:
  - You can search for version-specific features in /feesh settings GUI (e.g. search for 1.14.0 to see new settings added in this version).
  - You can provide search query when calling /feesh command: `/feesh 1.14.0` or `/feesh profit tracker`.
- Weather update preparation:
  - Renamed `/feeshSpiderDenRainSchedule` to `/feeshWeatherSchedule` and changed its output to show upcoming Mild / Extreme weather events schedule.
  - Removed old Rain timer overlay/alert and added new Weather timer/alert working for all new weather-affected worlds. **Please re-enable in settings if you need it!**
  - Removed "Blizzards started" counter from Personal Bests, because Blizzard in a Bottle will become a mixin after the update.
- Added alert when a fishing drop (e.g. raw fish) overflows into your inventory, meaning sack is full [disabled by default]. It offers buttons for Supercrafting a compacted item / Bazaar sell.
- Added "Alert when Day/Night started" when Skyblock time hits 6:00am or 7:00pm [disabled by default]. Can be useful for swapping Light/Dark baits or other activities.
- Trackers commands adjustments:
  - Added command to search item data in Fishing profit tracker:
    - `/feeshGetItemFishingProfitTracker` / `/feeshGetItemFishingProfitTrackerTotal`
    - Pass item ID or full/partial item name as argument
    - [Guide](https://github.com/Sleepy-Panda/Feesh/blob/develop/docs/Editing%20profit%20tracker.md#getting-tracker-items)
  - Renamed some commands to edit Fishing profit tracker, to follow consistent naming style.
  - Adjustments to editing Treasure fishing tracker data:
    - Allowed 0 as Treasure Dye drop count in `/feeshSetTrackerDrops` command, to initialize catches before your first Treasure Dye.
    - Added `/feeshSetTreasureCatches` / `/feeshSetTreasureCatchesTotal` to set Good/Great/Outstanding catches counts for Session and Total mode.
    - Added [Editing treasure fishing tracker guide](https://github.com/Sleepy-Panda/Feesh/blob/develop/docs/Editing%20treasure%20fishing%20tracker.md).

## Bugfixes

- Removed Corruption I book from profit tracker as they are not in the drop pool anymore.
- Fixed outdated amount of Lotus when calculating profit for some trophy frogs.
- Removed Bayou Travel Scroll from `/feeshJunkerJoelShopPrices` command output.
- Fixed Tadgang's tadpoles nametags not being hidden after changing their mob level.
- Fixed NPC price for Foraging Exp Boost profit tracker drop.
- Fixed sacks items counting in the Fishing profit tracker after sending stash to sacks.
- Aligned elapsed time calculation for Fishing profit tracker and Efficiency tracker.

# 1.13.0

Released on: 2026-08-24

## Features

- Added Sea Brine (new Brineling drop) to Fishing profit tracker.
- Added Uncommon Foraging Exp Boost (Ent drop) and removed Epic Foraging Exp Boost in the Fishing profit tracker.
- Added Giant Isopod to the ALL CHAT rare catch share functionality.
- Added option to hide Trophy Fish/Frog catch messages from the chat for selected rarities [disabled by default].
  - You will still see newly discovered ones, but cleanup chat from already obtained trophies.
- Added option to hide lootshare messages when in Frozen Blaze armor [disabled by default].
- Added SkyHanni party chat message format for cocoon alert.

## Bugfixes

- Fixed partial Magma Pillar highlighting.
- Fixed detection if player is in Trophy armor not working sometimes when SB does not return equipped armor details.
- Fixed some cases of items not being counted into the Fishing profit tracker on pickup (e.g. while in pet menu).
- Pinned Dyes at the top of Fishing profit tracker for NPC Sell price mode.
- Made "Equip fishing armor" alert no longer repeat while the same armor is equipped.
- Made non-reforged Frozen Blaze armor no more triggering "Equip fishing armor" alert.
- Fixed "Mute Reindrake gifts" not working when killing other player's dragon.
  - There is still issue with Sound Controller overriding mute applied by Feesh.
- Fixed numbers rounding issue showing "1000k" instead of "1M" sometimes.

## Other

- Removed support of 1.21.11. RIP
- Added debug command /feeshDebugLogSounds for logging every sound played within 5 seconds.

# 1.12.3

Released on: 2026-08-12

## Bugfixes

- Track new drops in Fishing profit tracker: Goldolot Shard, Veilshroom Bunch.
- Fixed charmed shards not being counted in Fishing profit tracker, after SB changed the chat message.

# 1.12.2

Released on: 2026-08-06

## Bugfixes

- Fixed Miria's contests above Legendary not being tracked in the profit tracker.
- Show [Immune] flag for 5 seconds for Silkbreeze in HP tracker.
- Removed Rubber Snorkel from fishing profit tracker pool.
- Fixed player death alert/message not triggering when killed by a Torrid.

# 1.12.1

Released on: 2026-08-04

## Bugfixes

- Fixed Sprawl and Silkbreeze sea creature catches not being tracked (SB changed catch message).
- Adapted to new format of shards treasure messages so they are counted in profit tracker.
- Fixed NPC price for new Torrhus Canyon drops in profit tracker.

# 1.12.0

Released on: 2026-08-03

## Features

- Added "Hide Tadgang nametags" setting to hide Tadgang tadpoles (not frogs) nametags in Moonglade Marsh [disabled by default].

## Bugfixes

- Fixed Galatea functionalities not working after Hypixel renamed the island to Moonglade Marsh (Torrhus Canyon SB Update).
- Fixed "Equip fishing armor" alert showing when Hypixel does not return armor piece name / NBT data every few seconds (Torrhus Canyon SB Update).
- Fixed rare mobs highlight not applying sometimes when the server lags.
- Fixed Fishing hook timer flickering (not hiding original timer armorstand) sometimes.

## Other

- Refactored way of handling armor stand spawn events.

# 1.11.0

Released on: 2026-07-24

## Features

- Torrhus Canyon alpha:
  - Added new sea creatures, drops and alerts.
  - Added Miria's contests to fishing profit tracker.
  - Enabled hotspot functionalities on new island.
  - Added Torrhus Canyon tracker with Silkbreeze/Giant Isopod catch statistics [disabled by default].
- "Sea creatures per hour tracker" is replaced with Efficiency tracker:
  - It offers various selectable stats, such as Catches/h, SC catches/h, SC/h, etc.
  - Needs re-enabling in settings with new configuration!
- Added setting to compact rod parts in the tooltip [disabled by default] - it removes rod parts descriptions to have shorter tooltip.
- Added Octopus Tendril and Troubled Bubble rare drop alert & party chat message. Make sure to enable if you need it! (or use ALL)
- Added Plasma to the fishing profit tracker (new Mithril Grubber drop from Alpha server).
- Added toggle to use gradient color for sea creature name in "Compact sea creature catch messages" feature.
- Gradient color for mod name prefix in chat c:
- Added Flux and its variations to Deployable overlay / Deployable expiration alert.
- Added setting to control amount of seconds for alert before deployable expiration.
- Added "Alert when out of air soon" for Galatea / Torrhus Canyon.

## Bugfixes

- Fixed rare mobs highlight colors not matching new SB color schema.
- Fixed Martin NPC's bobber counted in Bobbin' Time overlay.

## Other

- Removed support of 1.21.10. RIP

# 1.10.0

Released on: 2026-07-07

## Features

- Added "ALL" option for Rare Drops (alert and party message).
  - The idea is that you can select ALL once, so all existing and future drops in the list will be always enabled. By default, config library adds new list items as unselected, so you had to manually select new ones.
- Personal Best adjustments:
  - Added Total Moby-Ducks consumed and Total Blizzards started.
  - Renamed `/feeshPersonalBest` to `/feeshPersonalBests`.
  - Made PBs not counted on Alpha.

## Bugfixes

- **Fixed rare drop-related functionalities being broken due to Hypixel changing various text symbols (such as Magic Find icon).**
  - For now this update is on Hypixel Alpha, but they might move it to Live server soon, so old Feesh versions will be broken.
  - [[July 3] 0.26 Release Candidate](https://hypixel.net/threads/july-3-0-26-release-candidate.6118706/)
- Fixed alerts not working for Pyroclasm VI book (renamed Magmarizer VI).
- Removed duplicated RARE DROP! chat alert for Singed Powder and Bobbin' Scriptures, as now there is same alert from Hypixel.
- Fixed text of negative pet level up profit in /feeshPetLevelUpProfit.

# 1.9.0

Released on: 2026-06-26

## Features

- Added support for Minecraft 26.2 (Fabric). Please let me know if you face any issues!
- Added Expertise kills counter to the Items settings section, showing exact Expertise counter on the fishing rods [disabled by default].
- Added option to set a keybind for bulk resetting multiple trackers' data, to quickly reset current fishing session.
  - You can also choose what trackers to include. By default, it's set to Fishing profit tracker, Sea creatures tracker, Sc/h tracker.
- Added option "Do not activate when wearing Trophy armor" for Fishing profit tracker [disabled by default].
- Added **Snake Eyes** drop statistics to the Bayou tracker.
  - To init your drop count: `/feeshSetTrackerDrops SNAKE_EYES <count> <titanoboas-since-last> [YYYY-MM-DD hh:mm:ss]`
  - Example: `/feeshSetTrackerDrops SNAKE_EYES 5 20 2026-06-10 23:00:00` means 5 Snake Eyes drops in total, last drop was 20 Titanoboas ago, on 2026-06-10 23:00:00.
- Reworked `/feeshSetTrackerDrops` command to accept <sc_count_since_last> parameter, added [guide](https://github.com/Sleepy-Panda/Feesh/blob/develop/docs/Editing%20tracker%20drops.md).

## Bugfixes

- Fixed Werewolf not being highlighted when selected in settings.
- Fixed slot number that enables Fishing Bag, after SB moved it.
- Made deployables overlay working everywhere in Skyblock if your deployable is placed.
- Fixed outdated "is fishing rod" item check.

## Other

- Refactored way of reading text from items / lore.
- Refactored way to detect enabled features in slot text / slot background category.
- Reused code for resetting various overlays.
- A lot of refactorings to add 26.2 support.

# 1.8.1

Released on: 2026-06-22

## Bugfixes

- (I hope) fixed various crashes and bugs appearing in lore-related functionalities.
  - It seems something was done with formatting codes in items' lore on SB side. Please report if more issues arise!

# 1.8.0

Released on: 2026-06-07

## Features

- Changed visual representation of data in Sea creatures tracker and Fishing profit tracker, to look more like a table.
- Added alert/party chat message when a new Trophy Fish discovered.
- Added option to use Ctrl+Click instead of Click to interact with overlay buttons. This might help to avoid undesired overlays interactions when in Chat/Inventory.
- Added option to set delay before players get unhidden for "Hide players near bobber" feature, to avoid players flickering on rod re-cast.
- Added alert & pchat message when dropping a **Magmarizer VI** book.
  - **Make sure to select them in the settings dropdowns if you need!**
- Added "RNG meter" for Treasure fishing tracker, to track progress towards pity.
- Added timer and alert when your Puddle Jumper is about to arrive to its destination.
  - Can be used to swap your gear before Puddle Jumper finishes its jumping and gives the loot.

## Bugfixes

- Fixed Condensed Lily Pad and Stridersurfer Shard not being tracked by Fishing profit tracker.
- Fixed blank bait name in "Out of bait soon" chat message.
- Removed RARE DROP! chat alerts for the items that now have RARE DROP! chat message from SB.

# 1.7.1

Released on: 2026-05-27

## Features

- Added Lotus Atoll tracker with while fishing on Lotus Atoll [disabled by default]:
  - Frog Prince and Puddle Jumper catch statistics
  - Prince's Crown Jewel drop statistics
- Added alert & pchat message when dropping a **Prince's Crown Jewel** and **Snake Eyes**.
  - **Make sure to select them in the settings dropdowns if you need!**

## Bugfixes

- Added Flipflopper and Seashine creatures to HP tracker and mob highlighting.
- Added Flipflopper Shard and Seashine Shard to Fishing profit tracker.
- Decreased minimum value to 10 seconds for "Idle seconds to auto-pause all trackers" setting.
- Added on-screen alert when reaching PB.

# 1.7.0

Released on: 2026-05-26

## Features

### Lotus Atoll SB Update

- Enabled existing features for Lotus Atoll.
- Added new Lotus Atoll and Hotspot sea creatures to existing features.
- Added new fishing drops and applied item renamings.
- Added settings for alert & pchat message when a new Trophy Frog discovered.
- Adjusted sea creatures rarities as per new /scg.
- Enabled Rain timer/alert functionality for Bayou.
- Enabled hotspots functionality for Park.
- Added alert when a Wormhole is gone.

### Sea creatures tracker

- Added option to count cocooned sea creatures into the tracker.
- Added option to show cocooned SC stats in the tracker [disabled by default, to not make overlay too bloated with details].
- Added tooltips with various extra info when you hover over a line (while in Inventory).
  - So even if you hide %, DH or BS info from the tracker, you still can explore it on line hover.
- Added overall DH and BS statistics to Total line.
- Improved editing data in the tracker, for easier data migration/fixes:
  - Added commands to set count / +count / -count for Total, DH and BS stats of a sea creature.
  - Removed inline buttons for [+] and [-], as it was misleading what stats they should affect.
  - Added detailed [user guidance](https://github.com/Sleepy-Panda/Feesh/blob/develop/docs/Editing%20sea%20creatures%20tracker.md).

### Fishing profit tracker

- Improved editing data in the tracker, for easier data migration/fixes:
  - Added commands to set count / +count / -count for items.
  - Added commands to manage elapsed time.
  - Added detailed [user guidance](https://github.com/Sleepy-Panda/Feesh/blob/develop/docs/Editing%20profit%20tracker.md).
- Added option to count trash Isle drops (Slug Boots, Moogma Leggings, etc) as AH price/NPC price/Crimson Essence.

### Other

- Extended list of sea creatures you can select for alert/pchat message/highlight/HP tracker:
  - **Now you can toggle those functionalities for any sea creature.**
  - Only "rare" creatures are selected by default.
  - Please actualize your selections :) As they might reset due to this change.
- Added alert/pchat message when you cocoon a specific sea creature.
- Added Bait tracker [disabled by default] & related out of bait / bait changed alerts.
- Added option to set idle time to autopause all trackers' timers (set to 3 minutes by default).
- Added selection of Auction prices API source - you can choose between LBIN or 7-days average LBIN.
- Added personal best tracking for double hook streak.
- Added alert after personal SC cap is reached (based on chat message).
- Changed alert on Nessie destination to appear only if you were fishing recently.
  - So basically only fishers are alerted, other players don't get notified even if they're close.
- Moved all "Last on" datetimes from the overlays into tooltip appearing on line hover (while in Inventory).
- Added 2 more items to `/feeshJunkerJoelShopPrices` output.

## Bugfixes

- Fixed some baits being added to Fishing profit tracker after adding Bait Bag preview in slot #9.
- Fixed Flash 1 book alert/pchat message not triggering when Roman skill numerals are enabled in SB settings.
- Fixed Magma Lord Necklace crafting recipe for /feeshGearCraftPrices.
- Fixed some overlays session data not auto-resetting after disabling that overlay.
- Fixed trophy armor checks to be executed more often than needed.
- (Hopefully) solved world detection issues that I can't reproduce.

# 1.6.1

Released on: 2026-05-02

## Bugfixes

- Fixed auction items prices not being loaded.
  - Migrated from Moulberry API to Elite Skyblock API for lowest BIN - https://api.eliteskyblock.com/resources/auctions/neu

# 1.6.0

Released on: 2026-05-01

## Features

- Added support for Minecraft 26.1.x (Fabric).
  - **This is experimental version, not fully tested on 26.1.1 / 26.1.2. Please let me know if you face any issues!**
- Added Night Squid to the "Highlight rare sea creatures" functionality, to easier hunt them.
- Added True Ice rare drop alert & party chat message. **Make sure to enable if you need it!**
- Added Ice Essence gains from actionbar to Fishing profit tracker.
  - This is not 100% accurate because not all total essence gains are displayed in actionbar.
- Added setting to autoshare Nessie's destination to party chat [disabled by default].
- Added Golden Bait and Treasure bait to the Fishing profit tracker, because of Seal pet's perk.
- Added Consumables tracker which shows consumed Moby-Duck's remaining time [disabled by default]. Also has expiration alert.
- Added "Mute Reindrake gifts" setting to mute loud 'totem used' sounds while picking up gifts from a Reindrake [disabled by default].
- Shortened coordinates chat message for Hotspots and Mythic creatures in Bayou, as there is only one zone on the island and no need to mention it.

## Bugfixes

- Fixed rare sea creatures not being highlighted sometimes.
- Fixed "Hotspot is gone" appearing sometimes when leaving the world after hotspot fishing.
- Fixed Fishing profit tracker not tracking sack drops when SkyHanni Sack hider is enabled.
- Fixed rare drop-based functionalities not working when other mod changes rare drop message format.
- Fixed Legendary Squid catch alert not working when SH pet rarity message modification enabled.

## Other

- Big rework related with adding 26.1 support - moved to official mappings instead of yarn. It means that every functionality was touched in order to migrate it. Please let me know if something is broken but was working before!
- Refactored how mod subscribes to various chat messages.

# 1.5.0

Released on: 2026-04-16

## Features

- Added Galatea water tracker which shows The Loch Emperor/Nessie catch statistics in Galatea [disabled by default].
- Show Nessie's immunity flag in Sea creature HP overlay, while Nessie is running away.
- Added Nessie destination alert which announces when a Nessie decides into which cave to swim.
- Added setting to mute Jade Dragon [disabled by default].
- Added Flash I drop alert and party chat message. **Make sure to enable if you need it!**
- Show player name who summoned a Reindrake, in the "Alert on ANY Reindrake" functionality.
- Added setting to limit the amount of lines shown in Sea creatures tracker, to avoid tracker being too long.
- Added +/-/x buttons when hovering a line in Sea creatures tracker (while in inventory), to add/substract/delete sea creatures from the view.
- Added Magma Core fishing tracker which shows Lava Pigman/Lava Blaze catch stats & Magma Core drop profits, while in Crystal Hollows [disabled by default].
- Added /feeshTerryShopPrices command which shows profits for selling Terry shop items compared with selling Hunk of Ice / Hunk of Blue Ice as is.

## Bugfixes

- Track Agatha Contest results even if Fishing profit tracker is paused, while it's visible.
- Fixed /feeshPlayTestSound not playing when sound mode is Off.
- Fixed own death sound not played for alert on killed by a Mythic sea creature.
- Fixed too wide background for overlays with inline buttons.
- Fixed deployable expiration alert playing twice sometimes.
- Fixed items counting in Fishing profit tracker after /gfs.
- Fixed deployables overlay not appearing when using Bubblegum on pet.

## Other

- Made Normal sound mode default for new mod users.
- Show selected price mode in the Fishing profit tracker towards total profit.
- Made sea creature names and drop names searchable in settings, to easier identify selectlists where they can be toggled.
- Refactored way of detecting new entities spawned in the world.
- Refactored data saving logic to debounce file writes. This accumulates data changes and saves them once over time, to avoid writing to the file too often.
- Refactored way how keybinds are registered. Hopefully this will fix periodic keybind reset issues.

## Special thanks

To the Casters discord and personally `jessbre` for supporting the mod!

Take the fish:

```
 _________         .    .
(..       \_    ,  |\  /|
 \       O  \  /|  \ \/ /
  \______    \/ |   \  / 
     vvvv\    \ |   /  |
     \^^^^  ==   \_/   |
      `\_   ===    \.  |
      / /\_   \ /      |
      |/   \_  \|      /
            \________/
```

# 1.4.0

Released on: 2026-03-31

## Features

- Added features for Jerry Island QoL SB update:
  - Added Nessie catch alert and chat message. **Make sure to enable if you need it!**
  - Added Vibrant Coral drop alert and chat message. **Make sure to enable if you need it!**
  - Added Nessie to various existing functionalities for rare sea creatures.
  - Enabled hotspots functionalities on Jerry's Workshop.
  - Added Blizzard timer and alert for Jerry's Workshop (added to existing Rain/Thunder functionality).
  - Actualized loot table and sea creatures rarities.
  - Removed functionalities related to Epic/Legendary Baby Yeti because there is no such drop anymore.
  - Some bugfixes caused by this patch.
- Added "Custom overlays style" settings section which lets you toggle gradient/single color background and border for the overlays. This style is toggleable for each overlay.
- Moved Water Hotspots & Bayou overlay into 2 separate overlays, because Water Hotspots might become more popular outside of Bayou. **Please re-enable in settings and adjust position if you used it!**
- Renamed Legion & Bobbin' Time tracker and its settings to Nearby entities counter, to fit new purpose of showing various entity counters. **Please re-enable in settings and adjust position if you used it!**
- Added Chumcap buckets to Nearby entities counter [disabled by default].
- Track Agatha's Contest rewards in the Fishing profit tracker. This includes Forest Essence and Agatha's coupons based on rank earned during contest.
- Added "Items" settings section with the following functionalities [all disabled by default]:
  - Highlight slots with trash enchanted books. Book names are configurable in settings. You can use it to quickly find books to throw away or insta sell.
  - Highlight Kat GUI slot with red color if you try to give her Epic Megalodon. _For those who sometimes puts pets into Kat instead of George by mistake c:_
  - Render percentage of Thunder / Storm / Hurricane Bottle charge progress in the item slot.
  - Render percentage of Moby-Duck evolving progress in the item slot.
  - Render recomb upgrade flag (R) for auto-recombobulated fishing drops in the item slot.

## Bugfixes

- Added Hilt of True Ice and Mob the Fish drops missing in the Fishing profit tracker.

# 1.3.0

Released on: 2026-03-10

## Features

- Added rare sea creatures highlighter (disabled by default). It applies glowing border to the rare sea creatures, Jawbus Followers and Wiki Tiki Laster Totems. Outline color depends on mob rarity. Not visible through walls!
  - Shoutout to **alpha-r** for contribiting into this feature!
- Added legendary Seal pet to `/feeshPetLevelUpPrices`.
- Added immunity timer to the Sea creatures HP overlay.
- Added `/feeshFearMongererShopPrices` command to see profitable items from Fear Mongerer NPC shop.
- Added `/feeshJunkerJoelShopPrices` command to see profitable items from Junker Joel NPC shop.

## Bugfixes

- Excluded Vanquisher from being tracked in Sc/h tracker and Barn fishing timer.
- Fixed Squid alert not working when Skyhanni's pet rarity chat setting enabled.
- Fixed (I hope) the issue when own Dwarven Lantern / Umberella was not shown in the overlay sometimes after placing.
- Fixed alert on `Lootshare!` pchat message not working.

## Special thanks

- alpha-r, for being the first contributor to this project :)

# 1.2.0

Released on: 2026-02-25

## Features

- Added support for 1.21.11.
- Added setting to hide other players' fishing hooks (disabled by default).
- Added Dwarven Lanterns to the deployables tracker and alerts (disabled by default).
- Added Rain/Thunderstorm timer overlay for Birch Park/Spider Den, and alert when Rain/Thunderstorm ends soon (disabled by default).
- Added settings to customize compact catch messages written to your chat when you catch any sea creature. You can type your own text for double hook and catch message.
- Added setting to hide other players near your bobber when a fishing rod is casted (disabled by default).

## Bugfixes

- Made Banshee alert / chat message not enabled by default for new mod users.

# 1.1.0

Released on: 2026-02-16

## Features

- Added Fishing festival tracker and related alerts
- Added Personal Best tracking for fishing festivals (total sharks, Great White Sharks caught)
- Show latest available version from Modrinth in the settings
- Added version checker which announces latest available version from Modrinth after joining the game
- Added price displaying settings for Rare Drop alert (Own / Own and party / Off)
- Added settings for Rare Catch / Rare Drop alerts to toggle alerts from different sources (Own / Own and party)
- Added setting for Legion & Bobbin' Time overlay to toggle which lines to show
- More precise % in Sea creatures tracker
- Added setting to count SC catches without double hook in Sea creatures per hour tracker
- Added setting for Banshee alert / party chat message (disabled by default) - requested for Ironman grind
- Added chat announcement for some Bayou drops when picked up by profit tracker
- Added data backups on game close - saved into MC folder/config/feesh/backup

## Bugfixes

- Added guidance and log warnings for custom sounds filename - MC rejects to play sounds when file name is not [a-z0-9-_]
- Track drops in Fishing profit tracker while being in Inventory and some other "safe" GUIs
- Do not track items taken from pet item swapping GUI in Fishing profit tracker
- Allow increase/decrease/delete max level pets in Fishing profit tracker
- Get rid of ,0 when formatting prices
- Fixed error in logs after generating sounds.json for custom sounds resource pack
- Made bigger hotspot detection radius
- Fixed (I hope) fake "hotspot is gone" alert when hotspot is still active
- Most important bugfix ever (thanks to gegerik for reporting)

## Special thanks

Big thanks to the people who helped with testing and feedback for 1.0.0-beta! Everyone who DM'd me or created issues, I really appreciate your help.

Take the fish:

    o   o
                  /^^^^^7
    '  '     ,oO))))))))Oo,
           ,'))))))))))))))), /{
      '  ,'o  ))))))))))))))))={
         >    ))))))))))))))))={
         `,   ))))))\ \)))))))={
           ',))))))))\/)))))' \{
             '*O))))))))O*'

# 1.0.0-beta

Released on: 2026-02-10

## Features

### General

- **Sound modes** — Meme (**customizable**), Normal (default MC sounds), or Off.

### Alerts

- **Rare sea creatures** — Shows a title and plays a sound when a rare sea creature is caught by you or your party members.
- **Rare drops** — Shows a title and plays a sound when a rare item drops. Supports price display and customizable drop types.
- **Any Reindrake** — Alerts when any Reindrake spawns in the lobby, even if caught by others. Offers option to warp to island spawn on click.
- **Spirit Mask** — Alerts when Spirit Mask's Second Wind is activated and when it's back.
- **Barn fishing timer** — Alerts when sea creatures are alive for 5+ minutes or when their count hits threshold (configurable per location).
- **Deployables** — Alerts when a deployable item expires in 10 seconds.
- **Pet level up** — Alerts when a pet reaches max level. Can show estimated leveling price in chat.
- **Hotspot found or gone** — Alerts when a hotspot is found or is gone.
- **Fishing Bag disabled** — Alerts when you start fishing with Fishing Bag disabled.
- **No fishing armor** — Alerts when fishing without fishing armor equipped.
- **Lootshare** — Alerts when "Lootshare!" message appears in party chat.
- **Chum bucket auto-pickup** — Alerts when Chum/Chumcap bucket is automatically picked up.
- **Golden Fish** — Alerts when a Golden Fish has spawned.
- **Thunder/Storm/Hurricane Bottle charged** — Alerts when bottle is fully charged.
- **Salt expired** — Alerts when a Salt has expired.
- **Worm the Fish** — Alerts when Worm the Fish is detected (Dirt Rod fishing).
- **Fishing Festival** — Alerts when the Fishing Festival ends, and posts amounts of sharks caught in chat. Also has option to track personal best per festival.

### Overlays

> You can change position, scale and alignment (Left, Center, Right) for each overlay in **/feeshMoveAllGuis**

- **Fishing profit tracker** - Shows how many coins you earned in total and per hour, with Session/Total modes.
- **Legion & Bobbin' Time tracker** — Shows players and fishing hooks count within 30 blocks.
- **Barn fishing timer** — Shows count of sea creatures nearby and how long they've been alive.
- **Deployables timer** — Shows remaining time of deployable items placed nearby.
- **Sea creatures HP** — Shows HP of nearby rare sea creatures in lootshare range with immunity indicator.
- **Sea creatures tracker** — Overview of caught sea creatures with Session/Total modes, percentages, and double hook stats.
- **Fishing hook timer** — Displays hook timer and fish arrival indicator. Requires Skyblock Fishing Timer enabled.
- **Sea creatures per hour tracker** — Shows sea creatures per hour and total caught per session.
- **Fishing Festival tracker** — Shows Great White, Tiger, Blue and Nurse shark counts caught during the Fishing Festival.
- **Jerry's Workshop tracker** — Yeti/Reindrake catch statistics in Jerry Workshop.
- **Water hotspots & Bayou tracker** — Titanoboa, Wiki Tiki, and Titanoboa Shed, Tiki Mask drop statistics for Backwater Bayou and Water Hotspots.
- **Crimson Isle tracker** — Fiery Scuttler, Ragnarok, Plhlegblast, Thunder, Lord Jawbus catch and Radioactive Vial drop stats.
- **Treasure fishing tracker** — Good/Great/Outstanding treasure catches and Treasure Dye drop statistics.
- **Archfiend Dice profit tracker** — Archfiend Dice / High Class Archfiend Dice profit overlay with Session/Total modes.

### Chat

- **Compact sea creature messages** — Shortens double hook and catch messages in your chat.
- **Share rare sea creatures** — Sends to PARTY chat when you catch a rare sea creature.
- **Share rare sea creatures location - ALL chat** — Sends to ALL chat with coordinates when you catch selected rare creatures.
- **Player death message** — Sends party chat when killed by Mythic sea creature (Thunder, Lord Jawbus, etc.).
- **Share rare drops** — Sends to PARTY chat when rare item drops.
- **Hotspot sharing** — Clickable message to share found hotspot location to PARTY or ALL chat. Optional autoshare.
- **Lootshare message** — Sends to PARTY chat when it's time to lootshare. Available via Keybind.

### Commands

- **/feesh** — Opens mod settings.
- **/feeshMoveAllGuis** — Move and resize all enabled overlay GUIs.
- **/feeshPauseAllTrackers** — Pause all active trackers which have a timer (also available as Keybind).
- **/feeshPersonalBest** — Displays all your personal best records tracked by the mod.
- **/feeshPetLevelUpPrices** — Calculates profits for leveling fishing pets from 1 to 100.
- **/feeshGearCraftPrices** — Calculates profits for crafting gear from fishing drops.
- **/feeshSpiderDenRainSchedule** — Displays nearest Spider's Den Rain/Thunderstorm events.
- **/feeshSetTrackerDrops** — Initialize drop history (Titanoboa Shed, Tiki Mask, Radioactive Vial, Treasure Dye).