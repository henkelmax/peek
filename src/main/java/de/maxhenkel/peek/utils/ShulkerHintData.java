package de.maxhenkel.peek.utils;

import de.maxhenkel.peek.Peek;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShulkerHintData {

    public static final Pattern DATA_PATTERN = Pattern.compile("\\{([^{}]+)}");

    @Nullable
    private Component label;
    @Nullable
    private List<ItemStack> displayItems = List.of();
    private boolean full;
    private boolean singleType;

    public ShulkerHintData(@Nullable Component label, List<ItemStack> displayItems) {
        this.label = label;
        this.displayItems = displayItems;
    }

    public ShulkerHintData() {

    }

    @Nullable
    public Component getLabel() {
        return label;
    }

    @Nullable
    public FormattedCharSequence getLabelFormatted() {
        if (label == null) {
            return null;
        }
        return label.getVisualOrderText();
    }

    @Nullable
    public List<ItemStack> getDisplayItems() {
        return displayItems;
    }

    public void setLabel(@Nullable Component label) {
        this.label = label;
    }

    public void setDisplayItems(List<ItemStack> displayItems) {
        this.displayItems = displayItems;
    }

    public boolean isFull() {
        return full;
    }

    public void setFull(boolean full) {
        this.full = full;
    }

    public boolean isSingleType() {
        return singleType;
    }

    public void setSingleType(boolean singleType) {
        this.singleType = singleType;
    }

    public static ShulkerHintData fromShulkerBox(NonNullList<ItemStack> contents, @Nullable Component name) {
        if (Peek.CONFIG.useShulkerBoxDataStrings.get()) {
            ShulkerHintData data = ShulkerHintData.fromDataString(ShulkerBoxUtils.getStringFromComponent(name));
            if (data != null) {
                return data;
            }
        }
        if (name != null && Peek.CONFIG.useShulkerBoxItemNames.get()) {
            ShulkerHintData data = ShulkerHintData.fromItemName(name);
            if (data != null) {
                return data;
            }
        }
        return fromContents(contents, name);
    }

    public static ShulkerHintData fromContents(NonNullList<ItemStack> contents, @Nullable Component name) {
        ShulkerHintData data = new ShulkerHintData();
        data.setDisplayItems(determineDisplayItems(contents));
        if (Peek.CONFIG.showShulkerBoxLabels.get()) {
            data.setLabel(name);
        }
        Item first = null;
        int nonEmpty = 0;
        boolean same = true;
        boolean full = true;
        for (ItemStack stack : contents) {
            if (stack.isEmpty()) {
                continue;
            }
            nonEmpty++;
            if (first == null) {
                first = stack.getItem();
            } else if (first != stack.getItem()) {
                same = false;
            }
            if (stack.getCount() < stack.getMaxStackSize()) {
                full = false;
            }
        }
        data.setSingleType(nonEmpty > 0 && same);
        data.setFull(data.isSingleType() && nonEmpty == contents.size() && full);
        return data;
    }

    private static List<ItemStack> determineDisplayItems(NonNullList<ItemStack> contents) {
        int count = switch (Peek.CONFIG.shulkerBoxDisplayMode.get()) {
            case ONE -> 1;
            case FOUR -> 4;
            case NINE, AUTO -> 9;
        };
        PeekConfigMode mode = getMode();
        if (mode == PeekConfigMode.NONE) {
            return List.of();
        }
        if (mode == PeekConfigMode.SINGLE_TYPE) {
            ItemStack item = ShulkerBoxUtils.getSingleTypeItem(contents);
            return item == null ? List.of() : List.of(item);
        }
        return switch (getOrder()) {
            case AMOUNT -> {
                Map<Item, Integer> amounts = new LinkedHashMap<>();
                for (ItemStack stack : contents) {
                    if (!stack.isEmpty()) {
                        amounts.merge(stack.getItem(), stack.getCount(), Integer::sum);
                    }
                }
                yield amounts.entrySet().stream()
                        .sorted(Map.Entry.<Item, Integer>comparingByValue().reversed())
                        .limit(count)
                        .map(entry -> new ItemStack(entry.getKey()))
                        .toList();
            }
            case SLOT_ORDER -> {
                List<ItemStack> items = new ArrayList<>();
                for (ItemStack stack : contents) {
                    if (!stack.isEmpty() && items.stream().noneMatch(item -> ItemStack.isSameItem(item, stack))) {
                        items.add(stack.copy());
                    }
                    if (items.size() >= count) {
                        break;
                    }
                }
                yield items;
            }
        };
    }

    private static PeekConfigMode getMode() {
        return switch (Peek.CONFIG.shulkerBoxItemDisplayType.get()) {
            case NONE -> PeekConfigMode.NONE;
            case SINGLE_TYPE -> Peek.CONFIG.shulkerBoxDisplayMode.get() == de.maxhenkel.peek.config.PeekConfig.ShulkerBoxDisplayMode.ONE
                    ? PeekConfigMode.SINGLE_TYPE : PeekConfigMode.MULTI;
            case BULK, MOST_COMMON -> PeekConfigMode.MULTI;
            case FIRST_ITEM, FIRST_TYPES -> PeekConfigMode.MULTI;
        };
    }

    private static de.maxhenkel.peek.config.PeekConfig.ShulkerItemOrder getOrder() {
        return switch (Peek.CONFIG.shulkerBoxItemDisplayType.get()) {
            case BULK, MOST_COMMON -> de.maxhenkel.peek.config.PeekConfig.ShulkerItemOrder.AMOUNT;
            case FIRST_ITEM, FIRST_TYPES -> de.maxhenkel.peek.config.PeekConfig.ShulkerItemOrder.SLOT_ORDER;
            default -> Peek.CONFIG.shulkerBoxItemOrder.get();
        };
    }

    private enum PeekConfigMode {
        NONE,
        SINGLE_TYPE,
        MULTI
    }

    @Nullable
    public static ShulkerHintData fromDataString(@Nullable String s) {
        if (s == null) {
            return null;
        }
        Matcher matcher = DATA_PATTERN.matcher(s);
        if (!matcher.find()) {
            return null;
        }
        ShulkerHintData data = new ShulkerHintData();
        String str = matcher.group(1);
        Map<String, String> map = parseData(str);
        String label = getFromMap(map, "label", "l");
        if (label != null) {
            data.setLabel(Component.literal(label));
        }
        String itemId = getFromMap(map, "item", "i");
        if (itemId != null) {
            Item item = ShulkerBoxUtils.byId(itemId);
            if (item != null) {
                data.setDisplayItems(List.of(new ItemStack(item)));
            }
        }
        return data;
    }

    @Nullable
    public static ShulkerHintData fromItemName(Component label) {
        Item item = ItemNameCache.byIdName(label.getString());
        if (item != null) {
            return new ShulkerHintData(null, List.of(new ItemStack(item)));
        }
        item = ItemNameCache.byName(label.getString());
        if (item != null) {
            return new ShulkerHintData(null, List.of(new ItemStack(item)));
        }
        return null;
    }

    @Nullable
    private static String getFromMap(Map<String, String> map, String... keys) {
        for (String key : keys) {
            if (map.containsKey(key)) {
                return map.get(key);
            }
        }
        return null;
    }

    private static Map<String, String> parseData(String s) {
        Map<String, String> data = new HashMap<>();
        String[] split = s.split(";");
        for (String str : split) {
            String[] split2 = str.split("=", 2);
            if (split2.length != 2) {
                continue;
            }
            data.put(split2[0], split2[1]);
        }
        return data;
    }

}
