package com.example.mixin;

import com.example.skill.SkillManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "actuallyHurt", at = @At("TAIL"))
	private void modid$healBloodlustAttacker(ServerLevel level, DamageSource damageSource, float amount, CallbackInfo ci) {
		Entity attacker = damageSource.getEntity();
		if (!(attacker instanceof ServerPlayer player)) {
			return;
		}

		LivingEntity target = (LivingEntity) (Object) this;
		if (player == target) {
			return;
		}

		SkillManager.healFromBloodlust(player, amount);
	}
}
