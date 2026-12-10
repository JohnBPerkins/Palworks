package dev.dayswork.mixin;

import com.cobblemon.mod.common.CobblemonNetwork;
import com.cobblemon.mod.common.net.PacketRegisterInfo;
import dev.dayswork.net.handlers.DexWorkSkillsHandler;
import dev.dayswork.net.handlers.OpenInventoryHandler;
import dev.dayswork.net.handlers.RequestDexWorkSkillsHandler;
import dev.dayswork.net.handlers.RequestPcWorkLevelsHandler;
import dev.dayswork.net.handlers.ToggleWorkerHandler;
import dev.dayswork.net.handlers.WorkActivityHandler;
import dev.dayswork.net.handlers.WorkLevelsHandler;
import dev.dayswork.net.handlers.WorkerDebugHandler;
import dev.dayswork.net.handlers.WorkerMoodHandler;
import dev.dayswork.net.handlers.WorkerStatusHandler;
import dev.dayswork.net.packets.DexWorkSkillsPacket;
import dev.dayswork.net.packets.OpenInventoryPacket;
import dev.dayswork.net.packets.RequestDexWorkSkillsPacket;
import dev.dayswork.net.packets.RequestPcWorkLevelsPacket;
import dev.dayswork.net.packets.ToggleWorkerPacket;
import dev.dayswork.net.packets.WorkActivityPacket;
import dev.dayswork.net.packets.WorkLevelsPacket;
import dev.dayswork.net.packets.WorkerDebugPacket;
import dev.dayswork.net.packets.WorkerMoodPacket;
import dev.dayswork.net.packets.WorkerStatusPacket;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to register Day's Work network packets with Cobblemon's network system.
 */
@Mixin(value = CobblemonNetwork.class, remap = false)
public abstract class CobblemonNetworkMixin {

    /**
     * Inject into the C2S (Client to Server) packet list to add our packets.
     */
    @Inject(method = "generateC2SPacketInfoList", at = @At("RETURN"))
    private void addDaysWorkC2SPackets(CallbackInfoReturnable<List<PacketRegisterInfo<?>>> cir) {
        List<PacketRegisterInfo<?>> list = cir.getReturnValue();

        // Register OpenInventoryPacket
        list.add(new PacketRegisterInfo<>(
                OpenInventoryPacket.ID, OpenInventoryPacket::decode, new OpenInventoryHandler(), null));

        list.add(new PacketRegisterInfo<>(
                ToggleWorkerPacket.ID, ToggleWorkerPacket::decode, new ToggleWorkerHandler(), null));

        list.add(new PacketRegisterInfo<>(
                RequestPcWorkLevelsPacket.ID,
                RequestPcWorkLevelsPacket::decode,
                new RequestPcWorkLevelsHandler(),
                null));

        list.add(new PacketRegisterInfo<>(
                RequestDexWorkSkillsPacket.ID,
                RequestDexWorkSkillsPacket::decode,
                new RequestDexWorkSkillsHandler(),
                null));
    }

    /**
     * Inject into the S2C (Server to Client) packet list to add our packets.
     */
    @Inject(method = "generateS2CPacketInfoList", at = @At("RETURN"))
    private void addDaysWorkS2CPackets(CallbackInfoReturnable<List<PacketRegisterInfo<?>>> cir) {
        cir.getReturnValue()
                .add(new PacketRegisterInfo<>(
                        WorkerStatusPacket.ID, WorkerStatusPacket::decode, new WorkerStatusHandler(), null));
        cir.getReturnValue()
                .add(new PacketRegisterInfo<>(
                        WorkActivityPacket.ID, WorkActivityPacket::decode, new WorkActivityHandler(), null));
        cir.getReturnValue()
                .add(new PacketRegisterInfo<>(
                        WorkerDebugPacket.ID, WorkerDebugPacket::decode, new WorkerDebugHandler(), null));
        cir.getReturnValue()
                .add(new PacketRegisterInfo<>(
                        WorkLevelsPacket.ID, WorkLevelsPacket::decode, new WorkLevelsHandler(), null));
        cir.getReturnValue()
                .add(new PacketRegisterInfo<>(
                        WorkerMoodPacket.ID, WorkerMoodPacket::decode, new WorkerMoodHandler(), null));
        cir.getReturnValue()
                .add(new PacketRegisterInfo<>(
                        DexWorkSkillsPacket.ID, DexWorkSkillsPacket::decode, new DexWorkSkillsHandler(), null));
    }
}
