package roidrole.expandedheight.mixins.minecraft;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import roidrole.expandedheight.injected.AddSPacketChunkData;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Mixin(SPacketChunkData.class)
public abstract class MixinSPacketChunkData implements AddSPacketChunkData {
	// Making things use an array of masks instead of a single one

	@Shadow
	private int chunkX;
	@Shadow
	private int chunkZ;
	@Shadow
	private boolean fullChunk;
	@Shadow
	private byte[] buffer;
	@Shadow
	private List<NBTTagCompound> tileEntityTags;

	@Shadow
	protected abstract int calculateChunkSize(Chunk chunkIn, boolean p_189556_2_, int p_189556_3_);
	@Shadow
	public abstract int extractChunkData(PacketBuffer buf, Chunk chunkIn, boolean writeSkylight, int changedSectionFilter);
	@Shadow
	protected abstract ByteBuf getWriteBuffer();

	@Unique
	private int[] expandedworld_sectionMasks;

	@Unique
	public void expandedheight_createPacket(Chunk chunk, boolean fullChunk, int[] changedSectionFilter) {
		this.chunkX = chunk.x;
		this.chunkZ = chunk.z;
		this.fullChunk = fullChunk;
		this.expandedworld_sectionMasks = changedSectionFilter;
		boolean flag = chunk.getWorld().provider.hasSkyLight();
		this.buffer = new byte[this.calculateChunkSize(chunk, flag, 0)];
		this.extractChunkData(new PacketBuffer(this.getWriteBuffer()), chunk, flag, 0);
		//So the list has a size of 0. This means less mixins
		this.tileEntityTags = Collections.emptyList();
	}

	//Because PlayerChunkMapEntry#sendToPlayer·s call this constructor for a full chunk we need to init the field to non-null.
	//It's this or checking in the functions that use it.
	@WrapOperation(
		method = "<init>(Lnet/minecraft/world/chunk/Chunk;I)V",
		at = @At(
			//constructor at head is illegal
			value = "INVOKE",
			target = "Lnet/minecraft/world/chunk/Chunk;getWorld()Lnet/minecraft/world/World;"
		)
	)
	private World setSectionMasks(Chunk instance, Operation<World> original, Chunk chunkIn, int changedSectionFilter){
		this.expandedworld_sectionMasks = new int[instance.getBlockStorageArray().length/16];
		Arrays.fill(this.expandedworld_sectionMasks, changedSectionFilter);
		return original.call(instance);
	}


	//1. Modify calculateChunkSize and extractChunkData to use multiple masks
	@ModifyVariable(
		method = {"calculateChunkSize", "extractChunkData"},
		at = @At(
			value = "LOAD",
			ordinal = 0
		),
		ordinal = 0,
		argsOnly = true
	)
	private int useAppropriateMask(int original, @Local(ordinal = 2) int j){
		//Because one mask entry is for 256 blocks
		return this.expandedworld_sectionMasks[j/16];
	}

	@Expression("1 << ?")
	@ModifyExpressionValue(
		method = {"calculateChunkSize", "extractChunkData"},
		at = @At(value = "MIXINEXTRAS:EXPRESSION")
	)
	private int useAppropriateShift(int result, @Local(ordinal = 2) int j){
		return 1 << (j & 15);
	}

	//2. Modify calculateChunkSize and extractChunkData to write the masks in the data at packet head
	//This way, we know the first items in the payload are the masks.
	//They are interpreted in Chunk#read, because that method can't access the original packet.
	@ModifyReturnValue(
		method = "calculateChunkSize",
		at = @At("RETURN")
	)
	private int addMasksToSize(int original){
		return original + 2 * this.expandedworld_sectionMasks.length;
	}
	@Inject(
		method = "extractChunkData",
		at = @At("HEAD")
	)
	private void readAllMasks(PacketBuffer buf, Chunk chunkIn, boolean writeSkylight, int changedSectionFilter, CallbackInfoReturnable<Integer> cir){
		for (int expandedworldSectionMask : this.expandedworld_sectionMasks) {
			buf.writeShort(expandedworldSectionMask);
		}
	}

	//3. calculateChunkSize should also compute the new masks to send.
	//It is safe to modify the current ones as they are not reused.
	//The condition is the same in calculateChunkSize and extractChunkData. Only calculateChunkSize happens early enough
	@Inject(
		method = "calculateChunkSize",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/chunk/storage/ExtendedBlockStorage;getData()Lnet/minecraft/world/chunk/BlockStateContainer;"
		)
	)
	private void setFlag(
		Chunk chunkIn,
		boolean p_189556_2_,
		int p_189556_3_,
		CallbackInfoReturnable<Integer> cir,
		@Share("empty") LocalIntRef empty
	){
		empty.set(0);
	}

	@Expression("? = ? + 1")
	@Inject(
		method = "calculateChunkSize",
		at = @At(value = "MIXINEXTRAS:EXPRESSION")
	)
	private void updateMask(
		Chunk chunkIn,
		boolean p_189556_2_,
		int p_189556_3_,
		CallbackInfoReturnable<Integer> cir,
		@Share("empty") LocalIntRef empty,
		@Local(ordinal = 2) int j
	){
		this.expandedworld_sectionMasks[j/16] &= ~(empty.get() << (j & 15));
		empty.set(1);
	}
}
