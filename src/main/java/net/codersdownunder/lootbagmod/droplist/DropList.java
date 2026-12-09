package net.codersdownunder.lootbagmod.droplist;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.codersdownunder.lootbagmod.LootBagConfigNew;
import net.codersdownunder.lootbagmod.LootBagMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;

public final class DropList {
    private static final Set<String> ADMIN_ITEMS = Set.of(
            "minecraft:air", "minecraft:cave_air", "minecraft:void_air", LootBagMod.MOD_ID + ":lootbag",
            "minecraft:command_block", "minecraft:chain_command_block", "minecraft:repeating_command_block",
            "minecraft:command_block_minecart", "minecraft:structure_block", "minecraft:structure_void",
            "minecraft:jigsaw", "minecraft:barrier", "minecraft:light", "minecraft:bedrock", "minecraft:debug_stick",
            "minecraft:spawner", "minecraft:end_portal_frame", "minecraft:budding_amethyst", "minecraft:knowledge_book");

    private static List<Item> cachedPool;

    private DropList() {}

    public static synchronized void markDirty() {
        cachedPool = null;
    }

    public static synchronized List<Item> currentPool() {
        if (cachedPool == null) {
            cachedPool = buildPool();
        }
        return cachedPool;
    }

    private static List<Item> buildPool() {
        var config = LootBagConfigNew.COMMON;
        boolean whitelistMode = config.enableWhitelist.get();
        boolean excludeAdmin = config.excludeAdminItems.get();
        Set<String> blacklist = normalized(config.blacklist.get());
        Set<String> namespaces = normalized(config.modNames.get());
        Set<String> contains = config.enableContainsList.get() ? normalized(config.containsList.get()) : Set.of();
        Set<Item> pool = new LinkedHashSet<>();

        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            if (!usable(item, key, excludeAdmin)) {
                continue;
            }
            String id = key.toString();
            boolean listed = namespaces.contains(key.getNamespace()) || contains.stream().anyMatch(id::contains);
            if (whitelistMode ? listed : !listed && !blacklist.contains(id)) {
                pool.add(item);
            }
        }

        if (whitelistMode) {
            for (String entry : normalized(config.whitelist.get())) {
                ResourceLocation key = ResourceLocation.tryParse(entry);
                Item item = key == null ? null : BuiltInRegistries.ITEM.get(key);
                if (item == null || item == Items.AIR) {
                    LootBagMod.LOGGER.warn("LootBagMod: whitelist entry '{}' is not a usable item and will be ignored", entry);
                } else if (usable(item, key, excludeAdmin)) {
                    pool.add(item);
                }
            }
        }

        LootBagMod.LOGGER.info("LootBagMod: loot pool rebuilt - {} items (whitelist mode: {})", pool.size(), whitelistMode);
        if (pool.isEmpty()) {
            LootBagMod.LOGGER.warn("LootBagMod: the loot pool is empty; bags will not be consumed until the config is fixed");
        }
        return List.copyOf(pool);
    }

    private static boolean usable(Item item, ResourceLocation key, boolean excludeAdmin) {
        if (key == null || item == Items.AIR) {
            return false;
        }
        String id = key.toString();
        return !excludeAdmin || (!(item instanceof SpawnEggItem) && !id.endsWith("_spawn_egg") && !ADMIN_ITEMS.contains(id));
    }

    private static Set<String> normalized(List<? extends String> entries) {
        Set<String> result = new LinkedHashSet<>();
        for (String entry : entries) {
            String normalized = entry.trim().toLowerCase(Locale.ROOT);
            if (!normalized.isEmpty()) {
                result.add(normalized);
            }
        }
        return result;
    }
}
