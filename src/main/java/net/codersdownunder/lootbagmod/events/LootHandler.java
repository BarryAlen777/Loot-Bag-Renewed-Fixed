package net.codersdownunder.lootbagmod.events;

import java.util.Set;
import net.codersdownunder.lootbagmod.LootBagConfigNew;
import net.codersdownunder.lootbagmod.LootBagMod;
import net.codersdownunder.lootbagmod.init.ItemInit;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

public final class LootHandler {
    private static final String CHESTS = "chests/";
    private static final String INJECT_POOL = "lootbagmod_inject";
    private static final Set<String> INJECT_CHESTS = Set.of(
            "abandoned_mineshaft", "buried_treasure", "desert_pyramid", "end_city_treasure", "jungle_temple",
            "simple_dungeon", "stronghold_corridor", "stronghold_crossing", "stronghold_library");

    private LootHandler() {}

    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        if (!"minecraft".equals(name.getNamespace()) || !name.getPath().startsWith(CHESTS)) {
            return;
        }
        String file = name.getPath().substring(CHESTS.length());
        if (!INJECT_CHESTS.contains(file) || event.getTable().getPool(INJECT_POOL) != null) {
            return;
        }
        var nestedTable = ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath(LootBagMod.MOD_ID, "inject/" + file));
        event.getTable().addPool(LootPool.lootPool()
                .name(INJECT_POOL)
                .setRolls(ConstantValue.exactly(1))
                .add(NestedLootTable.lootTableReference(nestedTable))
                .build());
    }

    public static void onMobDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide) {
            return;
        }

        var config = LootBagConfigNew.COMMON;
        String entityName = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
        boolean hostile = mob.getType().getCategory() == MobCategory.MONSTER;
        boolean utilityNpc = mob instanceof AbstractVillager || mob instanceof AbstractGolem;
        String source = null;
        if (config.allHostileMobs.get() && hostile) {
            source = "all hostile mobs";
        } else if (config.allNonHostileMobs.get() && !hostile
                && !(utilityNpc && config.excludeVillagersAndGolems.get())) {
            source = "all non-hostile mobs";
        } else if (config.mobList.get().contains(entityName)) {
            source = "mob list";
        }

        int chance = config.dropChance.get();
        int looting = getLootingLevel(event);
        int percent = (int) Math.min(100L, (long) chance * Math.max(1, looting));
        int roll = mob.level().random.nextInt(100);
        boolean dropped = source != null && roll < percent;
        if (dropped) {
            event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(),
                    new ItemStack(ItemInit.LOOTBAG.get())));
        }

        if (config.entityName.get()) {
            LootBagMod.LOGGER.info("LootBagMod: {} ({}) roll {}/{} -> {}", entityName,
                    source == null ? "not in any drop list" : source, roll, percent, dropped ? "bag dropped" : "no bag");
            if (event.getSource().getEntity() instanceof Player player) {
                player.displayClientMessage(Component.literal("LootBagMod: " + entityName + " [" + roll + "/" + percent + "]"), false);
            }
        }
    }

    private static int getLootingLevel(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return 0;
        }
        // The NeoForge event has no looting field; resolve the data-driven enchantment on the killer.
        return attacker.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.LOOTING)
                .map(looting -> EnchantmentHelper.getEnchantmentLevel(looting, attacker))
                .orElse(0);
    }
}
