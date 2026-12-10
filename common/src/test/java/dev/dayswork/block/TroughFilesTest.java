package dev.dayswork.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Every wood's trough and every bed has its blockstate, models, recipe, loot table and name. */
class TroughFilesTest {
    private static final Path RESOURCES = Path.of("src/main/resources");

    /** {@code <path>.json} is there. */
    private static void assertJson(String path) {
        String file = path + ".json";
        assertTrue(Files.isRegularFile(RESOURCES.resolve(file)), "missing " + file);
    }

    /** Every part a bed's blocks can be ({@code part_x}, {@code part_z}) is drawn by a model that's there. */
    private static void assertEveryPartHasAModel(String bed) throws IOException {
        JsonObject variants = JsonParser.parseString(
                        Files.readString(RESOURCES.resolve("assets/dayswork/blockstates/" + bed + ".json")))
                .getAsJsonObject()
                .getAsJsonObject("variants");
        for (int x = 0; x < WorkerBedBlock.MAX_SIZE; x++) {
            for (int z = 0; z < WorkerBedBlock.MAX_SIZE; z++) {
                String part = "part_x=" + x + ",part_z=" + z;
                assertTrue(variants.has(part), bed + " has no model for " + part);
                String model = variants.getAsJsonObject(part).get("model").getAsString();
                assertJson("assets/dayswork/models/" + model.replaceFirst("^dayswork:", ""));
            }
        }
    }

    /** A bed's rim is picked by where it's drawn: its shape and its models are the same size. */
    @Test
    void aBedsRimIsTheSizeItsModelsDrawIt() throws IOException {
        String[] corners = {"template_bed", "template_large_bed_corner", "template_huge_bed_corner"};
        for (int size = 1; size <= WorkerBedBlock.MAX_SIZE; size++) {
            JsonObject model = JsonParser.parseString(Files.readString(
                            RESOURCES.resolve("assets/dayswork/models/block/" + corners[size - 1] + ".json")))
                    .getAsJsonObject();
            String north = "[16," + WorkerBedBlock.rimHeight(size) + "," + WorkerBedBlock.rimWidth(size) + "]";
            boolean found = false;
            for (var element : model.getAsJsonArray("elements")) {
                JsonObject box = element.getAsJsonObject();
                found |= "[0,0,0]".equals(box.get("from").toString())
                        && box.get("to").toString().equals(north);
            }
            assertTrue(found, corners[size - 1] + " has no north rim " + north);
        }
    }

    @Test
    void everyWoodHasItsFiles() throws IOException {
        JsonObject lang = JsonParser.parseString(Files.readString(RESOURCES.resolve("assets/dayswork/lang/en_us.json")))
                .getAsJsonObject();
        for (String wood : ModBlocks.WOODS) {
            String trough = wood + "_trough";
            assertJson("assets/dayswork/blockstates/" + trough);
            assertJson("assets/dayswork/models/block/" + trough + "_base");
            assertJson("assets/dayswork/models/block/" + trough + "_wall");
            assertJson("assets/dayswork/models/item/" + trough);
            assertJson("data/dayswork/recipe/" + trough);
            assertJson("data/dayswork/loot_table/blocks/" + trough);
            assertTrue(lang.has("block.dayswork." + trough), "no name for the " + wood + " trough");
        }
        // Straw, and each of the 16 wools, in 3 sizes
        assertEquals(17 * WorkerBedBlock.MAX_SIZE, ModBlocks.bedIds().size());
        for (String bed : ModBlocks.bedIds()) {
            assertJson("assets/dayswork/blockstates/" + bed);
            assertEveryPartHasAModel(bed);
            assertJson("assets/dayswork/models/item/" + bed);
            assertJson("data/dayswork/recipe/" + bed);
            assertJson("data/dayswork/loot_table/blocks/" + bed);
            assertTrue(lang.has("block.dayswork." + bed), "no name for the " + bed);
            if (bed.contains("_wool_")) {
                assertJson("data/dayswork/recipe/dye_" + bed); // dyed from another colour's
            }
        }
        for (int level = 1; level <= TroughFeed.MAX_FILL; level++) {
            assertJson("assets/dayswork/models/block/trough_fill_" + level);
        }
    }
}
