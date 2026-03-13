package com.example.skill;

import net.minecraft.network.chat.Component;

public enum SkillType {
	NONE("", "none"),
	PERMANENT_JUMP_BOOST("modid.skill.permanent_jump_boost", "permanent_jump_boost");

	private static final String TAG_PREFIX = "modid.skill.";

	private final String translationKey;
	private final String id;

	SkillType(String translationKey, String id) {
		this.translationKey = translationKey;
		this.id = id;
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

	public Component getDisplayName() {
		if (this == NONE) {
			return Component.literal("none");
		}

		return Component.translatable(this.translationKey);
	}

	public static SkillType fromTag(String tag) {
		for (SkillType skillType : values()) {
			if (!skillType.getTag().isEmpty() && skillType.getTag().equals(tag)) {
				return skillType;
			}
		}

		return NONE;
	}
}
