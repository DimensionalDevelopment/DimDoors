package org.dimdev.dimdoors.rift.targets

import net.minecraft.core.Rotations
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.dimdev.dimdoors.api.rift.target.EntityTarget
import org.dimdev.dimdoors.block.ModBlocks
import org.dimdev.dimdoors.pockets.VirtualLocation
import org.dimdev.dimdoors.subsystem.graph.Vertex
import org.dimdev.dimdoors.util.Location
import org.dimdev.dimdoors.util.TeleportReason
import org.dimdev.dimdoors.util.TeleportUtil
import org.dimdev.dimdoors.util.math.MathUtil.entityEulerAngle
import org.dimdev.dimdoors.worldgen.ModDimensions

object LimboTarget : VirtualTarget<LimboTarget>(), EntityTarget {
    override fun receiveEntity(
        owner: Vertex,
        entity: Entity,
        relativePos: Vec3,
        relativeAngle: Rotations,
        relativeVelocity: Vec3,
        location: Location?
    ): Boolean {
        teleportToLimbo(entity, relativeAngle, relativeVelocity, TeleportReason.Rift)

        return true
    }

    override val type get() = VirtualTargets.LIMBO

    override fun copy(): LimboTarget = this

    fun teleportToLimbo(entity: Entity, relativeAngle: Rotations = entityEulerAngle(entity), relativeVelocity: Vec3 = entity.deltaMovement, reason: TeleportReason = TeleportReason.Undefined) {
        var teleportPos = entity.blockPosition()

        while (ModDimensions.LIMBO_DIMENSION.getBlockState(
                VirtualLocation.getTopPos(
                    ModDimensions.LIMBO_DIMENSION,
                    teleportPos.x,
                    teleportPos.z
                )
            ).block === ModBlocks.ETERNAL_FLUID) { teleportPos = teleportPos.offset(1, 0, 1) }

        TeleportUtil.teleport(
            entity,
            ModDimensions.LIMBO_DIMENSION,
            teleportPos.atY(255),
            relativeAngle,
            relativeVelocity,
            reason
        )
    }
}
