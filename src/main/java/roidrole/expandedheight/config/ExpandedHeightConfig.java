package roidrole.expandedheight.config;

import com.cleanroommc.configanytime.ConfigAnytime;
import net.minecraftforge.common.config.Config;

@Config(modid = "expandedheight", name = "expandedheight/general")
public class ExpandedHeightConfig {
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

	static {
		ConfigAnytime.register(ExpandedHeightConfig.class);
	}
}
