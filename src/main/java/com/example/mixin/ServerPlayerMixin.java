package com.example.mixin;

import com.example.skill.SkillManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
	@Inject(method = "die", at = @At("HEAD"), cancellable = true)
	private void modid$triggerDivineProtection(DamageSource damageSource, CallbackInfo ci) {
		ServerPlayer player = (ServerPlayer) (Object) this;
		if (!SkillManager.tryTriggerDivineProtection(player)) {
			return;
		}

		ci.cancel();
	}

	@Inject(method = "die", at = @At("TAIL"))
	private void modid$clearTemporaryStateOnDeath(DamageSource damageSource, CallbackInfo ci) {
		ServerPlayer player = (ServerPlayer) (Object) this;
		SkillManager.clearTemporaryStateOnDeath(player);
	}
}
