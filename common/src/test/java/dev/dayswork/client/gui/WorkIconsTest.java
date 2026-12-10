package dev.dayswork.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.dayswork.DaysWork;
import dev.dayswork.job.JobType;
import dev.dayswork.suitability.Suitability;
import dev.dayswork.worker.WorkerStatus;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

/**
 * Every picture and sprite a job, skill or status shows exists, and every picture in the icon folder
 * is used. That every item exists: WorkStatusGameTests.
 */
class WorkIconsTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets");
    private static final Path PICTURES = ASSETS.resolve("dayswork/textures/gui/icon");

    /** Every icon in use: each job's, each shown skill's, each status's, off and the Pokédex filter's "any". */
    static List<WorkIcons.Icon> allIcons() {
        List<WorkIcons.Icon> icons = new ArrayList<>(List.of(WorkIcons.OFF, WorkIcons.ANY_SKILL));
        for (JobType job : JobType.values()) {
            icons.add(WorkIcons.forJob(job));
        }
        for (Suitability skill : Suitability.values()) {
            WorkIcons.Icon icon = WorkIcons.forSkill(skill);
            if (icon != null) {
                icons.add(icon);
            }
        }
        for (WorkerStatus status : WorkerStatus.values()) {
            icons.add(WorkIcons.forStatus(status));
        }
        return icons;
    }

    private static Set<Path> pictureFiles() {
        Set<Path> files = new TreeSet<>();
        for (WorkIcons.Icon icon : allIcons()) {
            if (icon instanceof WorkIcons.Picture picture) {
                files.add(ASSETS.resolve(picture.texture().getNamespace())
                        .resolve(picture.texture().getPath()));
            }
        }
        return files;
    }

    @Test
    void everyPictureExists() {
        for (Path file : pictureFiles()) {
            assertTrue(Files.isRegularFile(file), "missing " + file);
        }
    }

    @Test
    void everyPictureIsUsed() throws IOException {
        Set<Path> used = new TreeSet<>(pictureFiles());
        used.removeIf(file -> !file.startsWith(PICTURES));
        try (Stream<Path> files = Files.list(PICTURES)) {
            assertEquals(new TreeSet<>(files.toList()), used);
        }
    }

    @Test
    void everyDaysWorkSpriteExists() {
        for (WorkIcons.Icon icon : allIcons()) {
            if (icon instanceof WorkIcons.GuiSprite sprite) {
                for (ResourceLocation id : new ResourceLocation[] {sprite.sprite(), sprite.under()}) {
                    if (id != null && DaysWork.MOD_ID.equals(id.getNamespace())) {
                        Path file = ASSETS.resolve(id.getNamespace())
                                .resolve("textures/gui/sprites")
                                .resolve(id.getPath() + ".png");
                        assertTrue(Files.isRegularFile(file), "missing sprite " + file);
                    }
                }
            }
        }
    }
}
