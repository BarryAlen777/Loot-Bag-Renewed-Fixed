package net.codersdownunder.lootbagmod;

import java.util.List;
import net.codersdownunder.lootbagmod.droplist.DropList;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class LootBagConfigNew {
    public static final Common COMMON;
    static final ModConfigSpec SPEC;

    static {
        var pair = new ModConfigSpec.Builder().configure(Common::new);
        COMMON = pair.getLeft();
        SPEC = pair.getRight();
    }

    private LootBagConfigNew() {}

    static void onConfigChange(ModConfigEvent event) {
        if (LootBagMod.MOD_ID.equals(event.getConfig().getModId())) {
            // Invalidate on load, reload and unload (including leaving a single-player world).
            DropList.markDirty();
        }
    }

    public static final class Common {
        public final ModConfigSpec.IntValue stackSize;
        public final ModConfigSpec.IntValue drops;
        public final ModConfigSpec.BooleanValue itemsInInventory;
        public final ModConfigSpec.BooleanValue excludeAdminItems;
        public final ModConfigSpec.BooleanValue entityName;
        public final ModConfigSpec.BooleanValue itemsDropped;
        public final ModConfigSpec.BooleanValue itemsDroppedChat;
        public final ModConfigSpec.BooleanValue enableWhitelist;
        public final ModConfigSpec.ConfigValue<List<? extends String>> blacklist;
        public final ModConfigSpec.ConfigValue<List<? extends String>> whitelist;
        public final ModConfigSpec.ConfigValue<List<? extends String>> modNames;
        public final ModConfigSpec.ConfigValue<List<? extends String>> containsList;
        public final ModConfigSpec.BooleanValue enableContainsList;
        public final ModConfigSpec.ConfigValue<List<? extends String>> mobList;
        public final ModConfigSpec.IntValue dropChance;
        public final ModConfigSpec.BooleanValue allHostileMobs;
        public final ModConfigSpec.BooleanValue allNonHostileMobs;
        public final ModConfigSpec.BooleanValue excludeVillagersAndGolems;

        Common(ModConfigSpec.Builder builder) {
            // Keep the old section names and keys so existing common TOML files still match.
            builder.push("Loot Bag Mod Config");
            builder.push("Misc");
            stackSize = builder.comment("开包时每次抽取的物品数量上限。每次随机给 1 个到此上限，但不会超过该物品自身的堆叠上限。")
                    .defineInRange("stacksize", 15, 1, 64);
            drops = builder.comment("每打开一个战利品包，随机抽取物品的次数。同一种物品可能被抽到多次。")
                    .defineInRange("dropamount", 10, 1, 1000);
            itemsInInventory = builder.comment("开启时，开出的物品优先放进背包，装不下的部分掉在地上；关闭时，全部掉在地上。")
                    .define("itemsininventory", true);
            excludeAdminItems = builder.comment("开启时，即使白名单允许，也不会开出刷怪蛋、命令方块、屏障、刷怪笼等特殊物品。")
                    .define("excludeadminitems", true);
            builder.pop();

            builder.push("Debug/Modpack tools");
            entityName = builder.comment("开启时，生物死亡后在日志中记录生物编号和掉包判定；若由玩家击杀，也在该玩家的聊天栏显示判定数值。")
                    .define("entityname", false);
            itemsDropped = builder.comment("开启时，在日志中记录每次开包抽到的物品编号、数量和领取玩家。")
                    .define("itemsdropped", false);
            itemsDroppedChat = builder.comment("开启时，在开包玩家的聊天栏显示每次抽到的物品名称和数量。")
                    .define("itemsdroppedchat", false);
            builder.pop();

            builder.push("Black And White Lists");
            enableWhitelist = builder.comment("开启白名单模式时，只从白名单及 modlist、contains 匹配的物品中抽取；关闭时使用默认奖励池，按黑名单等规则排除物品。")
                    .define("enablewhitelist", false);
            blacklist = builder.comment("禁止开出的物品编号列表，仅在白名单模式关闭时生效。例如：minecraft:air。")
                    .defineListAllowEmpty("blacklist", List.of("lootbagmod:lootbag", "minecraft:air", "minecraft:command_block",
                            "minecraft:structure_block", "minecraft:knowledge_book", "minecraft:chain_command_block",
                            "minecraft:repeating_command_block", "minecraft:barrier", "minecraft:enchanted_book",
                            "minecraft:written_book", "minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion",
                            "minecraft:structure_void", "minecraft:spawner", "minecraft:bedrock", "minecraft:command_block_minecart",
                            "minecraft:jigsaw", "minecraft:debug_stick", "minecraft:light", "minecraft:end_portal_frame",
                            "minecraft:budding_amethyst"), value -> value instanceof String);
            whitelist = builder.comment("白名单中的物品编号列表，仅在白名单模式开启时生效。例如：minecraft:stone。")
                    .defineListAllowEmpty("whitelist", List.of("minecraft:stone", "minecraft:nether_star"), value -> value instanceof String);
            builder.pop();

            builder.push("Mod List");
            modNames = builder.comment("按模组编号筛选物品，例如 tconstruct。匹配的物品从默认奖励池排除，只加入白名单奖励池。")
                    .defineListAllowEmpty("modlist", List.of("tconstruct"), value -> value instanceof String);
            builder.pop();

            builder.push("Contains List");
            containsList = builder.comment("填写要匹配的文字，例如 apples。启用 enablecontains 后，只要物品编号包含其中任意一项，就从默认奖励池排除，只加入白名单奖励池。")
                    .defineListAllowEmpty("contains", List.of("apples", "creative"), value -> value instanceof String);
            enableContainsList = builder.comment("是否启用 contains 列表，按物品编号中包含的文字筛选物品。")
                    .define("enablecontains", false);
            builder.pop();

            builder.push("Mob Drops");
            mobList = builder.comment("允许掉落战利品包的生物编号列表，例如 minecraft:blaze。列表中的生物不需要开启下方的全部生物掉落开关。")
                    .defineListAllowEmpty("mobdropslist", List.of("minecraft:blaze", "minecraft:cave_spider", "minecraft:creeper",
                            "minecraft:drowned", "minecraft:elder_guardian", "minecraft:enderman", "minecraft:endermite",
                            "minecraft:evoker"), value -> value instanceof String);
            dropChance = builder.comment("符合条件的生物掉包的基础概率，单位为百分比。掠夺 I 不改变概率，掠夺 II、III 分别乘以 2、3，最高为 100%。")
                    .defineInRange("dropchance", 10, 1, 100);
            allHostileMobs = builder.comment("开启时，所有被游戏归类为怪物的生物都有机会掉包，不必逐个加入 mobdropslist。")
                    .define("allHostileMobs", false);
            allNonHostileMobs = builder.comment("开启时，未被游戏归类为怪物的生物也有机会掉包；村民、流浪商人和傀儡还受下方设置限制。玩家和盔甲架不受此项影响。")
                    .define("allNonHostileMobs", false);
            excludeVillagersAndGolems = builder.comment("开启时，allNonHostileMobs 不会让村民、流浪商人和傀儡掉包；如果在 mobdropslist 中单独列出，仍然可以掉包。")
                    .define("excludevillagersandgolems", true);
            builder.pop(2);
        }
    }
}
