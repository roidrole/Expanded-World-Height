package roidrole.expandedheight.mixins.bettercaves.config;

import com.yungnickyoung.minecraft.bettercaves.config.cavern.ConfigFlooredCavern;
import com.yungnickyoung.minecraft.bettercaves.config.cavern.ConfigLiquidCavern;
import net.minecraftforge.common.config.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import roidrole.expandedheight.config.ConfigManager;

@Mixin({ConfigLiquidCavern.class, ConfigFlooredCavern.class})
public abstract class MixinCommonConfigCaverns {
	@SuppressWarnings("unused")
	@Config.RangeInt(
		min = 0,
		max = ConfigManager.absoluteHeightLimit
	)
	@Shadow(remap = false)
	public int cavernBottom;

	@SuppressWarnings("unused")
	@Config.RangeInt(
		min = 0,
		max = ConfigManager.absoluteHeightLimit
	)
	@Shadow(remap = false)
	public int cavernTop;
}
