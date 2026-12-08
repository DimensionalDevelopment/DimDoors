package org.dimdev.dimdoors.item.door

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import org.dimdev.dimdoors.blockentity.EntranceRiftBlockEntity
import org.dimdev.dimdoors.item.door.condition.Condition
import org.dimdev.dimdoors.item.door.condition.Conditions
import org.dimdev.dimdoors.rift.RiftData
import org.dimdev.dimdoors.rift.targets.VirtualTarget

@ConsistentCopyVisibility
data class RiftDataList private constructor(private val entries: List<Entry>) {

    fun getRiftData(rift: EntranceRiftBlockEntity<*>): RiftData =
        entries.firstOrNull { it.condition.matches(rift) }?.data ?: throw IllegalStateException("Could not find any matching rift data")

    private data class Entry(val data: RiftData, val condition: Condition) {
        companion object {
            val CODEC: Codec<Entry> = RecordCodecBuilder.create { instance -> instance.group(
                RiftData.CODEC.fieldOf("data").forGetter(Entry::data),
                Conditions.codec.fieldOf("condition").forGetter(Entry::condition)
            ).apply(instance, ::Entry) }
        }
    }

    data class OptRiftData (val destination: VirtualTarget<*>) {
        companion object {
            @JvmField
            val CODEC: Codec<OptRiftData> = RecordCodecBuilder.create { instance -> instance.group(
                VirtualTarget.CODEC.fieldOf("destination").forGetter(OptRiftData::destination),
            ).apply(instance, ::OptRiftData)
            }
        }
    }

    class Builder {
        private val entries = mutableListOf<Entry>()

        fun add(data: RiftData, condition: Condition): Builder {
            entries.add(Entry(data, condition))
            return this
        }

        fun add(target: VirtualTarget<*>, condition: Condition): Builder = add(target.toRiftData(), condition)

        fun builder() = RiftDataList(entries.toList())
    }

    companion object {
        @JvmField
        val CODEC: Codec<RiftDataList> = Entry.CODEC.listOf().xmap(::RiftDataList, RiftDataList::entries)

        @JvmStatic
        fun builder() = Builder()

        @JvmStatic
        fun of(data: RiftData, condition: Condition) = RiftDataList(listOf(Entry(data, condition)))

        @JvmStatic
        fun of(target: VirtualTarget<*>, condition: Condition) = of(target.toRiftData(), condition)
    }
}
