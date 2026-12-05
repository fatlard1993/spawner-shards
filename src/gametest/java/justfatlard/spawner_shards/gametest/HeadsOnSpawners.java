package justfatlard.spawner_shards.gametest;

import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Where a mob head sets a spawner and where it does not. On a spawner, in survival, the head is
 * taken and the spawner set. On a trial spawner it is only a head, and is put down on top as one:
 * a dragon head there would have made a trial spawner of dragons that nothing ever spends. In
 * adventure mode it does nothing at all, as a spawn egg does nothing there.
 */
public final class HeadsOnSpawners implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			BlockPos origin = server.computeOnServer(s -> connection.getServerPlayer().blockPosition());
			int x = origin.getX() + 8;
			int y = 120;
			int z = origin.getZ();

			// Peaceful, so a spawner set to zombies stays quiet while it is looked at.
			server.runCommand("difficulty peaceful");
			server.runCommand("fill %d %d %d %d %d %d minecraft:smooth_stone".formatted(x - 2, y - 1, z - 2, x + 6, y - 1, z + 8));
			server.runCommand("fill %d %d %d %d %d %d minecraft:air".formatted(x - 2, y, z - 2, x + 6, y + 3, z + 8));
			server.runOnServer(s -> connection.getServerPlayer()
					.teleportTo(s.overworld(), x + 4.5, y, z + 0.5, java.util.Set.of(), 90F, 0F, true));
			context.waitTicks(5);

			// The control: without it the two refusals below pass on a mod that never runs at all.
			BlockPos spawner = new BlockPos(x, y, z);
			server.runCommand("setblock %d %d %d minecraft:spawner".formatted(x, y, z));
			click(context, server, connection, spawner, GameType.SURVIVAL);
			expect(server.computeOnServer(s -> {
				int left = connection.getServerPlayer().getMainHandItem().getCount();
				if (left != 1) return "a zombie head on a spawner in survival left " + left + " of 2 in hand, not 1";
				if (!s.overworld().getBlockState(spawner.above()).isAir()) return "a zombie head on a spawner was put down as a block, not fed to it";
				return "";
			}));

			BlockPos trial = new BlockPos(x, y, z + 3);
			server.runCommand("setblock %d %d %d minecraft:trial_spawner".formatted(trial.getX(), trial.getY(), trial.getZ()));
			click(context, server, connection, trial, GameType.SURVIVAL);
			expect(server.computeOnServer(s -> s.overworld().getBlockState(trial.above()).is(Blocks.ZOMBIE_HEAD)
					? "" : "a zombie head on a trial spawner was taken as a spawner setting, not put down on top as a head"));

			BlockPos guarded = new BlockPos(x, y, z + 6);
			server.runCommand("setblock %d %d %d minecraft:spawner".formatted(guarded.getX(), guarded.getY(), guarded.getZ()));
			click(context, server, connection, guarded, GameType.ADVENTURE);
			expect(server.computeOnServer(s -> {
				int left = connection.getServerPlayer().getMainHandItem().getCount();
				return left == 2 ? "" : "a zombie head on a spawner in adventure mode was taken (" + left + " of 2 left)";
			}));

			server.runOnServer(s -> connection.getServerPlayer().setGameMode(GameType.CREATIVE));
		}
	}

	/** Two zombie heads in hand, in {@code mode}, and a right-click on the top of {@code at}. */
	private static void click(ClientGameTestContext context, TestServerContext server, TestServerConnection connection,
			BlockPos at, GameType mode) {
		server.runOnServer(s -> {
			ServerPlayer player = connection.getServerPlayer();
			player.setGameMode(mode);
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ZOMBIE_HEAD, 2));
			player.gameMode.useItemOn(player, s.overworld(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
					new BlockHitResult(Vec3.upFromBottomCenterOf(at, 1.0), Direction.UP, at, false));
		});
		context.waitTicks(5);
	}

	private static void expect(String complaint) {
		if (!complaint.isEmpty()) throw new AssertionError(complaint);
	}
}
