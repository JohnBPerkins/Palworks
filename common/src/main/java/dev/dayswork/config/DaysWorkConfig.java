package dev.dayswork.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.dayswork.DaysWork;
import dev.dayswork.job.WorkRange;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

/**
 * Server settings players and modpacks can tune, from {@code config/dayswork.json}. Every field
 * is optional (left out, it keeps its default), and each must be in its range, or the file is
 * ignored with a warning and the defaults are used. Read when the server starts; admins can also
 * change each setting in game ({@code /dayswork config}, see {@link ConfigKeys}), which writes the file.
 *
 * @param partyWorkOnByDefault whether a Pokémon's work in its owner's party starts switched on.
 *     Each Pokémon has a switch for the party and one for a pasture, set from these two when
 *     Day's Work first sees it (a Pokémon with a work skill, out in the world); its owner flips the
 *     one for where it is. Changing them leaves every Pokémon already seen as it is
 * @param pastureWorkOnByDefault whether a pastured Pokémon's work starts switched on
 * @param workRangeHorizontal how far (blocks, each way) round itself a worker looks for and takes
 *     jobs
 * @param workRangeVertical how far up and down it does
 * @param ownerRange how far (straight line) from its owner a party Pokémon takes jobs. At most
 *     Cobblemon's teleport-back distance ({@link WorkRange#OWNER_LEASH}), or it would be yanked back mid-walk
 * @param pickupRadius how far round a pickup job's spot its items are looked for (the worker goes up to each)
 * @param fertilizeChancePerLevel the chance, for each of a waterer's Watering levels, that watering
 *     a crop also fertilizes it, as bone meal would: 0.1 is 10% at level 1, 30% at level 3. At most
 *     0.2, so level 5 is at most certain
 * @param wateringCooldownSeconds how long after a crop is watered until it can be watered again
 * @param hunger how workers get hungry and eat (the {@code hunger} object in the file)
 * @param sleep how pastured workers sleep (the {@code sleep} object in the file)
 * @param mood how workers' mood goes down and back up (the {@code mood} object in the file)
 */
