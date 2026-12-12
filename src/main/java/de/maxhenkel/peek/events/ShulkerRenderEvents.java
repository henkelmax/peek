package de.maxhenkel.peek.events;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import de.maxhenkel.peek.Peek;
import de.maxhenkel.peek.interfaces.PeekShulkerBoxRenderState;
import de.maxhenkel.peek.utils.ItemRenderUtils;
import de.maxhenkel.peek.utils.ShulkerHintData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.util.List;

public class ShulkerRenderEvents {

    public static final Identifier SHULKER_ITEM_CONDITION = Identifier.fromNamespaceAndPath(Peek.MODID, "shulker_item");

    private static final Matrix4f[][] GRID_MATRICES = new Matrix4f[6][];
    private static final float SINGLE_ITEM_SCALE = 1F;
    private static final float NAMED_ITEM_Y_SCALE = 0.75F;
    private static final float FLAT_MODEL_SCALE = 2F;
    private static final float STATUS_LABEL_OFFSET = 0.02F;
    @Nullable
    private static ItemStackRenderState ironBlock;
    @Nullable
    private static ItemStackRenderState goldBlock;

    public static void onExtractShulkerBoxRenderState(ShulkerBoxBlockEntity shulkerBoxBlockEntity, ShulkerBoxRenderState shulkerBoxRenderState) {
        if (!(shulkerBoxRenderState instanceof PeekShulkerBoxRenderState peekShulkerBoxRenderState)) {
            throw new IllegalStateException("ShulkerBoxRenderState is not a PeekShulkerBoxRenderState");
        }
        if (!Peek.CONFIG.showShulkerBoxBlockHint.get()) {
            peekShulkerBoxRenderState.peek$setLabel(null);
            peekShulkerBoxRenderState.peek$setDisplayItems(null);
            peekShulkerBoxRenderState.peek$setFull(false);
            peekShulkerBoxRenderState.peek$setSingleType(false);
            peekShulkerBoxRenderState.peek$setItemScales(null);
            return;
        }
        ShulkerHintData shulkerHintData = ShulkerHintData.fromShulkerBox(shulkerBoxBlockEntity.getItems(), shulkerBoxBlockEntity.getCustomName());
        peekShulkerBoxRenderState.peek$setLabel(shulkerHintData.getLabelFormatted());

        ItemStackRenderState[] displayItems = new ItemStackRenderState[shulkerHintData.getDisplayItems().size()];
        float[] itemScales = new float[displayItems.length];
        for (int i = 0; i < displayItems.length; i++) {
            ItemStack item = createShulkerRenderStack(shulkerHintData.getDisplayItems().get(i));
            displayItems[i] = ItemRenderUtils.fromStack(shulkerBoxBlockEntity.getLevel(), shulkerBoxBlockEntity.getBlockPos(), item);
            itemScales[i] = getItemScale(displayItems[i], displayItems.length == 1);
        }
        peekShulkerBoxRenderState.peek$setDisplayItems(displayItems);
        peekShulkerBoxRenderState.peek$setItemScales(itemScales);
        peekShulkerBoxRenderState.peek$setFull(shulkerHintData.isFull());
        peekShulkerBoxRenderState.peek$setSingleType(shulkerHintData.isSingleType());
    }

    public static void onSubmitShulkerBoxLabel(ShulkerBoxRenderState shulkerBoxRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        if (!(shulkerBoxRenderState instanceof PeekShulkerBoxRenderState peekState)) {
            throw new IllegalStateException("ShulkerBoxRenderState is not a PeekShulkerBoxRenderState");
        }
        onSubmitShulkerBoxLabel(shulkerBoxRenderState.direction, shulkerBoxRenderState.progress, peekState.peek$getDisplayItems(), peekState.peek$getItemScales(), peekState.peek$getLabel(), shulkerBoxRenderState.lightCoords, poseStack, submitNodeCollector, peekState.peek$isFull(), peekState.peek$isSingleType());
    }

    public static void submitShulkerBoxItemLabel(ShulkerHintData shulkerHintData, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light) {
        List<ItemStack> items = shulkerHintData.getDisplayItems();
        ItemStackRenderState[] displayItems = new ItemStackRenderState[items.size()];
        float[] itemScales = new float[displayItems.length];
        for (int i = 0; i < items.size(); i++) {
            displayItems[i] = ItemRenderUtils.fromStack(Minecraft.getInstance().level, null, createShulkerRenderStack(items.get(i)));
            itemScales[i] = getItemScale(displayItems[i], displayItems.length == 1);
        }
        poseStack.pushPose();
        poseStack.translate(-0.5F, 1.5F, 0.5F);
        poseStack.rotateAround(Axis.XP.rotationDegrees(180F), 1F, 0F, 0F);
        onSubmitShulkerBoxLabel(Direction.UP, 0F, displayItems, itemScales, shulkerHintData.getLabelFormatted(), light, poseStack, submitNodeCollector, shulkerHintData.isFull(), shulkerHintData.isSingleType());
        poseStack.popPose();
    }

    private static void onSubmitShulkerBoxLabel(Direction direction, float progress, @Nullable ItemStackRenderState[] displayItems, @Nullable float[] itemScales, @Nullable FormattedCharSequence label, int lightCoords, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, boolean full, boolean singleType) {
        Minecraft mc = Minecraft.getInstance();

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.rotate(direction.getRotation());
        poseStack.translate(0F, 0.5F, 0F);
        poseStack.translate(0F, progress * 0.5F, 0F);
        poseStack.rotateAround(Axis.YP.rotationDegrees(-270F * progress), 0F, 1F, 0F);

        poseStack.rotateAround(Axis.XP.rotationDegrees(-90F), 1F, 0F, 0F);

        boolean hasStatusMark = false;
        if (Peek.CONFIG.showShulkerBoxStatusBorders.get() && (full || singleType)) {
            ItemStackRenderState border = getBorderState(mc, full);
            if (border != null) {
                hasStatusMark = true;
                poseStack.pushPose();
                poseStack.rotateAround(Axis.YP.rotationDegrees(180F), 0F, 1F, 0F);
                poseStack.scale(1.8F, 1.8F, 0.01F);
                border.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, 0);
                poseStack.popPose();
            }
        }

