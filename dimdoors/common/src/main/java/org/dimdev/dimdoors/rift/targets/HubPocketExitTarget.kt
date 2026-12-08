package org.dimdev.dimdoors.rift.targets

import org.dimdev.dimdoors.subsystem.graph.Vertex
import org.dimdev.dimdoors.subsystem.player.HubRegistry
import org.dimdev.dimdoors.util.RGBA

object HubPocketExitTarget : PlayerTrackingExitTarget<HubPocketExitTarget, HubRegistry>() {
    val color: RGBA = RGBA(0f, 0.5f, 1f, 1f)

    override val type get() = VirtualTargets.HUB_EXIT

    override fun copy(): HubPocketExitTarget {
        return this
    }

    override fun getColor(owner: Vertex): RGBA = color

    override val subsystem: HubRegistry get() = HubRegistry.instance
}
