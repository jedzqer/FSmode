package com.example.item;

import com.example.SkillMod;
import com.example.skill.SkillType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;

public final class ModItems {
	private static final Map<SkillType, Item> SKILL_BOOKS = new EnumMap<>(SkillType.class);

	private ModItems() {
	}

	public static void register() {
		for (SkillType skillType : SkillType.values()) {
			if (skillType == SkillType.NONE) {
				continue;
			}

			Identifier itemId = Identifier.fromNamespaceAndPath(SkillMod.MOD_ID, skillType.getBookItemPath());
			Item book = Registry.register(
				BuiltInRegistries.ITEM,
				itemId,
				new SkillBookItem(
					skillType,
					new Item.Properties()
						.setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), itemId))
						.stacksTo(1)
						.rarity(Rarity.UNCOMMON)
						.component(DataComponents.LORE, createSkillBookLore(skillType))
						.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
				)
			);
			SKILL_BOOKS.put(skillType, book);
		}

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
			for (Item book : SKILL_BOOKS.values()) {
				entries.accept(book);
			}
		});
	}

	public static Item getSkillBook(SkillType skillType) {
		return SKILL_BOOKS.get(skillType);
	}

	private static ItemLore createSkillBookLore(SkillType skillType) {
		List<Component> lines = java.util.Arrays.stream(skillType.getBookDescriptionLineKeys())
			.<Component>map(key -> Component.translatable(key).withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)))
			.toList();
		return new ItemLore(lines);
	}
}
