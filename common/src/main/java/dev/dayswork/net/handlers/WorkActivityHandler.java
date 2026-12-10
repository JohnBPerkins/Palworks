package dev.dayswork.net.handlers;

import com.cobblemon.mod.common.api.net.ClientNetworkPacketHandler;
import dev.dayswork.client.ClientWorkerData;
import dev.dayswork.net.packets.WorkActivityPacket;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.NotNull;

/** Client-side handler for WorkActivityPacket: remembers it for the party HUD. */
public class WorkActivityHandler implements ClientNetworkPacketHandler<WorkActivityPacket> {

    @Override
    public void handle(@NotNull WorkActivityPacket packet, @NotNull Minecraft client) {
        ClientWorkerData.putActivity(packet.getPokemonUUID(), packet.getActivity());
    }
}
