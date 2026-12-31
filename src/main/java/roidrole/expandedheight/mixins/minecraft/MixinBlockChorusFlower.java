package roidrole.expandedheight.mixins.minecraft;

import net.minecraft.block.BlockChorusFlower;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(BlockChorusFlower.class)
public abstract class MixinBlockChorusFlower {
	@ModifyConstant(
		method = "updateTick",
		constant = @Constant(intValue = 256)
	)
	private int useWorldHeight(int constant, World worldIn){
		return worldIn.getHeight();
	}
}
