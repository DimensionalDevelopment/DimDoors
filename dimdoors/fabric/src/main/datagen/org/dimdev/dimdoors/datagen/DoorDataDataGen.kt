package org.dimdev.dimdoors.datagen

import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import org.dimdev.dimdoors.ModRegistryKeys
import org.dimdev.dimdoors.block.ModBlocks
import org.dimdev.dimdoors.item.door.RiftDataList
import org.dimdev.dimdoors.item.door.condition.Condition
import org.dimdev.dimdoors.pockets.PocketGenerationHelper
import org.dimdev.dimdoors.rift.targets.*
import org.dimdev.dimdoors.util.ext.key
import org.dimdev.dimdoors.worldgen.ModDimensions

object DoorDataDataGen {
    fun bootstrap(ctx: DimDoorsDynamicRegistryProvider.RegistrationHelper) {
        ctx.register(key(ModBlocks.QUARTZ_DOOR), RiftDataList.builder()
            .add(PrivatePocketExitTarget, Condition.level(ModDimensions.PERSONAL))
            .add(PrivatePocketTarget, Condition.not(Condition.level(ModDimensions.PERSONAL)))
            .builder()
        )

        ctx.register(key(Blocks.CRIMSON_DOOR), RiftDataList.of(
            DungeonTarget(PocketGenerationHelper.NETHER_DUNGEONS),
            Condition.alwaysTrue())
        )

        ctx.register(key(ModBlocks.AMALGAM_DOOR), RiftDataList.of(
            DungeonTarget(PocketGenerationHelper.MYTH_DUNGEONS),
            Condition.alwaysTrue())
        )

        ctx.register(key(ModBlocks.STONE_DOOR), RiftDataList.of(
            DungeonTarget(PocketGenerationHelper.ALL_DUNGEONS),
            Condition.alwaysTrue())
        )


        ctx.register(key(Blocks.IRON_DOOR), RiftDataList.of(PublicPocketTarget, Condition.alwaysTrue()))

        ctx.register(key(Blocks.OAK_DOOR), RiftDataList.of(EscapeTarget.of(true), Condition.alwaysTrue()))

        ctx.register(key(ModBlocks.DRIFTWOOD_DOOR), RiftDataList.builder()
            .add(HubPocketExitTarget, Condition.level(ModDimensions.PERSONAL))
            .add(HubPocketTarget, Condition.not(Condition.level(ModDimensions.PERSONAL)))
            .builder()
        )
    }

    private fun key(door: Block): ResourceKey<RiftDataList> = ModRegistryKeys.DOOR_DATA.key(door.builtInRegistryHolder().key().location())
}
