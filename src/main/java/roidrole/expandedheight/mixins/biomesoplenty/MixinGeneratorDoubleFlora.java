package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.generator.GeneratorDoubleFlora;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GeneratorDoubleFlora.class)
public abstract class MixinGeneratorDoubleFlora {
	@ModifyConstant(
		method = "generate",
		constant = @Constant(intValue = 254)
	)
	private int useWorldgenHeightMinusOne(int constant, World world){
		return world.getActualHeight() - 2;
	}
}
