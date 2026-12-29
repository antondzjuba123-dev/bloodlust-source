package dev.bloodlust.test;

import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.ConfigStore;
import dev.bloodlust.gui.ClickGuiScreen;
import dev.bloodlust.gui.MenuWindow;
import dev.bloodlust.gui.PanelLayout;
import dev.bloodlust.gui.render.Palette;
import dev.bloodlust.hud.HudLayout;
import dev.bloodlust.hud.HudPanel;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.ModuleManager;
import dev.bloodlust.module.combat.TargetKind;
import dev.bloodlust.module.combat.TargetPriority;
import dev.bloodlust.module.world.OreGroup;
import dev.bloodlust.waypoint.Waypoint;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

public final class MenuTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		// The title screen has the icon, name and version in the top left corner, and no big logo or splash text.
		context.setScreen(() -> new net.minecraft.client.gui.screens.TitleScreen());
		context.waitTicks(20);
		context.takeScreenshot("title-screen");
		context.setScreen(() -> null);

		try (World world = new World(context)) {
			ModuleManager modules = world.modules;
			check(context.computeOnClient(minecraft -> minecraft.getResourceManager()
					.getResource(Bloodlust.id("font/medium.ttf")).isPresent()), "The game loaded the fonts inside the mod");
			world.input.pressKey(InputConstants.KEY_RSHIFT);
			context.waitForScreen(ClickGuiScreen.class);
			world.settle();
			check(find(context, "kill_aura:card") != null, "The menu opens on the window with all modules");
			context.takeScreenshot("menu-all");

			click(context, world, "view:panels");
			world.settle();
			check(Bloodlust.appearance().floatingPanels.get(), "Changing to the panels is remembered");
			context.takeScreenshot("menu-panels");
			testPanels(context, world);
			click(context, world, "view:window");
			world.settle();
			check(!Bloodlust.appearance().floatingPanels.get(), "Changing back to the window is remembered too");

			click(context, world, "tab:ACTIVE");
			click(context, world, "tab:COMBAT");
			world.settle();
			context.takeScreenshot("menu-combat");

			click(context, world, "kill_aura:toggle");
			check(modules.killAura.isEnabled(), "Clicking the switch turns Kill Aura on");
			click(context, world, "kill_aura:card");
			check(!modules.killAura.isEnabled(), "Clicking anywhere on the tile switches it as well");
			click(context, world, "kill_aura:card");
			check(modules.killAura.isEnabled(), "A second click switches it back on");
			world.settle();
			context.takeScreenshot("menu-kill-aura-on");
			click(context, world, "kill_aura:favourite");
			check(modules.killAura.isFavourite(), "The star makes a module a favourite");
			click(context, world, "kill_aura:favourite");
			check(!modules.killAura.isFavourite(), "A second click on the star takes it off again");
			click(context, world, "kill_aura:settings");
			world.settle();
			check(find(context, "page:back") != null && find(context, "fly:card") == null, "The gear opens the module's own page");
			context.takeScreenshot("menu-kill-aura-page");

			reveal(context, world, "kill_aura.range");
			click(context, world, "kill_aura.range");
			checkBetween(modules.killAura.range.get(), 3.4, 3.6, "Range after clicking the middle of the slider");
			reveal(context, world, "kill_aura.priority.weakest");
			click(context, world, "kill_aura.priority.weakest");
			check(modules.killAura.priority.get() == TargetPriority.WEAKEST, "Clicking a chip changes the priority");
			reveal(context, world, "kill_aura.targets.neutral");
			click(context, world, "kill_aura.targets.neutral");
			check(modules.killAura.rules.kinds.isSelected(TargetKind.NEUTRAL)
					&& modules.killAura.rules.kinds.isSelected(TargetKind.HOSTILE), "Target chips can be combined");
			click(context, world, "page:reset");
			check(modules.killAura.range.get() != 3.5 && modules.killAura.priority.get() == TargetPriority.NEAREST
					&& !modules.killAura.rules.kinds.isSelected(TargetKind.NEUTRAL), "Reset puts every setting back");
			reveal(context, world, "kill_aura.priority.weakest");
			click(context, world, "kill_aura.priority.weakest");
			reveal(context, world, "kill_aura.targets.neutral");
			click(context, world, "kill_aura.targets.neutral");
			reveal(context, world, "kill_aura.range");
			drag(context, world, "kill_aura.range", 4000);
			checkBetween(modules.killAura.range.get(), 6, 6, "Range after dragging past the right end");
			reveal(context, world, "kill_aura.spare_named");
			world.settle();
			context.takeScreenshot("menu-page-scrolled");
			click(context, world, "kill_aura.spare_named");
			check(!modules.killAura.rules.spareNamed.get(), "Clicking a setting switch flips it");
			world.input.pressKey(InputConstants.KEY_ESCAPE);
			world.settle();
			check(find(context, "kill_aura:card") != null, "Escape goes back from the page to the tiles");

			click(context, world, "tab:MOVEMENT");
			world.settle();
			context.takeScreenshot("menu-movement");
			rightClick(context, world, "speed:card");
			world.settle();
			check(find(context, "page:back") != null, "A right click opens the page as well");
			reveal(context, world, "speed:key");
			click(context, world, "speed:key");
			context.takeScreenshot("menu-press-a-key");
			world.input.pressKey(InputConstants.KEY_H);
			check(modules.speed.key() == InputConstants.KEY_H, "Pressing a key binds it");
			click(context, world, "page:back");
			world.settle();
			check(find(context, "speed:card") != null, "The arrow goes back to the tiles");
			click(context, world, "tab:PLAYER");
			world.settle();
			context.takeScreenshot("menu-player");

			click(context, world, "tab:WORLD");
			click(context, world, "xray:settings");
			world.settle();
			context.takeScreenshot("menu-world");
			reveal(context, world, "xray.groups.water");
			click(context, world, "xray.groups.water");
			check(modules.xray.groups.isSelected(OreGroup.WATER), "Chips on a later line can be clicked too");
			click(context, world, "tab:WORLD");
			world.settle();
			check(find(context, "xray:card") != null, "Clicking the page in the sidebar goes back to the tiles");

			click(context, world, "tab:VISUALS");
			world.settle();
			context.takeScreenshot("menu-visuals");
			reveal(context, world, "trajectories:settings");
			click(context, world, "trajectories:settings");
			world.settle();
			check(find(context, "trajectories:key") != null, "A module without settings has a page with its key");
			context.takeScreenshot("menu-page-no-settings");
			world.input.typeChars("fly");
			world.settle();
			check(find(context, "page:back") == null && find(context, "fly:card") != null,
					"Typing on a module's page starts a search");
			world.input.pressKey(InputConstants.KEY_ESCAPE);
			world.settle();

			testPages(context, world);

			world.input.typeChars("targ");
			world.settle();
			context.takeScreenshot("menu-search");
			check(find(context, "auto_target:toggle") != null, "Searching finds Auto Target");
			check(find(context, "fly:toggle") == null, "Searching hides modules that do not match");
			world.input.typeChars("xyz");
			world.settle();
			context.takeScreenshot("menu-search-empty");
			world.input.pressKey(InputConstants.KEY_ESCAPE);
			check(context.computeOnClient(minecraft -> minecraft.screen instanceof ClickGuiScreen),
					"The first Escape only clears the search");

			click(context, world, "tab:WORLD");
			world.input.resizeWindow(1920, 1080);
			world.settle();
			context.takeScreenshot("menu-1080p");
			world.input.resizeWindow(3840, 2160);
			click(context, world, "tab:COMBAT");
			world.settle();
			context.takeScreenshot("menu-4k");

			testUpgrades(context, world);

			world.input.pressKey(InputConstants.KEY_RSHIFT);
			check(context.computeOnClient(minecraft -> minecraft.screen == null), "Right Shift closes the menu");
			context.runOnClient(minecraft -> modules.killAura.setEnabled(false));
			world.input.pressKey(InputConstants.KEY_H);
			context.waitTicks(2);
			check(context.computeOnClient(minecraft -> modules.speed.isActive()), "The new key switches Speed on");

			checkConfig(context, modules);
			context.runOnClient(minecraft -> {
				modules.speed.setKey(Module.NO_KEY);
				Bloodlust.saveConfig();
			});
			context.waitTicks(5);
		}
	}

	/** The floating category panels the menu opens on. Leaves Kill Aura off and every panel where it started. */
	private static void testPanels(ClientGameTestContext context, World world) {
		ModuleManager modules = world.modules;
		PanelLayout layout = Bloodlust.panelLayout();

		for (Category category : Category.values()) {
			check(find(context, "panel:" + category.name() + ":header") != null, "There is a panel for " + category);
		}

		click(context, world, "kill_aura:card");
		check(modules.killAura.isEnabled(), "A left click on a module in a panel switches it on");
		world.settle();
		context.takeScreenshot("menu-panels-kill-aura-on");
		click(context, world, "kill_aura:card");
		check(!modules.killAura.isEnabled(), "A second left click switches it off again");

		rightClick(context, world, "kill_aura:card");
		world.settle();
		context.takeScreenshot("menu-panels-settings");
		click(context, world, "kill_aura.range");
		checkBetween(modules.killAura.range.get(), 3.2, 3.8, "Range after clicking the middle of the slider in a panel");
		modules.killAura.range.reset();
		rightClick(context, world, "kill_aura:card");
		world.settle();
		check(find(context, "kill_aura.range") == null, "A second right click folds the settings away");

		double[] before = find(context, "panel:COMBAT:header");
		drag(context, world, "panel:COMBAT:header", 120);
		double[] after = find(context, "panel:COMBAT:header");
		check(after != null && after[0] > before[0] + 60, "Dragging a header moves the panel");
		world.settle();
		context.takeScreenshot("menu-panels-moved");
		context.runOnClient(minecraft -> layout.reset());
		world.settle();

		check(!layout.isRolledUp(Category.COMBAT), "Panels start unrolled");
		click(context, world, "panel:COMBAT:header");
		check(layout.isRolledUp(Category.COMBAT), "Clicking a header rolls the panel up");
		world.settle();
		context.takeScreenshot("menu-panels-rolled-up");
		click(context, world, "panel:COMBAT:header");
		check(!layout.isRolledUp(Category.COMBAT), "Clicking it again unrolls it");

		world.input.typeChars("targ");
		world.settle();
		context.takeScreenshot("menu-panels-search");
		check(find(context, "auto_target:card") != null, "Searching shows Auto Target in the results panel");
		check(find(context, "fly:card") == null, "Searching hides modules that do not match");
		world.input.pressKey(InputConstants.KEY_ESCAPE);
		check(context.computeOnClient(minecraft -> minecraft.screen instanceof ClickGuiScreen),
				"The first Escape only clears the search");
		check(find(context, "fly:card") != null, "Clearing the search brings the panels back");
	}

	/** Right-click shortcuts, sorting, the movable window and the opacity of panels. */
	private static void testUpgrades(ClientGameTestContext context, World world) {
		ModuleManager modules = world.modules;

		// Called on the Combat page with Kill Aura on, which the pages test has left behind.
		check(modules.killAura.isEnabled(), "Kill Aura is on before the right-click tests");
		check(!modules.killAura.rules.spareNamed.get(), "Spare named mobs was switched off by the earlier test");
		reveal(context, world, "kill_aura:card");
		rightClick(context, world, "kill_aura:card");
		check(modules.killAura.isEnabled(), "Right-clicking a tile does not switch the module");
		reveal(context, world, "kill_aura.spare_named");
		rightClick(context, world, "kill_aura.spare_named");
		check(modules.killAura.rules.spareNamed.get(), "Right-clicking a switch puts back its default");
		reveal(context, world, "kill_aura.priority.weakest");
		rightClick(context, world, "kill_aura.priority.weakest");
		check(modules.killAura.priority.get() == TargetPriority.NEAREST, "Right-clicking a chip puts back the default");
		click(context, world, "page:back");

		reveal(context, world, "order:sort");
		click(context, world, "order:sort");
		world.settle();
		context.takeScreenshot("menu-sorted");
		click(context, world, "order:sort");
		click(context, world, "order:sort");
		check(find(context, "order:sort") != null, "The sort button cycles back to the default order");

		// The window never leaves the screen, whatever is asked of it or was saved.
		MenuWindow menu = Bloodlust.menuWindow();
		MenuWindow.Frame usual = menu.frame(860, 480);
		check(usual.width() == 720 && usual.height() == 420 && usual.x() == 70 && usual.y() == 30,
				"The menu is in the middle at its usual size, not " + usual);
		menu.place(new MenuWindow.Frame(5000, 5000, 2000, 2000), 860, 480);
		MenuWindow.Frame big = menu.frame(860, 480);
		check(big.x() >= 6 && big.y() >= 6 && big.x() + big.width() <= 854 && big.y() + big.height() <= 474,
				"A menu that is too big and too far away is kept on the screen, not " + big);
		menu.place(new MenuWindow.Frame(0, 0, 100, 100), 860, 480);
		MenuWindow.Frame small = menu.frame(860, 480);
		check(small.width() >= 460 && small.height() >= 300 && small.x() == 6 && small.y() == 6,
				"A menu cannot be made too small, and stays at the edge it was dragged to, not " + small);
		menu.reset();
		check(menu.frame(860, 480).equals(usual), "Resetting puts the menu back in the middle");

		HudLayout layout = Bloodlust.hudLayout();
		check(layout.opacity(HudPanel.WATERMARK) == 100, "Panels start fully opaque");
		layout.changeOpacity(HudPanel.WATERMARK, -3);
		check(layout.opacity(HudPanel.WATERMARK) == 85, "Three steps down is 85%, not " + layout.opacity(HudPanel.WATERMARK));
		layout.changeOpacity(HudPanel.WATERMARK, -50);
		check(layout.opacity(HudPanel.WATERMARK) == 20, "Panels never get fainter than 20%");
		layout.reset(HudPanel.WATERMARK);
		check(layout.opacity(HudPanel.WATERMARK) == 100, "Resetting a panel puts its opacity back too");

		// The config test further down expects the changes the first part of this test made.
		context.runOnClient(minecraft -> {
			modules.killAura.priority.set(TargetPriority.WEAKEST);
			modules.killAura.rules.spareNamed.set(false);
		});
	}

	/** The pages below the categories. */
	private static void testPages(ClientGameTestContext context, World world) {
		ModuleManager modules = world.modules;
		click(context, world, "tab:WAYPOINTS");
		world.settle();
		context.takeScreenshot("menu-waypoints-empty");
		world.input.typeChars("Home base");
		world.settle();
		context.takeScreenshot("menu-waypoints-typing");
		world.input.pressKey(InputConstants.KEY_RETURN);
		click(context, world, "waypoint:add");
		world.settle();
		check(waypoints(context).equals(List.of("Waypoint 2", "Home base")), "Enter and the button both add a waypoint");
		check(modules.waypoints.isEnabled(), "Adding a waypoint switches Waypoints on");
		click(context, world, "waypoint:0:show");
		check(!context.computeOnClient(minecraft -> Bloodlust.waypoints().here().getFirst().visible()),
				"The eye hides a waypoint");
		world.settle();
		context.takeScreenshot("menu-waypoints");
		click(context, world, "waypoint:0:delete");
		check(waypoints(context).equals(List.of("Home base")), "The bin deletes the waypoint it belongs to");
		click(context, world, "waypoint:0:delete");

		click(context, world, "tab:APPEARANCE");
		world.settle();
		context.takeScreenshot("menu-appearance");
		click(context, world, "appearance.palette.ember");
		world.settle();
		check(Bloodlust.appearance().palette.get() == Palette.EMBER, "Clicking a swatch changes the accent colour");
		context.takeScreenshot("menu-appearance-ember");

		click(context, world, "tab:ACTIVE");
		world.settle();
		context.takeScreenshot("menu-active-ember");
		click(context, world, "active:all_off");
		check(context.computeOnClient(minecraft -> modules.enabled().isEmpty()), "Switch all off does what it says");
		click(context, world, "kill_aura:toggle");
		check(modules.killAura.isEnabled(), "Modules stay on the page, so that one can go back on");
		context.runOnClient(minecraft -> Bloodlust.appearance().palette.reset());
	}

	private static List<String> waypoints(ClientGameTestContext context) {
		return context.computeOnClient(minecraft -> Bloodlust.waypoints().here().stream().map(Waypoint::name).toList());
	}

	private static void checkConfig(ClientGameTestContext context, ModuleManager modules) {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("bloodlust.json");
		Path copy = file.resolveSibling("bloodlust-test-copy.json");

		try {
			JsonObject saved = JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonObject("modules");
			check(saved.getAsJsonObject("speed").get("enabled").getAsBoolean(), "The config file has Speed switched on");
			check(saved.getAsJsonObject("speed").get("key").getAsInt() == InputConstants.KEY_H,
					"The config file has the new key");
			Files.copy(file, copy, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

			context.runOnClient(minecraft -> {
				World.resetModules();
				modules.speed.setKey(Module.NO_KEY);
				new ConfigStore(copy, modules.all(), Map.of("appearance", Bloodlust.appearance().all())).load();
			});
			check(modules.speed.isEnabled() && modules.speed.key() == InputConstants.KEY_H
					&& modules.killAura.range.get() == 6.0 && modules.killAura.priority.get() == TargetPriority.WEAKEST
					&& modules.killAura.rules.kinds.isSelected(TargetKind.NEUTRAL)
					&& !modules.killAura.rules.spareNamed.get(), "Loading the file brings every change back");

			Files.writeString(copy, "{\"modules\":{\"fly\":{\"enabled\":\"?\",\"settings\":{\"speed\":9999,"
					+ "\"vertical_speed\":\"fast\",\"safe_landing\":7}},\"speed\":[]}}");
			context.runOnClient(minecraft -> {
				World.resetModules();
				new ConfigStore(copy, modules.all(), Map.of("appearance", Bloodlust.appearance().all())).load();
			});
			check(modules.fly.speed.get() == 50 && modules.fly.verticalSpeed.get() == 9 && modules.fly.safeLanding.get(),
					"Out of range values are limited and wrong ones ignored");

			Files.writeString(copy, "{ this is not json");
			context.runOnClient(minecraft -> new ConfigStore(copy, modules.all(), Map.of("appearance", Bloodlust.appearance().all())).load());
			Path broken = copy.resolveSibling(copy.getFileName() + ".broken");
			check(Files.exists(broken) && !Files.exists(copy), "A broken file is set aside instead of crashing");
			Files.delete(broken);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** Scrolls from the top of the page until the control is on screen, or fails if it never shows up. */
	private static void reveal(ClientGameTestContext context, World world, String id) {
		if (find(context, id) != null) {
			return;
		}

		scrollBy(context, world, 100);

		for (int i = 0; i < 40 && find(context, id) == null; i++) {
			scrollBy(context, world, -2);
		}

		check(find(context, id) != null, "Scrolling brings " + id + " into view");
	}

	/** Negative notches scroll down, as with a mouse wheel. */
	private static void scrollBy(ClientGameTestContext context, World world, double notches) {
		context.runOnClient(minecraft -> minecraft.screen.mouseScrolled(0, 0, 0, notches));
		world.settle();
	}

	private static double[] find(ClientGameTestContext context, String id) {
		return context.computeOnClient(minecraft -> ((ClickGuiScreen) minecraft.screen).locate(id).orElse(null));
	}

	private static double[] moveTo(ClientGameTestContext context, World world, String id) {
		context.waitTicks(1);
		double[] pixels = find(context, id);
		check(pixels != null, "Control " + id + " is on screen");
		double[] cursor = context.computeOnClient(minecraft -> {
			var window = minecraft.getWindow();
			return new double[] {pixels[0] * window.getScreenWidth() / window.getWidth(),
					pixels[1] * window.getScreenHeight() / window.getHeight()};
		});
		world.input.setCursorPos(cursor[0], cursor[1]);
		context.waitTicks(1);
		return cursor;
	}

	private static void click(ClientGameTestContext context, World world, String id) {
		moveTo(context, world, id);
		world.input.pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
		context.waitTicks(1);
	}

	private static void rightClick(ClientGameTestContext context, World world, String id) {
		moveTo(context, world, id);
		world.input.pressMouse(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
		context.waitTicks(1);
	}

	private static void drag(ClientGameTestContext context, World world, String id, double distance) {
		double[] start = moveTo(context, world, id);
		world.input.holdMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
		context.waitTicks(1);
		world.input.setCursorPos(start[0] + distance, start[1]);
		context.waitTicks(2);
		world.input.releaseMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
		context.waitTicks(1);
	}
}
