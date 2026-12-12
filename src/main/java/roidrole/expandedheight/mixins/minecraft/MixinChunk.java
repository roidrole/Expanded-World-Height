package roidrole.expandedheight.mixins.minecraft;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(value = Chunk.class, priority = 1200)
public abstract class MixinChunk {
	@Shadow
	@Final
	private World world;

	@Shadow
	private int queuedLightChecks;

	@Shadow
	@Final
	private ExtendedBlockStorage[] storageArrays;

	@ModifyConstant(
		method = "<init>(Lnet/minecraft/world/World;Lnet/minecraft/world/chunk/ChunkPrimer;II)V",
		constant = @Constant(
			intValue = 256
		)
	)
	private int useWorldgenHeight(int constant){
		return this.world.getActualHeight();
	}


	@ModifyConstant(
		method = "isEmptyBetween",
		constant = @Constant(
			intValue = 256
		)
	)
	private int useWorldHeight(int constant){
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

	@Inject(
		method = "read",
		at = @At("HEAD")
	)
	private void readSectionMasks(
		PacketBuffer buf,
		int availableSections,
		boolean groundUpContinuous,
		CallbackInfo ci,
		@Share("availableSections") LocalRef<int[]> eh_sectionMasks
	){
		//One mask is good for 16 sections
		int[] sectionMasks = new int[this.storageArrays.length/16];
		for (int i = 0; i < sectionMasks.length; i++) {
			sectionMasks[i] = buf.readShort() & 0xFFFF;
		}
		eh_sectionMasks.set(sectionMasks);
	}

	@Definition(id = "availableSections", local = @Local(type = int.class, argsOnly = true))
	@Expression("availableSections")
	@ModifyExpressionValue(
		method = "read",
		at = @At("MIXINEXTRAS:EXPRESSION")
	)
	private int useCorrectMask(
		int original,
		@Local(name = {"i", "j"}) int loopIndex,
		@Share("availableSections") LocalRef<int[]> eh_sectionMasks
	){
		return eh_sectionMasks.get()[loopIndex/16];
	}

	@Expression("1 << ?")
	@ModifyExpressionValue(
		method = "read",
		at = @At(value = "MIXINEXTRAS:EXPRESSION")
	)
	private int useAppropriateShift(int result, @Local(name = {"i", "j"}) int loopIndex){
		return 1 << (loopIndex & 15);
	}
}
