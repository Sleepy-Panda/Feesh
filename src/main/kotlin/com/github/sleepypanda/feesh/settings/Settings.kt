package com.github.sleepypanda.feesh.settings

import com.github.sleepypanda.feesh.FeeshMod
import com.github.sleepypanda.feesh.constants.RareDropTypes
import com.github.sleepypanda.feesh.settings.models.AlertableSeaCreatureTypes
import com.github.sleepypanda.feesh.settings.models.HighlightableSeaCreatureTypes
import com.github.sleepypanda.feesh.settings.models.HpTrackableSeaCreatureTypes
import com.github.sleepypanda.feesh.settings.categories.General
import com.github.sleepypanda.feesh.settings.categories.Alerts
import com.github.sleepypanda.feesh.settings.categories.Chat
import com.github.sleepypanda.feesh.settings.categories.Overlays
import com.github.sleepypanda.feesh.settings.categories.Commands
import com.github.sleepypanda.feesh.settings.categories.WorldRendering
import com.github.sleepypanda.feesh.settings.categories.Items
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.github.sleepypanda.feesh.utils.enums.FormattingCodes.*
import com.github.sleepypanda.feesh.features.help.VersionChecker
import com.github.sleepypanda.feesh.utils.openUriCompat
import com.google.gson.JsonObject
import com.teamresourceful.resourcefulconfig.api.types.info.ResourcefulConfigLink
import com.teamresourceful.resourcefulconfig.api.types.options.TranslatableValue
import com.teamresourceful.resourcefulconfigkt.api.ConfigKt
import java.util.function.UnaryOperator

object Settings : ConfigKt("${FeeshMod.MOD_ID}/config") {
    override val name: TranslatableValue
        get() = Literal("${FeeshMod.MOD_NAME} ${FeeshMod.version}")
        
    override val description: TranslatableValue
        get() = Literal(
            "Fishing QOL mod for Hypixel Skyblock. ${if (VersionChecker.cachedLatestVersion.isNullOrEmpty()) "" else "${WHITE}Latest on Modrinth: ${if (VersionChecker.isLatestVersion) "${WHITE}${VersionChecker.cachedLatestVersion} - ${GREEN}${BOLD}Up to date" else "${WHITE}${VersionChecker.cachedLatestVersion} - ${RED}${BOLD}Update available"}"}"
        )
    
    override val links: Array<ResourcefulConfigLink> = arrayOf(
        ResourcefulConfigLink.create(
            "https://modrinth.com/project/feesh/versions",
            "modrinth",
            TranslatableValue("Modrinth"),
        ),
        ResourcefulConfigLink.create(
            "https://github.com/Sleepy-Panda/Feesh",
            "code",
            TranslatableValue("GitHub"),
        ),
    )

    override val patches: Map<Int, UnaryOperator<JsonObject>> = mapOf(
        1 to UnaryOperator { json ->
            val names = listOf(
                RareDropTypes.PISCARY_6,
                RareDropTypes.BABY_YETI_COMMON,
                RareDropTypes.SEVERED_PINCER,
                RareDropTypes.CHAIN_OF_THE_END_TIMES,
                RareDropTypes.BRIMSTONE_HANDLE,
                RareDropTypes.MOUND_OF_SEAGRASS,
                RareDropTypes.ISOPOD_HUSK,
            ).map { it.name }
            addSelectOptions(json, "Alerts", "alertOnRareDropTypes", names)
            addSelectOptions(json, "Chat", "messageOnRareDropTypes", names)
            json
        },
        2 to UnaryOperator { json ->
            addSelectOptions(json, "Alerts", "alertOnSeaCreaturesList", listOf(AlertableSeaCreatureTypes.HUB_GUARDIAN.name))
            addSelectOptions(json, "Chat", "shareSeaCreaturesList", listOf(AlertableSeaCreatureTypes.HUB_GUARDIAN.name))
            addSelectOptions(json, "World Rendering", "highlightSeaCreaturesList", listOf(HighlightableSeaCreatureTypes.HUB_GUARDIAN.name))
            addSelectOptions(json, "Overlays", "seaCreaturesHpTrackedList", listOf(HpTrackableSeaCreatureTypes.HUB_GUARDIAN.name))
            json
        },
    )

    override val version = patches.maxOf { it.key } + 1

    init {
        separator {
            title = "Welcome to ${FeeshMod.MOD_NAME}!"
            description = "${GRAY}Made by ${AQUA}MoonTheSadFisher ${GRAY}with ${RED}❤\n${GRAY}My Discord: m00nlight_sky"
        }

        separator {
            this.title = "${AQUA}${BOLD}Credits & Links"
        }

        button {
            title = "Casters Discord"
            description = "Big fishing community with guides, discussions and more. Check out #feesh-mod / #mod-discussion channels for mod news & discussions!"
            text = "Join Casters"
            onClick {
                openLink("https://discord.gg/fishing")
            }
        }

        button {
            title = "Elite Skyblock's Lowest BIN API"
            description = "API used by Feesh for getting auction lbin prices."
            text = "Open API"
            onClick {
                openLink("https://api.eliteskyblock.com/resources/auctions/neu")
            }
        }

        button {
            title = "Elite Skyblock's 7-days average API"
            description = "API used by Feesh for getting auction average lbin prices."
            text = "Open API"
            onClick {
                openLink("https://api.eliteskyblock.com/resources/auctions/neu/average-lbin/7day")
            }
        }

        button {
            title = "Elite Skyblock"
            description = "Elite Skyblock is a website to view player's farming stats."
            text = "Open website"
            onClick {
                openLink("https://eliteskyblock.com/")
            }
        }

        button {
            title = "Hypixel Skyblock's bazaar API"
            description = "API used by Feesh for getting bazaar prices."
            text = "Open API"
            onClick {
                openLink("https://api.hypixel.net/skyblock/bazaar?product")
            }
        }

        // Settings categories
        category(General)
        category(Alerts)        
        category(Chat)
        category(Overlays)
        category(Items)
        category(WorldRendering)
        category(Commands)
    }
    
    fun save() = FeeshMod.INSTANCE.settings.save()

    private fun openLink(url: String) {
        openUriCompat(url)
    }

    private fun addSelectOptions(json: JsonObject, category: String, entry: String, names: List<String>) {
        val categoryJson = json.get(category)?.takeIf { it.isJsonObject }?.asJsonObject ?: return
        val selected = categoryJson.get(entry)?.takeIf { it.isJsonArray }?.asJsonArray ?: return
        val existing = selected.map { it.asString }.toSet()
        names.filter { it !in existing }.forEach { selected.add(it) }
    }
}