package resourcedefense.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import resourcedefense.node.NodeLookup;

public final class NodeProximityParticles {
	private static final int SEARCH_RADIUS = 5;
	private static final int RESCAN_INTERVAL = 10;

	private static final List<NodeLookup.FoundNode> CACHED = new ArrayList<>();
	private static int scanCooldown;

	private NodeProximityParticles() {
	}

	public static void register() {
		ClientTickEvents.END_WORLD_TICK.register(NodeProximityParticles::tick);
	}

	private static void tick(ClientLevel level) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;
		if (player == null) {
			CACHED.clear();
			return;
		}

		if (scanCooldown <= 0) {
			rescan(level, player);
			scanCooldown = RESCAN_INTERVAL;
		} else {
			scanCooldown--;
		}

		double feetY = player.getY();
		double headY = feetY + player.getBbHeight();
		for (NodeLookup.FoundNode node : CACHED) {
			if (NodeLookup.hasExtractorInColumn(level, node.pos().getX(), node.pos().getZ())) {
				continue;
			}
			for (int i = 0; i < 4; i++) {
				double particleY = feetY + level.random.nextDouble() * (headY - feetY);
				level.addParticle(
					ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, node.type().particleColor()),
					node.pos().getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.25,
					particleY,
					node.pos().getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.25,
					0.0,
					0.02,
					0.0
				);
			}
		}
	}

	private static void rescan(ClientLevel level, Player player) {
		CACHED.clear();
		CACHED.addAll(NodeLookup.findNodesNear(level, player.getX(), player.getZ(), SEARCH_RADIUS));
	}
}
