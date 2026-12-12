package roidrole.expandedheight.mixins.minecraft;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.block.state.IBlockState;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.network.play.server.SPacketMultiBlockChange;
import net.minecraft.server.management.PlayerChunkMap;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import roidrole.expandedheight.injected.AddSPacketChunkData;
import roidrole.expandedheight.injected.AddSPacketMultiBlockChange;

import javax.annotation.Nullable;
import java.util.Arrays;

@Mixin(PlayerChunkMapEntry.class)
public abstract class MixinPlayerChunkMapEntry {
	//So,
	//This class send three separate packets depending on circumstances
	//SPacketBlockChange sends a single block, I can just ModifyVariable the y value to use expandedheight_arrayIndex.
	//SPacketChunkData, which has a filter being a bit mask of section → 512 limit when extending to 0xFFFFFFFF
	//   To bypass this 512 limit, we store the sections in the packet itself, with a bool at the head of sections
	//SPacketMultiBlockChange, sending the changed block array directly. This one I can send multiple of.

	//Shadowed fields and methods
	@Shadow
	@Final
	private PlayerChunkMap playerChunkMap;

	@Shadow
	private short[] changedBlocks;

	@Shadow
	private int changedSectionFilter;

	@Shadow
	private int changes;
	@Shadow
	@Nullable
	private Chunk chunk;

	@Shadow
	public abstract void sendPacket(Packet<?> packetIn);

	@Shadow
	protected abstract void sendBlockEntity(@Nullable TileEntity be);

	//At minimum, changedBlock needs to become a short[][] as the current system hardcodes 8 bits for y.
	@Unique
	private short[][] expandedheight_changedBlock;
	@Unique
	private int[] expandedheight_changedSectionFilter;
	@Unique
	private int[] expandedheight_changes;

	//The last height to have changed
	//Used to know which y index changed in single block packets
	@Unique
	private int expandedheight_arrayIndex = 0;

	//To populate the field
	@Inject(
		method = "<init>",
		at = @At("TAIL")
	)
	private void setChangedBlockArray(PlayerChunkMap mapIn, int chunkX, int chunkZ, CallbackInfo ci){
		int arrayLength = mapIn.getWorldServer().getHeight()/256;
		this.expandedheight_changedBlock = new short[arrayLength][64];
		this.expandedheight_changedSectionFilter = new int[arrayLength];
		this.expandedheight_changes = new int[arrayLength];
	}

	//Note: after blockChanged, it is guaranteed that changedBlocks is correct ⇒ single block packet need not be reworked
	@WrapMethod(
		method = "blockChanged"
	)
	private void wrapBlockChanged(int x, int y, int z, Operation<Void> original){
		int arrayIndex = y/256;
		this.expandedheight_arrayIndex = arrayIndex;
		int globalChanges = this.changes;
		int oldChanges = this.expandedheight_changes[arrayIndex];

		this.changedSectionFilter = this.expandedheight_changedSectionFilter[arrayIndex];
		this.changedBlocks = this.expandedheight_changedBlock[arrayIndex];
		//We have to modify changes because it's used to increase changedBlocks length
		this.changes = this.expandedheight_changes[arrayIndex];
		original.call(x, y & 255, z);
		this.expandedheight_changedBlock[arrayIndex] = this.changedBlocks;
		this.expandedheight_changedSectionFilter[arrayIndex] = this.changedSectionFilter;
		this.expandedheight_changes[arrayIndex] = this.changes;
		//Because changes is sometimes not incremented, we need to detect incrementation
		this.changes = globalChanges + this.changes - oldChanges;
	}

