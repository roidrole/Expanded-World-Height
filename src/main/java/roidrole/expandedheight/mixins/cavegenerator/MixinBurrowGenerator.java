package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.world.generator.BurrowGenerator;
import com.personthecat.cavegenerator.world.generator.PrimerContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(BurrowGenerator.class)
public abstract class MixinBurrowGenerator {
	@ModifyConstant(
		method = "generateShelled",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldHeight(int constant, PrimerContext ctx){
		return ((AccPrimerContext)ctx).getWorld().getActualHeight() - 1;
	}
}
