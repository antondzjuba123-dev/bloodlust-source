package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.gui.ClickGuiScreen;
import dev.bloodlust.module.ModuleManager;
import java.util.List;
import java.util.Properties;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.entity.monster.zombie.Husk;

/** Joins a real dedicated server and makes sure that every module runs there too. */
public final class ServerTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		World.resetModules();
		ModuleManager modules = Bloodlust.modules();
		Properties properties = new Properties();
		properties.setProperty("server-ip", "127.0.0.1");
		properties.setProperty("gamemode", "survival");
		properties.setProperty("allow-flight", "true");

		try (var server = context.worldBuilder().createServer(properties); var connection = server.connect()) {
			connection.getClientWorld().waitForChunksRender();
			server.runCommand("tp @a 0.5 " + GROUND + " 0.5 0 0");
			server.runCommand("summon husk 0.5 " + GROUND + " 3 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
			context.waitTicks(10);
			context.runOnClient(minecraft -> modules.all().forEach(module -> module.setEnabled(true)));
			context.waitTicks(40);

			List<String> idle = context.computeOnClient(minecraft -> World.idleModules(modules));
			check(idle.isEmpty(), "Every module is active on a server, but not " + idle);
			// Server Switcher opens the server list when it is switched on, which would stop the menu key from working later.
			context.runOnClient(minecraft -> minecraft.setScreen(null));
			check(context.computeOnClient(minecraft -> minecraft.player.blockInteractionRange() == 7
					&& minecraft.player.maxUpStep() == 1.0F), "Reach and Step work on a server");
			check(context.computeOnClient(minecraft -> modules.freecam.isEnabled()), "Freecam stays on on a server");
			check(context.computeOnClient(minecraft -> modules.autoTarget.target() instanceof Husk),
					"Auto Target finds the husk on a server");
			double huskHealth = server.computeOnServer(running -> {
				for (var entity : running.overworld().getAllEntities()) {
					if (entity instanceof Husk husk && husk.isAlive()) {
						return (double) husk.getHealth();
					}
				}

				return 0.0;
			});
			check(huskHealth < 20, "Kill Aura hits the husk in reach on a server");

			context.getInput().pressKey(InputConstants.KEY_RSHIFT);
			context.waitForScreen(ClickGuiScreen.class);
			context.waitTicks(20);
			context.takeScreenshot("menu-on-server");
			context.setScreen(() -> null);
		} finally {
			World.resetModules();
		}
	}
}
