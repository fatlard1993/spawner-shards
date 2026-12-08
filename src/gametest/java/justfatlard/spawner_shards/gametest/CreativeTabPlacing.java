package justfatlard.spawner_shards.gametest;

import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import justfatlard.spawner_shards.Main;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

/**
 * Spawner shards sit in the Ingredients tab straight after the ominous trial key, not in a tab of
 * their own.
 */
public final class CreativeTabPlacing implements FabricClientGameTest {
	private static final String MOD_ID = "spawner-shards-justfatlard";

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, MOD_ID, session -> {
			CreativePlacing.check(session, MOD_ID)
				.after(CreativeModeTabs.INGREDIENTS, Items.OMINOUS_TRIAL_KEY, Main.SPAWNER_SHARDS)
				.verify();
		});
		System.out.println("[spawner-shards test] PASSED CreativeTabPlacing");
	}
}
