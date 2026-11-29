package roidrole.expandedheight;

import com.google.common.eventbus.EventBus;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.SaveHandler;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.versioning.DependencyParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import roidrole.expandedheight.config.ConfigManager;
import roidrole.expandedheight.config.ExpandedHeightConfig;

import java.util.*;

public class ExpandedHeightCoreContainer extends DummyModContainer implements WorldAccessContainer {

	public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_ID);

	public static final String dependencies = "required:configanytime;required:mixinbooter@[10.7,)";

	public ExpandedHeightCoreContainer() {
		super(new ModMetadata());
		ModMetadata meta = this.getMetadata();
		meta.modId = Tags.MOD_ID + "core";
		meta.name = Tags.MOD_NAME + " Core";
		meta.version = Tags.VERSION;
		DependencyParser dependencyParser = new DependencyParser(Tags.MOD_ID, FMLCommonHandler.instance().getSide());
		DependencyParser.DependencyInfo info = dependencyParser.parseDependencies(dependencies);
		meta.dependencies = info.dependencies;
		meta.dependants = info.dependants;
		meta.authorList = Collections.singletonList("roidrole");
		meta.credits = "__sayys";
		meta.description = "Higher Worlds";
		meta.logoFile = "/logo.png";
	}

	@Override
	public boolean registerBus(EventBus bus, LoadController controller) {
		return true;
	}

	@Override
	public NBTTagCompound getDataForWriting(SaveHandler handler, WorldInfo info) {
		NBTTagCompound tag = new NBTTagCompound();
		int[] heights = new int[ConfigManager.worldHeight.size() * 2 + 1];
		int index = 0;
		heights[index++] = ExpandedHeightConfig.defaultWorldHeight;
		for (Int2IntMap.Entry entry : ConfigManager.worldHeight.int2IntEntrySet()) {
			heights[index++] = entry.getIntKey();
			heights[index++] = entry.getIntValue();
		}
		tag.setIntArray("heights", heights);
		return tag;
	}

	@Override
	public void readData(SaveHandler handler, WorldInfo info, Map<String, NBTBase> propertyMap, NBTTagCompound tag) {
		int[] heights = tag.getIntArray("heights");
		if(heights.length == 0){
			//Assume the mod was just added
			return;
		}
		List<String> dimensionMessages = new ArrayList<>();
		if(ExpandedHeightConfig.defaultWorldHeight < heights[0]){
			dimensionMessages.add(String.format("Default: %s -> %s", heights[0], ExpandedHeightConfig.defaultWorldHeight));
		}
		for (int i = 1; i < heights.length;) {
			if(ConfigManager.worldHeight.get(heights[i++]) < heights[i++]){
				int dimId = heights[i - 2];
				dimensionMessages.add(String.format("Dimension %s: %s -> %s", dimId, heights[i - 1], ConfigManager.worldHeight.get(dimId)));
			}
		}
		if(dimensionMessages.isEmpty()){
			return;
		}
		dimensionMessages.addAll(0, Arrays.asList(
			Tags.MOD_NAME + " saved this save with higher build limits.\n",
			dimensionMessages.size() + " dimensions were saved with a higher build limit.",
			"If you continue all blocks higher than new build limits will be removed.",
			"Making a backup is recommended.\n",
			"Relevant dimensions:"
		));

		if (!StartupQuery.confirm(String.join("\n", dimensionMessages))) {
			StartupQuery.abort();
		}
	}
}
