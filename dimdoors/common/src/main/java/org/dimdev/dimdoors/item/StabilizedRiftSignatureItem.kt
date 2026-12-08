package org.dimdev.dimdoors.item

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class StabilizedRiftSignatureItem(settings: Properties) : RiftSignatureItem(settings) {
    override fun postUsage(player: ServerPlayer, stack: ItemStack): Boolean {
        if (player.abilities.instabuild) return true
        val inventory = player.inventory
        val pearl = (0 until inventory.containerSize).map(inventory::getItem).firstOrNull { it.`is`(Items.ENDER_PEARL) } ?: return false
        pearl.shrink(1)
        return true
    }
}
