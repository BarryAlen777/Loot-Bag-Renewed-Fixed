package net.codersdownunder.lootbagmod;


import java.util.List;

import org.apache.commons.lang3.tuple.Pair;

import com.google.common.collect.Lists;

import net.codersdownunder.lootbagmod.droplist.DropList;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

public class LootBagConfigNew {

	public static class Common {

		public static final String MOB_DROPS = "Mob Drops";
		public static final String BLACK_WHITE_LISTS = "Black And White Lists";
		public static final String MISC = "Misc";
		public static final String DEBUG = "Debug/Modpack tools";
		public static final String MOD_LIST = "Mod List";
		public static final String CONTAINS_LIST = "Contains List";

		// 1.20.1 note: there is no "minecraft:spawn_egg" item (every mob has its own
		// <mob>_spawn_egg) and the spawner block item is "minecraft:spawner", not
		// "minecraft:mob_spawner" - both of those used to be dead entries that blocked nothing.
		// Spawn eggs are now filtered by item type in DropList instead.
		private static List<String> BlackListList = Lists.newArrayList("lootbagmod:lootbag","minecraft:air","minecraft:command_block","minecraft:structure_block","minecraft:knowledge_book","minecraft:chain_command_block","minecraft:repeating_command_block","minecraft:barrier","minecraft:enchanted_book","minecraft:written_book","minecraft:potion","minecraft:splash_potion","minecraft:lingering_potion","minecraft:structure_void","minecraft:spawner","minecraft:bedrock","minecraft:command_block_minecart","minecraft:jigsaw","minecraft:debug_stick","minecraft:light","minecraft:end_portal_frame","minecraft:budding_amethyst");
		private static List<String> WhiteListList = Lists.newArrayList("minecraft:stone", "minecraft:nether_star");
		private static List<String> MobListList = Lists.newArrayList("minecraft:blaze", "minecraft:cave_spider", "minecraft:creeper", "minecraft:drowned", "minecraft:elder_guardian", "minecraft:enderman", "minecraft:endermite", "minecraft:evoker");
		private static List<String> ModNames = Lists.newArrayList("tconstruct");
		private static List<String> ContainsListValues = Lists.newArrayList("apples", "creative");

		public static ForgeConfigSpec.ConfigValue<List<? extends String>> BlackList;
		public static ForgeConfigSpec.ConfigValue<List<? extends String>> WhiteList;
		public static ForgeConfigSpec.ConfigValue<List<? extends String>> MobList;
		public static ForgeConfigSpec.ConfigValue<List<? extends String>> ModName;
		public static ForgeConfigSpec.ConfigValue<List<? extends String>> ContainsList;

		public static ForgeConfigSpec.BooleanValue EnableWhitelist;
		public static ForgeConfigSpec.BooleanValue ExcludeAdminItems;
		public static ForgeConfigSpec.BooleanValue EntityName;
		public static ForgeConfigSpec.BooleanValue ItemsDropped;
		public static ForgeConfigSpec.BooleanValue ItemsDroppedChat;
		public static ForgeConfigSpec.BooleanValue ItemsInInventory;
		public static ForgeConfigSpec.BooleanValue EnableContainsList;

		public static ForgeConfigSpec.BooleanValue AllHostileMobs;
		public static ForgeConfigSpec.BooleanValue AllNonHostileMobs;
		public static ForgeConfigSpec.BooleanValue ExcludeVillagersAndGolems;

		public static ForgeConfigSpec.IntValue StackSize;
		public static ForgeConfigSpec.IntValue Drops;
		public static ForgeConfigSpec.IntValue DropChance;

