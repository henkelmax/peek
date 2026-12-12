package de.maxhenkel.peek.mixin;

import de.maxhenkel.peek.Peek;
import de.maxhenkel.peek.data.ShulkerBoxCache;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShulkerBoxBlockEntity.class)
public abstract class ClientShulkerBoxCacheMixin {

    @Shadow
    protected abstract void loadAdditional(ValueInput input);

    @Shadow
    protected abstract void saveAdditional(net.minecraft.world.level.storage.ValueOutput output);

    @Inject(method = "<init>(Lnet/minecraft/world/item/DyeColor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At("TAIL"))
    private void peek$loadCachedData(DyeColor color, BlockPos blockPos, BlockState blockState, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        CompoundTag cached = ShulkerBoxCache.get(minecraft.level, blockPos);
        if (cached == null) {
            return;
        }
        try (ProblemReporter.ScopedCollector collector = new ProblemReporter.ScopedCollector(Peek.LOGGER)) {
            loadAdditional(TagValueInput.create(collector, minecraft.level.registryAccess(), cached));
        }
    }

    @Inject(method = "loadAdditional(Lnet/minecraft/world/level/storage/ValueInput;)V", at = @At("TAIL"))
    private void peek$cacheLoadedData(ValueInput input, CallbackInfo ci) {
        peek$saveCache();
    }

    @Inject(method = "setChanged()V", at = @At("HEAD"))
    private void peek$cacheChangedData(CallbackInfo ci) {
        peek$saveCache();
    }

    @Unique
    private void peek$saveCache() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !minecraft.level.isClientSide()) {
            return;
        }
        try (ProblemReporter.ScopedCollector collector = new ProblemReporter.ScopedCollector(Peek.LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(collector, minecraft.level.registryAccess());
            saveAdditional(output);
            CompoundTag data = output.buildResult();
            if (data != null && !data.isEmpty()) {
                ShulkerBoxCache.put(minecraft.level, ((ShulkerBoxBlockEntity) (Object) this).getBlockPos(), data);
            }
        }
    }
}
