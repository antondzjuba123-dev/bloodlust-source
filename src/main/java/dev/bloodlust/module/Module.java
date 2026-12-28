package dev.bloodlust.module;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.setting.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.jspecify.annotations.Nullable;

/**
 * A feature that can be switched on and off.
 *
 * <p>"Enabled" is what the user chose. "Active" means it is really running: enabled, in a world, with a living
 * player. Code that changes the game must check {@link #isActive()}, never {@link #isEnabled()}.
 */
public abstract class Module {
	public static final int NO_KEY = -1;

	private final String id;
	private final String name;
	private final String description;
	private final Category category;
	private final Icon icon;
	private final List<Setting<?>> settings = new ArrayList<>();
	private final List<String> aliases = new ArrayList<>();

	private boolean enabled;
	private boolean active;
	private boolean favourite;
	private int key = NO_KEY;

	protected Module(String id, String name, String description, Category category, Icon icon) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.category = category;
		this.icon = icon;
	}

	protected final <S extends Setting<?>> S add(S setting) {
		settings.add(setting);
		return setting;
	}

	/** Other names people know this feature by. The search finds them too. */
	protected final void alsoKnownAs(String... names) {
		aliases.addAll(List.of(names));
	}

	public final List<String> aliases() {
		return Collections.unmodifiableList(aliases);
	}

	public final String id() {
		return id;
	}

	public final String name() {
		return name;
	}

	public final String description() {
		return description;
	}

	public final Category category() {
		return category;
	}

	public final Icon icon() {
		return icon;
	}

	public final List<Setting<?>> settings() {
		return Collections.unmodifiableList(settings);
	}

	public final boolean isEnabled() {
		return enabled;
	}

	public final void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	/** Also false right after leaving a world, before the next tick has caught up. */
	public final boolean isActive() {
		return active && Minecraft.getInstance().level != null;
	}

	/** Whether the user put this module on the Favourites page. */
	public final boolean isFavourite() {
		return favourite;
	}

	public final void setFavourite(boolean favourite) {
		this.favourite = favourite;
	}

	/** GLFW key code that toggles this module, or {@link #NO_KEY}. */
	public final int key() {
		return key;
	}

	public final void setKey(int key) {
		this.key = key;
	}

	/** True if the module only works while its key is held. Otherwise the key switches the module on and off. */
	public boolean usesHeldKey() {
		return false;
	}

	/** Runs once per game tick. {@code player} is null when there is no world to act in. */
	final void update(@Nullable LocalPlayer player) {
		boolean shouldRun = enabled && player != null && player.isAlive() && !player.isSpectator();

		if (shouldRun != active) {
			active = shouldRun;

			if (shouldRun) {
				onActivate(player);
			} else {
				onDeactivate();
			}
		}

		if (shouldRun) {
			onTick(player);
		} else if (player != null) {
			onIdleTick(player);
		} else {
			onWorldLeft();
		}
	}

	final void renderWorld(LocalPlayer player, Camera camera, float partialTick) {
		if (isActive()) {
			onWorldRender(player, camera, partialTick);
		}
	}

	protected void onActivate(LocalPlayer player) {
	}

	protected void onDeactivate() {
	}

	/** Every tick while active. */
	protected void onTick(LocalPlayer player) {
	}

	/** Every frame while active, just before the world is drawn. Gizmos can be added here. */
	protected void onWorldRender(LocalPlayer player, Camera camera, float partialTick) {
	}

	/** Every tick in a world while not active, for winding effects down. */
	protected void onIdleTick(LocalPlayer player) {
	}

	/** Every tick outside a world. Must drop all state that could still affect the game. */
	protected void onWorldLeft() {
	}
}
