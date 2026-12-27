package net.augustus.modules.modes.targetesp;

import java.awt.Color;
import net.augustus.modules.render.TargetESP;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_74425583;

public abstract class AbstractColoredTargetEspMode extends AbstractTargetEspMode {
   private final ColorSetting color;
   private final BooleanValue hitColorBoolean;
   private final ColorSetting hitColor;

   public AbstractColoredTargetEspMode(TargetESP targetESP, SettingGroup doubleValue, String str) {
      super(targetESP, doubleValue, str);
      String str2 = str + "Color";
      Color color2 = new Color(41, 146, 222, 120);
      ColorSetting colorSetting = new ColorSetting(targetESP, str2, color2, doubleValue);
      colorSetting = (ColorSetting)colorSetting.withDisplayName("Color");
      this.color = (ColorSetting)colorSetting.withVisibility(() -> this.isSelected());
      this.hitColorBoolean = (BooleanValue)((BooleanValue)new BooleanValue(targetESP, str + "HitColorBoolean", true, doubleValue).withDisplayName("Hit color"))
         .withVisibility(() -> this.isSelected());
      String str6 = str + "HitColor";
      color2 = new Color(255, 0, 0, 120);
      this.hitColor = (ColorSetting)((ColorSetting)new ColorSetting(targetESP, str6, color2, doubleValue).withDisplayName("Hit color"))
         .withVisibility(() -> this.isHitColorVisible());
   }

   public float getInterpolatedRenderX(C_74425583 entity) {
      return (float)(entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosX());
   }

   public float getInterpolatedRenderY(C_74425583 entity) {
      return (float)(entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosY());
   }

   public float getInterpolatedRenderZ(C_74425583 entity) {
      return (float)(entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosZ());
   }

   public int getTargetColor(C_74425583 entity) {
      int n;
      if (this.hitColorBoolean.getValue() && entity.f_51635995 != 0) {
         n = this.hitColor.getColorInt(0);
      } else {
         n = this.color.getColorInt(0);
      }

      return n;
   }

   private boolean isHitColorVisible() {
      return this.isSelected() && this.hitColorBoolean.getValue();
   }
}
