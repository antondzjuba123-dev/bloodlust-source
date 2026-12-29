package dev.bloodlust.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.Relation;
import dev.bloodlust.gui.component.AppearancePanel;
import dev.bloodlust.gui.component.Buttons;
import dev.bloodlust.gui.component.CardGrid;
import dev.bloodlust.gui.component.KeyCapture;
import dev.bloodlust.gui.component.KeyList;
import dev.bloodlust.gui.component.ModulePage;
import dev.bloodlust.gui.component.PeopleList;
import dev.bloodlust.gui.component.ProfileList;
import dev.bloodlust.gui.component.ScrollArea;
import dev.bloodlust.gui.component.TextField;
import dev.bloodlust.gui.component.TextRow;
import dev.bloodlust.gui.component.ToggleSwitch;
import dev.bloodlust.gui.component.WaypointList;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.gui.render.FrameClock;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.gui.render.Smooth;
import dev.bloodlust.gui.render.TextStyle;
import dev.bloodlust.gui.render.Theme;
import dev.bloodlust.module.Module;
import dev.bloodlust.module.ModuleManager;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * The menu: a window with pages on the left and the chosen one on the right, or floating panels for whoever likes those
 * better. Typing searches through all modules from any page.
 */
public final class ClickGuiScreen extends Screen {
	private static final float RADIUS = 9;
	/** The corner that resizes the window. */
	private static final float GRIP = 16;
	/** The strip along the top that moves the window, where nothing else is. */
	private static final float TITLE_BAR = 42;
	private static final float SIDEBAR = 134;
	private static final float MARGIN = 14;
	private static final float HEADER_CENTER = 25;
	private static final float SEARCH_HEIGHT = 22;
	private static final float CONTENT_TOP = 46;
	private static final float FOOTER = 24;

	private static final float TAB_TOP = 54;
	/** The row of buttons at the bottom of the sidebar. */
	private static final float SIDEBAR_FOOTER = 30;
	private static final float MAX_TAB_HEIGHT = 24;
	/** Extra room between the categories and the other pages. */
	private static final float TAB_GROUP_GAP = 11;
	private static final int MAX_SEARCH_LENGTH = 40;
	private static final String PANELS_HINT =
			"Left-click: on / off   \u00B7   Right-click: settings   \u00B7   Drag a header to move it   \u00B7   Type to search";
	private static final String DEFAULT_HINT =
			"Click a module to switch it, right-click for its settings, or just type to search";

	private static Tab tab = Tab.ALL;
	/** The floating category panels, or the window with pages. The menu opens on whichever the player prefers. */
	private static boolean panelMode;
	private static final float MIN_BAR_WIDTH = 480;
	private static final float BAR = 32;
	private static final float BAR_TOP = 9;
	private static final float BAR_FIELD_HEIGHT = 20;
	private static final List<Tab> PAGE_BUTTONS = List.of(Tab.FAVOURITES, Tab.ACTIVE, Tab.PEOPLE, Tab.WAYPOINTS, Tab.PROFILES,
			Tab.KEYS, Tab.APPEARANCE);
	private static final String SOURCE_CODE = "https://github.com/antondzjuba123-dev/bloodlust-source";
	private static final String PATREON = "https://www.patreon.com/bloodlustclient";
	private static ModuleOrder order = ModuleOrder.DEFAULT;
	/** How far down each page was scrolled when it was left, so that coming back puts you where you were. */
	private static final Map<Tab, Float> SCROLLS = new EnumMap<>(Tab.class);

	private final ModuleManager modules;
	private final MenuWindow menu = Bloodlust.menuWindow();
	private final KeyCapture keys = new KeyCapture();
	private final CardGrid cards;
	private final ScrollArea scroll = new ScrollArea();
	private final WaypointList waypoints;
	private final PeopleList people;
	private final ProfileList profiles;
	private final KeyList keyList;
	private final AppearancePanel appearance;
	private final TextField search = new TextField("search", Icon.SEARCH, "Search", MAX_SEARCH_LENGTH);
	private final ToggleSwitch waypointSwitch;
	private final PanelView panelView = new PanelView(Bloodlust.panelLayout());
	/** Modules stay on the Active page after you switch them off there, in case it was a slip. */
	private final Set<Module> recentlyActive = new HashSet<>();
	/** The module whose settings are open, in place of the page it was on. */
	private @Nullable ModulePage opened;

