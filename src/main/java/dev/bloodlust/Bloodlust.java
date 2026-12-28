package dev.bloodlust;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloodlust.command.Commands;
import dev.bloodlust.config.ConfigStore;
import dev.bloodlust.config.LegacyFiles;
import dev.bloodlust.config.PeopleStore;
import dev.bloodlust.config.ProfileStore;
import dev.bloodlust.config.SupporterList;
import dev.bloodlust.config.WaypointStore;
import dev.bloodlust.gui.Appearance;
import dev.bloodlust.gui.ClickGuiScreen;
import dev.bloodlust.gui.MenuWindow;
import dev.bloodlust.gui.PanelLayout;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.hud.Hud;
import dev.bloodlust.hud.HudLayout;
import dev.bloodlust.hud.Toasts;
import dev.bloodlust.lan.LanGuest;
import dev.bloodlust.lan.LanHost;
import dev.bloodlust.lan.PlayerRules;
import dev.bloodlust.module.ModuleManager;
import dev.bloodlust.module.visuals.MobOutlinesModule;
import java.nio.file.Path;
import java.util.Map;
import java.util.OptionalInt;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Entry point. The mixins call into the static methods here; everything else hangs off the objects created here. */
public final class Bloodlust implements ClientModInitializer {
	public static final String MOD_ID = "bloodlust";
	public static final Logger LOGGER = LoggerFactory.getLogger("Bloodlust");
	public static final int GUI_KEY = InputConstants.KEY_RSHIFT;

	private static final Path CONFIG_FOLDER = FabricLoader.getInstance().getConfigDir();
	/** Has to run before any of the stores below read their files. */
	private static final boolean COPIED_OLD_SETTINGS = LegacyFiles.copyOldSettings(CONFIG_FOLDER);
	private static final Appearance APPEARANCE = new Appearance();
	private static final HudLayout HUD_LAYOUT = new HudLayout();
	private static final MenuWindow MENU_WINDOW = new MenuWindow();
	private static final PanelLayout PANEL_LAYOUT = new PanelLayout();
	private static final PeopleStore PEOPLE = new PeopleStore(CONFIG_FOLDER.resolve(MOD_ID + "-people.json"));
	private static final WaypointStore WAYPOINTS = new WaypointStore(CONFIG_FOLDER.resolve(MOD_ID + "-waypoints.json"));
	private static final ModuleManager MODULES = new ModuleManager(WAYPOINTS);
	private static final LanHost LAN_HOST = new LanHost();
	private static final LanGuest LAN_GUEST = new LanGuest(MODULES);
	private static final ConfigStore CONFIG = new ConfigStore(CONFIG_FOLDER.resolve(MOD_ID + ".json"), MODULES.all(),
			Map.of("appearance", APPEARANCE.all(), "hud", HUD_LAYOUT.settings(), "menu", MENU_WINDOW.settings(),
					"panels", PANEL_LAYOUT.settings()));
	private static final ProfileStore PROFILES = new ProfileStore(CONFIG_FOLDER.resolve(MOD_ID + "-profiles"),
			CONFIG_FOLDER.resolve(MOD_ID + "-accounts.json"), CONFIG);
	private static final Commands COMMANDS = new Commands(MODULES, PEOPLE, PROFILES, HUD_LAYOUT,
			CONFIG_FOLDER.resolve(MOD_ID + "-scripts"));
	private static final SupporterList SUPPORTERS = new SupporterList();
	private static final Toasts TOASTS = new Toasts();
	private static final Hud HUD = new Hud(MODULES, HUD_LAYOUT, TOASTS);

	private static boolean started;

