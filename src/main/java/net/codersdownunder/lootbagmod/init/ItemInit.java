package net.codersdownunder.lootbagmod.init;

import net.codersdownunder.lootbagmod.LootBagMod;
import net.codersdownunder.lootbagmod.items.LootBagItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ItemInit {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LootBagMod.MOD_ID);
    public static final DeferredItem<LootBagItem> LOOTBAG = ITEMS.register("lootbag",
            () -> new LootBagItem(new Item.Properties()));

    private ItemInit() {}

    public static void addCreativeContents(BuildCreativeModeTabContentsEvent event) {
        if (CreativeModeTabs.INGREDIENTS.equals(event.getTabKey())) {
            event.accept(LOOTBAG.get());
        }
    }
}
