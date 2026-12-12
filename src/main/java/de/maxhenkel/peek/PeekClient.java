package de.maxhenkel.peek;

import de.maxhenkel.peek.data.DataStore;
import de.maxhenkel.peek.data.ShulkerBoxCache;
import de.maxhenkel.peek.events.DecoratedPotRenderEvents;
import de.maxhenkel.peek.events.HudEvents;
import de.maxhenkel.peek.events.ShulkerRenderEvents;
import de.maxhenkel.peek.interfaces.PeekPackRepository;
import de.maxhenkel.peek.itemproperties.DecoratedPotItemConditionalItemModelProperty;
import de.maxhenkel.peek.itemproperties.ShulkerItemConditionalItemModelProperty;
import de.maxhenkel.peek.resourcepacks.PeekResourcePack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;

public class PeekClient implements ClientModInitializer {

    public static PeekResourcePack ORTHOGONAL_SHULKER_ICONS;

    @Override
    public void onInitializeClient() {
        ORTHOGONAL_SHULKER_ICONS = new PeekResourcePack("flat_shulker_icons", Component.translatable("resourcepack.peek.flat_shulker_icons"));
        PeekPackRepository repository = (PeekPackRepository) Minecraft.getInstance().getResourcePackRepository();
        repository.peek$addSource((consumer) -> consumer.accept(ORTHOGONAL_SHULKER_ICONS.toPack()));
        HudEvents.init();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            DataStore.enderChestInventory = null;
            ShulkerBoxCache.load(ShulkerBoxCache.getWorldId(handler.getServerData()));
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ShulkerBoxCache.save();
        });

        Registry.register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, ShulkerRenderEvents.SHULKER_ITEM_CONDITION, ShulkerItemConditionalItemModelProperty.MAP_CODEC);
        Registry.register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, DecoratedPotRenderEvents.DECORATED_POT_ITEM_CONDITION, DecoratedPotItemConditionalItemModelProperty.MAP_CODEC);
    }

}
