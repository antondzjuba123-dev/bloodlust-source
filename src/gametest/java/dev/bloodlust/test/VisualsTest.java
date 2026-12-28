package dev.bloodlust.test;

import static dev.bloodlust.test.Pixels.changed;
import static dev.bloodlust.test.Pixels.count;
import static dev.bloodlust.test.Pixels.groundBrightness;
import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import com.sun.net.httpserver.HttpServer;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.SupporterList;
import dev.bloodlust.module.visuals.Headpiece;
import dev.bloodlust.module.visuals.SupporterCape;
import dev.bloodlust.setting.Setting;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Checks what ends up on screen, by looking at the pixels where that is the only proof. */
public final class VisualsTest implements FabricClientGameTest {
	private static final int HOSTILE = 0xFF6B81;
	private static final int PASSIVE = 0x7BE495;
	private static final int CHEST = 0xFFB454;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			world.command("gamerule advance_time false");
			testThroughWalls(context, world);
			testZoom(context, world);
			testFreecam(context, world);
			testInfoHud(context, world);
			testCosmetics(context, world);
			testSupporters(context, world);
			testFullbright(context, world);
		}
	}

	private static void testThroughWalls(ClientGameTestContext context, World world) {
		world.command("fill -8 -60 5 8 -52 5 minecraft:stone");
		world.command("summon husk 2.5 -60 8.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
		world.command("summon cow -2.5 -60 8.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
		world.command("setblock 0 -60 8 minecraft:chest");
		world.command("setblock 1 -60 8 minecraft:barrel");
		world.command("setblock -1 -60 8 minecraft:furnace");
		context.waitTicks(20);
		BufferedImage plain = world.screenshot("walls-off");
		check(count(plain, HOSTILE) == 0 && count(plain, PASSIVE) == 0 && count(plain, CHEST) == 0,
				"Nothing shows through the wall at first");

		world.enable(world.modules.mobOutlines);
		context.waitTicks(5);
		BufferedImage outlines = world.screenshot("mob-outlines");
		check(count(outlines, HOSTILE) > 20, "Mob Outlines shows the husk behind the wall");
		check(count(outlines, PASSIVE) == 0, "Mob Outlines leaves out the cow by default");
		world.disable(world.modules.mobOutlines);

		world.enable(world.modules.tracers);
		context.waitTicks(5);
		check(count(world.screenshot("tracers"), HOSTILE) > 20, "Tracers draws a line to the husk");
		context.runOnClient(minecraft -> world.modules.tracers.filter.range.set(8.0));
		context.waitTicks(5);
		check(count(world.screenshot("tracers-short"), HOSTILE) == 0, "Tracers stops at its range");
		world.disable(world.modules.tracers);

		world.enable(world.modules.storageFinder);
		context.waitTicks(5);
		check(context.computeOnClient(minecraft -> world.modules.storageFinder.found()) == 2,
				"Storage Finder finds the chest and the barrel, and not the furnace");
		check(count(world.screenshot("storage-finder"), CHEST) > 20, "Storage Finder draws the chest behind the wall");
		world.command("setblock 0 -60 8 minecraft:air");
		context.waitTicks(5);
		check(context.computeOnClient(minecraft -> world.modules.storageFinder.found()) == 1,
				"Storage Finder forgets a chest that is gone");
		world.disable(world.modules.storageFinder);
		world.command("kill @e[type=!player]");
	}

	private static void testZoom(ClientGameTestContext context, World world) {
		context.runOnClient(minecraft -> world.modules.zoom.setKey(InputConstants.KEY_C));
		world.enable(world.modules.zoom);
		world.selectSlot(4);
		double normal = offCenter(context);
		world.input.holdKey(InputConstants.KEY_C);
		world.settle();
		double zoomed = offCenter(context);
		context.takeScreenshot("zoom");
		// 70 degrees divided by 4: tan(35) / tan(8.75)
		checkBetween(zoomed / normal, 4.4, 4.7, "How much bigger things look at 4x zoom");
		checkBetween(context.computeOnClient(minecraft -> world.modules.zoom.turnScale()), 0.24, 0.26,
				"Mouse speed at 4x zoom");
		world.input.scroll(3);
		world.settle();
		check(offCenter(context) > zoomed * 1.2, "The mouse wheel zooms in further");
		check(world.selectedSlot() == 4, "The mouse wheel does not change the slot while zooming");
		world.input.releaseKey(InputConstants.KEY_C);
		world.settle();
		checkBetween(offCenter(context) / normal, 0.99, 1.01, "Size after letting go of the key");
		check(world.modules.zoom.isEnabled(), "The zoom key does not switch the module off");
		world.disable(world.modules.zoom);
		world.selectSlot(0);
	}

	/** How far from the middle of the screen a point slightly to the side is drawn. */
	private static double offCenter(ClientGameTestContext context) {
		context.waitTicks(1);
		return context.computeOnClient(minecraft -> {
			Vec3 eye = minecraft.gameRenderer.getMainCamera().position();
			return Math.abs(minecraft.gameRenderer.projectPointToScreen(eye.add(0.5, 0, 10)).x);
		});
	}

	private static void testFreecam(ClientGameTestContext context, World world) {
		world.command("fill -8 -60 5 8 -52 5 minecraft:air");
		world.command("setblock 0 -59 2 minecraft:dirt");
		world.teleport(0.5, GROUND, 0.5);
		Vec3 start = world.position();
		world.input.pressKey(InputConstants.KEY_B);
		context.waitTicks(3);
		check(context.computeOnClient(minecraft -> world.modules.freecam.isActive()), "The B key switches Freecam on");

		world.input.holdKey(options -> options.keyDown);
		world.input.holdKey(options -> options.keyJump);
		context.waitTicks(20);
		world.input.releaseKey(options -> options.keyJump);
		world.input.releaseKey(options -> options.keyDown);
		context.waitTicks(10);
		Vec3 camera = camera(context);
		check(camera.z < start.z - 4 && camera.y > start.y + 4, "The camera flies up and back");
		checkBetween(world.position().distanceTo(start), 0, 0.001, "Distance the player moved meanwhile");
		context.takeScreenshot("freecam");

		float yaw = context.computeOnClient(minecraft -> minecraft.player.getYRot());
		world.input.holdKeyFor(options -> options.keyAttack, 60);
		check(world.block(0, -59, 2).is(Blocks.DIRT), "Clicking in Freecam does not break blocks");
		check(context.computeOnClient(minecraft -> minecraft.player.getYRot()) == yaw, "The player keeps looking the same way");

		world.command("damage @p 1");
		context.waitTicks(5);
		check(!world.modules.freecam.isEnabled(), "Getting hurt ends Freecam");
		checkBetween(camera(context).distanceTo(world.position().add(0, 1.62, 0)), 0, 0.1,
				"Distance from the camera to the player's eyes afterwards");
		world.input.holdKeyFor(options -> options.keyDown, 10);
		check(world.position().distanceTo(start) > 0.5, "The movement keys work again");
		world.command("setblock 0 -59 2 minecraft:air");
	}

	private static Vec3 camera(ClientGameTestContext context) {
		return context.computeOnClient(minecraft -> minecraft.gameRenderer.getMainCamera().position());
	}

	private static void testInfoHud(ClientGameTestContext context, World world) {
		world.teleport(0.5, GROUND, 0.5);
		context.runOnClient(minecraft -> {
			world.modules.infoHud.otherDimension.set(true);
			world.modules.infoHud.setEnabled(true);
			world.modules.autoSprint.setEnabled(true);
			world.modules.noFall.setEnabled(true);
			world.modules.storageFinder.setEnabled(true);
		});
		context.waitTicks(10);
		context.takeScreenshot("info-hud");
		world.command("effect give @a minecraft:speed 60");
		world.command("effect give @a minecraft:slowness 60");
		context.waitTicks(10);
		context.takeScreenshot("info-hud-effects");
		world.command("effect clear @a");
		context.runOnClient(minecraft -> {
			world.modules.infoHud.setEnabled(false);
			world.modules.autoSprint.setEnabled(false);
			world.modules.noFall.setEnabled(false);
			world.modules.storageFinder.setEnabled(false);
		});
	}

	private static void testCosmetics(ClientGameTestContext context, World world) {
		world.teleport(0.5, GROUND, 0.5);
		context.runOnClient(minecraft -> {
			minecraft.options.hideGui = true;
			minecraft.options.setModelPart(PlayerModelPart.CAPE, false);
			minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			minecraft.player.setXRot(60);
		});
		context.waitTicks(20);
		BufferedImage bare = world.screenshot("cosmetics-off");
		world.enable(world.modules.chinaHat);
		context.waitTicks(5);
		// Only its edge, without the fill, would be about 600.
		checkBetween(changed(bare, world.screenshot("china-hat")), 1200, 5000, "Pixels of the China Hat seen from above");
		context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
		world.settle();
		BufferedImage dressed = world.screenshot("china-hat-inventory");
		world.disable(world.modules.chinaHat);
		context.waitTicks(5);
		checkBetween(changed(dressed, world.screenshot("inventory-plain")), 200, 5000, "Pixels of the China Hat in the inventory");
		context.setScreen(() -> null);

		context.runOnClient(minecraft -> minecraft.player.setXRot(0));
		context.waitTicks(5);
		bare = world.screenshot("cape-off");
		world.enable(world.modules.cape);
		context.waitTicks(5);
		checkBetween(changed(bare, world.screenshot("cape")), 1500, 8000, "Pixels of the Cape with capes hidden in the skin options");
		world.disable(world.modules.cape);
		context.runOnClient(minecraft -> {
			minecraft.options.hideGui = false;
			minecraft.options.setModelPart(PlayerModelPart.CAPE, true);
			minecraft.options.setCameraType(CameraType.FIRST_PERSON);
		});
		context.waitTicks(5);
	}

	private static void testSupporters(ClientGameTestContext context, World world) {
		SupporterList list = new SupporterList();
		check(list.read("# note\n\n[Cape]\n Red_1 \nJohn Smith\nnot-a-name\n[Gold]\nBlue halo\nMary Jane\nGreen\nred_1 horns\n"), "The list of supporters is understood");
		check(list.find("RED_1") != null, "Capitals don't matter");
		check(list.find("red_1").gold(), "Somebody on both lists keeps the better one");
		check(list.find("Blue").headpiece() == Headpiece.HALO && list.find("Green").headpiece() == Headpiece.CROWN,
				"A headpiece can be chosen, and is a crown otherwise");
		check(list.find("John") == null && list.find("Mary") == null && list.find("not") == null, "Nobody else is on the list");
		check(!list.read("<html>Red_1</html>") && list.find("Blue") != null, "A page that is not a list changes nothing");
		testDownload(context, list);

		String self = context.computeOnClient(minecraft -> minecraft.player.getGameProfile().name());
		world.teleport(0.5, GROUND, 0.5);
		context.runOnClient(minecraft -> {
			minecraft.options.hideGui = true;
			minecraft.options.setModelPart(PlayerModelPart.CAPE, false);
			minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			minecraft.player.setXRot(0);
		});
		world.enable(world.modules.supporterCosmetics);
		context.waitTicks(20);
		BufferedImage bare = world.screenshot("supporter-none");
		setSupporters(context, "[Cape]\n" + self);
		BufferedImage cape = world.screenshot("supporter-cape");
		checkBetween(changed(bare, cape), 1500, 8000, "Pixels of the supporter cape");
		context.runOnClient(minecraft -> world.modules.supporterCosmetics.cape.set(SupporterCape.GOLD));
		context.waitTicks(5);
		checkBetween(changed(cape, world.screenshot("supporter-cape-gold-refused")), 0, 300, "Pixels that change when the gold cape is not yours");
		context.runOnClient(minecraft -> world.modules.supporterCosmetics.cape.set(SupporterCape.BEST));

		context.runOnClient(minecraft -> world.modules.supporterCosmetics.headpiece.set(Headpiece.NOTHING));
		setSupporters(context, "[Gold]\n" + self);
		BufferedImage gold = world.screenshot("supporter-gold");
		checkBetween(changed(cape, gold), 1500, 8000, "Pixels that differ between the two capes");

		for (Headpiece headpiece : new Headpiece[] { Headpiece.CROWN, Headpiece.HALO, Headpiece.HORNS }) {
			context.runOnClient(minecraft -> world.modules.supporterCosmetics.headpiece.set(headpiece));
			context.waitTicks(5);
			checkBetween(changed(gold, world.screenshot("supporter-" + headpiece.label().toLowerCase())), 100, 4000,
					"Pixels of the " + headpiece.label());
		}

		context.runOnClient(minecraft -> minecraft.options.setCameraType(CameraType.THIRD_PERSON_FRONT));

		for (Headpiece headpiece : new Headpiece[] { Headpiece.CROWN, Headpiece.HALO, Headpiece.HORNS }) {
			context.runOnClient(minecraft -> world.modules.supporterCosmetics.headpiece.set(headpiece));
			context.waitTicks(5);
			world.screenshot("supporter-front-" + headpiece.label().toLowerCase());
		}

		world.give("armor.head", "diamond_helmet");
		context.runOnClient(minecraft -> world.modules.supporterCosmetics.headpiece.set(Headpiece.CROWN));
		context.waitTicks(5);
		world.screenshot("supporter-front-crown-helmet");
		world.give("armor.head", "air");
		context.runOnClient(minecraft -> minecraft.options.setCameraType(CameraType.FIRST_PERSON));
		testOtherSupporter(context, world);

		setSupporters(context, "[Cape]");
		world.disable(world.modules.supporterCosmetics);
		context.runOnClient(minecraft -> {
			world.modules.supporterCosmetics.settings().forEach(Setting::reset);
			minecraft.options.hideGui = false;
			minecraft.options.setModelPart(PlayerModelPart.CAPE, true);
		});
		context.waitTicks(5);
	}

	/** Somebody else who supports Bloodlust, seen from behind. */
	private static void testOtherSupporter(ClientGameTestContext context, World world) {
		setSupporters(context, "[Cape]");
		context.runOnClient(minecraft -> {
			RemotePlayer other = new RemotePlayer(minecraft.level, new GameProfile(UUIDUtil.createOfflinePlayerUUID("Helper"), "Helper"));
			other.setId(987654);
			other.snapTo(0.5, GROUND, 3.5, 0, 0);
			minecraft.level.addEntity(other);
		});
		context.waitTicks(20);
		BufferedImage plain = world.screenshot("supporter-other-none");
		setSupporters(context, "[Gold]\nhelper halo");
		BufferedImage dressed = world.screenshot("supporter-other");
		checkBetween(changed(plain, dressed), 2000, 40000, "Pixels of somebody else's cape and halo");
		context.runOnClient(minecraft -> world.modules.supporterCosmetics.others.set(false));
		context.waitTicks(5);
		// Their arms keep moving a little.
		checkBetween(changed(plain, world.screenshot("supporter-other-hidden")), 0, 2000, "Pixels left when others are not shown");
		context.runOnClient(minecraft -> minecraft.level.removeEntity(987654, Entity.RemovalReason.DISCARDED));
	}

	/** From a small web server on this computer. */
	private static void testDownload(ClientGameTestContext context, SupporterList list) {
		try {
			HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
			server.createContext("/", exchange -> {
				boolean known = exchange.getRequestURI().getPath().equals("/list");
				byte[] answer = "[Gold]\nOnline horns\n".getBytes(StandardCharsets.UTF_8);
				exchange.sendResponseHeaders(known ? 200 : 404, answer.length);
				exchange.getResponseBody().write(answer);
				exchange.close();
			});
			server.start();
			String address = "http://127.0.0.1:" + server.getAddress().getPort();
			list.download(address + "/missing");
			context.waitTicks(40);
			check(list.find("Blue") != null, "Without an answer the old list stays");
			list.download(address + "/list");
			context.waitFor(minecraft -> list.find("Online") != null);
			check(list.find("Online").gold() && list.find("Blue") == null, "The newest list replaces the old one");
			server.stop(0);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void setSupporters(ClientGameTestContext context, String list) {
		context.runOnClient(minecraft -> Bloodlust.supporters().read(list));
		context.waitTicks(5);
	}

	private static void testFullbright(ClientGameTestContext context, World world) {
		world.command("time set midnight");
		context.waitTicks(20);
		double dark = groundBrightness(world.screenshot("night"));
		world.enable(world.modules.fullbright);
		context.waitTicks(30);
		double bright = groundBrightness(world.screenshot("night-fullbright"));
		checkBetween(bright / dark, 2, 100, "Brightness of the ground at night with Fullbright compared to without");
		world.disable(world.modules.fullbright);
		context.waitTicks(40);
		checkBetween(groundBrightness(world.screenshot("night-again")) / dark, 0.9, 1.1, "Brightness after switching it off");
	}
}
