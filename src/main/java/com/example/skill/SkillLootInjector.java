package com.example.skill;

import com.example.item.ModItems;
import java.util.Set;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class SkillLootInjector {
	private static final Set<ResourceKey<net.minecraft.world.level.storage.loot.LootTable>> TARGET_TABLES = Set.of(
		BuiltInLootTables.NETHER_BRIDGE,
		BuiltInLootTables.BASTION_BRIDGE,
		BuiltInLootTables.BASTION_HOGLIN_STABLE,
		BuiltInLootTables.BASTION_OTHER,
		BuiltInLootTables.BASTION_TREASURE
	);

	private static final int ADRENALINE_WEIGHT = 5;
	private static final int BERSERK_WEIGHT = 5;
	private static final int BLOODLUST_WEIGHT = 4;
	private static final int JUMP_BOOST_II_WEIGHT = 8;
	private static final int JUMP_BOOST_I_WEIGHT = 12;
	private static final int DIVINE_PROTECTION_WEIGHT = 2;
	private static final int EMPTY_WEIGHT = 42;

	private SkillLootInjector() {
	}

	public static void register() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!source.isBuiltin() || !TARGET_TABLES.contains(key)) {
				return;
			}

			tableBuilder.withPool(LootPool.lootPool()
				.setRolls(ConstantValue.exactly(1.0F))
				.add(EmptyLootItem.emptyItem().setWeight(EMPTY_WEIGHT))
				.add(LootItem.lootTableItem(ModItems.getSkillBook(SkillType.PERMANENT_JUMP_BOOST_I)).setWeight(JUMP_BOOST_I_WEIGHT))
				.add(LootItem.lootTableItem(ModItems.getSkillBook(SkillType.PERMANENT_JUMP_BOOST_II)).setWeight(JUMP_BOOST_II_WEIGHT))
				.add(LootItem.lootTableItem(ModItems.getSkillBook(SkillType.ADRENALINE)).setWeight(ADRENALINE_WEIGHT))
				.add(LootItem.lootTableItem(ModItems.getSkillBook(SkillType.BERSERK)).setWeight(BERSERK_WEIGHT))
				.add(LootItem.lootTableItem(ModItems.getSkillBook(SkillType.BLOODLUST)).setWeight(BLOODLUST_WEIGHT))
				.add(LootItem.lootTableItem(ModItems.getSkillBook(SkillType.DIVINE_PROTECTION)).setWeight(DIVINE_PROTECTION_WEIGHT))
			);
		});
	}
}
