package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.biome.overworld.BOPOverworldBiome;
import biomesoplenty.common.biome.overworld.BiomeGenBog;
import biomesoplenty.common.biome.overworld.BiomeGenMangrove;
import biomesoplenty.common.biome.overworld.BiomeGenQuagmire;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({
	BOPOverworldBiome.class,
	BiomeGenBog.class,
	BiomeGenMangrove.class,
	BiomeGenQuagmire.class
})
public abstract class CommonMixinBOPBiomes {
	@ModifyConstant(
		method = "genTerrainBlocks",
		constant = @Constant(intValue = 255)
	)
	private int useWorldgenHeight(int constant, World world){
		return world.getActualHeight() - 1;
	}
}
