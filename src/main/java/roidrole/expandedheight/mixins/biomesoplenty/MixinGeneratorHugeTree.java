package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.generator.tree.GeneratorHugeTree;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GeneratorHugeTree.class)
public abstract class MixinGeneratorHugeTree {
	@ModifyConstant(
		method = "checkEnoughSpace",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldgenHeight(int constant, World worldIn){
		return worldIn.getActualHeight() - 1;
	}
}