	/** Smaller than usual if the window is too low for all the pages. */
	private float tabHeight = MAX_TAB_HEIGHT;

	private final FrameClock clock = new FrameClock();
	private final Smooth opening = new Smooth(0, 16);
	private final Smooth selection = new Smooth(tabY(tab), 18);
	private final Smooth pageChange = new Smooth(1, 14);

	/** A key that was just bound also arrives as typed text, which must not end up in the search box. */
	private boolean swallowTyping;
	/** Right Shift closes the menu, unless it was held to type a capital letter. */
	private boolean closeOnRelease;
	private Ui.@Nullable DragHandler dragging;
	private @Nullable Ui frame;
	private float windowX;
	private float windowY;
	private float windowWidth;
	private float windowHeight;
	private WindowDrag windowDrag = WindowDrag.NONE;
	/** Moving: where in the window it was grabbed. Resizing: where the mouse was on the screen. */
	private float grabX;
	private float grabY;
	private float grabWidth;
	private float grabHeight;

	public ClickGuiScreen(ModuleManager modules) {
		super(Component.literal("Bloodlust"));
		this.modules = modules;
		this.cards = new CardGrid(modules.all());
		this.waypoints = new WaypointList(Bloodlust.waypoints(), modules.waypoints);
		this.people = new PeopleList(Bloodlust.people());
		this.profiles = new ProfileList(Bloodlust.profiles());
		this.keyList = new KeyList(modules, keys);
		this.appearance = new AppearancePanel(Bloodlust.appearance(),
				this::movePanels);
		this.waypointSwitch = new ToggleSwitch(24, 13, modules.waypoints.isEnabled());
		this.recentlyActive.addAll(modules.enabled());
		this.scroll.restore(SCROLLS.getOrDefault(tab, 0F));
		panelMode = Bloodlust.appearance().floatingPanels.get();
	}

	private void movePanels() {
		minecraft.setScreen(new HudEditScreen(Bloodlust.hudLayout(), this));
	}

