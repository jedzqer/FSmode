package com.example.skill;

import net.minecraft.network.chat.Component;

public enum SkillType {
	NONE("", "none", SkillCategory.NONE, -1),
	PERMANENT_JUMP_BOOST_II("modid.skill.permanent_jump_boost_2", "permanent_jump_boost_2", SkillCategory.PASSIVE, 2),
	ADRENALINE("modid.skill.adrenaline", "adrenaline", SkillCategory.TRIGGER, -1),
	BERSERK("modid.skill.berserk", "berserk", SkillCategory.ACTIVE, -1),
	BLOODLUST("modid.skill.bloodlust", "bloodlust", SkillCategory.ACTIVE, -1),
	DIVINE_PROTECTION("modid.skill.divine_protection", "divine_protection", SkillCategory.TRIGGER, -1);

	private static final String TAG_PREFIX = "modid.skill.";
	private static final String LEGACY_JUMP_BOOST_TAG = "modid.skill.permanent_jump_boost";

	private final String translationKey;
	private final String id;
	private final SkillCategory category;
	private final int jumpBoostAmplifier;

	SkillType(String translationKey, String id, SkillCategory category, int jumpBoostAmplifier) {
		this.translationKey = translationKey;
		this.id = id;
		this.category = category;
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

	public String[] getBookDescriptionLineKeys() {
		return switch (this) {
			case PERMANENT_JUMP_BOOST_II -> new String[] {
				getBookDescriptionKey() + ".1",
				getBookDescriptionKey() + ".2"
			};
			case ADRENALINE, DIVINE_PROTECTION -> new String[] {
				getBookDescriptionKey() + ".1",
				getBookDescriptionKey() + ".2",
				getBookDescriptionKey() + ".3"
			};
			case BERSERK, BLOODLUST -> new String[] {
				getBookDescriptionKey() + ".1",
				getBookDescriptionKey() + ".2"
			};
			case NONE -> new String[0];
		};
	}

	public int getJumpBoostAmplifier() {
		return this.jumpBoostAmplifier;
	}

	public boolean isPassive() {
		return this.category == SkillCategory.PASSIVE;
	}

	public boolean isTrigger() {
		return this.category == SkillCategory.TRIGGER;
	}

	public boolean isActive() {
		return this.category == SkillCategory.ACTIVE;
	}

	public Component getDisplayName() {
		if (this == NONE) {
			return Component.literal("none");
		}

		return Component.translatable(this.translationKey);
	}

	public static SkillType fromTag(String tag) {
		if (LEGACY_JUMP_BOOST_TAG.equals(tag)) {
			return PERMANENT_JUMP_BOOST_II;
		}

		for (SkillType skillType : values()) {
			if (!skillType.getTag().isEmpty() && skillType.getTag().equals(tag)) {
				return skillType;
			}
		}

		return NONE;
	}

	public enum SkillCategory {
		NONE,
		PASSIVE,
		TRIGGER,
		ACTIVE
	}
}
