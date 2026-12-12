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

//Access this class from ConfigManager
class ReaderBuildLimit {

	// This is common to all worlds. Use only in NetServerPlayHandler
	static final int buildLimit;
	static final Int2IntMap worldHeight;

	static {
		ExpandedHeightCoreContainer.LOGGER.info("Reading build limit configurations...");
		worldHeight = new Int2IntOpenHashMap();
		worldHeight.defaultReturnValue(ExpandedHeightConfig.defaultWorldHeight);
		File heightFile = new File("config/expandedheight/heights.json");
		if(!heightFile.exists()){
			worldHeight.put(0, 512);
			worldHeight.put(-1, 256);
			ConfigManager.writeJson(
				heightFile,
				new String[]{
					"This file allows comments. These will not be regenerated if deleted, but won't harm the read if left",
					"Here are overrides for per-dimension height.",
					"Keys correspond to the dimension id, values to the maximal height"
				},
				worldHeight
			);
		} else {
			try (Reader reader = new FileReader(heightFile)) {
				JsonReader jsonReader = new JsonReader(reader);
				ConfigManager.readJson(jsonReader, worldHeight);
			} catch (JsonParseException | NumberFormatException | IllegalStateException e) {
				throw new RuntimeException("Malformed config file!", e);
			} catch (IOException e) {
				throw new RuntimeException("Error reading config, it is likely malformed", e);
			}
		}
		buildLimit = Utils.getMaxValue(worldHeight);
	}
}