	/** Changes between the window and the floating panels, also for the next time the menu opens. */
	private void setPanelMode(boolean panels) {
		panelMode = panels;
		Bloodlust.appearance().floatingPanels.set(panels);
		opening.snap(0);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void removed() {
		if (search.isBlank()) {
			SCROLLS.put(tab, scroll.position());
		}

		TextRow.stopTyping();
		Bloodlust.saveConfig();
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (Bloodlust.appearance().blur.get()) {
			renderBlurredBackground(graphics);
		}

		float darkness = Bloodlust.appearance().darkness.get().floatValue() / 100;
		graphics.fill(0, 0, width, height, Theme.fade(Theme.BACKDROP, opening.get() * darkness));
	}

	@Override
	public void render(GuiGraphics graphics, int guiMouseX, int guiMouseY, float partialTick) {
		swallowTyping = false;
		Canvas canvas = new Canvas(minecraft, graphics);
		Window window = minecraft.getWindow();
		float screenX = toCanvas(minecraft.mouseHandler.getScaledXPos(window));
		float screenY = toCanvas(minecraft.mouseHandler.getScaledYPos(window));

		if (panelMode) {
			renderPanels(canvas, graphics, screenX, screenY);
			return;
		}

		dragWindow(canvas, screenX, screenY);

		MenuWindow.Frame placed = menu.frame(canvas.screenWidth(), canvas.screenHeight());
		float w = placed.width();
		float h = placed.height();
		windowX = placed.x();
		windowY = placed.y();
		windowWidth = w;
		windowHeight = h;
		tabHeight = Math.min(MAX_TAB_HEIGHT, (h - TAB_TOP - TAB_GROUP_GAP - SIDEBAR_FOOTER - 8) / Tab.values().length);

		float mouseX = screenX - windowX;
		float mouseY = screenY - windowY;
		Ui ui = new Ui(canvas, mouseX, mouseY, clock.next());

		if (dragging != null) {
			dragging.drag(mouseX);
		}

		float shown = opening.update(1, ui.seconds);
		canvas.begin(windowX, windowY);
		canvas.setAlpha(shown);
		canvas.zoom(0.99F + 0.01F * shown, w / 2, h / 2);
		drawWindow(canvas, w, h);
		drawSidebar(ui, h);

		float x = SIDEBAR + MARGIN;
		float contentWidth = w - SIDEBAR - 2 * MARGIN;
		drawHeader(ui, x, contentWidth);

		// A new page rises into place while it fades in.
		float arrived = pageChange.update(1, ui.seconds);
		canvas.multiplyAlpha(arrived);
		drawPage(ui, x, CONTENT_TOP + 6 * (1 - arrived), contentWidth, h - CONTENT_TOP - FOOTER);
		canvas.setAlpha(shown);

		String hint = ui.hint().isEmpty() ? DEFAULT_HINT : ui.hint();
		canvas.text(canvas.fit(hint, TextStyle.SMALL, contentWidth - GRIP), x, h - FOOTER / 2 - 1, TextStyle.SMALL,
				Theme.TEXT_MUTED);

		boolean overGrip = isOverGrip(mouseX, mouseY);
		drawGrip(canvas, w, h, overGrip || windowDrag == WindowDrag.RESIZE);
		canvas.end();

		if (overGrip || windowDrag == WindowDrag.RESIZE) {
			graphics.requestCursor(CursorTypes.RESIZE_ALL);
		} else if (ui.isOverClickable()) {
			graphics.requestCursor(CursorTypes.POINTING_HAND);
		}

		frame = ui;
	}

	/** The main view: a bar along the top and one floating panel for each category. */
	private void renderPanels(Canvas canvas, GuiGraphics graphics, float screenX, float screenY) {
		windowX = 0;
		windowY = 0;
		windowWidth = canvas.screenWidth();
		windowHeight = canvas.screenHeight();
		Ui ui = new Ui(canvas, screenX, screenY, clock.next());

		if (dragging != null) {
			dragging.drag(screenX);
		}

		float shown = opening.update(1, ui.seconds);
		canvas.begin(0, 0);
		canvas.setAlpha(shown);
		canvas.zoom(0.99F + 0.01F * shown, windowWidth / 2, windowHeight / 2);
		panelView.draw(ui, modules, keys, search.isBlank() ? null : modules.search(search.text()));
		drawTopBar(ui);

		String hint = ui.hint().isEmpty() ? PANELS_HINT : ui.hint();
		canvas.textCentered(canvas.fit(hint, TextStyle.SMALL, windowWidth - 24), windowWidth / 2, windowHeight - 11,
				TextStyle.SMALL, Theme.TEXT_MUTED);
		canvas.end();

		if (ui.isOverClickable()) {
			graphics.requestCursor(CursorTypes.POINTING_HAND);
		}

		frame = ui;
	}

	/** A floating bar that lines up with the row of panels below it. */
	private void drawTopBar(Ui ui) {
		Canvas canvas = ui.canvas;
		float w = Math.min(Math.max(PanelLayout.rowWidth(windowWidth), MIN_BAR_WIDTH), windowWidth - 20);
		float left = (windowWidth - w) / 2;
		float centerY = BAR_TOP + BAR / 2;
		canvas.shadow(left, BAR_TOP + 3, w, BAR, 12, Theme.fade(Theme.SHADOW, 0.8F));
		canvas.outlinedRoundRect(left, BAR_TOP, w, BAR, 6, Theme.SIDEBAR, Theme.OUTLINE);

		canvas.logo(left + 7, centerY - 11, 22, 0xFFFFFFFF);
		float nameX = left + 34;
		canvas.text("Bloodlust", nameX, centerY, TextStyle.TITLE, Theme.TEXT);
		float versionX = nameX + canvas.textWidth("Bloodlust", TextStyle.TITLE) + 6;
		String version = "v" + Bloodlust.version();
		canvas.text(version, versionX, centerY + 1.5F, TextStyle.SMALL, Theme.TEXT_MUTED);

		// Three more than the pages: the window at the start and the links at the end.
		float windowButton = left + w - 6 - (PAGE_BUTTONS.size() + 3) * 24;
		float buttonsLeft = windowButton + 24;
		Buttons.icon(ui, "view:window", Icon.GRID, windowButton + 12, centerY, Theme.TEXT_MUTED, "Change to the window",
				() -> setPanelMode(false));

		for (int i = 0; i < PAGE_BUTTONS.size(); i++) {
			Tab page = PAGE_BUTTONS.get(i);
			Buttons.icon(ui, "tab:" + page.name(), page.icon, buttonsLeft + 12 + 24 * i, centerY, Theme.TEXT_MUTED,
					page.label, () -> openPage(page));
		}

		// The game asks before it opens the browser.
		Buttons.icon(ui, "link:source", Icon.TERMINAL, buttonsLeft + 12 + 24 * PAGE_BUTTONS.size(), centerY, Theme.TEXT_MUTED,
				"Source code on GitHub", () -> ConfirmLinkScreen.confirmLinkNow(this, SOURCE_CODE));
		Buttons.icon(ui, "link:patreon", Icon.HEART, buttonsLeft + 36 + 24 * PAGE_BUTTONS.size(), centerY, Theme.TEXT_MUTED,
				"Support Bloodlust on Patreon", () -> ConfirmLinkScreen.confirmLinkNow(this, PATREON));

		canvas.rect(windowButton - 6, centerY - 8, 1, 16, Theme.OUTLINE);
		float resetX = windowButton - 14 - Buttons.textWidth(canvas, "Reset panels");
		float freeLeft = versionX + canvas.textWidth(version, TextStyle.SMALL) + 14;
		boolean showReset = resetX - 10 - freeLeft >= 90;
		float freeRight = showReset ? resetX - 10 : windowButton - 14;

		if (showReset) {
			Buttons.text(ui, "view:reset", "Reset panels", resetX, centerY - BAR_FIELD_HEIGHT / 2, BAR_FIELD_HEIGHT,
					panelView::resetLayout);
		}

		// In the middle of the screen if there is room for that.
		float searchWidth = Math.clamp(freeRight - freeLeft, 60, 200);
		float searchX = Math.clamp((windowWidth - searchWidth) / 2, freeLeft, Math.max(freeLeft, freeRight - searchWidth));
		search.draw(ui, searchX, centerY - BAR_FIELD_HEIGHT / 2, searchWidth, BAR_FIELD_HEIGHT);
	}

	/** Leaves the panels for one of the pages that need more room. */
	private void openPage(Tab page) {
		panelMode = false;
		show(page);
	}

	/** Moves or resizes the window while the mouse button is held down. */
	private void dragWindow(Canvas canvas, float screenX, float screenY) {
		float screenWidth = canvas.screenWidth();
		float screenHeight = canvas.screenHeight();

		switch (windowDrag) {
			case MOVE -> menu.place(new MenuWindow.Frame(screenX - grabX, screenY - grabY, windowWidth, windowHeight),
					screenWidth, screenHeight);
			case RESIZE -> menu.place(new MenuWindow.Frame(windowX, windowY, grabWidth + screenX - grabX,
					grabHeight + screenY - grabY), screenWidth, screenHeight);
			case NONE -> {
			}
		}
	}

	private boolean isOverGrip(float x, float y) {
		return x >= windowWidth - GRIP && x < windowWidth && y >= windowHeight - GRIP && y < windowHeight;
	}

	/** Six small dots in the bottom right corner, the usual sign that a window can be resized there. */
	private static void drawGrip(Canvas canvas, float w, float h, boolean active) {
		int color = active ? Theme.highlight() : Theme.fade(Theme.TEXT_MUTED, 0.5F);

		for (int row = 0; row < 3; row++) {
			for (int column = 0; column <= row; column++) {
				canvas.circle(w - 7 - 4 * column, h - 7 - 4 * (row - column), 0.9F, color);
			}
		}
	}

	private float toCanvas(double gui) {
		Window window = minecraft.getWindow();
		return (float) gui * window.getGuiScale() / Canvas.fitScale(window);
	}

	private static void drawWindow(Canvas canvas, float w, float h) {
		canvas.shadow(0, 5, w, h, 22, Theme.SHADOW);
		canvas.outlinedRoundRect(0, 0, w, h, RADIUS, Theme.WINDOW, Theme.OUTLINE);
		canvas.roundRect(5, 5, SIDEBAR - 5, h - 10, 6, Theme.SIDEBAR);
	}

	private void drawSidebar(Ui ui, float h) {
		Canvas canvas = ui.canvas;
		canvas.logo(14, 15, 26, 0xFFFFFFFF);
		canvas.text("Bloodlust", 46, 23.5F, TextStyle.TITLE, Theme.TEXT);
		canvas.text("Version " + Bloodlust.version(), 46, 36.5F, TextStyle.SMALL, Theme.TEXT_MUTED);

		float left = 11;
		float rowWidth = SIDEBAR - 17;
		float highlightY = selection.update(tabY(tab), ui.seconds);

		if (search.isBlank()) {
			canvas.roundRect(left, highlightY, rowWidth, tabHeight - 1, 5, Theme.TILE);
			canvas.roundRect(left, highlightY + tabHeight / 4, 2, tabHeight / 2 - 1, 1, Theme.primary());
		}

		float dividerY = tabY(Tab.FAVOURITES) - TAB_GROUP_GAP / 2 - 0.5F;
		canvas.rect(left + 6, dividerY, rowWidth - 12, 1, Theme.OUTLINE);

		for (Tab entry : Tab.values()) {
			drawTab(ui, entry, left, tabY(entry), rowWidth);
		}

		drawSidebarFooter(ui, left, h - 5 - SIDEBAR_FOOTER, rowWidth);
	}

	private void drawSidebarFooter(Ui ui, float left, float y, float width) {
		float centerY = y + SIDEBAR_FOOTER / 2;
		float step = width / 4;
		ui.canvas.rect(left + 6, y, width - 12, 1, Theme.OUTLINE);
		Buttons.icon(ui, "view:panels", Icon.PANELS, left + step * 0.5F, centerY, Theme.TEXT_MUTED, "Change to floating panels",
				() -> setPanelMode(true));
		Buttons.icon(ui, "view:hud", Icon.MOVE, left + step * 1.5F, centerY, Theme.TEXT_MUTED,
				"Move what Bloodlust shows on the screen", this::movePanels);
		// The game asks before it opens the browser.
		Buttons.icon(ui, "link:source", Icon.TERMINAL, left + step * 2.5F, centerY, Theme.TEXT_MUTED, "Source code on GitHub",
				() -> ConfirmLinkScreen.confirmLinkNow(this, SOURCE_CODE));
		Buttons.icon(ui, "link:patreon", Icon.HEART, left + step * 3.5F, centerY, Theme.TEXT_MUTED,
				"Support Bloodlust on Patreon", () -> ConfirmLinkScreen.confirmLinkNow(this, PATREON));
	}

	private void drawTab(Ui ui, Tab entry, float left, float y, float rowWidth) {
		Canvas canvas = ui.canvas;
		float centerY = y + (tabHeight - 1) / 2;
		boolean current = entry == tab && search.isBlank();
		boolean hovered = ui.button("tab:" + entry.name(), left, y, rowWidth, tabHeight, button -> show(entry));
		int color = current || hovered ? Theme.TEXT : Theme.TEXT_MUTED;
		canvas.icon(entry.icon, left + 19, centerY, 12, color);
		canvas.text(entry.label, left + 32, centerY, current ? TextStyle.STRONG : TextStyle.BODY, color);

		int count = switch (entry) {
			case FAVOURITES -> modules.favourites().size();
			case ACTIVE -> modules.enabled().size();
			case PEOPLE -> Bloodlust.people().all().size();
			case PROFILES -> Bloodlust.profiles().names().size();
			case WAYPOINTS -> Bloodlust.waypoints().here().size();
			case KEYS -> keyList.count();
			case ALL, APPEARANCE -> 0;
			default -> (int) modules.in(entry.category).stream().filter(Module::isEnabled).count();
		};

		if (count > 0) {
			canvas.textRight(Integer.toString(count), left + rowWidth - 9, centerY, TextStyle.SMALL, Theme.TEXT_MUTED);
		}
	}

	private float tabY(Tab entry) {
		return TAB_TOP + entry.ordinal() * tabHeight + (entry.isAboveLine() ? 0 : TAB_GROUP_GAP);
	}

	private void show(Tab next) {
		Tab previous = tab;
		boolean searching = !search.isBlank();
		boolean goingBack = opened != null && next == previous;
		opened = null;

		if (next != previous || searching || goingBack) {
			pageChange.snap(0);
		}

		if (!searching) {
			SCROLLS.put(previous, scroll.position());
		}

		if (next == Tab.PROFILES) {
			Bloodlust.profiles().refresh();
		}

		tab = next;
		search.set("");

		// Coming back to a page puts you where you were. Clicking the page you are on takes you to the top.
		if (next == previous && !searching && !goingBack) {
			scroll.toTop();
		} else {
			scroll.restore(SCROLLS.getOrDefault(next, 0F));
		}

		refreshRecentlyActive();
	}

	private void openModule(Module module) {
		opened = new ModulePage(module, keys);
		pageChange.snap(0);
	}

	/** Back to the page or the search results the module was on, at the same place. */
	private void closeModule() {
		opened = null;
		keys.stopListening();
		pageChange.snap(0);
	}

	private void refreshRecentlyActive() {
		recentlyActive.clear();
		recentlyActive.addAll(modules.enabled());
	}

	private void nextOrder() {
		order = order.next();
		scroll.toTop();
		refreshRecentlyActive();
	}

	/** Pages that list module cards, as opposed to people, waypoints and so on. */
	private boolean isModulePage() {
		return !search.isBlank() || tab.isAboveLine() || tab == Tab.FAVOURITES || tab == Tab.ACTIVE;
	}

	private boolean isOnWaypoints() {
		return tab == Tab.WAYPOINTS;
	}

	private void drawHeader(Ui ui, float x, float contentWidth) {
		Canvas canvas = ui.canvas;
		String title = search.isBlank() ? tab.label : "Search results";

		if (opened != null) {
			opened.drawHeader(ui, x, HEADER_CENTER, contentWidth, title, this::closeModule);
			return;
		}

		canvas.text(title, x, HEADER_CENTER, TextStyle.TITLE, Theme.TEXT);
		float afterTitle = x + canvas.textWidth(title, TextStyle.TITLE) + 9;
		float right = x + contentWidth;

		if (isOnWaypoints()) {
			boolean on = modules.waypoints.isEnabled();
			ui.button("waypoints:toggle", right - 110, HEADER_CENTER - 10, 110, 20,
					button -> modules.waypoints.setEnabled(!modules.waypoints.isEnabled()));
			waypointSwitch.draw(ui, right - 24, HEADER_CENTER, on);
			canvas.textRight("Show in the world", right - 31, HEADER_CENTER, TextStyle.SMALL, Theme.TEXT_MUTED);
			return;
		}

		if (field() != search) {
			return;
		}

		float searchWidth = Math.min(180, contentWidth * 0.42F);
		float searchX = right - searchWidth;
		search.draw(ui, searchX, HEADER_CENTER - SEARCH_HEIGHT / 2, searchWidth, SEARCH_HEIGHT);

		// Whatever is drawn after the title ends here. The buttons on the right only appear if they fit.
		float used = afterTitle;
		List<Module> visible = isModulePage() ? visibleModules() : List.of();

		if (!search.isBlank() || tab.isAboveLine()) {
			long on = visible.stream().filter(Module::isEnabled).count();
			String count = on + " of " + visible.size() + " on";
			canvas.text(count, afterTitle, HEADER_CENTER + 1, TextStyle.SMALL, Theme.TEXT_MUTED);
			used += canvas.textWidth(count, TextStyle.SMALL) + 10;
		} else if (tab == Tab.ACTIVE && !modules.enabled().isEmpty()) {
			Buttons.text(ui, "active:all_off", "Switch all off", afterTitle, HEADER_CENTER - 9, 18,
					() -> modules.enabled().forEach(module -> module.setEnabled(false)));
			used += Buttons.textWidth(canvas, "Switch all off") + 10;
		}

		if (visible.isEmpty()) {
			return;
		}

		// A search is ranked by how well it matches, so the order is not up to the player there.
		if (search.isBlank()) {
			String label = "Sort: " + order.label;
			float width = Buttons.textWidth(canvas, label);

			if (searchX - 8 - width >= used) {
				Buttons.text(ui, "order:sort", label, searchX - 8 - width, HEADER_CENTER - 9, 18, this::nextOrder);
			}
		}
	}

	private List<Module> visibleModules() {
		if (!search.isBlank()) {
			return modules.search(search.text());
		}

		List<Module> listed = tab == Tab.FAVOURITES
				? modules.favourites()
				: tab.category != null
						? modules.in(tab.category)
						: tab == Tab.ALL
								? modules.all()
								: modules.all().stream().filter(module -> module.isEnabled() || recentlyActive.contains(module)).toList();
		return order.sort(listed, recentlyActive);
	}

	private void drawPage(Ui ui, float x, float y, float width, float height) {
		if (opened != null) {
			opened.draw(ui, x, y, width, height);
			return;
		}

		if (search.isBlank() && tab == Tab.WAYPOINTS) {
			waypoints.draw(ui, x, y, width, height);
			return;
		}

		if (search.isBlank() && tab == Tab.PEOPLE) {
			people.draw(ui, x, y, width, height);
			return;
		}

		if (search.isBlank() && tab == Tab.PROFILES) {
			profiles.draw(ui, x, y, width, height);
			return;
		}

		if (search.isBlank() && tab == Tab.KEYS) {
			keyList.draw(ui, x, y, width, height);
			return;
		}

		if (search.isBlank() && tab == Tab.APPEARANCE) {
			appearance.draw(ui, x, y, width, height);
			return;
		}

		List<Module> visible = visibleModules();

		if (visible.isEmpty()) {
			drawEmpty(ui.canvas, x + width / 2, y + 60, width);
			return;
		}

		float top = scroll.begin(ui, x, y, width, height);
		// Pages that mix categories say which one each module is from.
		boolean mixed = !search.isBlank() || tab.category == null;
		scroll.end(ui, cards.draw(ui, visible, x, top, width, y, height, mixed, this::openModule));
	}

	private void drawEmpty(Canvas canvas, float centerX, float y, float width) {
		boolean searching = !search.isBlank();
		String title = searching
				? "Nothing matches \u201C" + canvas.fit(search.text(), TextStyle.STRONG, width - 130) + "\u201D"
				: tab == Tab.FAVOURITES ? "No favourites yet" : "Nothing is switched on";
		canvas.textCentered(title, centerX, y, TextStyle.STRONG, Theme.TEXT);
		canvas.textCentered(searching ? "Try a module name or a category"
						: tab == Tab.FAVOURITES ? "Point at a module and click its star" : "Modules you switch on show up here",
				centerX, y + 16, TextStyle.SMALL, Theme.TEXT_MUTED);
	}

	private float toWindowX(double guiX) {
		Window window = minecraft.getWindow();
		return (float) guiX * window.getGuiScale() / Canvas.fitScale(window) - windowX;
	}

	private float toWindowY(double guiY) {
		Window window = minecraft.getWindow();
		return (float) guiY * window.getGuiScale() / Canvas.fitScale(window) - windowY;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (frame == null || event.button() != Ui.LEFT_BUTTON && event.button() != Ui.RIGHT_BUTTON) {
			return false;
		}

		float x = toWindowX(event.x());
		float y = toWindowY(event.y());
		Optional<Ui.Region> hit = frame.regionAt(x, y);

		if (hit.isEmpty() || !keys.isControl(hit.get().id())) {
			keys.stopListening();
		}

		if (hit.isEmpty() || !TextRow.isTypingIn(hit.get().id())) {
			TextRow.stopTyping();
		}

		if (hit.isEmpty()) {
			return startWindowDrag(event, x, y, doubleClick);
		}

		Ui.Region region = hit.get();
		region.onPress().press(event.button());

		if (panelMode) {
			panelView.startDrag(toCanvas(event.x()), toCanvas(event.y()), windowWidth, windowHeight);
		}

		if (region.onDrag() != null && event.button() == Ui.LEFT_BUTTON) {
			dragging = region.onDrag();
			dragging.drag(x);
		} else {
			Sounds.click();
		}

		return true;
	}

	/**
	 * Called for a click that hit no control. The bottom right corner resizes the window, the strip along the top moves
	 * it, and a double click on that strip puts it back in the middle.
	 */
	private boolean startWindowDrag(MouseButtonEvent event, float x, float y, boolean doubleClick) {
		if (panelMode || event.button() != Ui.LEFT_BUTTON) {
			return false;
		}

		if (isOverGrip(x, y)) {
			windowDrag = WindowDrag.RESIZE;
			grabX = toCanvas(event.x());
			grabY = toCanvas(event.y());
			grabWidth = windowWidth;
			grabHeight = windowHeight;
			Sounds.click();
			return true;
		}

		if (x >= 0 && x < windowWidth && y >= 0 && y < TITLE_BAR) {
			if (doubleClick) {
				menu.reset();
			} else {
				windowDrag = WindowDrag.MOVE;
				grabX = x;
				grabY = y;
			}

			return true;
		}

		return false;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		panelView.release();
		windowDrag = WindowDrag.NONE;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (panelMode) {
			panelView.scroll(toWindowX(mouseX), toWindowY(mouseY), scrollY, !search.isBlank());
			return true;
		}

		if (opened != null) {
			opened.scroll(scrollY);
			return true;
		}

		if (!search.isBlank()) {
			scroll.scroll(scrollY);
			return true;
		}

		switch (tab) {
			case WAYPOINTS -> waypoints.scroll(scrollY);
			case PEOPLE -> people.scroll(scrollY);
			case PROFILES -> profiles.scroll(scrollY);
			case KEYS -> keyList.scroll(scrollY);
			case APPEARANCE -> appearance.scroll(scrollY);
			default -> scroll.scroll(scrollY);
		}

		return true;
	}

	/** Where typed text goes. Some pages have no modules to search for, but need names. */
	private TextField field() {
		if (panelMode) {
			return search;
		}

		return switch (tab) {
			case WAYPOINTS -> waypoints.name;
			case PEOPLE -> people.name;
			case PROFILES -> profiles.name;
			case KEYS -> keyList.name;
			default -> search;
		};
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (keys.isListening()) {
			finishListening(event.key());
			return true;
		}

		if (TextRow.isTyping()) {
			TextRow.keyPressed(event);
			return true;
		}

		switch (event.key()) {
			case Bloodlust.GUI_KEY -> closeOnRelease = true;
			case InputConstants.KEY_ESCAPE -> {
				if (opened != null) {
					closeModule();
				} else if (field().text().isEmpty()) {
					onClose();
				} else {
					field().set("");
					scroll.toTop();
				}
			}
			case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> {
				switch (tab) {
					case WAYPOINTS -> waypoints.addHere();
					case PEOPLE -> people.add(Relation.FRIEND);
					case PROFILES -> profiles.saveTyped();
					default -> {
					}
				}
			}
			default -> {
				if (field().keyPressed(event)) {
					opened = null;
					scroll.toTop();
				}
			}
		}

		return true;
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		if (event.key() == Bloodlust.GUI_KEY && closeOnRelease) {
			onClose();
			return true;
		}

		return super.keyReleased(event);
	}

	private void finishListening(int key) {
		switch (key) {
			// Escape cancels, and the menu key stays reserved for the menu.
			case InputConstants.KEY_ESCAPE, Bloodlust.GUI_KEY -> keys.stopListening();
			case InputConstants.KEY_BACKSPACE, InputConstants.KEY_DELETE -> keys.bind(Module.NO_KEY);
			default -> keys.bind(key);
		}

		swallowTyping = true;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		closeOnRelease = false;

		if (TextRow.isTyping()) {
			TextRow.charTyped(event);
			return true;
		}

		if (swallowTyping || keys.isListening() || !field().charTyped(event)) {
			return false;
		}

		opened = null;
		scroll.toTop();
		return true;
	}

	private enum WindowDrag {
		NONE,
		MOVE,
		RESIZE
	}

	/** Where a control was last drawn, in window pixels. Lets the in-game tests click real controls. */
	public Optional<double[]> locate(String id) {
		if (frame == null) {
			return Optional.empty();
		}

		float scale = Canvas.fitScale(Minecraft.getInstance().getWindow());
		return frame.region(id).map(Ui.Region::bounds).filter(b -> b.width() > 0 && b.height() > 0).map(b -> new double[] {
				(windowX + b.x() + b.width() / 2) * scale, (windowY + b.y() + b.height() / 2) * scale});
	}
}
