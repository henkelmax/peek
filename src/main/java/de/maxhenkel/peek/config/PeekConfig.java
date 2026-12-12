package de.maxhenkel.peek.config;

import de.maxhenkel.configbuilder.ConfigBuilder;
import de.maxhenkel.configbuilder.entry.ConfigEntry;
import de.maxhenkel.configbuilder.entry.IntegerConfigEntry;
import de.maxhenkel.peek.Peek;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

import java.math.BigInteger;

public class PeekConfig {

    public final ConfigEntry<Boolean> showEmptyContainers;

    public final ConfigEntry<Boolean> peekShulkerBoxes;
    public final ConfigEntry<Boolean> peekChests;
    public final ConfigEntry<Boolean> peekBarrels;
    public final ConfigEntry<Boolean> peekDispensers;
    public final ConfigEntry<Boolean> peekHoppers;
    public final ConfigEntry<Boolean> peekExplorationMaps;
    public final ConfigEntry<Boolean> peekCompasses;
    public final ConfigEntry<Boolean> peekRecoveryCompasses;
    public final ConfigEntry<Boolean> peekSuspiciousStews;
    public final ConfigEntry<Boolean> peekEnderChests;
    public final ConfigEntry<Boolean> peekSulfurCubeArchetype;

    public final ConfigEntry<Boolean> cacheShulkerBoxes;

    public final ConfigEntry<Boolean> showShulkerBoxItemHint;
    public final ConfigEntry<Boolean> showShulkerBoxBlockHint;
    public final ConfigEntry<Boolean> showShulkerBoxLabels;
    public final ConfigEntry<Boolean> useShulkerBoxDataStrings;
    public final ConfigEntry<Boolean> useShulkerBoxItemNames;
    public final ConfigEntry<ShulkerItemDisplayType> shulkerBoxItemDisplayType;
    public final ConfigEntry<ShulkerItemOrder> shulkerBoxItemOrder;
    public final ConfigEntry<ShulkerBoxDisplayMode> shulkerBoxDisplayMode;
    public final ConfigEntry<Boolean> showShulkerBoxStatusBorders;
    public final ConfigEntry<Double> shulkerBoxItemScale;
    public final ConfigEntry<Boolean> hideShulkerBoxDataStrings;
    public final ConfigEntry<Boolean> sendShulkerBoxDataToClient;

    public final ConfigEntry<Boolean> showDecoratedPotHint;
    public final ConfigEntry<Boolean> sendDecoratedPotDataToClient;

    public final IntegerConfigEntry bundleColumns;
    public final IntegerConfigEntry bundleItemCount;

    public final ConfigEntry<Boolean> showHud;
    public final ConfigEntry<String> hudBackgroundColor;
    public final ConfigEntry<String> hudTextColor;

    public final int hudBackgroundColorValue;
    public final int hudTextColorValue;

