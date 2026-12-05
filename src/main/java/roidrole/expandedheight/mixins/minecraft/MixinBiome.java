package roidrole.expandedheight.mixins.minecraft;

import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(Biome.class)
public abstract class MixinBiome {
	@ModifyConstant(
		method = "generateBiomeTerrain",
		constant = @Constant(intValue = 255)
	)
	private int useWorldHeight(int constant, World worldIn){
		return worldIn.getHeight();
	}
}
