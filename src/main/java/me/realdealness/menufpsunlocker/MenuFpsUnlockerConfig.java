package me.realdealness.menufpsunlocker;

import me.contaria.speedrunapi.config.SpeedrunConfigAPI;
import me.contaria.speedrunapi.config.api.SpeedrunConfig;
import me.contaria.speedrunapi.config.api.SpeedrunOption;
import me.contaria.speedrunapi.config.api.annotations.Config;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.AbstractButtonWidget;
import net.minecraft.client.options.DoubleOption;
import net.minecraft.text.LiteralText;

import java.lang.reflect.Field;

@Environment(EnvType.CLIENT)
public class MenuFpsUnlockerConfig implements SpeedrunConfig {
  
  public static MenuFpsUnlockerConfig INSTANCE;

  @Config
  public boolean useCustomFps = false;

  @Config
  public int customFpsLimit = 60;

  @Override
  public String modID() {
    return "menufpsunlocker";
  }

  {
    MenuFpsUnlockerConfig.INSTANCE = this;
  }

  @Override
  public SpeedrunOption<?> parseField(Field field, SpeedrunConfig config, String... idPrefix) {
    if ("customFpsLimit".equals(field.getName())) {
      return new SpeedrunConfigAPI.CustomOption.Builder<Integer>(this, this, field, idPrefix)
        .createWidget((option, innerConfig, configStorage, optionField) -> {
          DoubleOption fpsOption = new DoubleOption(
            "speedrunapi.config.menufpsunlocker.option.customFpsLimit",
            60.0, 610.0, 10.0f,
            (opts) -> (double) this.customFpsLimit,
            (opts, val) -> {
              this.customFpsLimit = val.intValue();
              option.set(this.customFpsLimit);
            },
            (opts, opt) -> new LiteralText("")
          );
          
          AbstractButtonWidget slider = fpsOption.createButton(MinecraftClient.getInstance().options, 0, 0, 150);
          
          return new AbstractButtonWidget(0, 0, 150, 20, new LiteralText("")) {
            @Override
            public void render(net.minecraft.client.util.math.MatrixStack matrices, int mouseX, int mouseY, float delta) {
              slider.x = this.x;
              slider.y = this.y;
              slider.setWidth(this.getWidth());
              slider.active = MenuFpsUnlockerConfig.INSTANCE.useCustomFps;
              
              String text;
              if (!slider.active) {
                text = "-";
              } else if (MenuFpsUnlockerConfig.INSTANCE.customFpsLimit >= 610) {
                text = "Unlimited";
              } else {
                text = String.valueOf(MenuFpsUnlockerConfig.INSTANCE.customFpsLimit);
              }
              slider.setMessage(new LiteralText(text));
              
              slider.render(matrices, mouseX, mouseY, delta);
            }
            
            @Override public boolean mouseClicked(double mouseX, double mouseY, int button) { return slider.active && slider.mouseClicked(mouseX, mouseY, button); }
            @Override public boolean mouseReleased(double mouseX, double mouseY, int button) { return slider.active && slider.mouseReleased(mouseX, mouseY, button); }
            @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) { return slider.active && slider.mouseDragged(mouseX, mouseY, button, deltaX, deltaY); }
            @Override public boolean mouseScrolled(double mouseX, double mouseY, double amount) { return slider.active && slider.mouseScrolled(mouseX, mouseY, amount); }
            @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) { return slider.active && slider.keyPressed(keyCode, scanCode, modifiers); }
            @Override public boolean keyReleased(int keyCode, int scanCode, int modifiers) { return slider.active && slider.keyReleased(keyCode, scanCode, modifiers); }
            @Override public boolean charTyped(char chr, int modifiers) { return slider.active && slider.charTyped(chr, modifiers); }
            @Override public boolean changeFocus(boolean lookForwards) { return slider.active && slider.changeFocus(lookForwards); }
            @Override public boolean isMouseOver(double mouseX, double mouseY) { return slider.active && slider.isMouseOver(mouseX, mouseY); }
            @Override public void mouseMoved(double mouseX, double mouseY) { if (slider.active) slider.mouseMoved(mouseX, mouseY); }
          };
        })
        .build();
    }
    return SpeedrunConfig.super.parseField(field, config, idPrefix);
  }
}
