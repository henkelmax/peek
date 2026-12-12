package de.maxhenkel.peek.interfaces;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.util.FormattedCharSequence;

import javax.annotation.Nullable;

public interface PeekShulkerBoxRenderState {

    @Nullable
    FormattedCharSequence peek$getLabel();

    void peek$setLabel(@Nullable FormattedCharSequence label);

    @Nullable
    ItemStackRenderState[] peek$getDisplayItems();

    void peek$setDisplayItems(@Nullable ItemStackRenderState[] displayItems);

    boolean peek$isFull();

    void peek$setFull(boolean full);

    boolean peek$isSingleType();

    void peek$setSingleType(boolean singleType);

    @Nullable
    float[] peek$getItemScales();

    void peek$setItemScales(@Nullable float[] itemScales);

}
