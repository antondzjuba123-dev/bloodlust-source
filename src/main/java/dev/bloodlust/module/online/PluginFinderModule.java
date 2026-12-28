package dev.bloodlust.module.online;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Lists the server's plugins in the chat after you join. It reads them from the commands every player gets sent, such as
 * "essentials:home". Many servers hide those, and then there is nothing to find.
 */
public final class PluginFinderModule extends Module {
	private static final String GAME = "minecraft";

	private @Nullable CommandDispatcher<ClientSuggestionProvider> reported;

	public PluginFinderModule() {
		super("plugin_finder", "Plugin Finder", "Lists a server's plugins", Category.ONLINE, Icon.SEARCH);
		alsoKnownAs("PluginDetector");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		CommandDispatcher<ClientSuggestionProvider> commands = player.connection.getCommands();

		if (commands == reported || commands.getRoot().getChildren().isEmpty()) {
			return;
		}

		reported = commands;
		List<String> plugins = commands.getRoot().getChildren().stream().map(CommandNode::getName)
				.filter(name -> name.indexOf(':') > 0).map(name -> name.substring(0, name.indexOf(':')))
				.filter(name -> !name.equals(GAME)).distinct().sorted().toList();
		String message = plugins.isEmpty()
				? "No plugins found. The server has none or hides them."
				: plugins.size() + " plugins: " + String.join(", ", plugins);
		player.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.GRAY), false);
	}

	@Override
	protected void onDeactivate() {
		if (!isEnabled()) {
			reported = null;
		}
	}

	@Override
	protected void onWorldLeft() {
		reported = null;
	}
}
