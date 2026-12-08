package org.dimdev.dimdoors.rift

import com.mojang.serialization.Codec
import net.minecraft.core.Holder
import net.minecraft.util.Mth
import org.dimdev.dimcore.api.errata.schema.Schemas
import org.dimdev.dimcore.util.DatapackLoader
import org.dimdev.dimdoors.DimensionalDoors
import org.dimdev.dimdoors.ModRegistryKeys
import org.dimdev.dimdoors.rift.targets.VirtualTarget
import org.dimdev.dimdoors.util.RGBA
import java.util.*

class RiftData(
    var destination: VirtualTarget<*> = VirtualTarget.NoneTarget,
    var alwaysDelete: Boolean = false,
    var colorOverride: RGBA = RGBA.NONE,
    var color: RGBA = RGBA.NONE,
    private var sizeImpl : Int = 0,
    private var weightImpl : Int = 5,
    var linksRemaining: Int = 0,
    var isOneWay: Boolean = false
) {

    var size: Int
        get() = sizeImpl
        set(value) {
            sizeImpl = Mth.clamp(value, 0 , 150)
        }

    var weight: Int
        get() = weightImpl
        set(value) {
            weightImpl = Mth.clamp(value, -100, 100)
        }

    fun copy(
        destination: VirtualTarget<*> = this.destination.copy(),
        alwaysDelete: Boolean = this.alwaysDelete,
        colorOverride: RGBA = this.colorOverride.copy(),
        color: RGBA = this.color.copy(),
        size: Int = this.size,
        weight: Int = this.weight,
        linksRemaining: Int = this.linksRemaining,
        isOneWay: Boolean = this.isOneWay
    ) = RiftData(destination, alwaysDelete, colorOverride, color, size, weight, linksRemaining, isOneWay)

    override fun equals(other: Any?) = other is RiftData
            && destination == other.destination
            && alwaysDelete == other.alwaysDelete
            && colorOverride == other.colorOverride
            && color == other.color
            && size == other.size
            && weight == other.weight
            && linksRemaining == other.linksRemaining
            && isOneWay == other.isOneWay

    override fun hashCode() = Objects.hash(destination, alwaysDelete, colorOverride, color, size, weight, linksRemaining, isOneWay)

    companion object {
        val CODEC = Schemas.record<RiftData>(DimensionalDoors.id("rift_data")) { instance -> instance.group(
                VirtualTarget.CODEC.optionalFieldOf("destination", VirtualTarget.NoneTarget).forGetter(RiftData::destination),
                RGBA.CODEC.optionalFieldOf("color", RGBA.NONE).readOnly().forGetter(RiftData::color),
                Schemas.BOOL.optionalFieldOf("alwaysDelete", false).forGetter(RiftData::alwaysDelete),
                RGBA.CODEC.optionalFieldOf("colorOverride", RGBA.NONE).forGetter(RiftData::colorOverride),
                Schemas.int(0, 150).optionalFieldOf("size", 0).forGetter(RiftData::size),
                Schemas.int(-100, 100, 5).optionalFieldOf("weight", 5).forGetter(RiftData::weight),
                Codec.BOOL.optionalFieldOf("forcedColor", false).forGetter { false },
            ).apply(instance) { destination, color, alwaysDelete, colorOverride, size, weight, forcedColor ->
                val data = RiftData()
                data.destination = destination
                data.color = color
                data.alwaysDelete = alwaysDelete
                data.colorOverride = colorOverride.takeUnless { it == RGBA.NONE } ?: color.takeIf { forcedColor } ?: RGBA.NONE
                data.size = size
                data.weight = weight
                data
            }
        }

        val HOLDER_CODEC: Codec<Holder<RiftData>> = DatapackLoader.holderCodec(ModRegistryKeys.RIFT_DATA)
    }
}
