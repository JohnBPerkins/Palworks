package dev.dayswork.hunger;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.dayswork.DaysWork;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * What can go in a trough, and how much fullness each item gives a worker that eats it.
 *
 * <ul>
 *   <li>A trough takes ordinary food ({@link #isOrdinaryFood}: bread, carrots, cooked fish...) and
 *       the items of the item tag {@code dayswork:trough_food}: by default Cobblemon's berries and
 *       Aprijuices, and raw chicken (whose chance of Hunger rules it out as ordinary food). Mochi is left out: it's for EV training, and a trough would waste it. Nothing in
 *       the item tag {@code dayswork:not_trough_food} goes in, food or not: by default Cobblemon's
 *       evolution items (its Sweets and apples are food) and held items (its Medicinal Leek). Tags
 *       reach the client, so it agrees with the server.</li>
 *   <li>Datapack files {@code data/<namespace>/dayswork/trough_food/<name>.json} give how much
 *       fullness an item, or the items of a tag, give: {@code {"values": [{"item":
 *       "cobblemon:oran_berry", "fullness": 2}, {"tag": "cobblemon:berries", "fullness": 1}]}}. An
 *       item they don't name gives a quarter of the hunger it fills on a player's bar, rounded up
 *       ({@link HungerMath#foodFullness}), if it's food, and otherwise 1, as Cobblemon's berries,
 *       Mochi and Aprijuice do when hand-fed. Items named outright win over tags; between tags, the
 *       first file (by name) wins.</li>
 * </ul>
 */
public final class TroughFood {
    /** What a trough takes besides ordinary food. */
    public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM, DaysWork.id("trough_food"));

    /** What a trough never takes, even if it's food. */
    public static final TagKey<Item> NOT_TROUGH_FOOD = TagKey.create(Registries.ITEM, DaysWork.id("not_trough_food"));

    // The fields of a file's entries
    private static final String ITEM = "item";
    private static final String TAG_FIELD = "tag";
    private static final String FULLNESS = "fullness";

    /** The fullness an item gives if no file says otherwise. */
    public static final int DEFAULT_FULLNESS = 1;

    /** No values: everything gives {@link #DEFAULT_FULLNESS}. */
    public static final TroughFood EMPTY = new TroughFood(Map.of(), List.of());

    private static volatile TroughFood current = EMPTY;

    private final Map<ResourceLocation, Integer> items;
    private final List<TagValue> tags;

    private record TagValue(TagKey<Item> tag, int fullness) {}

    private TroughFood(Map<ResourceLocation, Integer> items, List<TagValue> tags) {
        this.items = items;
        this.tags = tags;
    }

    /** The values loaded from the datapacks. */
    public static TroughFood current() {
        return current;
    }

    /** Use these values (on load, and in tests). */
    public static void setCurrent(TroughFood values) {
        current = values;
    }

    /** Whether a trough takes this item. */
    public static boolean accepts(ItemStack stack) {
        return !stack.isEmpty() && !stack.is(NOT_TROUGH_FOOD) && (stack.is(TAG) || isOrdinaryFood(stack));
    }

    /** Whether a trough takes this item, as it usually is. */
    public static boolean accepts(Item item) {
        return accepts(item.getDefaultInstance());
    }

    /**
     * Whether this is ordinary food: something a player can eat that only fills them. Food that
     * does anything else when eaten is left out: the bad (rotten flesh, spider eyes, poisonous
     * potatoes, pufferfish; raw chicken too, but the trough food tag lets it back in) and the precious (golden apples), which a transporter would
     * otherwise fetch from a chest to fill a trough. So is food that leaves a bowl or bottle
     * behind (stews, honey): a trough has nowhere to put it.
     */
    public static boolean isOrdinaryFood(ItemStack stack) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        return food != null
                && food.effects().isEmpty()
                && food.usingConvertsTo().isEmpty()
                && !stack.getItem().hasCraftingRemainingItem();
    }

    /** The fullness one of these gives a worker that eats it, from a trough or by hand. */
    public int fullnessOf(ItemStack stack) {
        Integer named = items.get(
                stack.getItemHolder().unwrapKey().map(key -> key.location()).orElse(null));
        if (named != null) {
            return named;
        }
        for (TagValue value : tags) {
            if (stack.is(value.tag())) {
                return value.fullness();
            }
        }
        FoodProperties food = stack.get(DataComponents.FOOD);
        return food != null ? HungerMath.foodFullness(food.nutrition()) : DEFAULT_FULLNESS;
    }

    /** How many values were loaded: items, then tags. */
    public int itemCount() {
        return items.size();
    }

    public int tagCount() {
        return tags.size();
    }

    /** The fullness this file names for an item outright, or null (for tests). */
    Integer valueForItem(ResourceLocation item) {
        return items.get(item);
    }

    /** The tags with values, in the order they're tried (for tests). */
    List<ResourceLocation> tagOrder() {
        List<ResourceLocation> order = new ArrayList<>(tags.size());
        for (TagValue value : tags) {
            order.add(value.tag().location());
        }
        return order;
    }

    /**
     * The values in these files, by file id. A bad entry is skipped with a warning; the rest of the
     * file still counts.
     */
    public static TroughFood fromFiles(Map<String, JsonElement> files, Consumer<String> warn) {
        Map<ResourceLocation, Integer> items = new HashMap<>();
        List<TagValue> tags = new ArrayList<>();
        // In order of file id, so which tag wins doesn't depend on load order
        for (Map.Entry<String, JsonElement> file : new TreeMap<>(files).entrySet()) {
            String fileId = file.getKey();
            if (!file.getValue().isJsonObject()
                    || !file.getValue().getAsJsonObject().has("values")
                    || !file.getValue().getAsJsonObject().get("values").isJsonArray()) {
                warn.accept(fileId + ": needs a \"values\" list");
                continue;
            }
            JsonArray values = file.getValue().getAsJsonObject().getAsJsonArray("values");
            for (int i = 0; i < values.size(); i++) {
                String where = fileId + " values[" + i + "]";
                if (!values.get(i).isJsonObject()) {
                    warn.accept(where + ": should be an object");
                    continue;
                }
                JsonObject entry = values.get(i).getAsJsonObject();
                Integer fullness = fullness(entry, where, warn);
                if (fullness == null) {
                    continue;
                }
                if (entry.has(ITEM) == entry.has(TAG_FIELD)) {
                    warn.accept(where + ": needs one of \"item\" or \"tag\"");
                    continue;
                }
                JsonElement named = entry.has(ITEM) ? entry.get(ITEM) : entry.get(TAG_FIELD);
                if (!named.isJsonPrimitive() || !named.getAsJsonPrimitive().isString()) {
                    // Read as text regardless, an object here (a tag file's {"id": ..., "required":
                    // false}) threw, and that failed the whole datapack reload
                    warn.accept(where + ": its item or tag should be an id in quotes");
                    continue;
                }
                String idText = named.getAsString();
                ResourceLocation id = ResourceLocation.tryParse(idText.startsWith("#") ? idText.substring(1) : idText);
                if (id == null) {
                    warn.accept(where + ": \"" + idText + "\" isn't a valid id");
                    continue;
                }
                if (entry.has(ITEM)) {
                    items.putIfAbsent(id, fullness);
                } else {
                    tags.add(new TagValue(TagKey.create(Registries.ITEM, id), fullness));
                }
            }
        }
        return new TroughFood(Collections.unmodifiableMap(items), Collections.unmodifiableList(tags));
    }

    private static Integer fullness(JsonObject entry, String where, Consumer<String> warn) {
        if (!entry.has(FULLNESS)
                || !entry.get(FULLNESS).isJsonPrimitive()
                || !entry.get(FULLNESS).getAsJsonPrimitive().isNumber()) {
            warn.accept(where + ": needs a \"fullness\" number");
            return null;
        }
        int fullness = entry.get(FULLNESS).getAsInt();
        if (fullness < 1 || fullness > 20) {
            warn.accept(where + ": \"fullness\" must be 1 to 20, not " + fullness);
            return null;
        }
        return fullness;
    }
}
