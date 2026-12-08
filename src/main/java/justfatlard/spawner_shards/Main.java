package justfatlard.spawner_shards;

import justfatlard.pandorical.api.ItemRegistration;
import justfatlard.pandorical.api.PandoricalApi;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main implements ModInitializer {
	public static final String MOD_ID = "spawner-shards-justfatlard";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Identifier SPAWNER_SHARDS_ID = Identifier.fromNamespaceAndPath(MOD_ID, "spawner_shards");

	public static final ResourceKey<Item> SPAWNER_SHARDS_KEY = ResourceKey.create(Registries.ITEM, SPAWNER_SHARDS_ID);

	public static final Item SPAWNER_SHARDS = new Item(
		new Item.Properties().setId(SPAWNER_SHARDS_KEY)
	);

	@Override
	public void onInitialize() {
		if (PandoricalApi.isAvailable()) {
			PandoricalApi.content().registerItem(MOD_ID + ":spawner_shards", new ItemRegistration()
				.model(MOD_ID + ":item/spawner_shards"));
			PandoricalApi.content().registerModAssets(MOD_ID);
			MobHeadSpawner.claimSpawnerInteraction();
		}

		Registry.register(BuiltInRegistries.ITEM, SPAWNER_SHARDS_ID, SPAWNER_SHARDS);

		// Among the ingredients after the trial keys, the other thing a spawner gives up.
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output ->
			output.insertAfter(Items.OMINOUS_TRIAL_KEY, SPAWNER_SHARDS));

		SpawnerShardLoot.register();
		MobHeadSpawner.register();

		LOGGER.info("Loaded (server-side with Pandorical)");
	}
}