	@Override
	public void onInitializeClient() {
		CONFIG.load();
		WAYPOINTS.load();
		PEOPLE.load();
		PROFILES.load();
		SUPPORTERS.load();
		PayloadTypeRegistry.playC2S().register(PlayerRules.TYPE, PlayerRules.CODEC);
		LAN_HOST.register();
		LAN_GUEST.register();
		if (COPIED_OLD_SETTINGS) {
			LOGGER.info("Copied your settings from Duskline, the client's old name.");
		}

		LOGGER.info("Loaded {} modules. Press Right Shift in a world to open the menu.", MODULES.all().size());
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static String version() {
		return FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow().getMetadata().getVersion().getFriendlyString();
	}

	public static ModuleManager modules() {
		return MODULES;
	}

	public static WaypointStore waypoints() {
		return WAYPOINTS;
	}

	public static PeopleStore people() {
		return PEOPLE;
	}

	public static SupporterList supporters() {
		return SUPPORTERS;
	}

	public static ProfileStore profiles() {
		return PROFILES;
	}

	public static Appearance appearance() {
		return APPEARANCE;
	}

	public static HudLayout hudLayout() {
		return HUD_LAYOUT;
	}

	public static MenuWindow menuWindow() {
		return MENU_WINDOW;
	}

	public static PanelLayout panelLayout() {
		return PANEL_LAYOUT;
	}

	public static Commands commands() {
		return COMMANDS;
	}

	public static Toasts toasts() {
		return TOASTS;
	}

	/**
	 * How this player's modules change the checks that the server repeats. Safe to call from any thread: the server asks
	 * as well, for guests as well as for the player who is hosting. Guests without Bloodlust keep the normal rules.
	 */
	public static PlayerRules rulesOf(Player player) {
		return player instanceof ServerPlayer serverPlayer && LanHost.isGuest(serverPlayer)
				? LAN_HOST.rulesOf(serverPlayer)
				: MODULES.rulesOf(player);
	}

	public static void saveConfig() {
		CONFIG.save();
	}

	/** The game does not know the account yet while mods are loading, so this waits for the first tick. */
	private static void loadProfileOfAccount(Minecraft minecraft) {
		String profile = PROFILES.profileOf(minecraft.getUser().getName());

		if (profile != null && !PROFILES.load(profile)) {
			LOGGER.warn("Could not load the profile {} for this account", profile);
		}
	}

	public static void onClientTick(Minecraft minecraft) {
		if (!started) {
			started = true;
			loadProfileOfAccount(minecraft);
		}

		if (!minecraft.isPaused()) {
			MODULES.tick(minecraft);
			LAN_GUEST.tick(minecraft);
			COMMANDS.tick(minecraft);
		}
	}

	public static void onHudRender(Minecraft minecraft, GuiGraphics graphics, float partialTick) {
		if (minecraft.player != null && !minecraft.options.hideGui) {
			HUD.render(minecraft, minecraft.player, graphics, partialTick);
		}
	}

	public static void onWorldRender(Minecraft minecraft, Camera camera, float partialTick) {
		try (Gizmos.TemporaryCollection ignored = minecraft.levelRenderer.collectPerFrameGizmos()) {
			MODULES.renderWorld(minecraft, camera, partialTick);
		}
	}

	/** The colour to outline this entity in, if it should have an outline. The one that was singled out stands out. */
	public static OptionalInt outlineColor(Entity entity) {
		boolean singledOut = MODULES.autoTarget.isOutlined(entity) || MODULES.playerFinder.isOutlined(entity)
				|| MODULES.bowAim.isAimingAt(entity);
		int color = singledOut ? Theme.highlight() : MODULES.mobOutlines.colorOf(entity);

		if (color == MobOutlinesModule.NONE && !singledOut) {
			color = MODULES.itemEsp.colorOf(entity);
		}
		return color == MobOutlinesModule.NONE ? OptionalInt.empty() : OptionalInt.of(color & 0xFFFFFF);
	}

	/** Called for key presses while no screen is open. Returns true if the game should not see the key. */
	public static boolean onKeyPressed(Minecraft minecraft, int key) {
		if (minecraft.player == null || InputConstants.isKeyDown(minecraft.getWindow(), InputConstants.KEY_F3)) {
			return false;
		}

		if (key == GUI_KEY) {
			minecraft.setScreen(new ClickGuiScreen(MODULES));
			return true;
		}

		if (MODULES.handleKey(key)) {
			saveConfig();
		}

		return false;
	}
}
