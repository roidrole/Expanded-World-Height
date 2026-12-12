package roidrole.expandedheight.mixins.bettercaves;

import com.yungnickyoung.minecraft.bettercaves.util.BetterCavesUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(BetterCavesUtils.class)
public abstract class MixinBetterCavesUtils {
	@ModifyConstant(
		method = {"getSurfaceAltitudeForColumn", "searchSurfaceAltitudeInRangeForColumn"},
		constant = @Constant(intValue = 255),
		remap = false
	)
	private static int useWorldHeightMinusOne(int constant){
		return ConfigManager.primerHeight();
	}
}