		Common(ForgeConfigSpec.Builder builder) {
			builder.comment("战利品包配置。布尔开关使用 true（开启）或 false（关闭）。").push("Loot Bag Mod Config");

			builder.comment("开包次数、每次抽取的数量和物品发放方式。").push(MISC);
			StackSize = builder.comment("每次抽到的物品数量在 1 到此值之间随机，且不超过该物品的堆叠上限。可填 1～64。")
					.defineInRange("stacksize", 15, 1, 64);
			Drops = builder.comment("每个战利品包抽取物品的次数，可填 1～1000。每次独立抽取，同一种物品可以抽到多次。")
					.defineInRange("dropamount", 10, 1, 1000);
			ItemsInInventory = builder.comment("开启时，物品优先放入背包，放不下的部分掉到地上；关闭时，物品全部掉到地上。")
					.define("itemsininventory", true);
			ExcludeAdminItems = builder.comment("开启时，无论使用黑名单还是白名单，都不发放刷怪蛋、命令方块、刷怪笼、调试棒等管理用物品。")
					.define("excludeadminitems", true);
			builder.pop();

			builder.comment("调试和整合包排查选项；日常游玩可以保持关闭。").push(DEBUG);
			EntityName = builder.comment("生物死亡时，在日志中记录生物 ID 和掉落判定；若由玩家击杀，也会在该玩家的聊天栏显示 ID 和判定数值。")
					.define("entityname", false);
			ItemsDropped = builder.comment("在游戏日志中记录每次开包抽到的物品 ID、数量和玩家名。")
					.define("itemsdropped", false);
			ItemsDroppedChat = builder.comment("在开包玩家的聊天栏显示每次抽到的物品名称和数量。")
					.define("itemsdroppedchat", false);
			builder.pop();

			builder.comment("选择用黑名单排除物品，还是用白名单限制可抽到的物品。").push(BLACK_WHITE_LISTS);
			EnableWhitelist = builder.comment("关闭时，从未被排除的物品中抽取；开启时，只从 whitelist、modlist 和已启用的 contains 匹配到的物品中抽取。")
					.define("enablewhitelist", false);
			BlackList = builder.comment("黑名单：仅在白名单模式关闭时生效。填写完整物品 ID（冒号两侧不加空格），例如 \"lootbagmod:lootbag\"。")
					.define("blacklist", BlackListList);
			WhiteList = builder.comment("白名单：仅在白名单模式开启时生效，此时忽略 blacklist。填写完整物品 ID，例如 \"minecraft:nether_star\"。")
					.define("whitelist", WhiteListList);
			builder.pop();

			builder.comment("按物品所属的模组批量筛选。").push(MOD_LIST);
			ModName = builder.comment("填写物品 ID 冒号前的部分，例如 \"tconstruct\"，不加冒号。匹配的物品在默认模式下被排除，在白名单模式下被纳入。")
					.define("modlist", ModNames);
			builder.pop();

			builder.comment("按物品 ID 中包含的文字批量筛选。").push(CONTAINS_LIST);
			ContainsList = builder.comment("填写要匹配的关键词，例如 \"creative\"。匹配的是完整物品 ID，不是游戏里显示的名称；匹配的物品在默认模式下被排除，在白名单模式下被纳入。")
					.define("contains", ContainsListValues);
			EnableContainsList = builder.comment("开启后才使用 contains 关键词列表。")
					.define("enablecontains", false);
			builder.pop();

			builder.comment("哪些生物会掉落战利品包，以及掉落的概率。").push(MOB_DROPS);
			MobList = builder.comment("无论下方两个按类别放开的开关是否开启，名单里的生物都可以掉包。填写完整生物 ID，例如 \"minecraft:zombie\"。")
					.define("mobdropslist", MobListList);
			DropChance = builder.comment("符合条件的生物掉落战利品包的基础概率，单位为百分比，可填 1～100。掠夺 II、III 分别乘以 2、3，最高为 100%。")
					.defineInRange("dropchance", 10, 1, 100);
			AllHostileMobs = builder.comment("开启后，游戏中归为怪物类别的生物都可掉包，无需逐个填入 mobdropslist。")
					.define("allHostileMobs", false);
			AllNonHostileMobs = builder.comment("开启后，未归为怪物类别的生物也可掉包（例如动物）；玩家和盔甲架始终不会掉包。")
					.define("allNonHostileMobs", false);
			ExcludeVillagersAndGolems = builder.comment("开启后，allNonHostileMobs 不会自动放开村民、流浪商人和傀儡（包括铁傀儡和雪傀儡）；在 mobdropslist 里明确列出的生物仍可掉包。")
					.define("excludevillagersandgolems", true);
			builder.pop();

			builder.pop();

		}
	}

	    static final ForgeConfigSpec commonSpec;
	    public static final Common COMMON;

	    static
	    {
	        final Pair<Common, ForgeConfigSpec> commonSpecPair = new ForgeConfigSpec.Builder().configure(Common::new);
	        commonSpec = commonSpecPair.getRight();
	        COMMON = commonSpecPair.getLeft();
	    }

	    /**
	     * The item lists are derived data: they have to be thrown away whenever the config is loaded or
	     * reloaded, otherwise flipping enablewhitelist at runtime left LootBagItem reading the new value
	     * while the list it draws from was still the old (often empty) one - the bag got consumed and
	     * gave nothing. Loading is covered as well because the first build (during FMLCommonSetupEvent)
	     * can happen before the file has actually been read. Rebuilding stays lazy and runs on the server
	     * thread on the next bag, never from this (possibly async) config callback.
	     */
	    @SubscribeEvent
	    public static void onConfigChange(final ModConfigEvent configEvent) {
	    	if (!(configEvent instanceof ModConfigEvent.Loading) && !(configEvent instanceof ModConfigEvent.Reloading)) {
	    		return;
	    	}
	    	ModConfig config = configEvent.getConfig();
	    	if (config == null || !LootBagMod.modid.equals(config.getModId())) {
	    		return;
	    	}
	    	DropList.markDirty();
	    	LootBagMod.LOGGER.debug("{} config loaded/reloaded, loot lists will be rebuilt", LootBagMod.modid);
	    }
}
