package org.dimdev.dimdoors.rift

import com.mojang.serialization.Codec
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.Vec3i
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.Mth
import org.dimdev.dimcore.api.errata.schema.Schemas
import org.dimdev.dimcore.util.DatapackLoader
import org.dimdev.dimdoors.DimensionalDoors
import org.dimdev.dimdoors.ModRegistryKeys
import org.dimdev.dimdoors.pockets.PocketGenerationHelper
import org.dimdev.dimdoors.rift.targets.*
import org.dimdev.dimdoors.subsystem.registry.LegacyDimensionalRegistryMigrator.parseOrNull
import org.dimdev.dimdoors.util.Location
import org.dimdev.dimdoors.util.NbtUtil
import org.dimdev.dimdoors.util.RGBA
import java.util.*

class RiftData(
    var destination: VirtualTarget<*> = VirtualTarget.NoneTarget,
    var alwaysDelete: Boolean = false,
    var colorOverride: RGBA = RGBA.NONE,
    var color: RGBA = RGBA.NONE,
    private var sizeImpl : Int = 0,
    private var weightImpl : Int = 5,
    var isOneWay: Boolean = false
) {
    var size: Int
        get() = sizeImpl
        set(value) { sizeImpl = Mth.clamp(value, 0 , 150) }

    var weight: Int
        get() = weightImpl
        set(value) { weightImpl = Mth.clamp(value, -100, 100) }

    fun copy(
        destination: VirtualTarget<*> = this.destination.copy(),
        alwaysDelete: Boolean = this.alwaysDelete,
        colorOverride: RGBA = this.colorOverride.copy(),
        color: RGBA = this.color.copy(),
        size: Int = this.size,
        weight: Int = this.weight,
        isOneWay: Boolean = this.isOneWay
    ) = RiftData(destination, alwaysDelete, colorOverride, color, size, weight, isOneWay)

    override fun equals(other: Any?) = other is RiftData
            && destination == other.destination
            && alwaysDelete == other.alwaysDelete
            && colorOverride == other.colorOverride
            && color == other.color
            && size == other.size
            && weight == other.weight
            && isOneWay == other.isOneWay

    override fun hashCode() = Objects.hash(destination, alwaysDelete, colorOverride, color, size, weight, isOneWay)

    companion object {
        val CODEC = Schemas.record<RiftData>(DimensionalDoors.id("rift_data")) { instance -> instance.group(
            VirtualTarget.CODEC.optionalFieldOf("destination", VirtualTarget.NoneTarget).forGetter(RiftData::destination),
            RGBA.CODEC.optionalFieldOf("color", RGBA.NONE).readOnly().forGetter(RiftData::color),
            Schemas.BOOL.optionalFieldOf("alwaysDelete", false).forGetter(RiftData::alwaysDelete),
            RGBA.CODEC.optionalFieldOf("colorOverride", RGBA.NONE).forGetter(RiftData::colorOverride),
            Schemas.int(0, 150).optionalFieldOf("size", 0).forGetter(RiftData::size),
            Schemas.int(-100, 100, 5).optionalFieldOf("weight", 5).forGetter(RiftData::weight),
            Schemas.BOOL.optionalFieldOf("isOneWay", false).forGetter(RiftData::isOneWay),
            Codec.BOOL.optionalFieldOf("forcedColor", false).forGetter { false })
            .apply(instance) { destination, color, alwaysDelete, colorOverride, size, weight, forcedColor, isOneWay -> RiftData(destination, alwaysDelete, colorOverride, colorOverride.takeUnless { it == RGBA.NONE } ?: color.takeIf { forcedColor } ?: RGBA.NONE, size, weight, isOneWay) }
        }

        val HOLDER_CODEC: Codec<Holder<RiftData>> = DatapackLoader.holderCodec(ModRegistryKeys.RIFT_DATA)

        fun upgradeDestination(tag: CompoundTag, owner: Location): VirtualTarget<*> {
            fun wrapped() = upgradeDestination(tag.getCompound("wrappedDestination"), owner).takeUnless { it === VirtualTarget.NoneTarget }
            fun reference(location: Location?) = location?.asTarget() ?: VirtualTarget.NoneTarget
            fun decodeDestination(tag: CompoundTag): VirtualTarget<*> = NbtUtil.deserialize(tag, VirtualTarget.CODEC)

            return when (tag.getString("type")) {
                "" -> VirtualTarget.NoneTarget
                "dimdoors:global", "dimdoors:rift_reference" -> reference(Location.CODEC.parseOrNull(tag.getCompound("target")))
                "dimdoors:local" -> reference(BlockPos.CODEC.parseOrNull(tag.get("target"))?.let { Location(owner.worldId, it) })
                "dimdoors:relative" -> reference(Vec3i.CODEC.parseOrNull(tag.get("offset"))?.let { Location(owner.worldId, owner.blockPos.offset(it)) })
                "dimdoors:public_pocket" -> wrapped() ?: PublicPocketTarget
                "dimdoors:template" -> wrapped() ?: decodeDestination(tag.apply {
                    putString("type", "dimdoors:generator")
                    putString("template", getString("template").replace("dimdoors:lab/", "dimdoors:myth/lab/"))
                })
                "dimdoors:temp" -> TempTarget(
                    upgradeDestination(tag.getCompound("temp"), owner),
                    upgradeDestination(tag.getCompound("original"), owner)
                )
                "dimdoors:pocket_entrance" -> PocketEntranceMarker(
                    tag.getFloat("weight"),
                    upgradeDestination(tag.getCompound("ifDestination"), owner),
                    upgradeDestination(tag.getCompound("otherwiseDestination"), owner)
                )
                "dimdoors:available_link" -> DungeonTarget(PocketGenerationHelper.ALL_DUNGEONS)
                else -> decodeDestination(tag)
            }
        }
    }
}
