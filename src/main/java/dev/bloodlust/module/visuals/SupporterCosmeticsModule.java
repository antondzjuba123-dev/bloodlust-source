package dev.bloodlust.module.visuals;

import dev.bloodlust.Bloodlust;
import dev.bloodlust.config.SupporterList.Supporter;
import dev.bloodlust.gui.render.Icon;
import dev.bloodlust.module.Category;
import dev.bloodlust.module.Module;
import dev.bloodlust.setting.BooleanSetting;
import dev.bloodlust.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;

/**
 * Shows the capes and headpieces of the people who support Bloodlust on Patreon, to everybody who uses it. The settings
 * only change what supporters see on themselves: what others see is in the list of supporters.
 */
public final class SupporterCosmeticsModule extends Module {
	private static final ClientAsset.Texture BLOODLUST = SupporterCape.BLOODLUST.texture();
	private static final ClientAsset.Texture GOLD = SupporterCape.GOLD.texture();

	public final ModeSetting<SupporterCape> cape = add(new ModeSetting<>("cape", "Your cape", SupporterCape.BEST));
	public final ModeSetting<Headpiece> headpiece = add(new ModeSetting<>("headpiece", "On your head", Headpiece.CROWN));
	public final BooleanSetting others = add(new BooleanSetting("others", "Show on others", true));

	public SupporterCosmeticsModule() {
		super("supporter_cosmetics", "Supporter Cosmetics", "Capes, crowns and more for our Patreon supporters", Category.VISUALS,
				Icon.HEART);
		alsoKnownAs("Patreon");
		// Otherwise hardly anybody would see what the supporters wear.
		setEnabled(true);
	}

	public PlayerSkin apply(Avatar wearer, PlayerSkin skin) {
		ClientAsset.Texture texture = capeOf(wearer);
		return texture == null ? skin : new PlayerSkin(skin.body(), texture, null, skin.model(), skin.secure());
	}

	public boolean givesCape(Avatar wearer) {
		return capeOf(wearer) != null;
	}

	private ClientAsset.@Nullable Texture capeOf(Avatar wearer) {
		Supporter supporter = supporter(wearer);

		if (supporter == null) {
			return null;
		}

		return switch (wearer instanceof LocalPlayer ? cape.get() : SupporterCape.BEST) {
			case BEST, GOLD -> supporter.gold() ? GOLD : BLOODLUST;
			case BLOODLUST -> BLOODLUST;
			case NOTHING -> null;
		};
	}

	/** What the player with this entity ID has on their head. */
	Headpiece headpieceOf(int entityId) {
		Minecraft minecraft = Minecraft.getInstance();

		if (!isActive() || !(minecraft.level.getEntity(entityId) instanceof Player wearer)) {
			return Headpiece.NOTHING;
		}

		Supporter supporter = supporter(wearer);

		if (supporter == null || !supporter.gold()) {
			return Headpiece.NOTHING;
		}

		return wearer instanceof LocalPlayer ? headpiece.get() : supporter.headpiece();
	}

	private @Nullable Supporter supporter(Avatar wearer) {
		return isActive() && wearer instanceof Player player && (player instanceof LocalPlayer || others.get())
				? Bloodlust.supporters().find(player.getGameProfile().name())
				: null;
	}
}
