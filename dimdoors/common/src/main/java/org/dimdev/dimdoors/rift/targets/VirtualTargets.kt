package org.dimdev.dimdoors.rift.targets

import com.mojang.serialization.MapCodec
import org.dimdev.dimcore.api.PlatformRegistry.MapCodecPlatformRegistry
import org.dimdev.dimdoors.DimensionalDoors
import org.dimdev.dimdoors.ModRegistryKeys
import org.dimdev.dimdoors.rift.targets.VirtualTarget.NoneTarget

object VirtualTargets : MapCodecPlatformRegistry<VirtualTarget<*>>(ModRegistryKeys.VIRTUAL_TARGET, DimensionalDoors.getSided()) {
    val DUNGEON = create("dungeon") { DungeonTarget.CODEC }
    val DELVING = create("delving") { DelvingTarget.codec }
    val EXTENSION = create("extension", ExtensionTarget)
    val SELECTOR= create("selector") { SelectorTarget.CODEC }
    val GENERATOR = create("generator") { GeneratorTarget.CODEC }
    val ESCAPE = create("escape") { EscapeTarget.CODEC }
    val RIFT_REFERENCE = create("rift_reference") { RiftReference.CODEC }
    val TEMP = create("temp") { TempTarget.CODEC }
    val LIMBO = create("limbo", LimboTarget)
    val PUBLIC_POCKET = create("public_pocket", PublicPocketTarget)
    val POCKET_ENTRANCE = create("pocket_entrance") { PocketEntranceMarker.CODEC }
    val POCKET_EXIT = create("pocket_exit", PocketExitMarker)
    val PRIVATE = create("private", PrivatePocketTarget)
    val PRIVATE_POCKET_EXIT = create("private_pocket_exit", PrivatePocketExitTarget)
    val DIALING = create("dialing") { DialingTargetImpl.CODEC }
    val DIALING_EXIT = create("dialing_pocket_exit", DialingExitTarget)
    val HUB = create("hub", HubPocketTarget)
    val HUB_EXIT = create("hub_pocket_exit", HubPocketExitTarget)
    val UNSTABLE = create("unstable", UnstableTarget)
    val ID_MARKER = create("id_marker") { IdMarker.CODEC }
    val NONE = create("none", NoneTarget)

    private fun <T : VirtualTarget<*>> create(name: String, value: T): MapCodec<T> = create(name) { MapCodec.unit(value) }
}