package at.johannes.skythunder.mixin;

import at.johannes.skythunder.config.SkythunderConfigManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpellParticle.class)
public abstract class SpellParticleMixin extends SingleQuadParticle {

    @Shadow
    protected abstract boolean isCloseToScopingPlayer();

    protected SpellParticleMixin(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
    }

    @Inject(method = "isCloseToScopingPlayer", at = @At("HEAD"), cancellable = true)
    private void skythunder$cullClosePotionParticles(CallbackInfoReturnable<Boolean> cir) {
        final boolean cull = SkythunderConfigManager.INSTANCE.getConfig().visuals.cullClosePotionParticles;
        final float cullDistance = SkythunderConfigManager.INSTANCE.getConfig().visuals.potionParticleCullDistance;
        final Player player = Minecraft.getInstance().player;

        if (cull && player != null && player.getEyePosition().distanceToSqr(this.x, this.y, this.z) < cullDistance * cullDistance) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "setAlpha", at = @At("TAIL"))
    private void skythunder$keepHiddenOnSetAlpha(float alpha, CallbackInfo ci) {
        if (this.isCloseToScopingPlayer()) {
            this.alpha = 0.0F;
        }
    }
}
