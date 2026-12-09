package net.codersdownunder.lootbagmod;

import com.mojang.logging.LogUtils;
import net.codersdownunder.lootbagmod.events.LootHandler;
import net.codersdownunder.lootbagmod.init.ItemInit;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(LootBagMod.MOD_ID)
public final class LootBagMod {
    public static final String MOD_ID = "lootbagmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LootBagMod(IEventBus modBus, ModContainer container) {
        ItemInit.ITEMS.register(modBus);
        modBus.addListener(ItemInit::addCreativeContents);
        modBus.addListener(LootBagConfigNew::onConfigChange);
        container.registerConfig(ModConfig.Type.COMMON, LootBagConfigNew.SPEC);

        NeoForge.EVENT_BUS.addListener(LootHandler::onLootTableLoad);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, LootHandler::onMobDrops);
    }
}
