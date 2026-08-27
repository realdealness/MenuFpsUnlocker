package me.realdealness.menufpsunlocker.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import me.realdealness.menufpsunlocker.MenuFpsUnlockerConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

  @Shadow public ClientWorld world;
  @Shadow public Screen currentScreen;
  @Shadow public Overlay overlay;
  @Shadow @Final public GameOptions options;

  @Shadow public abstract int getFramerateLimit();

  @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
  private void menufpsunlocker$overrideMenuFps(CallbackInfoReturnable<Integer> cir) {
    if (this.world == null && (this.currentScreen != null || this.overlay != null)) {
      if (MenuFpsUnlockerConfig.INSTANCE != null) {
        if (MenuFpsUnlockerConfig.INSTANCE.useCustomFps) {
          int limit = MenuFpsUnlockerConfig.INSTANCE.customFpsLimit;
          cir.setReturnValue(limit >= 610 ? 260 : limit);
        } else {
          cir.setReturnValue((int) this.options.maxFps);
        }
      }
    }
  }

  @Inject(method = "render", at = @At("TAIL"))
  private void menufpsunlocker$enforceHighFpsLimitAtTail(boolean tick, CallbackInfo ci) {
    if (this.world == null && (this.currentScreen != null || this.overlay != null)) {
      if (MenuFpsUnlockerConfig.INSTANCE != null && MenuFpsUnlockerConfig.INSTANCE.useCustomFps) {
        int limit = MenuFpsUnlockerConfig.INSTANCE.customFpsLimit;
        if (limit > 250 && limit < 610) {
          RenderSystem.limitDisplayFPS(limit);
        }
      }
    }
  }
}
