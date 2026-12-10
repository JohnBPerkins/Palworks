package dev.dayswork.hunger;

import com.cobblemon.mod.common.api.item.PokemonSelectingItem;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.dayswork.worker.WorkerStateManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Hand-feeding a worker ordinary food: its owner right-clicks it with bread, a carrot, a cooked
 * fish... Cobblemon hand-feeds a Pokémon only its own food, and a berry only when the berry's effect
 * would do something (an Oran Berry to one that's hurt), so a hungry worker would turn down
 * everything but a trough. Cobblemon's own items keep Cobblemon's rules. Called by
 * PokemonEntityHandFeedMixin once Cobblemon has done nothing with the click.
 */
public final class HandFeeding {
    private HandFeeding() {}

    /**
     * Whether a worker can be hand-fed this: food (something a player eats) that a trough takes,
     * ordinary food or food the trough food tag adds (raw chicken), but not one of Cobblemon's items
     * it uses on a Pokémon itself (its regional foods, which cure a status): those are left to
     * Cobblemon. Its berries and Aprijuices aren't food to a player, so they're Cobblemon's too.
     */
    public static boolean isHandFood(ItemStack stack) {
        return TroughFood.accepts(stack)
                && stack.has(DataComponents.FOOD)
                && !(stack.getItem() instanceof PokemonSelectingItem);
    }

    /**
     * Its owner has right-clicked {@code entity} with {@code stack} in their main hand, and
     * Cobblemon did nothing with it: feed it the food's fullness ({@link TroughFood#fullnessOf}) if
     * it's a worker its hunger applies to ({@link Hunger#appliesTo}), it isn't full, in a battle or
     * busy, and the owner isn't sneaking (that opens its interact wheel). Only fullness, as from a
     * trough, but it can be fed up to full. Returns whether it ate. On the client, which can't tell,
     * whether it might: then the click isn't also taken as the player eating the food.
     */
    public static boolean feed(PokemonEntity entity, Player player, ItemStack stack) {
        if (player.isShiftKeyDown() || entity.isBattling() || entity.isBusy() || !isHandFood(stack)) {
            return false;
        }
        if (entity.level().isClientSide()) {
            return true;
        }
        Pokemon pokemon = entity.getPokemon();
        if (!Hunger.appliesTo(pokemon, WorkerStateManager.get(pokemon)) || pokemon.isFull()) {
            return false;
        }
        pokemon.feedPokemon(TroughFood.current().fullnessOf(stack), true);
        stack.consume(1, player);
        return true;
    }
}
