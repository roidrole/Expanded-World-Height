package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.generator.GeneratorFlora;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GeneratorFlora.class)
public abstract class MixinGeneratorFlora {
	@ModifyConstant(
		method = "generate",
		constant = @Constant(intValue = 255)
	)
	private int useWorldgenHeightMinusOne(int constant, World world){
		return world.getActualHeight() - 1;
	}
}