	//----- Single block packet -----
	//Use the stored array index to get back the original y value
	@ModifyArg(
		method = "update",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/util/math/BlockPos;<init>(III)V",
			ordinal = 0
		),
		index = 1
	)
	private int setHeightOfChangedBlockPos(int y){
		return y | this.expandedheight_arrayIndex * 256;
	}

	//----- Full chunk packet -----
	//It uses a int mask where each bit represents a section. Max of 512 here.
	//It also bundles the TE data in the same packet, which explodes the size, as per forge's to-do.
	//Since we're already bundling twice the block data, with potentially more TEs, we decouple TE data from chunk packet.
	//This also has the advantage of making the constructor's mask practically useless

	@Inject(
		method = "update",
		at = @At(
			value = "NEW",
			target = "(Lnet/minecraft/world/chunk/Chunk;I)Lnet/minecraft/network/play/server/SPacketChunkData;"
		)
	)
	private void sendTESeparately(CallbackInfo ci){
		for (int i = 0; i < expandedheight_changes.length; i++) {
			expandedHeight_sendTEData(i);
		}
	}
	//Instead of carrying a separate bit mask, we can write in the packet itself when it's not used
	@Redirect(
		method = "update",
		at = @At(
			value = "NEW",
			target = "(Lnet/minecraft/world/chunk/Chunk;I)Lnet/minecraft/network/play/server/SPacketChunkData;"
		)
	)
	private SPacketChunkData createChunkDataWithoutTE(Chunk chunkIn, int changedSectionFilter){
		SPacketChunkData packet = new SPacketChunkData();
		((AddSPacketChunkData)packet).expandedheight_createPacket(chunkIn, false, this.expandedheight_changedSectionFilter);
		return packet;
	}

	//----- Multi block packet -----
	//Ugly, but the alternative would be to rework everything to use int.
	//Ideally, this would have been replaced by wrapping around sendPacket and the constructor, but here we are
	@Inject(
		method = "update",
		at = @At(
			value = "NEW",
			target = "(I[SLnet/minecraft/world/chunk/Chunk;)Lnet/minecraft/network/play/server/SPacketMultiBlockChange;"
		),
		cancellable = true
	)
	private void sendMultiplePackets(CallbackInfo ci){
		Chunk chunk = this.chunk;
		SPacketMultiBlockChange packet = new SPacketMultiBlockChange();
		((AccSPacketMultiblockChange)packet).setChunkPos(chunk.getPos());
		for (int i = 0; i < expandedheight_changes.length; i++) {
			int changes = this.expandedheight_changes[i];
			if(changes == 0){
				continue;
			}
			expandedHeight_sendTEData(i);
			short[] changedBlock = this.expandedheight_changedBlock[i];

			//Can't call constructor because it calls BlockUpdateData#getPos before we set vertical index
			((AddSPacketMultiBlockChange)packet).setExpandedheight_verticalIndex(i);
			SPacketMultiBlockChange.BlockUpdateData[] changedBlocksData = new SPacketMultiBlockChange.BlockUpdateData[changes];
			for (int j = 0; j < changes; ++j) {
				//Would have rather WrapOperation it, but here we are...
				short offset = changedBlock[j];
				int x = offset >> 12 & 15;
				int y = offset & 255 | i * 256;
				int z = offset >> 8 & 15;
				IBlockState state = chunk.getBlockState(x, y, z);
				changedBlocksData[j] = packet.new BlockUpdateData(changedBlock[j], state);
			}
			((AccSPacketMultiblockChange)packet).setChangedBlocks(changedBlocksData);
			this.sendPacket(packet);
		}
		this.changes = 0;
		this.changedSectionFilter = 0;
		this.cleaupChanges(null);
		ci.cancel();
	}


	//----- Cleanup -----
	@Inject(
		method = "update",
		at = @At("RETURN")
	)
	private void cleaupChanges(CallbackInfo ci){
		Arrays.fill(expandedheight_changes, 0);
		Arrays.fill(expandedheight_changedSectionFilter, 0);
	}

	//----- Helper functions -----
	@Unique
	private void expandedHeight_sendTEData(int verticalIndex){
		short[] changedBlock = this.expandedheight_changedBlock[verticalIndex];
		for (short offset : changedBlock) {
			//Would have rather WrapOperation it, but here we are...
			int x = offset >> 12 & 15;
			int y = offset & 255 | verticalIndex * 256;
			int z = offset >> 8 & 15;
			IBlockState state = chunk.getBlockState(x, y, z);
			if (state.getBlock().hasTileEntity(state)) {
				BlockPos pos = new BlockPos(x, y, z);
				this.sendBlockEntity(this.playerChunkMap.getWorldServer().getTileEntity(pos));
			}
		}
	}
}
