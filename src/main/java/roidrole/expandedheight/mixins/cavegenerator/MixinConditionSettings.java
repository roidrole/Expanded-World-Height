package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.data.ConditionSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(ConditionSettings.class)
public abstract class MixinConditionSettings {
	@ModifyConstant(
		method = "$default$height",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private static int usePrimerHeight(int constant){
		return ConfigManager.primerHeight();
	}
}
