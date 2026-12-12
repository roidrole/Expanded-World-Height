package roidrole.expandedheight.mixins.bettercaves;

import com.yungnickyoung.minecraft.bettercaves.world.carver.cave.CaveCarver;
import com.yungnickyoung.minecraft.bettercaves.world.carver.cavern.CavernCarver;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Optional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

//Priority 1200 to be able to target NoiseThreader mixins
@Mixin(value = {CaveCarver.class, CavernCarver.class}, priority = 1200)
public abstract class MixinCarvers {
	@Shadow(remap = false)
	private World world;

	@ModifyConstant(
		method = "carveColumn",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldHeightMinusOne(int constant){
		return this.world.getActualHeight() - 1;
	}

	//Method added by NoiseThreader
	@SuppressWarnings("all")
	@Optional.Method(modid = "noisethreader")
	@ModifyConstant(
		method = "noisethreader$carveColumnNew",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldHeightMinusOneWithNoiseThreader(int constant){
		return this.world.getActualHeight() - 1;
	}

}
