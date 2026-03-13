package com.example.skill;

import net.minecraft.network.chat.Component;

public enum SkillType {
	NONE("", "none", -1),
	PERMANENT_JUMP_BOOST_I("modid.skill.permanent_jump_boost_1", "permanent_jump_boost_1", 1),
	PERMANENT_JUMP_BOOST_II("modid.skill.permanent_jump_boost_2", "permanent_jump_boost_2", 2),
	ADRENALINE("modid.skill.adrenaline", "adrenaline", -1),
	BERSERK("modid.skill.berserk", "berserk", -1),
	BLOODLUST("modid.skill.bloodlust", "bloodlust", -1),
	DIVINE_PROTECTION("modid.skill.divine_protection", "divine_protection", -1);

	private static final String TAG_PREFIX = "modid.skill.";
	private static final String LEGACY_JUMP_BOOST_TAG = "modid.skill.permanent_jump_boost";

	private final String translationKey;
	private final String id;
	private final int jumpBoostAmplifier;

	SkillType(String translationKey, String id, int jumpBoostAmplifier) {
		this.translationKey = translationKey;
		this.id = id;
		this.jumpBoostAmplifier = jumpBoostAmplifier;
	}

	public String getTag() {
		if (this == NONE) {
			return "";
		}

		return TAG_PREFIX + this.id;
	}

	public String getId() {
		return this.id;
	}

	public String getBookItemPath() {
		return this.id + "_skill_book";
	}

	public String getBookDescriptionKey() {
		return "item.modid." + getBookItemPath() + ".desc";
	}

	public int getJumpBoostAmplifier() {
		return this.jumpBoostAmplifier;
	}

	public Component getDisplayName() {
		if (this == NONE) {
			return Component.literal("none");
		}

		return Component.translatable(this.translationKey);
	}

	public static SkillType fromTag(String tag) {
		if (LEGACY_JUMP_BOOST_TAG.equals(tag)) {
			return PERMANENT_JUMP_BOOST_I;
		}

		for (SkillType skillType : values()) {
			if (!skillType.getTag().isEmpty() && skillType.getTag().equals(tag)) {
				return skillType;
			}
		}

		return NONE;
	}
}
