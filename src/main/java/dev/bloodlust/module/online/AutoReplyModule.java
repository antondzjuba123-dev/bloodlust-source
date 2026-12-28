package dev.bloodlust.module.online;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.TextSetting;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Input;
import org.jspecify.annotations.Nullable;

/**
 * Answers private messages while you are away, which means you have not touched anything for a while. Every player gets
 * one answer, then nothing for a good while, and no more than a few answers go out per minute whoever writes.
 */
public final class AutoReplyModule extends Module {
	private static final int MAX_TEXT = ChatLine.MAX_LENGTH;
	private static final int MAX_PATTERN = 300;
	private static final int MAX_REPLIES_PER_MINUTE = 6;
	private static final int TICKS_PER_MINUTE = 60 * DelayedLine.TICKS_PER_SECOND;
	private static final double DELAY = 2;
	private static final double GAP = 4;
	private static final int MAX_WAITING = 3;
	private static final String NAME = "{name}";
	private static final String MESSAGE = "{message}";
	private static final Pattern PLAYER_NAME = Pattern.compile("\\w{1,16}");
	/** Several formats in one: "X whispers to you", "[X -> me]", "X wisps to you", "From X:". The first group that matched is the name. */
	private static final String FORMATS = "^(?:\\[(?:[^\\]]*\\s)?(\\w{1,16})\\s*(?:->|→|»|>)\\s*me\\]"
			+ "|(\\w{1,16}) (?:whispers|wisps|messages|tells) (?:to )?you|From (?:\\[[^\\]]*\\]\\s*)?(\\w{1,16})\\s*:)";

	public final TextSetting reply = add(new TextSetting("reply", "Answer", "I'm away right now, I'll answer when I'm back.",
			"Nothing", MAX_TEXT));
	public final NumberSetting cooldown = add(new NumberSetting("cooldown", "One answer per player every", 10, 1, 120, 1,
			" min"));
	public final NumberSetting idle = add(new NumberSetting("idle", "Away after", 60, 10, 600, 10, " s idle"));
	public final TextSetting format = add(new TextSetting("format", "Private messages look like", FORMATS,
			"A pattern; its first group is the name", MAX_PATTERN));
	public final TextSetting sendAs = add(new TextSetting("send_as", "Send the answer with", "/msg {name} {message}",
			"A command, for example /msg {name} {message}", MAX_TEXT));

	private final LineQueue queue = new LineQueue(MAX_WAITING, GAP);
	private final Map<String, Integer> answered = new HashMap<>();
	private final Deque<Integer> recentAnswers = new ArrayDeque<>();
	private String formatFor = "";
	private @Nullable Pattern pattern;
	private int ticks;
	private int idleTicks;
	private float lastYaw;
	private float lastPitch;

	public AutoReplyModule() {
		super("auto_reply", "Auto Reply", "Answers messages while away", Category.ONLINE, Icon.QUOTE);
		ChatPipeline.add(ChatPipeline.WATCH, this::read);
	}

	private Component read(Component line, ChatComponent chat, boolean system) {
		if (isActive() && idleTicks >= idle.get() * DelayedLine.TICKS_PER_SECOND) {
			String sender = senderOf(line.getString());
			ClientPacketListener connection = Minecraft.getInstance().getConnection();

			// Only somebody who is really on the server, so that a faked line can't send you anywhere.
			if (sender != null && connection != null && connection.getPlayerInfo(sender) != null && mayAnswer(sender)) {
				answer(sender);
			}
		}

		return line;
	}

	private @Nullable String senderOf(String text) {
		Pattern known = patternOf();

		if (known == null) {
			return null;
		}

		Matcher matcher = known.matcher(text);

		if (!matcher.find()) {
			return null;
		}

		for (int group = 1; group <= matcher.groupCount(); group++) {
			String name = matcher.group(group);

			if (name != null && PLAYER_NAME.matcher(name).matches()) {
				return name;
			}
		}

		return null;
	}

	private @Nullable Pattern patternOf() {
		if (!format.get().equals(formatFor)) {
			formatFor = format.get();

			try {
				pattern = formatFor.isBlank() ? null : Pattern.compile(formatFor, Pattern.CASE_INSENSITIVE);
			} catch (PatternSyntaxException e) {
				pattern = null;
			}
		}

		return pattern;
	}

	private boolean mayAnswer(String sender) {
		LocalPlayer player = Minecraft.getInstance().player;
		Integer last = answered.get(sender.toLowerCase(Locale.ROOT));

		while (!recentAnswers.isEmpty() && ticks - recentAnswers.peekFirst() > TICKS_PER_MINUTE) {
			recentAnswers.removeFirst();
		}

		return player != null && !sender.equalsIgnoreCase(player.getGameProfile().name())
				&& (last == null || ticks - last >= cooldown.get() * TICKS_PER_MINUTE)
				&& recentAnswers.size() < MAX_REPLIES_PER_MINUTE;
	}

	private void answer(String sender) {
		String command = sendAs.get().strip();

		// Anything else would be said out loud in the public chat.
		if (reply.isBlank() || !command.startsWith("/") || !command.contains(MESSAGE)) {
			return;
		}

		if (queue.offer(command.replace(NAME, sender).replace(MESSAGE, reply.get()), DELAY)) {
			answered.put(sender.toLowerCase(Locale.ROOT), ticks);
			recentAnswers.addLast(ticks);
		}
	}

	@Override
	protected void onTick(LocalPlayer player) {
		ticks++;
		idleTicks = isBusy(player) ? 0 : idleTicks + 1;
		lastYaw = player.getYRot();
		lastPitch = player.getXRot();
		queue.tick(player);
	}

	private boolean isBusy(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();
		Options options = minecraft.options;
		return minecraft.screen != null || !player.input.keyPresses.equals(Input.EMPTY) || player.getYRot() != lastYaw
				|| player.getXRot() != lastPitch || options.keyAttack.isDown() || options.keyUse.isDown();
	}

	@Override
	protected void onDeactivate() {
		queue.clear();
		idleTicks = 0;
	}

	@Override
	protected void onWorldLeft() {
		onDeactivate();
		answered.clear();
		recentAnswers.clear();
		ticks = 0;
	}
}
