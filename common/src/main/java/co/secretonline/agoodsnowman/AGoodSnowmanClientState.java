package co.secretonline.agoodsnowman;

import co.secretonline.agoodsnowman.wearable.SnowmanWearableManager;
import net.minecraft.util.RandomSource;

public class AGoodSnowmanClientState {
	public static final RandomSource RANDOM = RandomSource.create();
	public static final SnowmanWearableManager SNOWMAN_WEARABLE_MANAGER = new SnowmanWearableManager();
}
