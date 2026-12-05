package justfatlard.spawner_shards.gametest;

import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * A dragon spawner gives one dragon. A spawner tries its whole spawn count in a single tick, and
 * blowing the block apart did not stop the rest of that tick: every try after the first found the
 * cage gone, nothing in the way any more, and made a dragon of its own.
 *
 * <p>The spawner here tries twenty at a time, so a regression shows as many dragons rather than
 * depending on the order its random spawn spots happen to come in.
 */
public final class OneDragon implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			BlockPos origin = server.computeOnServer(s -> connection.getServerPlayer().blockPosition());
			// High in open sky: a dragon is sixteen blocks wide and eight tall, and a spawner only
			// spawns where all of that is clear.
			int x = origin.getX() + 32;
			int y = 220;
			int z = origin.getZ();
			BlockPos spawner = new BlockPos(x, y, z);

			server.runCommand("difficulty normal");
			server.runCommand("setblock %d %d %d minecraft:glass".formatted(x + 14, y - 1, z));
			server.runOnServer(s -> {
				var player = connection.getServerPlayer();
				player.setGameMode(GameType.CREATIVE);
				player.teleportTo(s.overworld(), x + 14.5, y, z + 0.5, java.util.Set.of(), 90F, 0F, true);
			});
			context.waitTicks(20);

			server.runCommand(("setblock %d %d %d minecraft:spawner{SpawnData:{entity:{id:\"minecraft:ender_dragon\"}},"
					+ "SpawnCount:20,MaxNearbyEntities:40,SpawnRange:0,RequiredPlayerRange:32,Delay:0}").formatted(x, y, z));

			boolean spent = false;
			for (int waited = 0; waited < 200 && !spent; waited += 5) {
				context.waitTicks(5);
				spent = server.computeOnServer(s -> !s.overworld().getBlockState(spawner).is(Blocks.SPAWNER));
			}
			if (!spent) throw new AssertionError("the dragon spawner never fired, so it proves nothing about how many it makes");
			context.waitTicks(10);

			int dragons = server.computeOnServer(s -> {
				var level = s.overworld();
				var found = level.getEntitiesOfClass(EnderDragon.class, new AABB(spawner).inflate(96));
				int count = found.size();
				found.forEach(Entity::discard);
				return count;
			});
			if (dragons != 1) throw new AssertionError("the dragon spawner made " + dragons + " dragons, not one");
		}
	}
}
