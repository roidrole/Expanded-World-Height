package roidrole.expandedheight.config;

import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import roidrole.expandedheight.ExpandedHeightCoreContainer;
import roidrole.expandedheight.Utils;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

class ReaderWorldgenHeight {

	// Global values are set as the map's maximal values
	// The max volume of a chunk primer. Should be 16×16×max_height
	static final int primerVolume;
	static final int primerYBits;
	static final int primerHeight;

	static final Int2IntMap maxHeight;


	static {
		if(ExpandedHeightConfig.separateWorldgenMaxHeight) {
			ExpandedHeightCoreContainer.LOGGER.info("Reading worldgen max height configurations...");
			maxHeight = new Int2IntOpenHashMap();
			maxHeight.defaultReturnValue(ExpandedHeightConfig.defaultWorldgenMaxHeight);
			File heightFile = new File("config/expandedheight/heights_worldgen.json");
			if (!heightFile.exists()) {
				maxHeight.put(0, 512);
				maxHeight.put(-1, 128);
				ConfigManager.writeJson(
					heightFile,
					new String[]{
						"This file allows comments. These will not be regenerated if deleted, but won't harm the read if left.",
						"Here are overrides for per-dimension worldgen height.",
						"Keys correspond to the dimension id, values to the maximal height.",
						"This file doesn't do anything if separateWorldgenMaxHeight is false!"
					},
					maxHeight
				);
			} else {
				try (Reader reader = new FileReader(heightFile)) {
					JsonReader jsonReader = new JsonReader(reader);
					ConfigManager.readJson(jsonReader, maxHeight);
				} catch (JsonParseException | NumberFormatException | IllegalStateException e) {
					throw new RuntimeException("Malformed config file!", e);
				} catch (IOException e) {
					throw new RuntimeException("Error reading config, it is likely malformed", e);
				}
			}
		} else {
			ExpandedHeightCoreContainer.LOGGER.info("Using build limit as worldgen max height");
			maxHeight = ConfigManager.getBuildLimitMap();
		}
		primerHeight = Utils.getMaxValue(maxHeight);
		primerVolume = 256 * primerHeight;
		primerYBits = 32 - Integer.numberOfLeadingZeros(primerHeight - 1);
	}
}
