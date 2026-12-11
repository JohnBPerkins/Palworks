package dev.dayswork.worker;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.dayswork.config.DaysWorkConfig;
import dev.dayswork.job.JobType;
import dev.dayswork.mood.Mood;
import dev.dayswork.mood.MoodMath;
import dev.dayswork.net.packets.DexWorkSkillsPacket;
import dev.dayswork.net.packets.WorkLevelsPacket;
import dev.dayswork.net.packets.WorkerMoodPacket;
import dev.dayswork.suitability.SpeciesWorkSkills;
import dev.dayswork.suitability.Suitability;
import dev.dayswork.suitability.SuitabilityDetector;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Keeps each player told their Pokémon's work levels ({@link WorkLevelsPacket}), for the PC and
 * summary screens:
 * <ul>
 *   <li>their party's, checked every {@link #PARTY_CHECK_TICKS} and sent when they change: when
 *       they join, and after an evolution, a form change, a party change or a {@code /reload};</li>
 *   <li>their PC's, all of them, when the client asks as the PC opens (at most once every
 *       {@link #PC_REQUEST_COOLDOWN_TICKS}, however often it asks).</li>
 * </ul>
 * A Pokémon's levels are cached by its form ({@code DatapackSuitabilityProvider}), so checking a
 * party costs a few map lookups.
 *
 * <p>Their moods ({@link WorkerMoodPacket}, see dev.dayswork.mood.Mood) go the same way, at the same
 * times: the party's when they change (as whole points), the PC's as it opens. While mood is off, a
 * player who was sent moods is told once to drop them.
 *
 * <p>Every species' work skills ({@link DexWorkSkillsPacket}, see SpeciesWorkSkills), for the
 * Pokédex's work skill filter, go when the client asks as the Pokédex opens, and only if they've
 * changed since that player was last sent them.
 */
public final class WorkLevelSync {
    static final int PARTY_CHECK_TICKS = 20;
    static final int PC_REQUEST_COOLDOWN_TICKS = 20;

    // What each player was last sent about each of their party's Pokémon: player -> Pokémon -> levels
    private static final Map<UUID, Map<UUID, Map<Suitability, Integer>>> SENT = new ConcurrentHashMap<>();
    // What each player was last sent about each of their party's Pokémon's moods
    private static final Map<UUID, Map<UUID, WorkerMoodPacket.Shown>> SENT_MOODS = new ConcurrentHashMap<>();
    // Server tick each player last asked for their PC's levels
    private static final Map<UUID, Integer> LAST_PC_REQUEST = new ConcurrentHashMap<>();
    // The species' work skills each player was last sent
    private static final Map<UUID, Map<ResourceLocation, Set<Suitability>>> SENT_DEX = new ConcurrentHashMap<>();

    private WorkLevelSync() {}

    /**
     * A Pokémon's level for each skill it has that there's work for (see JobType.hasWork). Empty if
     * it has none, so the PC and summary show neither skills nor a mood for one that can't work.
     */
    public static Map<Suitability, Integer> levelsOf(Pokemon pokemon) {
        Map<Suitability, Integer> levels = new EnumMap<>(Suitability.class);
        for (Suitability job : SuitabilityDetector.getSuitabilities(pokemon)) {
            if (JobType.hasWork(job)) {
                levels.put(job, SuitabilityDetector.getSuitabilityLevel(pokemon, job));
            }
        }
        return levels;
    }

    /** How a Pokémon's mood is shown, from what's saved of it (it may be in its ball, or the PC). */
    public static WorkerMoodPacket.Shown moodOf(Pokemon pokemon) {
        WorkerState state = WorkerStateManager.get(pokemon);
        double mood = state == null ? WorkerState.MAX_MOOD : state.getMood();
        DaysWorkConfig.MoodConfig config = DaysWorkConfig.current().mood();
        return new WorkerMoodPacket.Shown(
                (int) Math.round(mood),
                MoodMath.unhappy(mood, config.unhappyBelow()),
                state != null && state.isStriking());
    }

    /** Every server tick: every {@link #PARTY_CHECK_TICKS}, tell each player of any change to their party's levels. */
    public static void onServerTick(MinecraftServer server) {
        if (server.getTickCount() % PARTY_CHECK_TICKS != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            syncParty(player);
        }
    }

    /** Send the player the levels of their party's Pokémon that have changed since they were last sent. */
    public static void syncParty(ServerPlayer player) {
        Map<UUID, Map<Suitability, Integer>> sent = SENT.computeIfAbsent(player.getUUID(), k -> new HashMap<>());
        Map<UUID, Map<Suitability, Integer>> changed = new HashMap<>();
        for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getParty(player)) {
            Map<Suitability, Integer> levels = levelsOf(pokemon);
            if (!levels.equals(sent.get(pokemon.getUuid()))) {
                changed.put(pokemon.getUuid(), levels);
                sent.put(pokemon.getUuid(), levels);
            }
        }
        if (!changed.isEmpty()) {
            new WorkLevelsPacket(changed, DaysWorkConfig.current().fertilizeChancePerLevel()).sendToPlayer(player);
        }
        syncPartyMoods(player);
    }

    /** Send the player the moods of their party's Pokémon that have changed since they were last sent. */
    private static void syncPartyMoods(ServerPlayer player) {
        if (!Mood.enabled()) {
            // Turned off (it can be, in game): tell a player who was sent moods, once, to drop them
            if (SENT_MOODS.remove(player.getUUID()) != null) {
                WorkerMoodPacket.off().sendToPlayer(player);
            }
            return;
        }
        Map<UUID, WorkerMoodPacket.Shown> sent = SENT_MOODS.computeIfAbsent(player.getUUID(), k -> new HashMap<>());
        Map<UUID, WorkerMoodPacket.Shown> changed = new HashMap<>();
        for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getParty(player)) {
            WorkerMoodPacket.Shown mood = moodOf(pokemon);
            if (!mood.equals(sent.get(pokemon.getUuid()))) {
                changed.put(pokemon.getUuid(), mood);
                sent.put(pokemon.getUuid(), mood);
            }
        }
        if (!changed.isEmpty()) {
            new WorkerMoodPacket(changed, DaysWorkConfig.current().mood().strikeUntil()).sendToPlayer(player);
        }
    }

    /** Send the player the levels of every Pokémon in their PC, unless they asked very recently. */
    public static void sendPc(ServerPlayer player, int tick) {
        Integer last = LAST_PC_REQUEST.get(player.getUUID());
        if (last != null && tick - last < PC_REQUEST_COOLDOWN_TICKS) {
            return;
        }
        LAST_PC_REQUEST.put(player.getUUID(), tick);
        Map<UUID, Map<Suitability, Integer>> levels = new HashMap<>();
        for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getPC(player)) {
            levels.put(pokemon.getUuid(), levelsOf(pokemon));
        }
        if (!levels.isEmpty()) {
            new WorkLevelsPacket(levels, DaysWorkConfig.current().fertilizeChancePerLevel()).sendToPlayer(player);
        }
        if (!Mood.enabled()) {
            WorkerMoodPacket.off().sendToPlayer(player);
        } else {
            Map<UUID, WorkerMoodPacket.Shown> moods = new HashMap<>();
            for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getPC(player)) {
                moods.put(pokemon.getUuid(), moodOf(pokemon));
            }
            if (!moods.isEmpty()) {
                new WorkerMoodPacket(moods, DaysWorkConfig.current().mood().strikeUntil()).sendToPlayer(player);
            }
        }
    }

    /**
     * Send a player every species' work skills, as their Pokédex opens, unless they have them: the
     * client keeps them until it leaves, so they go once, and again after a {@code /reload} or an
     * admin's change. Whether they were sent.
     */
    public static boolean sendDex(ServerPlayer player) {
        Map<ResourceLocation, Set<Suitability>> skills = SpeciesWorkSkills.current();
        if (skills.equals(SENT_DEX.put(player.getUUID(), skills))) {
            return false;
        }
        new DexWorkSkillsPacket(skills).sendToPlayer(player);
        return true;
    }

    /** What this player was last sent about this party Pokémon's levels, if anything (tests). */
    public static Optional<Map<Suitability, Integer>> lastSent(UUID player, UUID pokemon) {
        return Optional.ofNullable(SENT.getOrDefault(player, Map.of()).get(pokemon));
    }

    /** What this player was last sent about this party Pokémon's mood, if anything (tests). */
    public static Optional<WorkerMoodPacket.Shown> lastSentMood(UUID player, UUID pokemon) {
        return Optional.ofNullable(SENT_MOODS.getOrDefault(player, Map.of()).get(pokemon));
    }

    /** Forget a player who left, so their party is sent afresh when they're back. */
    public static void forget(UUID player) {
        SENT.remove(player);
        SENT_MOODS.remove(player);
        LAST_PC_REQUEST.remove(player);
        SENT_DEX.remove(player);
    }

    /** Drop everything (server stop). */
    public static void clear() {
        SENT.clear();
        SENT_MOODS.clear();
        LAST_PC_REQUEST.clear();
        SENT_DEX.clear();
    }
}
