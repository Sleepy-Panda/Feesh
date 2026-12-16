package com.github.sleepypanda.feesh.settings.models

import com.github.sleepypanda.feesh.constants.RareDrops
import com.github.sleepypanda.feesh.constants.Sounds
import com.github.sleepypanda.feesh.utils.data.CustomSoundsManager
import com.github.sleepypanda.feesh.utils.openPathCompat
import com.github.sleepypanda.feesh.utils.enums.ColorCodes.*
import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import com.teamresourceful.resourcefulconfigkt.api.EntryDelegate
import com.teamresourceful.resourcefulconfigkt.api.ObjectKt
import kotlin.reflect.KParameter
import kotlin.reflect.KProperty
import kotlin.reflect.KType
import kotlin.reflect.KTypeParameter
import kotlin.reflect.KVisibility

/*
 * Base class for custom alert sounds settings.
 * Entries are registered dynamically by iterating sea creatures / rare drops lists,
 * so a newly added sea creature or drop automatically appears here with its default sound.
 */
abstract class CustomSoundSettings(
    private val editTitleKey: String,
) : ObjectKt(), Translatable {

    override fun getTranslationKey(): String = editTitleKey

    protected val soundEntries = mutableMapOf<String, EntryDelegate<String>>()

    init {
        button {
            title = "Open sounds folder"
            description = "${GRAY}Put your custom .ogg files into this folder, then set the file name for the needed sea creature / drop. Test a sound with ${AQUA}/feeshPlayTestSound fileName.ogg${GRAY}."
            text = "Open"
            onClick {
                val dir = CustomSoundsManager.soundsDir
                if (!dir.exists()) dir.mkdirs()
                openPathCompat(dir.toPath())
            }
        }
    }

    // Fallback when the config entry has no value
    protected fun addSoundEntry(id: String, displayName: String, defaultSound: String) {
        val entry = string(id, defaultSound) {
            this.name = Literal(displayName)
            this.description = Literal("Custom .ogg file name from the sounds folder, or embedded feesh_*.ogg sound file.")
            this.searchTerms = listOf(displayName)
        }
        soundEntries[id] = entry.provideDelegate(this, NamedProperty(id))
    }

    protected fun getSoundByEntryId(id: String): String? = soundEntries[id]?.get()?.takeIf { it.isNotBlank() }

    private class NamedProperty(override val name: String) : KProperty<Any?> {
        override val annotations: List<Annotation> get() = emptyList()
        override val getter: KProperty.Getter<Any?> get() = throw UnsupportedOperationException()
        override val isConst: Boolean get() = false
        override val isLateinit: Boolean get() = false
        override val isSuspend: Boolean get() = false
        override val isFinal: Boolean get() = true
        override val isOpen: Boolean get() = false
        override val isAbstract: Boolean get() = false
        override val parameters: List<KParameter> get() = emptyList()
        override val returnType: KType get() = throw UnsupportedOperationException()
        override val typeParameters: List<KTypeParameter> get() = emptyList()
        override val visibility: KVisibility get() = KVisibility.PUBLIC
        override fun call(vararg args: Any?): Any? = throw UnsupportedOperationException()
        override fun callBy(args: Map<KParameter, Any?>): Any? = throw UnsupportedOperationException()
    }
}

// Sounds played on rare sea creature catch alerts (Meme sound mode)
class CustomSeaCreatureSoundSettings : CustomSoundSettings("feesh.config.alerts.editCustomSeaCreatureAlertSounds") {
    init {
        AlertableSeaCreatureTypes.entries.forEach { seaCreature ->
            addSoundEntry(seaCreature.name, seaCreature.displayName, Sounds.FEESH_NOTIFICATION)
        }
    }

    fun getSeaCreatureSound(seaCreatureName: String): String? {
        val seaCreature = AlertableSeaCreatureTypes.entries.find { it.displayName.equals(seaCreatureName, ignoreCase = true) }
            ?: return null
        return getSoundByEntryId(seaCreature.name)
    }

    fun setSeaCreatureSound(seaCreatureName: String, soundFileName: String): Boolean {
        val seaCreature = AlertableSeaCreatureTypes.entries.find { it.displayName.equals(seaCreatureName, ignoreCase = true) }
            ?: return false
        val entry = soundEntries[seaCreature.name] ?: return false
        entry.set(soundFileName)
        return true
    }
}

// Sounds played on rare drop alerts (Meme sound mode)
class CustomRareDropSoundSettings : CustomSoundSettings("feesh.config.alerts.editCustomRareDropAlertSounds") {
    init {
        RareDrops.rareDrops.forEach { dropInfo ->
            addSoundEntry(getEntryId(dropInfo.id), dropInfo.itemName, dropInfo.defaultSoundFileName)
        }

        addSoundEntry(DELETED_DROP_ENTRY_ID, "Drop DELETED by High Class Archfiend Helmet", Sounds.FEESH_SAD_TROMBONE)
        addSoundEntry(DELETED_DYE_ENTRY_ID, "Dye DELETED by High Class Archfiend Helmet", Sounds.FEESH_SAD_TROMBONE)
    }

    fun getRareDropSound(dropId: String): String? = getSoundByEntryId(getEntryId(dropId))

    fun getDeletedRareDropSound(dropId: String): String? =
        getSoundByEntryId(if (dropId.startsWith("DYE_")) DELETED_DYE_ENTRY_ID else DELETED_DROP_ENTRY_ID)

    fun setRareDropSound(dropId: String, soundFileName: String): Boolean {
        val entry = soundEntries[getEntryId(dropId)] ?: return false
        entry.set(soundFileName)
        return true
    }

    companion object {
        private const val DELETED_DROP_ENTRY_ID = "DELETED_DROP"
        private const val DELETED_DYE_ENTRY_ID = "DELETED_DYE"

        // Drop IDs may contain characters like ';' (e.g. "BABY_YETI;0") - sanitize them for config entry ID
        // So far keep as is for "PHOENIX;?" ID
        private fun getEntryId(dropId: String): String = dropId.replace(';', '_')
    }
}
