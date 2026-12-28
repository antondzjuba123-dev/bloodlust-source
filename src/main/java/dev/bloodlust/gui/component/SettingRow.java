package dev.bloodlust.gui.component;

import dev.bloodlust.gui.Ui;
import dev.bloodlust.gui.render.Canvas;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.ModeSetting;
import dev.bloodlust.setting.MultiSetting;
import dev.bloodlust.setting.NumberSetting;
import dev.bloodlust.setting.Setting;
import dev.bloodlust.setting.TextSetting;
import java.util.List;
import java.util.function.BooleanSupplier;

/** The control for one setting. */
public abstract class SettingRow {
	protected final String id;
	private BooleanSupplier shown = () -> true;

	SettingRow(String id) {
		this.id = id;
	}

	/** Whether the setting matters at the moment. */
	public final boolean isShown() {
		return shown.getAsBoolean();
	}

	/** How much room the row needs at this width. */
	public abstract float height(Canvas canvas, float width);

	public abstract void draw(Ui ui, float x, float y, float width);

	/** @param owner id of what the setting belongs to, so that every control gets an id of its own */
	public static List<SettingRow> createAll(String owner, List<Setting<?>> settings) {
		return settings.stream().map(setting -> create(owner, setting)).toList();
	}

	private static SettingRow create(String owner, Setting<?> setting) {
		SettingRow row = createFor(owner + "." + setting.id(), setting);
		row.shown = setting::isShown;
		return row;
	}

	private static SettingRow createFor(String id, Setting<?> setting) {
		return switch (setting) {
			case NumberSetting number -> new SliderRow(id, number);
			case BooleanSetting toggle -> new SwitchRow(id, toggle);
			case ModeSetting<?> mode -> new ChipsRow<>(id, mode.name(), mode);
			case MultiSetting<?> multi -> new ChipsRow<>(id, multi.name(), multi);
			case TextSetting text -> new TextRow(id, text);
			default -> throw new IllegalArgumentException("No control for " + setting.getClass());
		};
	}
}
