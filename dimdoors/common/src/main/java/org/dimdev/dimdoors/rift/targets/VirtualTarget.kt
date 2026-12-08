package org.dimdev.dimdoors.rift.targets

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import org.dimdev.dimcore.api.MapCodecHasHolder
import org.dimdev.dimcore.api.errata.schema.Schemas
import org.dimdev.dimdoors.DimensionalDoors
import org.dimdev.dimdoors.api.rift.target.Target
import org.dimdev.dimdoors.rift.RiftData
import org.dimdev.dimdoors.subsystem.graph.Vertex
import org.dimdev.dimdoors.util.Copyable
import org.dimdev.dimdoors.util.RGBA

/**
 * A target that is not an actual object in the game such as a block or a block
 * entity. Only virtual targets can be saved to NBT.
 */
abstract class VirtualTarget<T : VirtualTarget<T>> : Target, Copyable<T>, MapCodecHasHolder<VirtualTarget<*>> {
    open fun register(owner: Vertex) {}

    open fun unregister(owner: Vertex) {}

    open fun shouldInvalidate() = false

    open fun getColor(owner: Vertex) = COLOR

    fun toRiftData(): RiftData = RiftData(destination = this)

    object NoneTarget : VirtualTarget<NoneTarget>() {
        override val type: MapCodec<NoneTarget> get() = VirtualTargets.NONE
        override fun copy() = NoneTarget
        override fun toString() = "[none]"
    }

    companion object {
        @JvmField
        val CODEC: Codec<VirtualTarget<*>> = Schemas.dispatch(VirtualTargets.registry, VirtualTargets.codec, DimensionalDoors.id("none")) { it }

        val COLOR: RGBA = RGBA(1f, 0f, 0f, 1f)
    }
}