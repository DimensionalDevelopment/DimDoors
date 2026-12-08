package org.dimdev.dimdoors.item

import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import org.dimdev.dimcore.api.client.ToolTipHelper
import org.dimdev.dimcore.api.ext.castOrNull
import org.dimdev.dimdoors.ModGameRules
import org.dimdev.dimdoors.block.ModBlocks
import org.dimdev.dimdoors.block.RiftVariantProvider
import org.dimdev.dimdoors.blockentity.BlockEntityRift
import org.dimdev.dimdoors.blockentity.ModBlockEntityTypes
import org.dimdev.dimdoors.pockets.TemplateUtils
import org.dimdev.dimdoors.sound.ModSoundEvents
import org.dimdev.dimdoors.util.LevelSpaceHelper
import org.dimdev.dimdoors.util.RotatedLocation
import org.dimdev.dimdoors.util.ext.translate
import org.dimdev.dimdoors.worldgen.ModDimensions
import kotlin.jvm.optionals.getOrNull

open class RiftSignatureItem(settings: Properties) : Item(settings) {
    override fun isFoil(stack: ItemStack): Boolean = stack.has(ModDataComponentTypes.DESTINATION)

    override fun useOn(itemUsageContext: UseOnContext): InteractionResult {
        val world = itemUsageContext.level.takeUnless { it.isClientSide }?.castOrNull<ServerLevel>() ?: return InteractionResult.SUCCESS

        val player = itemUsageContext.player?.castOrNull<ServerPlayer>() ?: return InteractionResult.FAIL

        if (ModDimensions.isPrivatePocketDimension(world) && !world.gameRules.getBoolean(ModGameRules.RIFT_SIGNATURE_WORKS_IN_PRIVATE_POCKETS)) {
            player.displayClientMessage(Component.translatable("tools.signature_blocked").withStyle(ChatFormatting.BLACK), true)
            return InteractionResult.FAIL
        }

        var pos = itemUsageContext.clickedPos
        var state = world.getBlockState(pos)
        val side = itemUsageContext.clickedFace

        val stack = itemUsageContext.itemInHand

        if (state.isRiftViable || !player.mayUseItemAt(pos, side.opposite, stack)) pos = pos.relative(side)

        pos = normalizeRiftProviderPos(world, pos)
        state = world.getBlockState(pos)

        if (state.isRiftViable) return InteractionResult.FAIL

        val source: RotatedLocation? = stack.source

        if (source == null) {
            stack.source = RotatedLocation(world.dimension(), pos, player.yRot, 0f)
            player.displayClientMessage(Component.translatable("${this.descriptionId}.stored"), true)
            world.playSound(null, player.blockPosition(), ModSoundEvents.RIFT_START, SoundSource.BLOCKS, 0.6f, 1f)
        } else {

            if(postUsage(player, stack)) {

            val sourceRift = getOrCreateRift(source.world, source.blockPos)
            val targetRift = getOrCreateRift(world, pos)


            TemplateUtils.linkRifts(sourceRift, targetRift)
            TemplateUtils.linkRifts(targetRift, sourceRift)

            player.displayClientMessage(Component.translatable("${this.descriptionId}.created"), true)

            world.playSound(null, player.blockPosition(), ModSoundEvents.RIFT_END, SoundSource.BLOCKS, 0.6f, 1f)
                }
        }

        return InteractionResult.SUCCESS
    }

    open fun postUsage(player: ServerPlayer, stack: ItemStack): Boolean {

        stack.hurtAndBreak(
            1,
            player.serverLevel(),
            player
        ) { }

        stack.source = null

        return true
    }

    override fun appendHoverText(
        itemStack: ItemStack,
        context: TooltipContext,
        list: MutableList<Component>,
        tooltipContext: TooltipFlag
    ) {
        val transform: RotatedLocation? = itemStack.source

        when {
            transform != null -> {
                list.add("${this.descriptionId}.bound.info0".translate(transform.x, transform.y, transform.z, transform.worldId.location().toString()))
                list.add("${this.descriptionId}.bound.info1".translate(transform.worldId.location().toString()))
            }
            else -> {
                ToolTipHelper.processTranslation(list, "${this.descriptionId}.unbound.info")
            }
        }
    }

    companion object {
        const val ID: String = "rift_signature"
        private fun normalizeRiftProviderPos(world: Level, pos: BlockPos): BlockPos {
            val state = world.getBlockState(pos)
            if (state.hasProperty(DoorBlock.HALF) && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER) {
                return pos.below()
            }
            return pos
        }

        val BlockState.isRiftViable: Boolean get() = !(this.canBeReplaced() || this.block is RiftVariantProvider)

        private fun normalizeRiftProviderLocation(location: RotatedLocation): RotatedLocation {
            val world = location.world

            val normalizedPos: BlockPos = normalizeRiftProviderPos(world, location.blockPos)
            if (normalizedPos == location.blockPos) {
                return location
            }
            return RotatedLocation(location.worldId, normalizedPos, location.yaw, location.pitch)
        }

        var ItemStack.source: RotatedLocation?
            get() = this[ModDataComponentTypes.DESTINATION]
            set(value) { this[ModDataComponentTypes.DESTINATION] = value }

        fun getOrCreateRift(world: ServerLevel, pos: BlockPos): BlockEntityRift<*>? {
            val pos = pos


            if (!LevelSpaceHelper.INSTANCE.prepareRiftCreation(world, pos)) return null

            val state = world.getBlockState(pos)

            return when {
                state.block is RiftVariantProvider -> state.block.castOrNull<RiftVariantProvider>()?.convertToRiftProvider(world, pos, state)?.also { it.register() }

                state.canBeReplaced() -> run {
                    world.setBlockAndUpdate(pos, ModBlocks.DETACHED_RIFT.defaultBlockState())
                    return world.getBlockEntity(pos, ModBlockEntityTypes.DETACHED_RIFT).getOrNull()?.also { it.register() }
                }

                else -> null
            }
        }
    }
}
