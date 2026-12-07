package dev.palworks.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Pokémon never trample farmland: a flier coming down to land (or one dropping off a ledge) on a
 * farm would turn it to dirt, and with workers about that's all the time. Only the trample in
 * {@code fallOn} is skipped, on both loaders (NeoForge asks its trample event first, then calls
 * the same {@code turnToDirt}); farmland still dries out to dirt, and other mobs and players still
 * trample it. Listed in palworks-common.mixins.json.
 */
@Mixin(FarmBlock.class)
public abstract class FarmBlockMixin {
    @WrapWithCondition(
            method =
                    "fallOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;F)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/block/FarmBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private boolean palworks$notByPokemon(Entity entity, BlockState state, Level level, BlockPos pos) {
        return !(entity instanceof PokemonEntity);
    }
}
