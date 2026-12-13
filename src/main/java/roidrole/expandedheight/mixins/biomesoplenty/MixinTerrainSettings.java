package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.TerrainSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(TerrainSettings.class)
public abstract class MixinTerrainSettings {
	@ModifyConstant(
		method = {"minHeight", "maxHeight", "setDefaults"},
		constant = @Constant(doubleValue = 255.0D),
		remap = false
	)
	private double useWorldgenHeightMinusOne(double constant){
		return ConfigManager.primerHeight() - 1;
	}
}
