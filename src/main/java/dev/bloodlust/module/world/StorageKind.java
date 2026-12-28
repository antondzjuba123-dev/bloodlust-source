package dev.bloodlust.module.world;

import dev.bloodlust.setting.Labeled;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import org.jspecify.annotations.Nullable;

/** The groups of blocks Storage Finder can show. */
public enum StorageKind implements Labeled {
	CHESTS("Chests", 0xFFB454),
	BARRELS("Barrels", 0xD08B5B),
	SHULKERS("Shulkers", 0xE08CFF),
	MACHINES("Machines", 0x9FB4D8),
	SPAWNERS("Spawners", 0xFF6B81),
	BEDS("Beds", 0x7BE495);

	private final String label;
	private final int rgb;

	StorageKind(String label, int rgb) {
		this.label = label;
		this.rgb = rgb;
	}

	@Override
	public String label() {
		return label;
	}

	int rgb() {
		return rgb;
	}

	static @Nullable StorageKind of(BlockEntity block) {
		return switch (block) {
			case ChestBlockEntity chest -> CHESTS;
			case EnderChestBlockEntity chest -> CHESTS;
			case BarrelBlockEntity barrel -> BARRELS;
			case ShulkerBoxBlockEntity box -> SHULKERS;
			case AbstractFurnaceBlockEntity furnace -> MACHINES;
			case HopperBlockEntity hopper -> MACHINES;
			case DispenserBlockEntity dispenser -> MACHINES;
			case CrafterBlockEntity crafter -> MACHINES;
			case BrewingStandBlockEntity stand -> MACHINES;
			case SpawnerBlockEntity spawner -> SPAWNERS;
			case TrialSpawnerBlockEntity spawner -> SPAWNERS;
			case BedBlockEntity bed -> BEDS;
			default -> null;
		};
	}
}
