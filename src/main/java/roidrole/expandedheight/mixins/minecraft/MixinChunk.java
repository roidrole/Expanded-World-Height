package roidrole.expandedheight.mixins.minecraft;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(value = Chunk.class, priority = 1200)
public abstract class MixinChunk {
	@Shadow
	@Final
	private World world;

	@Shadow
	private int queuedLightChecks;

	@ModifyConstant(
		method = {"<init>(Lnet/minecraft/world/World;Lnet/minecraft/world/chunk/ChunkPrimer;II)V", "isEmptyBetween"},
		constant = @Constant(
			intValue = 256
		)
	)
	private int useHeight(int constant){
		return this.world.getHeight();
	}

	@ModifyConstant(
		method = "<init>(Lnet/minecraft/world/World;II)V",
		constant = @Constant(
			intValue = 16
		)
	)
	private int actualHeight2(int constant, World worldIn){
		return worldIn.getHeight()/16;
	}

	@ModifyConstant(
		method = "relightBlock",
		constant = @Constant(
			intValue = 255
		)
	)
	private int useHeightMask(int constant){
		return ConfigManager.getMask(this.world.getHeight());
	}

	@ModifyConstant(
		method = "isEmptyBetween",
		constant = @Constant(
			intValue = 255
		)
	)
	private int useHeightMinusOne(int constant){
		return this.world.getHeight() - 1;
	}

	@ModifyVariable(
		method = "enqueueRelightChecks",
		name = "j",
		at = @At("STORE")
	)
	private int changeYBitsJ(int j){
		return this.queuedLightChecks % (this.world.getHeight()/16);
	}
	@ModifyVariable(
		method = "enqueueRelightChecks",
		name = "k",
		at = @At("STORE")
	)
	private int changeYBitsK(int k){
		return this.queuedLightChecks / (this.world.getHeight()/16) % 16;
	}
	@ModifyVariable(
		method = "enqueueRelightChecks",
		name = "l",
		at = @At("STORE")
	)
	private int changeYBitsL(int l){
		return this.queuedLightChecks / this.world.getHeight();
	}

	@ModifyConstant(
		method = "enqueueRelightChecks",
		constant = @Constant(intValue = 4096)
	)
	private int useWorldSize(int constant){
		// 16 (x) * 16 (z) * world.getHeight()/16 (y)
		return 16 * this.world.getHeight();
	}
}
