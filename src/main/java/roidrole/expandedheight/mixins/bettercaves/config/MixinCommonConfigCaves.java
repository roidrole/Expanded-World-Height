package roidrole.expandedheight.mixins.bettercaves.config;

import com.yungnickyoung.minecraft.bettercaves.config.cave.ConfigCubicCave;
import com.yungnickyoung.minecraft.bettercaves.config.cave.ConfigSimplexCave;
import com.yungnickyoung.minecraft.bettercaves.config.cave.ConfigSurfaceCave;
import com.yungnickyoung.minecraft.bettercaves.config.cave.ConfigVanillaCave;
import net.minecraftforge.common.config.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import roidrole.expandedheight.config.ConfigManager;

@Mixin({ConfigVanillaCave.class, ConfigSurfaceCave.class, ConfigSimplexCave.class, ConfigCubicCave.class})
public abstract class MixinCommonConfigCaves {
	@SuppressWarnings("unused")
	@Config.RangeInt(
		min = 0,
		max = ConfigManager.absoluteHeightLimit
	)
	@Shadow(remap = false)
	public int caveBottom;

	@SuppressWarnings("unused")
	@Config.RangeInt(
		min = 0,
		max = ConfigManager.absoluteHeightLimit
	)
	@Shadow(remap = false)
	public int caveTop;
}
