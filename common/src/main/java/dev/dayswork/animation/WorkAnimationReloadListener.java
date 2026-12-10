package dev.dayswork.animation;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import dev.dayswork.DaysWork;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Loads {@code data/<namespace>/dayswork/work_animations/<name>.json} into
 * {@link WorkAnimationData} when the server starts and on {@code /reload}. Registered once for both
 * loaders, through Architectury ({@code DaysWorkCommon.init}).
 */
public class WorkAnimationReloadListener extends SimpleJsonResourceReloadListener {
    public static final ResourceLocation ID = DaysWork.id("work_animations");
    public static final String DIRECTORY = "dayswork/work_animations";

    public WorkAnimationReloadListener() {
        super(new Gson(), DIRECTORY);
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<String, JsonElement> byId = new HashMap<>();
        files.forEach((id, json) -> byId.put(id.toString(), json));
        WorkAnimationData data = WorkAnimationData.fromFiles(
                byId, WorkAnimations.ALL, message -> DaysWork.LOGGER.warn("[work animations] {}", message));
        WorkAnimationData.setCurrent(data);
        DaysWork.LOGGER.info("Loaded work animations: {} species with their own", data.speciesCount());
    }
}