        if (displayItems != null && displayItems.length > 0) {
            poseStack.pushPose();
            poseStack.rotateAround(Axis.YP.rotationDegrees(180F), 0F, 1F, 0F);
            Matrix4f[] matrices = getGridMatrices(displayItems.length, label != null);
            for (int i = 0; i < displayItems.length; i++) {
                ItemStackRenderState displayItem = displayItems[i];
                if (displayItem == null || displayItem.isEmpty()) {
                    continue;
                }
                poseStack.pushPose();
                poseStack.last().pose().mul(matrices[i]);
                float scale = itemScales != null && i < itemScales.length ? itemScales[i] : 1F;
                poseStack.scale(scale, scale, scale);
                displayItem.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, 0);
                poseStack.popPose();
            }
            poseStack.popPose();
        }

        if (label != null) {
            poseStack.pushPose();
            poseStack.translate(0F, -6F / 16F, 0F);
            int width = mc.font.width(label);
            float textScale = Math.min(0.8F / width, 0.02F);
            poseStack.scale(textScale, textScale, textScale);
            poseStack.translate(0F, mc.font.lineHeight / 2F, 0F);
            poseStack.rotateAround(Axis.XP.rotationDegrees(180F), 1F, 0F, 0F);
            float textDepth = 0.05F + (hasStatusMark ? STATUS_LABEL_OFFSET / textScale : 0F);
            poseStack.translate(0F, 0F, -textDepth);
            submitNodeCollector.submitText(poseStack, -width / 2F, 0F, label, false, Font.DisplayMode.POLYGON_OFFSET, lightCoords, 0xFFFFFFFF, 0x00000000, 0xFF000000);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static Matrix4f[] getGridMatrices(int count, boolean named) {
        int index = count <= 1 ? 0 : count <= 4 ? 1 : 2;
        boolean compact = named && index > 0;
        int cacheIndex = index + (compact ? 3 : 0);
        Matrix4f[] matrices = GRID_MATRICES[cacheIndex];
        if (matrices != null) {
            return matrices;
        }
        int size = index == 0 ? 1 : index == 1 ? 4 : 9;
        int dimension = index + 1;
        float spacing = 1F / dimension;
        float verticalSpacing = compact ? NAMED_ITEM_Y_SCALE / dimension : spacing;
        float offset = (dimension - 1) * spacing / 2F;
        float verticalOffset = (dimension - 1) * verticalSpacing / 2F;
        matrices = new Matrix4f[size];
        for (int i = 0; i < size; i++) {
            int row = dimension - 1 - i / dimension;
            int column = dimension - 1 - i % dimension;
            float gridScale = switch (index) {
                case 0 -> SINGLE_ITEM_SCALE;
                case 1 -> 1.2F / dimension;
                default -> 1.35F / dimension;
            };
            matrices[i] = new Matrix4f()
                    .translate(column * spacing - offset, row * verticalSpacing - verticalOffset + (compact ? 2F / 16F : 0F), 0F)
                    .scale(gridScale, gridScale, gridScale);
        }
        GRID_MATRICES[cacheIndex] = matrices;
        return matrices;
    }

    private static float getItemScale(ItemStackRenderState state, boolean singleItemLayout) {
        AABB box = state.getModelBoundingBox();
        float x = (float) (box.maxX - box.minX);
        float y = (float) (box.maxY - box.minY);
        float z = (float) (box.maxZ - box.minZ);
        float extent = Math.max(x, z);
        if (extent <= 0F) {
            return Peek.CONFIG.shulkerBoxItemScale.get().floatValue();
        }
        float scale = Peek.CONFIG.shulkerBoxItemScale.get().floatValue() / extent;
        float smallest = Math.min(x, Math.min(y, z));
        float largest = Math.max(x, Math.max(y, z));
        float middle = x + y + z - smallest - largest;
        if (singleItemLayout && smallest < largest * 0.1F && middle > largest * 0.5F) {
            return scale * FLAT_MODEL_SCALE;
        }
        return scale;
    }

    @Nullable
    private static ItemStackRenderState getBorderState(Minecraft minecraft, boolean full) {
        if (minecraft.level == null) {
            return null;
        }
        if (full) {
            if (goldBlock == null) {
                goldBlock = ItemRenderUtils.fromStack(minecraft.level, null, new ItemStack(net.minecraft.world.item.Items.GOLD_BLOCK));
            }
            return goldBlock;
        }
        if (ironBlock == null) {
            ironBlock = ItemRenderUtils.fromStack(minecraft.level, null, new ItemStack(net.minecraft.world.item.Items.IRON_BLOCK));
        }
        return ironBlock;
    }

    private static final DataComponentType<Boolean> SHULKER_ITEM_TYPE = DataComponentType.<Boolean>builder().persistent(Codec.BOOL).build();

    public static boolean isShulkerRenderStack(ItemStack stack) {
        return stack.getComponents().getOrDefault(SHULKER_ITEM_TYPE, false);
    }

    public static ItemStack createShulkerRenderStack(@Nullable ItemStack source) {
        if (source == null) {
            return null;
        }
        ItemStack stack = source.copy();
        stack.applyComponents(DataComponentPatch.builder().set(SHULKER_ITEM_TYPE, true).build());
        return stack;
    }
}
