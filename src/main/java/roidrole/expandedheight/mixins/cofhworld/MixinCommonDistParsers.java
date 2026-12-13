package roidrole.expandedheight.mixins.cofhworld;

import cofh.cofhworld.parser.distribution.DistParserCave;
import cofh.cofhworld.parser.distribution.DistParserCustom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin({
	DistParserCave.class,
	DistParserCustom.class
})
public abstract class MixinCommonDistParsers {
	@ModifyConstant(
		method = "getFeature",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldgenHeight(int constant){
		return ConfigManager.primerHeight() - 1;
	}
}
