package dev.bloodlust.module.player;

import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.Names;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.TextSetting;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Buys the trades you ask for from a villager or wandering trader you open, one after the other. It pays with what you
 * carry and takes what you get straight into your inventory.
 */
public final class AutoTradeModule extends Module {
	private static final double MILLIS_PER_TICK = 50;
	private static final int NONE = -1;
	private static final int RESULT_SLOT = 2;
	/** How long to wait for the trade to fill the result slot before the trade counts as impossible. */
	private static final int TICKS_TO_ANSWER = 6;

	public final TextSetting buy = add(new TextSetting("buy", "Buy", "", "Names, like mending, bread", 100));
	public final MultiSetting<TradeGroup> groups = add(new MultiSetting<>("groups", "Also buy", TradeGroup.class,
			EnumSet.noneOf(TradeGroup.class)));
	public final NumberSetting maxTrades = add(new NumberSetting("max_trades", "Trades per visit", 10, 1, 100, 1, " trades"));
	public final NumberSetting delay = add(new NumberSetting("delay", "Wait between trades", 250, 50, 1000, 50, " ms"));
	public final BooleanSetting close = add(new BooleanSetting("close", "Close when done", true));

	/** Offers that could not be bought this visit, because nothing came out when they were picked. */
	private final Set<Integer> impossible = new HashSet<>();
	private int container = NONE;
	private int trades;
	private int picked = NONE;
	private int wait;
	private int waited;
	private boolean finished;

	public AutoTradeModule() {
		super("auto_trade", "Auto Trade", "Buys chosen trades from villagers", Category.PLAYER, Icon.GEM);
		alsoKnownAs("VillagerTrader", "AutoBuy");
	}

	@Override
	protected void onTick(LocalPlayer player) {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft.gameMode == null || !(minecraft.screen instanceof MerchantScreen screen)) {
			container = NONE;
			return;
		}

		MerchantMenu menu = screen.getMenu();

		if (menu.containerId != container) {
			container = menu.containerId;
			trades = 0;
			picked = NONE;
			finished = false;
			impossible.clear();
			wait = ticksBetweenTrades();
		}

		MerchantOffers offers = menu.getOffers();

		// The offers arrive a moment after the window does.
		if (finished || offers.isEmpty()) {
			return;
		}

		if (wait > 0) {
			wait--;
		} else if (picked == NONE) {
			pickNext(minecraft, player, menu, offers);
		} else {
			collect(minecraft, player, menu, offers);
		}
	}

	private void pickNext(Minecraft minecraft, LocalPlayer player, MerchantMenu menu, MerchantOffers offers) {
		int next = trades < maxTrades.get() ? findWanted(offers) : NONE;

		if (next == NONE) {
			finished = true;

			if (close.get()) {
				player.closeContainer();
			}

			return;
		}

		// The same three steps the game takes when you click a trade.
		menu.setSelectionHint(next);
		menu.tryMoveItems(next);
		minecraft.getConnection().send(new ServerboundSelectTradePacket(next));
		picked = next;
		waited = 0;
		wait = 1;
	}

	/** Takes the result of the picked trade, once it is there. */
	private void collect(Minecraft minecraft, LocalPlayer player, MerchantMenu menu, MerchantOffers offers) {
		ItemStack result = menu.getSlot(RESULT_SLOT).getItem();

		if (result.isEmpty() || !ItemStack.isSameItem(result, offers.get(picked).getResult())) {
			if (++waited > TICKS_TO_ANSWER) {
				impossible.add(picked);
				picked = NONE;
			}

			return;
		}

		minecraft.gameMode.handleInventoryMouseClick(menu.containerId, RESULT_SLOT, 0, ClickType.QUICK_MOVE, player);

		// Still there means there was no room for it.
		if (menu.getSlot(RESULT_SLOT).hasItem()) {
			finished = true;
		} else {
			trades++;
		}

		picked = NONE;
		wait = ticksBetweenTrades();
	}

	private int findWanted(MerchantOffers offers) {
		for (int i = 0; i < offers.size(); i++) {
			MerchantOffer offer = offers.get(i);

			if (!impossible.contains(i) && !offer.isOutOfStock() && isWanted(offer.getResult())) {
				return i;
			}
		}

		return NONE;
	}

	private boolean isWanted(ItemStack result) {
		if (groups.get().stream().anyMatch(group -> group.contains(result))) {
			return true;
		}

		String description = describe(result);
		return buy.parts().stream().map(Names::plain).anyMatch(name -> !name.isEmpty() && description.contains(name));
	}

	/** Everything a player may call the item: its name, its id, and for a book the enchantments inside. */
	private static String describe(ItemStack stack) {
		StringBuilder text = new StringBuilder(stack.getHoverName().getString())
				.append(' ').append(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
		ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
		stored.keySet().forEach(enchantment -> enchantment.unwrapKey()
				.ifPresent(key -> text.append(' ').append(key.identifier().getPath())));
		return Names.plain(text.toString());
	}

	private int ticksBetweenTrades() {
		return Math.max(1, (int) Math.round(delay.get() / MILLIS_PER_TICK));
	}

	@Override
	protected void onDeactivate() {
		reset();
	}

	@Override
	protected void onWorldLeft() {
		reset();
	}

	private void reset() {
		container = NONE;
		picked = NONE;
		impossible.clear();
	}
}
