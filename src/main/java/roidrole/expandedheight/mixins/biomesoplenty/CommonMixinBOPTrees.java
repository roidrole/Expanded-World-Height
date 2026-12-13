package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.generator.tree.*;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({
	GeneratorBayouTree.class,
	GeneratorBulbTree.class,
	GeneratorMangroveTree.class,
	GeneratorPalmTree.class,
	GeneratorPineTree.class,
	GeneratorProfileTree.class,
	GeneratorRedwoodTree.class,
	GeneratorTaigaTree.class
})
public abstract class CommonMixinBOPTrees {
	@ModifyConstant(
		method = "checkSpace",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldgenHeight(int constant, World world){
		return world.getActualHeight() - 1;
	}
}
