package dev.dayswork.neoforge.client;

import dev.dayswork.DaysWork;
import dev.dayswork.client.DaysWorkClient;
import dev.dayswork.client.debug.WorkerDebugRenderer;
import dev.dayswork.client.hud.WorkStatusHud;
import dev.dayswork.client.render.StatusIconRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/** NeoForge's client entry point: common client setup, plus the HUD and world render hooks. */
@Mod(value = DaysWork.MOD_ID, dist = Dist.CLIENT)
public class DaysWorkNeoForgeClient {
    public DaysWorkNeoForgeClient() {
        DaysWorkClient.init();

        // Work icons on the party HUD's cards. Cobblemon draws the party HUD earlier in the frame
        // (before the chat layer), so anything drawn from this event goes on top. Lowest priority
        // puts them after what else is drawn from it too, Cobblemon's Pokédex scanner among it.
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST,
                false,
                RenderGuiEvent.Post.class,
                renderEvent -> WorkStatusHud.render(renderEvent.getGuiGraphics()));

        // The /dayswork debug overlay (job icons above workers' heads, their paths and job blocks),
        // and what's holding workers back (hungry...), over their heads
        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, stageEvent -> {
            if (RenderLevelStageEvent.Stage.AFTER_ENTITIES.equals(stageEvent.getStage())) {
                float partialTick = stageEvent.getPartialTick().getGameTimeDeltaPartialTick(false);
                WorkerDebugRenderer.render(stageEvent.getCamera(), partialTick);
                StatusIconRenderer.render(stageEvent.getCamera(), partialTick);
            }
        });
    }
}
