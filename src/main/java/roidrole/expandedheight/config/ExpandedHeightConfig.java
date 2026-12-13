package roidrole.expandedheight.config;

import com.cleanroommc.configanytime.ConfigAnytime;
import net.minecraftforge.common.config.Config;
import roidrole.expandedheight.Tags;

@Config(modid = Tags.MOD_ID, name = Tags.MOD_ID+"/general")
public class ExpandedHeightConfig {
	@Config.Comment("The default build limit if no override is specified in ./heights.json")
	public static int defaultWorldHeight = 256;

	@Config.Comment({
		"In vanilla, generation attempts are spread along the entire y from 8 to max + 8",
		"Since this mod increases total height, here is your option to increase their frequency",
		"The base chance is divided by this value. It has to be an integer",
		"Vanilla default is 7"
	})
	@Config.RangeInt(min = 1)
	public static int caveAttemptDivider = 4;
	@Config.RangeInt(min = 0, max = ConfigManager.absoluteHeightLimit - 8)
	@Config.Comment("Vanilla default is 120")
	public static int maxCaveHeight = 240;

	@Config.Comment("Allows setting different worldgen max height and build limit. Might help with modded worldgen speed")
	public static boolean separateWorldgenMaxHeight = false;

	@Config.Comment("If separateWorldgenMaxHeight is true, the default worldgen max height")
	public static int defaultWorldgenMaxHeight = 200;

	static {
		ConfigAnytime.register(ExpandedHeightConfig.class);
	}
}