public record DaysWorkConfig(
        boolean partyWorkOnByDefault,
        boolean pastureWorkOnByDefault,
        int workRangeHorizontal,
        int workRangeVertical,
        int ownerRange,
        double pickupRadius,
        double fertilizeChancePerLevel,
        int wateringCooldownSeconds,
        HungerConfig hunger,
        SleepConfig sleep,
        MoodConfig mood) {
    public static final DaysWorkConfig DEFAULTS = new DaysWorkConfig(
            true, true, 32, 32, 24, 3.0, 0.1, 60, HungerConfig.DEFAULTS, SleepConfig.DEFAULTS, MoodConfig.DEFAULTS);

    /** These settings, with the default for the rest. */
    public DaysWorkConfig(
            int workRangeHorizontal,
            int workRangeVertical,
            int ownerRange,
            double pickupRadius,
            double fertilizeChancePerLevel,
            int wateringCooldownSeconds) {
        this(
                DEFAULTS.partyWorkOnByDefault(),
                DEFAULTS.pastureWorkOnByDefault(),
                workRangeHorizontal,
                workRangeVertical,
                ownerRange,
                pickupRadius,
                fertilizeChancePerLevel,
                wateringCooldownSeconds,
                HungerConfig.DEFAULTS,
                SleepConfig.DEFAULTS,
                MoodConfig.DEFAULTS);
    }

    /**
     * These settings, with a new Pokémon's work in the party and in a pasture switched on or off.
     */
    public DaysWorkConfig withWorkOnByDefault(boolean partyWorkOnByDefault, boolean pastureWorkOnByDefault) {
        return new DaysWorkConfig(
                partyWorkOnByDefault,
                pastureWorkOnByDefault,
                workRangeHorizontal,
                workRangeVertical,
                ownerRange,
                pickupRadius,
                fertilizeChancePerLevel,
                wateringCooldownSeconds,
                hunger,
                sleep,
                mood);
    }

    /** These settings with other hunger settings. */
    public DaysWorkConfig withHunger(HungerConfig hunger) {
        return new DaysWorkConfig(
                partyWorkOnByDefault,
                pastureWorkOnByDefault,
                workRangeHorizontal,
                workRangeVertical,
                ownerRange,
                pickupRadius,
                fertilizeChancePerLevel,
                wateringCooldownSeconds,
                hunger,
                sleep,
                mood);
    }

    /** These settings with other sleep settings. */
    public DaysWorkConfig withSleep(SleepConfig sleep) {
        return new DaysWorkConfig(
                partyWorkOnByDefault,
                pastureWorkOnByDefault,
                workRangeHorizontal,
                workRangeVertical,
                ownerRange,
                pickupRadius,
                fertilizeChancePerLevel,
                wateringCooldownSeconds,
                hunger,
                sleep,
                mood);
    }

    /** These settings with other mood settings. */
    public DaysWorkConfig withMood(MoodConfig mood) {
        return new DaysWorkConfig(
                partyWorkOnByDefault,
                pastureWorkOnByDefault,
                workRangeHorizontal,
                workRangeVertical,
                ownerRange,
                pickupRadius,
                fertilizeChancePerLevel,
                wateringCooldownSeconds,
                hunger,
                sleep,
                mood);
    }

    /**
     * How a worker's mood (0 to 100, separate from friendship) goes down and back up. Work wears it
     * down, and being Hungry or Tired too; while it's neither, and not at work, it comes back up. Below
     * {@code unhappyBelow} it's unhappy (a warning, nothing more), and at 0 it goes on strike: no work (it still eats and
     * sleeps) until it's back to {@code strikeUntil}. With its work off, or in its ball, it holds.
     *
     * @param enabled whether workers have a mood at all. Off, nothing here applies
     * @param workPerPoint how many units of work (as for hunger) take one point off
     * @param hungryDrainPerDay the points it loses over a Minecraft day while Hungry (no fullness left)
     * @param tiredDrainPerDay the points it loses over a day while Tired (it slept without a bed)
     * @param recoveryPerDay the points it gains back over a day while it's neither, and not at work
     * @param unhappyBelow the mood below which it's unhappy: on its way to a strike
     * @param strikeUntil the mood a worker on strike has to be back to before it works again
     */
    public record MoodConfig(
            boolean enabled,
            int workPerPoint,
            double hungryDrainPerDay,
            double tiredDrainPerDay,
            double recoveryPerDay,
            int unhappyBelow,
            int strikeUntil) {
        public static final MoodConfig DEFAULTS = new MoodConfig(true, 2, 50, 25, 100, 50, 30);

        public static final Codec<MoodConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        field(Codec.BOOL, "enabled", DEFAULTS.enabled()).forGetter(MoodConfig::enabled),
                        field(wholeRange(1, 500), "work_per_point", DEFAULTS.workPerPoint())
                                .forGetter(MoodConfig::workPerPoint),
                        field(Codec.doubleRange(0.0, 1000.0), "hungry_drain_per_day", DEFAULTS.hungryDrainPerDay())
                                .forGetter(MoodConfig::hungryDrainPerDay),
                        field(Codec.doubleRange(0.0, 1000.0), "tired_drain_per_day", DEFAULTS.tiredDrainPerDay())
                                .forGetter(MoodConfig::tiredDrainPerDay),
                        field(Codec.doubleRange(0.0, 1000.0), "recovery_per_day", DEFAULTS.recoveryPerDay())
                                .forGetter(MoodConfig::recoveryPerDay),
                        field(wholeRange(0, 100), "unhappy_below", DEFAULTS.unhappyBelow())
                                .forGetter(MoodConfig::unhappyBelow),
                        field(wholeRange(1, 100), "strike_until", DEFAULTS.strikeUntil())
                                .forGetter(MoodConfig::strikeUntil))
                .apply(instance, MoodConfig::new));
    }

    /**
     * How pastured workers sleep (party workers never do: they stay awake with their trainer). Each
     * sleeps in its species' Cobblemon sleep hours, at night if those are "any"; in a bed, or it wakes
     * Tired.
     *
     * @param enabled whether pastured workers keep a sleep schedule. Off, their sleep is Cobblemon's
     *     alone, as for any pastured Pokémon
     * @param tiredWorkSpeed how fast a Tired worker (one that slept without a bed) works and walks, as
     *     a share of its normal speed
     */
    public record SleepConfig(boolean enabled, double tiredWorkSpeed) {
        public static final SleepConfig DEFAULTS = new SleepConfig(true, 0.75);

        public static final Codec<SleepConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        field(Codec.BOOL, "enabled", DEFAULTS.enabled()).forGetter(SleepConfig::enabled),
                        field(Codec.doubleRange(0.1, 1.0), "tired_work_speed", DEFAULTS.tiredWorkSpeed())
                                .forGetter(SleepConfig::tiredWorkSpeed))
                .apply(instance, SleepConfig::new));
    }

    /**
     * How workers get hungry and eat. Hunger is the Pokémon's own Cobblemon fullness. While a sent-out
     * Pokémon's work is switched on, Cobblemon's own drain of it is paused and these rates apply
     * instead; with its work off it's left entirely to Cobblemon.
     *
     * @param enabled whether workers get hungry at all. Off, Day's Work leaves fullness to Cobblemon
     * @param workPerFullness how many units of work (a crop harvested, a seed planted, a trip made,
     *     every 8 logs of a tree) use up one point of fullness
     * @param idleDrainPerDay the share of its max fullness a worker loses over a Minecraft day while
     *     its work is on, working or not (0 for none)
     * @param troughFillFraction how full troughs fill a worker: it eats while below this share of its
     *     max fullness (rounded up). The rest is left for hand-feeding (Mochi, berries), which a full
     *     Pokémon refuses. A player's new Pokémon starts this full too (see StartingFullness). 0 and
     *     troughs never feed
     * @param emptyWorkSpeed how fast a worker with no fullness left works and walks, as a share of
     *     its normal speed
     */
    public record HungerConfig(
            boolean enabled,
            int workPerFullness,
            double idleDrainPerDay,
            double troughFillFraction,
            double emptyWorkSpeed) {
        public static final HungerConfig DEFAULTS = new HungerConfig(true, 20, 0.25, 0.5, 0.75);

        public static final Codec<HungerConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        field(Codec.BOOL, "enabled", DEFAULTS.enabled()).forGetter(HungerConfig::enabled),
                        field(wholeRange(1, 500), "work_per_fullness", DEFAULTS.workPerFullness())
                                .forGetter(HungerConfig::workPerFullness),
                        field(Codec.doubleRange(0.0, 1.0), "idle_drain_per_day", DEFAULTS.idleDrainPerDay())
                                .forGetter(HungerConfig::idleDrainPerDay),
                        field(Codec.doubleRange(0.0, 1.0), "trough_fill_fraction", DEFAULTS.troughFillFraction())
                                .forGetter(HungerConfig::troughFillFraction),
                        field(Codec.doubleRange(0.1, 1.0), "empty_work_speed", DEFAULTS.emptyWorkSpeed())
                                .forGetter(HungerConfig::emptyWorkSpeed))
                .apply(instance, HungerConfig::new));
    }

    public static final Codec<DaysWorkConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    field(Codec.BOOL, "party_work_on_by_default", DEFAULTS.partyWorkOnByDefault())
                            .forGetter(DaysWorkConfig::partyWorkOnByDefault),
                    field(Codec.BOOL, "pasture_work_on_by_default", DEFAULTS.pastureWorkOnByDefault())
                            .forGetter(DaysWorkConfig::pastureWorkOnByDefault),
                    field(wholeRange(8, 64), "work_range_horizontal", DEFAULTS.workRangeHorizontal())
                            .forGetter(DaysWorkConfig::workRangeHorizontal),
                    field(wholeRange(4, 64), "work_range_vertical", DEFAULTS.workRangeVertical())
                            .forGetter(DaysWorkConfig::workRangeVertical),
                    field(wholeRange(4, WorkRange.OWNER_LEASH), "owner_range", DEFAULTS.ownerRange())
                            .forGetter(DaysWorkConfig::ownerRange),
                    field(Codec.doubleRange(1.0, 8.0), "pickup_radius", DEFAULTS.pickupRadius())
                            .forGetter(DaysWorkConfig::pickupRadius),
                    field(Codec.doubleRange(0.0, 0.2), "fertilize_chance_per_level", DEFAULTS.fertilizeChancePerLevel())
                            .forGetter(DaysWorkConfig::fertilizeChancePerLevel),
                    field(wholeRange(5, 600), "watering_cooldown_seconds", DEFAULTS.wateringCooldownSeconds())
                            .forGetter(DaysWorkConfig::wateringCooldownSeconds),
                    field(HungerConfig.CODEC, "hunger", DEFAULTS.hunger()).forGetter(DaysWorkConfig::hunger),
                    field(SleepConfig.CODEC, "sleep", DEFAULTS.sleep()).forGetter(DaysWorkConfig::sleep),
                    field(MoodConfig.CODEC, "mood", DEFAULTS.mood()).forGetter(DaysWorkConfig::mood))
            .apply(instance, DaysWorkConfig::new));

    private static final String FILE_NAME = "dayswork.json";

    /**
     * A whole number, as JSON has it. Codec.INT cuts a fraction down to one (8.7 to 8). In a class
     * of its own so it's there whichever of the codecs above is built first.
     */
    private static final class Whole {
        static final Codec<Integer> CODEC = new PrimitiveCodec<>() {
            @Override
            public <T> DataResult<Integer> read(DynamicOps<T> ops, T input) {
                return ops.getNumberValue(input)
                        .flatMap(number -> number.doubleValue() == Math.rint(number.doubleValue())
                                ? DataResult.success(number.intValue())
                                : DataResult.error(() -> number + " isn't a whole number"));
            }

            @Override
            public <T> T write(DynamicOps<T> ops, Integer value) {
                return ops.createInt(value);
            }
        };
    }

    /**
     * A whole number from {@code min} to {@code max}. As {@code Codec.intRange}, but a fraction is
     * refused, as {@code /dayswork config set} refuses it, rather than quietly rounded down.
     */
    private static Codec<Integer> wholeRange(int min, int max) {
        return Whole.CODEC.validate(value -> value >= min && value <= max
                ? DataResult.success(value)
                : DataResult.error(() -> "Value " + value + " outside of range [" + min + ":" + max + "]"));
    }

    /**
     * An optional field: left out, it's {@code fallback}. Unlike {@code optionalFieldOf(name,
     * fallback)}, it's always written, so the file written with the defaults shows every setting.
     */
    private static <T> MapCodec<T> field(Codec<T> codec, String name, T fallback) {
        return codec.optionalFieldOf(name).xmap(value -> value.orElse(fallback), Optional::of);
    }

    private static volatile DaysWorkConfig current = DEFAULTS;
    // The file read by load, which save writes: none until then (in tests, and in-game tests)
    @Nullable
    private static volatile Path loadedFrom;

    /** Whether a new Pokémon's work starts on, in its owner's party or in a pasture. */
    public boolean workOnByDefault(boolean inParty) {
        return inParty ? partyWorkOnByDefault : pastureWorkOnByDefault;
    }

    /** The settings in use: the defaults until {@link #load} has run. */
    public static DaysWorkConfig current() {
        return current;
    }

    /** Use these settings (tests). */
    public static void setCurrent(DaysWorkConfig config) {
        current = config;
    }

    /**
     * Read {@code dayswork.json} from the loader's config folder, writing it with the defaults if
     * it isn't there, so there's a file to edit. Problems are logged, and the defaults used; a file
     * that isn't valid is left as it is, and a copy kept (see {@link InvalidFiles#keep}). A key
     * that isn't a setting (misspelt, or from another version) is logged too, and the rest used.
     */
    public static void load(Path configDir) {
        Path file = configDir.resolve(FILE_NAME);
        loadedFrom = file;
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(configDir);
                Files.writeString(file, toJson(DEFAULTS), StandardCharsets.UTF_8);
                current = DEFAULTS;
                return;
            }
            List<String> problems = new ArrayList<>();
            String json = Files.readString(file, StandardCharsets.UTF_8);
            current = parse(json, problems::add);
            for (String problem : problems) {
                DaysWork.LOGGER.warn("Ignoring config/{}: {}. Using the defaults.", FILE_NAME, problem);
            }
            if (!problems.isEmpty()) {
                InvalidFiles.keep(file); // /dayswork config writes over it, with the defaults
                return;
            }
            for (String name : ConfigKeys.unknown(json)) {
                DaysWork.LOGGER.warn(
                        "config/{}: there's no setting \"{}\", so it does nothing. Check its spelling"
                                + " (/dayswork config get lists them all).",
                        FILE_NAME,
                        name);
            }
        } catch (IOException e) {
            DaysWork.LOGGER.warn("Couldn't read or write config/{}; using the defaults", FILE_NAME, e);
            current = DEFAULTS;
        }
    }

    /**
     * Use these settings from now on ({@code /dayswork config}), and write them to {@code dayswork.json}
     * (once {@link #load} has read it). If they can't be written, nothing changes.
     */
    public static void save(DaysWorkConfig config) throws IOException {
        Path file = loadedFrom;
        if (file != null) {
            Files.createDirectories(file.getParent());
            Files.writeString(file, toJson(config), StandardCharsets.UTF_8);
        }
        current = config;
    }

    /** The settings in {@code json}, or the defaults (and a warning) if it isn't valid. */
    public static DaysWorkConfig parse(String json, Consumer<String> warn) {
        JsonElement element;
        try {
            element = JsonParser.parseString(json);
        } catch (JsonParseException e) {
            warn.accept("it isn't valid JSON (" + e.getMessage() + ")");
            return DEFAULTS;
        }
        DataResult<DaysWorkConfig> result = CODEC.parse(JsonOps.INSTANCE, element);
        if (result.error().isPresent()) {
            warn.accept(result.error().get().message());
            return DEFAULTS;
        }
        return result.getOrThrow();
    }

    /** The settings as the JSON file holds them. */
    public static String toJson(DaysWorkConfig config) {
        JsonElement json = CODEC.encodeStart(JsonOps.INSTANCE, config).getOrThrow();
        return new GsonBuilder().setPrettyPrinting().create().toJson(json) + "\n";
    }
}
