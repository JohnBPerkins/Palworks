package dev.dayswork.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.dayswork.inventory.WorkerInventoryManager;
import dev.dayswork.net.packets.WorkerStatusPacket;
import dev.dayswork.suitability.SuitabilityDetector;
import dev.dayswork.worker.WorkerStateManager;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tells the owner whether a Pokemon is working just before Cobblemon opens its interact wheel.
 *
 * <p>Cobblemon opens the wheel from the server: {@code showInteractionWheel} sends
 * {@code InteractPokemonUIPacket}, and the client builds the wheel when that arrives. Sending our
 * {@link WorkerStatusPacket} first, on the same connection, means it is always there by the time
 * {@code PokemonInteractHandler} adds the work toggle. Listed in dayswork-common.mixins.json.
 */
@Mixin(PokemonEntity.class)
public abstract class PokemonEntityInteractMixin {

    @Inject(method = "showInteractionWheel", at = @At("HEAD"), remap = false)
    private void dayswork$sendWorkerStatus(ServerPlayer player, ItemStack itemStack, CallbackInfo ci) {
        Pokemon pokemon = ((PokemonEntity) (Object) this).getPokemon();
        // Same condition Cobblemon uses to open the wheel: only the owner gets one.
        UUID ownerUUID = pokemon.getOwnerUUID();
        if (ownerUUID == null || !ownerUUID.equals(player.getUUID())) {
            return;
        }
        // A Pokemon with no work it can do gets no work options (the client shows them only if this
        // arrives).
        if (SuitabilityDetector.getSuitabilities(pokemon).isEmpty()) {
            return;
        }
        boolean enabled = WorkerStateManager.isEnabled(pokemon);
        new WorkerStatusPacket(
                        ((PokemonEntity) (Object) this).getUUID(),
                        enabled,
                        WorkerInventoryManager.carryModeFor(pokemon))
                .sendToPlayer(player);
    }
}