    public PeekConfig(ConfigBuilder builder) {
        showEmptyContainers = builder.booleanEntry(
                "show_empty_containers",
                false,
                "If empty containers should show the item slots in the tooltip"
        );

        peekShulkerBoxes = builder.booleanEntry(
                "peek_shulker_boxes",
                true,
                "Displays the items inside shulker boxes"
        );
        peekChests = builder.booleanEntry(
                "peek_chests",
                true,
                "Displays the items inside pick-blocked chests and trapped chests"
        );
        peekBarrels = builder.booleanEntry(
                "peek_barrels",
                true,
                "Displays the items inside pick-blocked barrels"
        );
        peekDispensers = builder.booleanEntry(
                "peek_dispensers",
                true,
                "Displays the items inside pick-blocked dispensers and droppers"
        );
        peekHoppers = builder.booleanEntry(
                "peek_hoppers",
                true,
                "Displays the items inside pick-blocked hoppers"
        );
        peekExplorationMaps = builder.booleanEntry(
                "peek_exploration_maps",
                true,
                "Displays the marker coordinates of exploration maps"
        );
        peekCompasses = builder.booleanEntry(
                "peek_compasses",
                true,
                "Displays the destinations of compasses"
        );
        peekRecoveryCompasses = builder.booleanEntry(
                "peek_recovery_compasses",
                true,
                "Displays your death location on recovery compasses"
        );
        peekSuspiciousStews = builder.booleanEntry(
                "peek_suspicious_stews",
                true,
                "Displays the effect of suspicious stews"
        );
        peekEnderChests = builder.booleanEntry(
                "peek_ender_chests",
                false,
                "Displays the cached contents of ender chests"
        );
        peekSulfurCubeArchetype = builder.booleanEntry(
                "peek_sulfur_cube_archetype",
                true,
                "Displays the archetype of sulfur cubes in a bucket",
                "Also shows all information about the archetype when advanced tooltips are enabled"
        );

        cacheShulkerBoxes = builder.booleanEntry(
                "cache_shulker_boxes",
                true,
                "Keeps contents of seen shulker boxes between sessions"
        );

        showShulkerBoxItemHint = builder.booleanEntry(
                "show_shulker_box_item_hint",
                true,
                "If this is enabled, the mod will show additional information about the items in shulker boxes when in item form"
        );
        showShulkerBoxBlockHint = builder.booleanEntry(
                "show_shulker_box_block_hint",
                true,
                "If this is enabled, the mod will show additional information about the shulker box block on the lid of the shulker box"
        );
        showShulkerBoxLabels = builder.booleanEntry(
                "show_shulker_box_labels",
                true,
                "If this is enabled, the mod will show the custom name of the shulker box on the lid of the shulker box"
        );
        useShulkerBoxDataStrings = builder.booleanEntry(
                "use_shulker_box_data_strings",
                false,
                "If this is enabled, the mod will use the data strings to determine what to show on the shulker box lid",
                "Note that this setting is experimental and subject to change"
        );
        useShulkerBoxItemNames = builder.booleanEntry(
                "use_shulker_box_item_names",
                false,
                "If this is enabled, the mod will use item names to determine what to show on the shulker box lid",
                "Note that this setting is experimental and subject to change"
        );
        shulkerBoxItemDisplayType = builder.enumEntry(
                "shulker_box_item_display_type",
                ShulkerItemDisplayType.SINGLE_TYPE,
                "How the mod should choose items for the shulker box lid",
                "This gets overridden if you are using data strings or item names",
                "Possible values:",
                "NONE: Don't show any item",
                "SINGLE_TYPE: Show an item only when the box contains one type",
                "BULK: Show the most common item types",
                "FIRST_ITEM: Show the first different item types"
        );
        shulkerBoxDisplayMode = builder.enumEntry(
                "shulker_box_display_mode",
                ShulkerBoxDisplayMode.ONE,
                "Maximum number of items to show on shulker boxes"
        );
        shulkerBoxItemOrder = builder.enumEntry(
                "shulker_box_item_order",
                ShulkerItemOrder.SLOT_ORDER,
                "Which items to show first in a multi-item preview"
        );
        showShulkerBoxStatusBorders = builder.booleanEntry(
                "show_shulker_box_status_borders",
                false,
                "Shows a border for single-type and full shulker boxes"
        );
        shulkerBoxItemScale = builder.doubleEntry(
                "shulker_box_item_scale",
                0.5D,
                0.1D,
                0.7D,
                "Scale of items shown on shulker boxes"
        );
        hideShulkerBoxDataStrings = builder.booleanEntry(
                "hide_shulker_box_data_strings",
                true,
                "If this is enabled, the mod will hide the data strings on tooltips and GUIs"
        );
        sendShulkerBoxDataToClient = builder.booleanEntry(
                "send_shulker_box_data_to_client",
                true,
                "If this is enabled, the mod will send the contents of placed down shulker boxes to the client",
                "This allows the mod to display hints on shulker boxes that are placed down without needing to open them first",
                "If you want to use this feature on a server, the server needs the mod installed and this setting enabled"
        );
        showDecoratedPotHint = builder.booleanEntry(
                "show_decorated_pot_hint",
                false,
                "If this is enabled, decorated pots will show the contained item and amount",
                "If you are playing on a player, you need to have the mod installed on the server with the config option 'send_decorated_pot_data_to_client' enabled",
                "If you are on singleplayer, the config option 'send_decorated_pot_data_to_client' must be enabled"
        );
        sendDecoratedPotDataToClient = builder.booleanEntry(
                "send_decorated_pot_data_to_client",
                true,
                "If this is enabled, the mod will send the contents of decorated pots to the client",
                "This allows the mod to display hints on decorated pots",
                "If you want to use this feature on a server, the server needs the mod installed and this setting enabled"
        );
        bundleColumns = builder.integerEntry(
                "bundle_columns",
                4, 4, 64,
                "The amount of horizontal items that should be displayed when hovering over a bundle"
        );
        bundleItemCount = builder.integerEntry(
                "bundle_item_count",
                12, 4, 64,
                "The amount of items that should be displayed when hovering over a bundle",
                "Must be larger or equal to the bundle columns"
        );
        showHud = builder.booleanEntry(
                "show_hud",
                false,
                "If the HUD should be shown",
                "NOTE: This option is experimental"
        );
        hudBackgroundColor = builder.stringEntry(
                "hud_background_color",
                "AA000000",
                "The background color of the HUD in ARGB hex"
        );
        hudTextColor = builder.stringEntry(
                "hud_text_color",
                "FFFFFFFF",
                "The color of the HUD text in ARGB hex"
        );

        hudBackgroundColorValue = new BigInteger(hudBackgroundColor.get(), 16).intValue();
        hudTextColorValue = new BigInteger(hudTextColor.get(), 16).intValue();
    }

    public int getBundleItemCount() {
        return Math.max(bundleColumns.get(), bundleItemCount.get());
    }

    private static Boolean shouldUseBundles;

    public static boolean shouldModifyBundles() {
        if (shouldUseBundles == null) {
            shouldUseBundles = !FabricLoader.getInstance().isModLoaded("bundlesbeyond");
            if (!shouldUseBundles) {
                Peek.LOGGER.info("Bundle configuration disabled, as Bundles Beyond is present");
            }
        }
        return shouldUseBundles;
    }

