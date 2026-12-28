package resourcedefense.client;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;

public final class ZonePreviewState {
	private static final Set<BlockPos> ENABLED = new HashSet<>();

	private ZonePreviewState() {
	}

	public static void toggle(BlockPos pos) {
		BlockPos key = pos.immutable();
		if (!ENABLED.add(key)) {
			ENABLED.remove(key);
		}
	}

	public static boolean isEnabled(BlockPos pos) {
		return ENABLED.contains(pos);
	}

	public static Set<BlockPos> enabledPositions() {
		return ENABLED;
	}
}
