package dev.bloodlust.test;

import static dev.bloodlust.test.World.GROUND;
import static dev.bloodlust.test.World.check;
import static dev.bloodlust.test.World.checkBetween;

import com.mojang.authlib.GameProfile;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.module.world.FoundPlayer;
import dev.bloodlust.module.world.PlayerFinderModule;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/** Player Finder, with other players who exist only on the server and reach the game over the normal connection. */
public final class PlayerFinderTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (World world = new World(context)) {
			PlayerFinderModule finder = world.modules.playerFinder;
			world.enable(finder);
			check(closest(context, finder) == null, "Nobody is found in an empty world, and not yourself either");
			context.takeScreenshot("player-finder-nobody");

			Guest alex = join(context, world, "Alex", -9.5, GROUND, 0.5);
			Guest steve = join(context, world, "Steve", 0.5, GROUND + 6, 20.5);
			checkClosest(context, finder, "Alex", 10, 10, 90);
			move(context, world, alex, -29.5, GROUND, 0.5);
			checkClosest(context, finder, "Steve", 20, 22, 0);
			testInView(context, world, finder, alex, steve);

			move(context, world, alex, -199.5, GROUND, 0.5);
			move(context, world, steve, 0.5, GROUND, -999.5);
			testFarAway(context, world, finder, alex);
			leave(context, world, steve);
			check(closest(context, finder) == null, "A player who left is forgotten");
		}
	}

	private static void testInView(ClientGameTestContext context, World world, PlayerFinderModule finder, Guest alex,
			Guest steve) {
		world.command("fill -12 -60 5 12 -50 5 minecraft:stone");
		context.waitTicks(10);
		check(isOutlined(context, steve) && !isOutlined(context, alex), "Only the closest player is outlined");
		context.takeScreenshot("player-finder-wall");
		context.runOnClient(minecraft -> finder.outline.set(false));
		check(!isOutlined(context, steve), "The outline can be switched off");
		context.runOnClient(minecraft -> finder.outline.set(true));
		world.enable(world.modules.infoHud);
		world.settle();
		context.takeScreenshot("player-finder-with-info");
		world.disable(world.modules.infoHud);
		world.command("fill -12 -60 5 12 -50 5 minecraft:air");

		world.command("team add red");
		world.command("team join red @a");
		world.command("team join red Steve");
		check(closest(context, finder).name().equals("Steve"), "Teammates count at first");
		context.runOnClient(minecraft -> finder.skipTeam.set(true));
		context.waitTicks(2);
		check(closest(context, finder).name().equals("Alex"), "Skip teammates moves on to the next player");
		context.runOnClient(minecraft -> finder.skipTeam.set(false));
	}

	private static void testFarAway(ClientGameTestContext context, World world, PlayerFinderModule finder, Guest alex) {
		// Further than the game loads, the server only names the chunk a player is in.
		checkClosest(context, finder, "Alex", 188, 212, 90);
		check(closest(context, finder).entity() == null, "Alex is too far away to be loaded");
		context.takeScreenshot("player-finder-far");
		context.runOnClient(minecraft -> finder.farAway.set(false));
		context.waitTicks(2);
		check(closest(context, finder) == null, "Without the locator bar only loaded players are found");
		context.runOnClient(minecraft -> finder.farAway.set(true));

		leave(context, world, alex);
		check(closest(context, finder).name().equals("Steve"), "Steve is next after Alex left");
		check(Double.isInfinite(context.computeOnClient(minecraft -> finder.closest().distance(minecraft.player))),
				"Nobody knows how far away a player 1000 blocks from here is");
		checkBetween(Math.abs(turn(context, finder)), 179, 180, "Angle to a player right behind you");
		context.takeScreenshot("player-finder-very-far");
	}

	private static void checkClosest(ClientGameTestContext context, PlayerFinderModule finder, String name, double min,
			double max, double turn) {
		FoundPlayer found = closest(context, finder);
		check(found != null && found.name().equals(name), name + " is the closest player");
		checkBetween(context.computeOnClient(minecraft -> found.distance(minecraft.player)), min, max, "Distance to " + name);
		checkBetween(turn(context, finder), turn - 3, turn + 3, "Angle to " + name);
	}

	private static FoundPlayer closest(ClientGameTestContext context, PlayerFinderModule finder) {
		return context.computeOnClient(minecraft -> finder.closest());
	}

	private static double turn(ClientGameTestContext context, PlayerFinderModule finder) {
		return context.computeOnClient(minecraft -> finder.closest().turn(minecraft.gameRenderer.getMainCamera(), 1));
	}

	private static boolean isOutlined(ClientGameTestContext context, Guest player) {
		return context.computeOnClient(minecraft -> Bloodlust.outlineColor(minecraft.level.getEntity(player.getId())).isPresent());
	}

	/** What the server does when someone joins, as far as other players notice. */
	private static Guest join(ClientGameTestContext context, World world, String name, double x, double y, double z) {
		Guest joined = world.onServer(player -> {
			Guest guest = new Guest(player.level(), name);
			guest.setPos(x, y, z);
			player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(guest)));
			player.level().addNewPlayer(guest);
			return guest;
		});
		context.waitTicks(10);
		return joined;
	}

	private static void move(ClientGameTestContext context, World world, Guest guest, double x, double y, double z) {
		world.onServer(player -> {
			guest.setPos(x, y, z);
			return null;
		});
		context.waitTicks(20);
	}

	private static void leave(ClientGameTestContext context, World world, Guest guest) {
		world.onServer(player -> {
			player.level().removePlayerImmediately(guest, Entity.RemovalReason.DISCARDED);
			player.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(guest.getUUID())));
			return null;
		});
		context.waitTicks(10);
	}

	/** Fabric's fake player never ticks, and the game leaves players off the locator bar until their first tick. */
	private static final class Guest extends FakePlayer {
		Guest(ServerLevel level, String name) {
			super(level, new GameProfile(UUIDUtil.createOfflinePlayerUUID(name), name));
		}

		@Override
		public void tick() {
			firstTick = false;
		}
	}
}
