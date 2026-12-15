package com.gamerforea.forestry;

import com.gamerforea.eventhelper.config.*;

import static net.minecraftforge.common.config.Configuration.CATEGORY_GENERAL;

@Config(name = "Forestry")
public final class EventConfig
{
	private static final String CATEGORY_BLACKLISTS = "blacklists";
	private static final String CATEGORY_EVENTS = "events";
	private static final String CATEGORY_OTHER = "other";
	private static final String CATEGORY_PERFORMANCE = "performance";

	@ConfigItemBlockList(name = "worktable",
						 category = CATEGORY_BLACKLISTS,
						 comment = "Чёрный список блоков/предметов для Рабочего стола",
						 oldName = "worktableBlackList",
						 oldCategory = CATEGORY_GENERAL)
	public static final ItemBlockList worktableBlackList = new ItemBlockList();

	@ConfigBoolean(name = "exploration",
				   category = CATEGORY_EVENTS,
				   comment = "Ивент для эффекта Exploration (даёт опыт)",
				   oldName = "eventExploration",
				   oldCategory = CATEGORY_GENERAL)
	public static boolean eventExploration = false;

	@ConfigBoolean(name = "aggressive",
				   category = CATEGORY_EVENTS,
				   comment = "Ивент для эффекта Aggressive (наносит урон)",
				   oldName = "eventAggressive",
				   oldCategory = CATEGORY_GENERAL)
	public static boolean eventAggressive = true;

	@ConfigBoolean(name = "radioactive",
				   category = CATEGORY_EVENTS,
				   comment = "Ивент для эффекта Radioactive (наносит урон и ломает блоки)",
				   oldName = "eventRadioactive",
				   oldCategory = CATEGORY_GENERAL)
	public static boolean eventRadioactive = true;

	@ConfigBoolean(name = "creeper",
				   category = CATEGORY_EVENTS,
				   comment = "Ивент для эффекта Creeper (создаёт взрывы)",
				   oldName = "eventCreeper",
				   oldCategory = CATEGORY_GENERAL)
	public static boolean eventCreeper = true;

	@ConfigBoolean(category = CATEGORY_OTHER,
				   comment = "Включить эффект Ressuration (опасно) (спавн мобов)",
				   oldCategory = CATEGORY_GENERAL)
	public static boolean enableRessuration = false;

	@ConfigBoolean(category = CATEGORY_OTHER, comment = "Включить эффект Radioactive", oldCategory = CATEGORY_GENERAL)
	public static boolean enableRadioactive = true;

	@ConfigBoolean(category = CATEGORY_OTHER, comment = "Включить эффект Exploration", oldCategory = CATEGORY_GENERAL)
	public static boolean enableExploration = true;

	@ConfigBoolean(category = CATEGORY_OTHER,
				   comment = "Разрешить автоматизацию пополнения рамок в пасеках",
				   oldCategory = CATEGORY_GENERAL)
	public static boolean enableApiaryFramesAutomation = false;

	@ConfigInt(category = CATEGORY_OTHER,
			   comment = "Режим исправления дюпа с OreDictionary (0 - выключен, 1 - стандартный, 2 - экспериментальный)",
			   oldCategory = CATEGORY_GENERAL,
			   min = 0,
			   max = 2)
	public static int oreDictFixMode = 1;

	@ConfigBoolean(category = CATEGORY_OTHER,
				   comment = "Включить защиту от переполнения стека в контейнерах",
				   oldCategory = CATEGORY_GENERAL)
	public static boolean fixContainerStackOverflow = true;

	@ConfigInt(category = CATEGORY_PERFORMANCE,
			   comment = "Максимальный радиус области работы пчёл",
			   oldCategory = CATEGORY_GENERAL,
			   min = 1,
			   max = 512)
	public static int beeAreaMaxRadius = 32;

	// @ConfigBoolean(category = CATEGORY_PERFORMANCE, comment = "")
	// public static boolean cacheRecipes = false;

	public static void init()
	{
		ConfigUtils.readConfig(EventConfig.class);
	}

	static
	{
		init();
	}
}
