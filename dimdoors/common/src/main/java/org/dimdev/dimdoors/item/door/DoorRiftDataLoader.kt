package org.dimdev.dimdoors.item.door

import net.minecraft.core.Holder
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import org.dimdev.dimcore.util.DatapackLoader.lookupOrThrow
import org.dimdev.dimdoors.ModRegistryKeys
import kotlin.jvm.optionals.getOrNull

object DoorRiftDataLoader {
    fun getRiftData(item: Item): RiftDataList? {
        return lookupOrThrow(ModRegistryKeys.DOOR_DATA).get(
            ResourceKey.create(
                ModRegistryKeys.DOOR_DATA, item.builtInRegistryHolder().key().location()
            )
        ).map(Holder.Reference<RiftDataList>::value).getOrNull()
    }
}