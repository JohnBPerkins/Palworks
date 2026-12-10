package dev.dayswork.job.handler;

import dev.dayswork.DaysWork;
import dev.dayswork.animation.WorkAnimations;
import dev.dayswork.inventory.WorkerInventory;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

final class PlantSeedsHandler implements JobHandler {

    private final List<Step> steps = List.of(Step.animated("plant", 20, WorkAnimations.PLANT, Step.effect(this::work)));

    @Override
    public List<Step> steps() {
        return steps;
    }

    private void work(JobContext ctx) {
        BlockPos plantPos = ctx.pos();
        WorkerInventory inventory = ctx.inventory();

        // Plant a carried seed: the first held item that can be planted on this block (not just
        // the first item, which may be something else, like a harvested crop).
        ItemStack seedStack = ItemStack.EMPTY;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()
                    && dev.dayswork.crop.CropAdapter.canPlantSeed(stack.getItem(), ctx.level(), plantPos.below())) {
                seedStack = stack;
                break;
            }
        }
        if (seedStack.isEmpty()) {
            DaysWork.LOGGER.debug("{} has no seeds to plant at {}", ctx.name(), plantPos);
            return;
        }

        net.minecraft.world.item.Item seed = seedStack.getItem();
        boolean planted = dev.dayswork.crop.CropAdapter.plantSeed(seed, ctx.level(), plantPos.below());
        if (planted) {
            seedStack.shrink(1);
            inventory.setChanged();
            ctx.didWork(1);
        } else {
            DaysWork.LOGGER.debug("{} failed to plant {} at {}", ctx.name(), seed.toString(), plantPos);
        }
    }
}
