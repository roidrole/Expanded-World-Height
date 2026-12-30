package roidrole.expandedheight;

import net.minecraftforge.fml.common.Mod;
import zone.rong.mixinbooter.Context;
import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.Arrays;
import java.util.List;

@Mod(
	modid = Tags.MOD_ID,
	name = Tags.MOD_NAME,
	version = Tags.VERSION,
	dependencies = ExpandedHeightCoreContainer.dependencies
)
public class ExpandedHeightMod implements ILateMixinLoader {
	@Override
	public List<String> getMixinConfigs() {
		return Arrays.asList(
			"mixins.expandedheight.bettercaves.json",
			"mixins.expandedheight.biomesoplenty.json",
			"mixins.expandedheight.biometweaker.json",
			"mixins.expandedheight.cavegenerator.json",
			"mixins.expandedheight.cofhworld.json",
			"mixins.expandedheight.celeritas.json",
			"mixins.expandedheight.dimensionalcontrol.json",
			"mixins.expandedheight.distanthorizons.json",
			"mixins.expandedheight.fbp.json",
			"mixins.expandedheight.lostcities.json",
			"mixins.expandedheight.nothirium.json",
			"mixins.expandedheight.rltweaker.json",
			"mixins.expandedheight.rtg.json",
			"mixins.expandedheight.tfc.json"
		);
	}

	@Override
	public boolean shouldMixinConfigQueue(Context context) {
		String mixinConfig = context.mixinConfig();
		String modid = mixinConfig.substring("mixins.expandedheight.".length(), mixinConfig.length() - ".json".length());
		return context.isModPresent(modid);
	}
}
