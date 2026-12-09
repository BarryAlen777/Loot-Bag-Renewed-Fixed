package net.codersdownunder.lootbagmod.items;

import java.util.List;
import net.codersdownunder.lootbagmod.LootBagConfigNew;
import net.codersdownunder.lootbagmod.LootBagMod;
import net.codersdownunder.lootbagmod.droplist.DropList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class LootBagItem extends Item {
    public LootBagItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack bag = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(bag);
        }
        if (player.isSpectator()) {
            return InteractionResultHolder.fail(bag);
        }

        List<Item> pool = DropList.currentPool();
        if (pool.isEmpty()) {
            return noLoot(player, bag);
        }

        var config = LootBagConfigNew.COMMON;
        RandomSource random = level.random;
        int rolls = config.drops.get();
        int maxStack = config.stackSize.get();
        boolean toInventory = config.itemsInInventory.get();
        boolean logItems = config.itemsDropped.get();
        boolean chatItems = config.itemsDroppedChat.get();
        int handedOut = 0;
        for (int i = 0; i < rolls; i++) {
            Item item = pool.get(random.nextInt(pool.size()));
            ItemStack stack = new ItemStack(item);
            if (stack.isEmpty()) {
                continue;
            }
            int count = stack.isStackable() ? Math.min(1 + random.nextInt(maxStack), stack.getMaxStackSize()) : 1;
            stack.setCount(count);
            if (toInventory) {
                giveOrDrop(player, stack);
            } else {
                player.drop(stack, true);
            }
            handedOut++;
            if (logItems) {
                LootBagMod.LOGGER.info("LootBagMod: {} x{} -> {}", BuiltInRegistries.ITEM.getKey(item), count, player.getScoreboardName());
            }
            if (chatItems) {
                player.displayClientMessage(Component.literal(count + " x ").append(stack.getHoverName()), false);
            }
        }

        if (handedOut == 0) {
            return noLoot(player, bag);
        }
        if (!player.isCreative()) {
            bag.shrink(1);
        }
        return InteractionResultHolder.consume(bag);
    }

    private static InteractionResultHolder<ItemStack> noLoot(Player player, ItemStack bag) {
        LootBagMod.LOGGER.warn("LootBagMod: no items could be handed out; bag NOT consumed");
        player.displayClientMessage(Component.translatable("message.lootbagmod.no_loot"), true);
        return InteractionResultHolder.fail(bag);
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        Inventory inventory = player.getInventory();
        if (inventory.getFreeSlot() == -1 && inventory.getSlotWithRemainingSpace(stack) == -1) {
            player.drop(stack, true);
            return;
        }
        ItemStack rest = stack.copy();
        player.addItem(rest);
        if (!rest.isEmpty()) {
            player.drop(rest, true);
        }
    }
}
