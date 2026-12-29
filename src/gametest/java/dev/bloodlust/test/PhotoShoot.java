package dev.bloodlust.test;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.ClickGuiScreen;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.ModuleManager;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Not a test: takes the pictures for the website, in a normal world. It is skipped unless the environment variable
 * BLOODLUST_PHOTOS is set.
 */
public final class PhotoShoot implements FabricClientGameTest {
	private ClientGameTestContext context;
	private TestSingleplayerContext world;
	/** Whether the world around the village has loaded already. */
	private boolean near;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (System.getenv("BLOODLUST_PHOTOS") == null) {
			return;
		}

		this.context = context;
		ModuleManager modules = Bloodlust.modules();
		World.resetModules();
		context.runOnClient(minecraft -> {
			minecraft.options.renderDistance().set(8);
			minecraft.getWindow().setWindowed(1600, 900); // the menus grow with the window
			minecraft.options.simulationDistance().set(6);
		});

		try (TestSingleplayerContext created = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(settings -> {
			settings.setSeed("bloodlust");
			settings.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
			settings.setAllowCommands(true);
			settings.setGenerateStructures(true);
		}).create()) {
			world = created;
			run("time set noon");
			run("weather clear 1000000");
			run("item replace entity @a weapon.mainhand with minecraft:torch");
			context.runOnClient(minecraft -> {
				modules.infoHud.fps.set(false);
				modules.infoHud.position.set(false);
			});
			BlockPos village = world.getServer().computeOnServer(server -> server.overworld()
					.findNearestMapStructure(StructureTags.VILLAGE, server.getPlayerList().getPlayers().getFirst().blockPosition(), 100, false));
			Bloodlust.LOGGER.info("[photo] village at {}", village);
			village(modules, village);
			underground(modules, village);
		} finally {
			context.runOnClient(minecraft -> minecraft.getWindow().setWindowed(854, 480));
			World.resetModules();
		}
	}

	private void village(ModuleManager modules, BlockPos village) {
		int x = village.getX(), z = village.getZ();

		int[][] sides = {{34, 34}, {-34, -34}};

		// From a little above, so that the houses don't hide each other.
		for (int i = 0; i < sides.length; i++) {
			stand(x + sides[i][0], z + sides[i][1], 9, x, z);

			if (i == 0) {
				context.getInput().pressKey(InputConstants.KEY_RSHIFT);
				context.waitForScreen(ClickGuiScreen.class);
				photo("menu");
				context.setScreen(() -> null);
			}

			run("time set midnight");
			photo("night-" + i);
			switchOn(modules.fullbright);
			photo("night-fullbright-" + i);
			switchOff(modules.fullbright);
			run("time set noon");
		}

		int[][] near = {{14, 14}, {-14, 14}, {14, -14}, {-14, -14}};

		for (int i = 0; i < near.length; i++) {
			stand(x + near[i][0], z + near[i][1], 4, x, z);
			switchOn(modules.storageFinder, modules.bedFinder, modules.infoHud);
			photo("finder-" + i);
			switchOff(modules.storageFinder, modules.bedFinder, modules.infoHud);
		}

		// Mobs around the village at night, as Mob Outlines, Name Tags, Tracers and the Radar show them.
		run("time set midnight");
		run("item replace entity @a weapon.mainhand with minecraft:diamond_sword");
		stand(x + 20, z + 20, 0, x, z);
		String[] mobs = {"zombie", "skeleton", "creeper", "spider", "zombie", "creeper"};

		for (int i = 0; i < mobs.length; i++) {
			int mobX = x + 12 - i * 5, mobZ = z + 2 + i % 3 * 5;
			run("summon minecraft:" + mobs[i] + " " + mobX + " " + (surface(mobX, mobZ)) + " " + mobZ
					+ " {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[" + (-45 + i * 10) + "f,0f]}");
		}

		photo("mobs-off");
		switchOn(modules.fullbright, modules.nameTags, modules.mobOutlines);
		photo("mobs-tags");
		switchOn(modules.radar, modules.infoHud, modules.keystrokes);
		photo("mobs-hud");
		switchOn(modules.tracers);
		photo("mobs-tracers");
		switchOff(modules.fullbright, modules.nameTags, modules.mobOutlines, modules.radar, modules.infoHud, modules.keystrokes, modules.tracers);
		run("kill @e[type=!player]");
		run("time set noon");
	}

	/** The end of a small tunnel, first as it is and then with X-Ray. */
	private void underground(ModuleManager modules, BlockPos village) {
		run("item replace entity @a weapon.mainhand with minecraft:diamond_pickaxe");
		int[][] places = {{0, -54, 0}, {120, -54, 40}, {-90, -52, 130}, {60, 14, -110}};

		for (int i = 0; i < places.length; i++) {
			int x = village.getX() + places[i][0], y = places[i][1], z = village.getZ() + places[i][2];
			run("tp @a " + x + " " + y + " " + z);
			wait(i == 0 ? 400 : 200);
			run("fill " + (x - 1) + " " + y + " " + (z - 1) + " " + (x + 1) + " " + (y + 2) + " " + (z + 6) + " minecraft:air");
			run("setblock " + (x + 1) + " " + (y + 1) + " " + (z + 4) + " minecraft:wall_torch[facing=west]");
			run("setblock " + (x - 1) + " " + (y + 1) + " " + (z + 1) + " minecraft:wall_torch[facing=east]");
			run("tp @a " + (x + 0.5) + " " + y + " " + (z + 0.5) + " 0 8");
			photo("mine-" + i);
			switchOn(modules.xray);
			photo("mine-xray-" + i);
			switchOff(modules.xray);
		}
	}

	/** Puts the player on an invisible block above the ground, looking at the middle. */
	private void stand(int x, int z, int above, int lookX, int lookZ) {
		run("tp @a " + x + " 120 " + z);
		wait(near ? 40 : 600);
		near = true;
		int y = surface(x, z) + above;
		run("setblock " + x + " " + (y - 1) + " " + z + " minecraft:barrier keep");
		run("tp @a " + (x + 0.5) + " " + y + " " + (z + 0.5) + " facing " + lookX + " " + (surface(lookX, lookZ) + 1) + " " + lookZ);
		wait(60);
	}

	private int surface(int x, int z) {
		return world.getServer().computeOnServer(server -> server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
	}

	private void run(String command) {
		world.getServer().runCommand(command);
		context.waitTicks(2);
	}

	private void switchOn(Module... modules) {
		context.runOnClient(minecraft -> {
			for (Module module : modules) {
				module.setEnabled(true);
			}
		});
	}

	private void switchOff(Module... modules) {
		context.runOnClient(minecraft -> {
			for (Module module : modules) {
				module.setEnabled(false);
			}
		});
	}

	/** The world loads and animations run on real time. Waiting for every last chunk in the distance would take minutes. */
	private void wait(int ticks) {
		for (int i = 0; i < ticks; i++) {
			context.waitTick();

			try {
				Thread.sleep(30);
			} catch (InterruptedException e) {
				throw new IllegalStateException(e);
			}
		}
	}

	private void photo(String name) {
		wait(40); // switching a module on can mean that the game draws every chunk again
		context.runOnClient(minecraft -> {
			minecraft.getToastManager().clear();
			minecraft.gui.getChat().clearMessages(true);
		});
		context.takeScreenshot(TestScreenshotOptions.of("photo-" + name).disableCounterPrefix());
	}
}