    public static enum ShulkerItemDisplayType {
        NONE("none"),
        SINGLE_TYPE("single_type"),
        BULK("bulk"),
        FIRST_ITEM("first_item"),
        MOST_COMMON("most_common"),
        FIRST_TYPES("first_types");

        private final Component name;
        private final Component description;

        ShulkerItemDisplayType(String name) {
            String key = "cloth_config.peek.shulker_box_item_display_type.%s".formatted(name);
            this.name = Component.translatable(key);
            this.description = Component.translatable("%s.description".formatted(key));
        }

        public Component getName() {
            return name;
        }

        public Component getDescription() {
            return description;
        }
    }

    public static enum ShulkerItemOrder {
        SLOT_ORDER("slot_order"),
        AMOUNT("amount");

        private final Component name;
        private final Component description;

        ShulkerItemOrder(String id) {
            String key = "cloth_config.peek.shulker_box_item_order." + id;
            name = Component.translatable(key);
            description = Component.translatable(key + ".description");
        }

        public Component getName() {
            return name;
        }

        public Component getDescription() {
            return description;
        }
    }

    public static enum ShulkerBoxDisplayMode {
        ONE("1x1"),
        FOUR("2x2"),
        NINE("3x3"),
        AUTO("auto");

        private final String id;
        private final Component name;
        private final Component description;

        ShulkerBoxDisplayMode(String id) {
            this.id = id;
            String key = "cloth_config.peek.shulker_box_display_mode." + id.replace('x', '_');
            name = Component.translatable(key);
            description = Component.translatable(key + ".description");
        }

        public Component getName() {
            return name;
        }

        public Component getDescription() {
            return description;
        }

        @Override
        public String toString() {
            return id;
        }
    }

    public static enum ShulkerPreviewMode {
        OFF("off"),
        SINGLE_TYPE("single_type"),
        ONE("1x1"),
        FOUR("2x2"),
        NINE("3x3");

        private final String id;
        private final Component name;
        private final Component description;

        ShulkerPreviewMode(String id) {
            this.id = id;
            String key = "cloth_config.peek.shulker_box_preview." + id.replace('x', '_');
            name = Component.translatable(key);
            description = Component.translatable(key + ".description");
        }

        public Component getName() {
            return name;
        }

        public Component getDescription() {
            return description;
        }

        @Override
        public String toString() {
            return id;
        }
    }

    public ShulkerPreviewMode getShulkerPreviewMode() {
        return switch (shulkerBoxItemDisplayType.get()) {
            case NONE -> ShulkerPreviewMode.OFF;
            case SINGLE_TYPE -> switch (shulkerBoxDisplayMode.get()) {
                case ONE -> ShulkerPreviewMode.SINGLE_TYPE;
                case FOUR -> ShulkerPreviewMode.FOUR;
                case NINE, AUTO -> ShulkerPreviewMode.NINE;
            };
            case BULK, MOST_COMMON, FIRST_ITEM, FIRST_TYPES -> switch (shulkerBoxDisplayMode.get()) {
                case ONE -> ShulkerPreviewMode.ONE;
                case FOUR -> ShulkerPreviewMode.FOUR;
                case NINE, AUTO -> ShulkerPreviewMode.NINE;
            };
        };
    }

    public void setShulkerPreviewMode(ShulkerPreviewMode mode) {
        switch (mode) {
            case OFF -> {
                shulkerBoxDisplayMode.set(ShulkerBoxDisplayMode.ONE);
                shulkerBoxItemDisplayType.set(ShulkerItemDisplayType.NONE);
            }
            case SINGLE_TYPE -> {
                shulkerBoxDisplayMode.set(ShulkerBoxDisplayMode.ONE);
                shulkerBoxItemDisplayType.set(ShulkerItemDisplayType.SINGLE_TYPE);
            }
            case ONE, FOUR, NINE -> {
                shulkerBoxDisplayMode.set(switch (mode) {
                    case ONE -> ShulkerBoxDisplayMode.ONE;
                    case FOUR -> ShulkerBoxDisplayMode.FOUR;
                    case NINE -> ShulkerBoxDisplayMode.NINE;
                    default -> ShulkerBoxDisplayMode.ONE;
                });
                if (shulkerBoxItemDisplayType.get() == ShulkerItemDisplayType.NONE || shulkerBoxItemDisplayType.get() == ShulkerItemDisplayType.SINGLE_TYPE) {
                    shulkerBoxItemDisplayType.set(shulkerBoxItemOrder.get() == ShulkerItemOrder.AMOUNT ? ShulkerItemDisplayType.BULK : ShulkerItemDisplayType.FIRST_ITEM);
                }
            }
        }
        shulkerBoxItemDisplayType.save();
        shulkerBoxDisplayMode.save();
    }

    public ShulkerItemOrder getShulkerItemOrder() {
        return switch (shulkerBoxItemDisplayType.get()) {
            case BULK, MOST_COMMON -> ShulkerItemOrder.AMOUNT;
            case FIRST_ITEM, FIRST_TYPES -> ShulkerItemOrder.SLOT_ORDER;
            default -> shulkerBoxItemOrder.get();
        };
    }

}
