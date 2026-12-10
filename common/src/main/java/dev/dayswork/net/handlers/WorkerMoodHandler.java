package dev.dayswork.net.handlers;

import com.cobblemon.mod.common.api.net.ClientNetworkPacketHandler;
import dev.dayswork.client.ClientWorkerData;
import dev.dayswork.net.packets.WorkerMoodPacket;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.NotNull;

/** Client-side handler for WorkerMoodPacket: remembers the moods for the PC and summary screens. */
public class WorkerMoodHandler implements ClientNetworkPacketHandler<WorkerMoodPacket> {

    @Override
    public void handle(@NotNull WorkerMoodPacket packet, @NotNull Minecraft client) {
        if (packet.isEnabled()) {
            ClientWorkerData.putMoods(packet.getMoods(), packet.getStrikeUntil());
        } else {
            ClientWorkerData.clearMoods(); // mood was turned off: show none
        }
    }
}
