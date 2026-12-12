package de.maxhenkel.peek.data;

import de.maxhenkel.peek.Peek;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class ShulkerBoxCache {

    private static final Map<String, Map<BlockPos, CompoundTag>> CACHE = new HashMap<>();
    @Nullable
    private static String worldId;

    private ShulkerBoxCache() {
    }

    public static void load(@Nullable String id) {
        CACHE.clear();
        worldId = id;
        if (!Peek.CONFIG.cacheShulkerBoxes.get() || id == null) {
            return;
        }
        File file = getFile(id);
        if (!file.isFile()) {
            return;
        }
        try {
            CompoundTag root = NbtIo.read(file.toPath());
            CompoundTag entries = root.getCompound("Entries").orElse(null);
            if (entries == null) {
                return;
            }
            for (String dimension : entries.keySet()) {
                ListTag list = entries.getList(dimension).orElse(null);
                if (list == null) {
                    continue;
                }
                Map<BlockPos, CompoundTag> dimensionCache = new HashMap<>();
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag entry = list.getCompound(i).orElse(null);
                    if (entry == null) {
                        continue;
                    }
                    BlockPos pos = BlockPos.of(entry.getLong("Pos").orElse(0L));
                    CompoundTag data = entry.getCompound("Data").orElse(null);
                    if (data != null) {
                        dimensionCache.put(pos, data);
                    }
                }
                CACHE.put(dimension, dimensionCache);
            }
        } catch (IOException e) {
            Peek.LOGGER.warn("Could not read shulker box cache", e);
        }
    }

    public static void save() {
        if (!Peek.CONFIG.cacheShulkerBoxes.get() || worldId == null || CACHE.isEmpty()) {
            return;
        }
        File file = getFile(worldId);
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        CompoundTag entries = new CompoundTag();
        for (Map.Entry<String, Map<BlockPos, CompoundTag>> dimension : CACHE.entrySet()) {
            ListTag list = new ListTag();
            for (Map.Entry<BlockPos, CompoundTag> entry : dimension.getValue().entrySet()) {
                CompoundTag value = new CompoundTag();
                value.putLong("Pos", entry.getKey().asLong());
                value.put("Data", entry.getValue().copy());
                list.add(value);
            }
            entries.put(dimension.getKey(), list);
        }
        CompoundTag root = new CompoundTag();
        root.put("Entries", entries);
        try {
            NbtIo.write(root, file.toPath());
        } catch (IOException e) {
            Peek.LOGGER.warn("Could not write shulker box cache", e);
        }
    }

    public static void put(Level level, BlockPos pos, CompoundTag data) {
        if (!Peek.CONFIG.cacheShulkerBoxes.get()) {
            return;
        }
        CACHE.computeIfAbsent(level.dimension().identifier().toString(), key -> new HashMap<>()).put(pos.immutable(), data.copy());
    }

    @Nullable
    public static CompoundTag get(Level level, BlockPos pos) {
        Map<BlockPos, CompoundTag> dimension = CACHE.get(level.dimension().identifier().toString());
        return dimension == null ? null : dimension.get(pos);
    }

    @Nullable
    public static String getWorldId(@Nullable ServerData serverData) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isLocalServer() && minecraft.getSingleplayerServer() != null) {
            return "local_" + minecraft.getSingleplayerServer().getWorldData().getLevelName();
        }
        if (serverData == null) {
            serverData = minecraft.getCurrentServer();
        }
        return serverData == null ? null : "server_" + serverData.ip.replace(':', '_');
    }

    private static File getFile(String id) {
        return FabricLoader.getInstance().getConfigDir().resolve(Peek.MODID).resolve("cache").resolve(id + ".nbt").toFile();
    }
}
