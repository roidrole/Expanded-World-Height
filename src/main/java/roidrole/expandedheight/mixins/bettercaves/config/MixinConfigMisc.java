package roidrole.expandedheight.mixins.bettercaves.config;

import com.yungnickyoung.minecraft.bettercaves.config.ConfigMisc;
import net.minecraftforge.common.config.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(ConfigMisc.class)
public abstract class MixinConfigMisc {
	@SuppressWarnings("unused")
	@Config.RangeInt(
		min = 0,
		max = ConfigManager.absoluteHeightLimit
	)
	@Shadow(remap = false)
	public int liquidAltitude;
}
