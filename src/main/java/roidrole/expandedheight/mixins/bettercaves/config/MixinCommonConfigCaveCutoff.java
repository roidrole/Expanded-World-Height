package roidrole.expandedheight.mixins.bettercaves.config;

import com.yungnickyoung.minecraft.bettercaves.config.cave.ConfigCubicCave;
import com.yungnickyoung.minecraft.bettercaves.config.cave.ConfigSimplexCave;
import net.minecraftforge.common.config.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import roidrole.expandedheight.config.ConfigManager;

@Mixin({ConfigSimplexCave.class, ConfigCubicCave.class})
public abstract class MixinCommonConfigCaveCutoff {
	@SuppressWarnings("unused")
	@Config.RangeInt(
		min = 0,
		max = ConfigManager.absoluteHeightLimit
	)
	@Shadow(remap = false)
	public int caveSurfaceCutoff;
}
