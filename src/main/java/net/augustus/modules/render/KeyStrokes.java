package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;

public class KeyStrokes extends Module implements RenderListener {
   public final KeyStrokeTile keyW = new KeyStrokeTile("W", mc.f_58088711.f_15607202, 20, 0, 18, 18);
   public final KeyStrokeTile keyA = new KeyStrokeTile("A", mc.f_58088711.f_20678369, 0, 20, 18, 18);
   public final KeyStrokeTile keyS = new KeyStrokeTile("S", mc.f_58088711.f_46759128, 20, 20, 18, 18);
   public final KeyStrokeTile keyD = new KeyStrokeTile("D", mc.f_58088711.f_25268871, 40, 20, 18, 18);
   public final KeyStrokeTile keyLmb = new KeyStrokeTile("LMB", mc.f_58088711.f_16700522, 0, 40, 28, 18);
   public final KeyStrokeTile keyRmb = new KeyStrokeTile("RMB", mc.f_58088711.f_49149367, 30, 40, 28, 18);
   public final ColorSetting backgroundColor = new ColorSetting(this, "BackGroundColor", new Color(0, 0, 0, 100));
   public final ColorSetting backgroundColorPressed = new ColorSetting(this, "BackGroundColorPressed", new Color(100, 100, 100, 100));
   public final ColorSetting keyColor = new ColorSetting(this, "KeyColor", Color.LIGHT_GRAY);
   public final ColorSetting keyColorPressed = new ColorSetting(this, "KeyColorPressed", Color.white);
   public final DoubleValue scale = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 1);
   public final DoubleValue fadeSpeed = new DoubleValue(this, "FadeSpeed", 300.0, 0.0, 1000.0, 0);
   public final DoubleValue x = new DoubleValue(this, "X", 80.0, 0.0, 100.0, 2);
   public final DoubleValue y = new DoubleValue(this, "Y", 80.0, 0.0, 100.0, 2);
   public final BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black);
   private final java.util.ArrayList<KeyStrokeTile> tiles = new java.util.ArrayList();

   public KeyStrokes() {
      super("KeyStrokes", "TastenStreicheln", new Color(95, 218, 222), Categorys.RENDER);
      this.tiles.add(this.keyW);
      this.tiles.add(this.keyA);
      this.tiles.add(this.keyS);
      this.tiles.add(this.keyD);
      this.tiles.add(this.keyLmb);
      this.tiles.add(this.keyRmb);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      C_37925375.m_55305366();
      C_37925375.m_55521633(1.0 / sr.m_51467571(), 1.0 / sr.m_51467571(), 1.0);
      C_37925375.m_55521633(this.scale.getValue(), this.scale.getValue(), 1.0);
      double d = mc.f_31800787 / this.scale.getValue();
      double d2 = mc.f_74192110 / this.scale.getValue();
      int n = C_45510667.m_78771816(d);
      int n2 = C_45510667.m_78771816(d2);
      int n3 = (int)((n - 58) * (this.x.getValue() / 100.0));
      int n4 = (int)((n2 - 58) * (this.y.getValue() / 100.0));

      for (KeyStrokeTile keyStrokeTile : this.tiles) {
         keyStrokeTile.render(n3, n4);
      }

      C_37925375.m_23590488();
      RenderUtil.resetGlColorState();
   }
}
