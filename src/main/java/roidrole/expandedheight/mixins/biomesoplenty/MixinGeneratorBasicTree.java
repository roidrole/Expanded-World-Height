package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.generator.tree.GeneratorBasicTree;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GeneratorBasicTree.class)
public abstract class MixinGeneratorBasicTree {
	@ModifyConstant(
		method = "generate",
		constant = @Constant(intValue = 256)
	)
	private int useWorldgenHeight(int constant, World world){
		return world.getActualHeight();
	}
}
