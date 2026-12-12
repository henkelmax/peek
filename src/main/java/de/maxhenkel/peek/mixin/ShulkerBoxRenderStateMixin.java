package de.maxhenkel.peek.mixin;

import de.maxhenkel.peek.interfaces.PeekShulkerBoxRenderState;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import javax.annotation.Nullable;

@Mixin(ShulkerBoxRenderState.class)
public class ShulkerBoxRenderStateMixin implements PeekShulkerBoxRenderState {

    @Unique
    @Nullable
    private FormattedCharSequence label;
    @Unique
    @Nullable
    private ItemStackRenderState[] displayItems;
    @Unique
    private boolean full;
    @Unique
    private boolean singleType;
    @Unique
    @Nullable
    private float[] itemScales;

    @Nullable
    @Override
    public FormattedCharSequence peek$getLabel() {
        return label;
    }

    @Override
    public void peek$setLabel(@Nullable FormattedCharSequence label) {
        this.label = label;
    }

    @Nullable
    @Override
    public ItemStackRenderState[] peek$getDisplayItems() {
        return displayItems;
    }

    @Override
    public void peek$setDisplayItems(@Nullable ItemStackRenderState[] displayItems) {
        this.displayItems = displayItems;
    }

    @Override
    public boolean peek$isFull() {
        return full;
    }

    @Override
    public void peek$setFull(boolean full) {
        this.full = full;
    }

    @Override
    public boolean peek$isSingleType() {
        return singleType;
    }

    @Override
    public void peek$setSingleType(boolean singleType) {
        this.singleType = singleType;
    }

    @Nullable
    @Override
    public float[] peek$getItemScales() {
        return itemScales;
    }

    @Override
    public void peek$setItemScales(@Nullable float[] itemScales) {
        this.itemScales = itemScales;
    }
}
