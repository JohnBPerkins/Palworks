package dev.dayswork.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import dev.dayswork.hunger.HandFeeding;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets an owner hand-feed their worker ordinary food (see {@link HandFeeding}). Cobblemon's
 * {@code attemptItemInteraction} is what a right-click with an item in the main hand tries, for the
 * Pokémon's owner only, once shears, dyes and the like are ruled out; it returns false when nothing
 * took the item (no species interaction, no evolution, no item of Cobblemon's own). Only then is the
 * food tried, so it never takes a click Cobblemon would have used. Listed in
 * dayswork-common.mixins.json.
 */
@Mixin(value = PokemonEntity.class, remap = false)
public abstract class PokemonEntityHandFeedMixin {

    @Inject(method = "attemptItemInteraction", at = @At("RETURN"), cancellable = true)
    private void dayswork$handFeed(Player player, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && HandFeeding.feed((PokemonEntity) (Object) this, player, stack)) {
            cir.setReturnValue(true);
        }
    }
}
