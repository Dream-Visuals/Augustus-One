package net.augustus.modules.render;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.StringValue;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_94584382;
import org.lwjgl.opengl.GL11;

public class ChinaHat extends Module implements RenderListener, OrientCameraListener, MotionListener {
   private final StringValue colorMode = new StringValue(this, "ColorMode", "Fade", new String[]{"Fade", "Rainbow", "Astolfo"});
   private final ColorSetting primaryColor = (ColorSetting)new ColorSetting(this, "Color1", new Color(255, 0, 0))
      .withVisibility(() -> this.isPrimaryColorVisible());
   private final ColorSetting secondaryColor = (ColorSetting)new ColorSetting(this, "Color2", new Color(0, 0, 255))
      .withVisibility(() -> this.isSecondaryColorVisible());
   private final DoubleValue rainbowAlpha = new DoubleValue(this, "Rainbow Alpha", 170.0, 0.1, 255.0, 2).visibleWhen(() -> this.isRainbowAlphaVisible());
   private final DoubleValue astolfoAlpha = new DoubleValue(this, "Astolfo Alpha", 170.0, 0.1, 255.0, 2).visibleWhen(() -> this.isAstolfoAlphaVisible());
   private final DoubleValue hatQualitiy = new DoubleValue(this, "HatQualitiy", 100.0, 8.0, 300.0, 0);
   private final DoubleValue radius = new DoubleValue(this, "Radius", 0.65, 0.1, 10.0, 3);
   private final DoubleValue height = new DoubleValue(this, "Height", 0.25, 0.1, 1.0, 3);
   private final DoubleValue yOffset = new DoubleValue(this, "Y Offset", 0.0, -0.1, 1.0, 3);
   private final DoubleValue rotationSpeed = new DoubleValue(this, "RotationSpeed", 1.0, 0.0, 360.0, 0);
   private final DoubleValue rotationOffset = new DoubleValue(this, "RotationOffset", 1.0, 0.0, 360.0, 0);
   private final BooleanValue inFirstPerson = new BooleanValue(this, "InFirstPerson", true);
   private final BooleanValue rotateWithPlayer = new BooleanValue(this, "Rotate with player", true);
   private final BooleanValue rotateWithSpoofRotations;
   private final BooleanValue rotateVertical;
   private final BooleanValue onlyWhileModuleRotation;
   private final SettingGroup outline;
   private final BooleanValue enabled;
   private final DoubleValue lineWidth;
   private final DoubleValue alpha;
   private final DoubleValue redOffset;
   private final DoubleValue greenOffset;
   private final DoubleValue blueOffset;
   private float cameraEyeHeight;
   private C_94584382 cameraOffset;
   private boolean usingSpoofedRotation;
   private float spinAngle;
   private float prevSpinAngle;

   public ChinaHat() {
      super("ChinaHat", "ChinaHut", new Color(50, 168, 139), Categorys.RENDER);
      BooleanValue booleanValue = new BooleanValue(this, "Rotate with spoof rotations", true);
      BooleanValue rotateWithPlayer2 = this.rotateWithPlayer;
      BooleanValue booleanValue2 = rotateWithPlayer2;
      this.rotateWithSpoofRotations = (BooleanValue)booleanValue.withVisibility(() -> booleanValue2.getValue());
      BooleanValue booleanValue3 = new BooleanValue(this, "Rotate vertical", false);
      final BooleanValue rotateWithPlayer3 = this.rotateWithPlayer;
      this.rotateVertical = (BooleanValue)booleanValue3.withVisibility(() -> rotateWithPlayer3.getValue());
      BooleanValue booleanValue5 = new BooleanValue(this, "Only while module rotation", true);
      final BooleanValue rotateVertical2 = this.rotateVertical;
      this.onlyWhileModuleRotation = (BooleanValue)booleanValue5.withVisibility(() -> rotateVertical2.getValue());
      this.outline = new SettingGroup(this, "Outline", false);
      this.enabled = new BooleanValue(this, "Enabled", true, this.outline);
      this.lineWidth = new DoubleValue(this, "Line-width", 2.0, 0.01, 4.0, 2, this.outline);
      this.alpha = new DoubleValue(this, "Alpha", 255.0, 0.1, 255.0, 2, this.outline);
      this.redOffset = new DoubleValue(this, "Red offset", -25.0, -255.0, 255.0, 1, this.outline);
      this.greenOffset = new DoubleValue(this, "Green offset", -25.0, -255.0, 255.0, 1, this.outline);
      this.blueOffset = new DoubleValue(this, "Blue offset", -25.0, -255.0, 255.0, 1, this.outline);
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
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(24, 100000);
   }

   @Override
   public void onPreMotion(EventMotion event) {
   }

   @Override
   public void onPostMotion() {
      this.usingSpoofedRotation = !Augustus.getInstance().getRotationController().hasNoActiveOwner();
      this.prevSpinAngle = this.spinAngle;
      if (this.rotationSpeed.getValue() == 0.0) {
         this.spinAngle = 0.0F;
      }

      this.spinAngle = (float)((this.spinAngle + this.rotationSpeed.getValue() / 20.0) % 360.0);
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.inFirstPerson.getValue() || mc.f_58088711.f_33865429 != 0) {
         C_37925375.m_55305366();
         C_37925375.m_94088189();
         C_37925375.m_12614319(770, 771);
         GL11.glEnable(2848);
         C_37925375.m_52015173();
         C_37925375.m_34926523();
         if (Config.isShaderPackLoaded()) {
            Shaders.disableTexture2D();
         }

         C_37925375.m_96682108();
         C_37925375.m_04437956();
         C_94584382 vec = this.cameraOffset.m_88858529(0.0, mc.f_58088711.f_33865429 == 0 ? 0.5 : 0.7 + this.yOffset.getValue(), 0.0);
         boolean value = this.rotateWithPlayer.getValue();
         int n = (int)this.hatQualitiy.getValue() / 2;
         double value2 = this.radius.getValue();
         double value3 = this.height.getValue();
         this.primaryColor.getColorInt(0);
         this.secondaryColor.getColorInt(0);
         double d = this.primaryColor.getRed() / 255.0;
         double d2 = this.primaryColor.getGreen() / 255.0;
         double d3 = this.primaryColor.getBlue() / 255.0;
         double d4 = this.primaryColor.getAlpha() / 255.0;
         double d5 = this.secondaryColor.getRed() / 255.0;
         double d6 = this.secondaryColor.getGreen() / 255.0;
         double d7 = this.secondaryColor.getBlue() / 255.0;
         double d8 = this.secondaryColor.getAlpha() / 255.0;
         float rotationYaw = mc.f_28396371.f_80130373;
         float f2 = value ? mc.f_28396371.f_03549461 : 0.0F;
         float f5 = (float)(this.interpolateAngle(this.prevSpinAngle, this.spinAngle, mc.getTimer().f_09102819) + this.rotationOffset.getValue());
         if (this.usingSpoofedRotation && value && this.rotateWithSpoofRotations.getValue()) {
            rotationYaw = MathStatisticsUtil.lerp(mc.f_28396371.f_28781883, mc.f_28396371.f_50412996, mc.getTimer().f_09102819);
            f2 = MathStatisticsUtil.lerp(mc.f_28396371.prevRotationPitchHead, mc.f_28396371.rotationPitchHead, mc.getTimer().f_09102819);
         }

         if (value) {
            f5 += rotationYaw;
         }

         double d9 = rotationYaw / 180.0 * Math.PI;
         C_94584382 vec2 = RotationUtil.getLookVector(0.0F, rotationYaw).scale(value2);
         C_94584382 vec3 = vec2.scale(-1.0);
         C_94584382 vec4 = new C_94584382(0.0, 1.0, 0.0);
         C_94584382 vec6 = vec4.m_19123419(vec3.m_70240096(vec2)).m_46481716();
         C_94584382 vec7 = vec2.m_88217972(vec);
         C_94584382 vec8 = vec7;
         double d10 = value2 * value2;
         C_37925375.m_89474766(0.0, this.cameraEyeHeight - (mc.f_58088711.f_33865429 == 0 ? 0.0 : 0.2) + (mc.f_28396371.m_40164672() ? -0.1 : 0.0), 0.0);
         if (this.rotateVertical.getValue()
            && (!this.onlyWhileModuleRotation.getValue() || !ClientManagers.rotationController.hasNoActiveOwner() && this.rotateWithSpoofRotations.getValue())) {
            C_37925375.m_51248307(-f2, (float)vec6.f_96140729, 0.0F, (float)vec6.f_88390642);
         }

         C_94584382 vec9 = RotationUtil.getLookVector(0.0F, f5).scale(value2);
         C_94584382 vec12 = vec9.scale(-1.0).m_70240096(vec9).m_19123419(vec4).m_46481716();
         C_94584382[] vecs = new C_94584382[n * 2 + 2];
         float[][] floatsArr = new float[vecs.length][];
         boolean flag = this.colorMode.getSelectedValue().equalsIgnoreCase("rainbow");
         boolean flag2 = this.colorMode.getSelectedValue().equalsIgnoreCase("astolfo");
         float f6 = C_45510667.m_08389758((float)this.rainbowAlpha.getValue() / 255.0F, 0.01F, 1.0F);
         float f7 = C_45510667.m_08389758((float)this.astolfoAlpha.getValue() / 255.0F, 0.01F, 1.0F);

         for (int i = 0; i <= n; i++) {
            double d11 = (double)i / n;
            C_94584382[] vecs2 = intersectCircleChord(
               this.projectOntoAxis(vec6, new C_94584382(Math.cos((d11 + 0.5) * Math.PI + d9), 0.0, Math.sin((d11 + 0.5) * Math.PI + d9)).scale(value2)),
               vec6,
               vec2,
               vec3,
               d10,
               i,
               n
            );
            C_94584382 vec15 = vecs2[0];
            C_94584382 vec16 = vecs2[1];
            C_94584382 vec17 = this.projectOntoAxis(vec12, vec15);
            C_94584382 vec18 = this.projectOntoAxis(vec12, vec16);
            double d12 = vec17.m_70240096(vec9).m_31856005() / value2 / 2.0;
            double d13 = vec18.m_70240096(vec9).m_31856005() / value2 / 2.0;
            double d14 = C_45510667.m_26112402(f5) + 180.0;
            vecs[i] = vec15;
            vecs[n * 2 + 1 - i] = vec16;
            vec15 = vec15.m_88217972(vec);
            vec16 = vec16.m_88217972(vec);
            if (flag) {
               double[] doubles = hsvToRgb((Math.atan2(vec15.f_88390642, vec15.f_96140729) / Math.PI * 180.0 + 180.0 - d14) % 360.0 / 360.0, 1.0, 1.0);
               C_37925375.m_64365553((float)doubles[0], (float)doubles[1], (float)doubles[2], f6);
            } else if (flag2) {
               int[] astolfoRgbArray = ColorUtil.getAstolfoRgbArray(
                  C_45510667.m_26112402(Math.atan2(vec15.f_88390642, vec15.f_96140729) / Math.PI * 180.0 + 180.0 - d14) + 180.0
               );
               C_37925375.m_64365553(astolfoRgbArray[0] / 255.0F, astolfoRgbArray[1] / 255.0F, astolfoRgbArray[2] / 255.0F, f7);
            } else {
               C_37925375.m_64365553(
                  MathStatisticsUtil.lerpFloat(d, d5, d12),
                  MathStatisticsUtil.lerpFloat(d2, d6, d12),
                  MathStatisticsUtil.lerpFloat(d3, d7, d12),
                  MathStatisticsUtil.lerpFloat(d4, d8, d12)
               );
            }

            floatsArr[i] = new float[]{
               C_37925375.f_82897829.f_50730622, C_37925375.f_82897829.f_19852135, C_37925375.f_82897829.f_24032310, C_37925375.f_82897829.f_38592913
            };
            GL11.glBegin(5);
            GL11.glVertex3d(vec7.f_96140729, vec7.f_95060918 - value3, vec7.f_88390642);
            GL11.glVertex3d(vec.f_96140729, vec.f_95060918, vec.f_88390642);
            GL11.glVertex3d(vec15.f_96140729, vec15.f_95060918 - value3, vec15.f_88390642);
            GL11.glEnd();
            if (flag) {
               double[] doubles2 = hsvToRgb((Math.atan2(vec16.f_88390642, vec16.f_96140729) / Math.PI * 180.0 + 180.0 - d14) % 360.0 / 360.0, 1.0, 1.0);
               C_37925375.m_64365553((float)doubles2[0], (float)doubles2[1], (float)doubles2[2], f6);
            } else if (flag2) {
               int[] astolfoRgbArray2 = ColorUtil.getAstolfoRgbArray(
                  C_45510667.m_26112402(Math.atan2(vec16.f_88390642, vec16.f_96140729) / Math.PI * 180.0 + 180.0 - d14) + 180.0
               );
               C_37925375.m_64365553(astolfoRgbArray2[0] / 255.0F, astolfoRgbArray2[1] / 255.0F, astolfoRgbArray2[2] / 255.0F, f7);
            } else {
               C_37925375.m_64365553(
                  MathStatisticsUtil.lerpFloat(d, d5, d13),
                  MathStatisticsUtil.lerpFloat(d2, d6, d13),
                  MathStatisticsUtil.lerpFloat(d3, d7, d13),
                  MathStatisticsUtil.lerpFloat(d4, d8, d13)
               );
            }

            floatsArr[n * 2 + 1 - i] = new float[]{
               C_37925375.f_82897829.f_50730622, C_37925375.f_82897829.f_19852135, C_37925375.f_82897829.f_24032310, C_37925375.f_82897829.f_38592913
            };
            GL11.glBegin(5);
            GL11.glVertex3d(vec8.f_96140729, vec8.f_95060918 - value3, vec8.f_88390642);
            GL11.glVertex3d(vec.f_96140729, vec.f_95060918, vec.f_88390642);
            GL11.glVertex3d(vec16.f_96140729, vec16.f_95060918 - value3, vec16.f_88390642);
            GL11.glEnd();
            vec7 = vec15;
            vec8 = vec16;
         }

         if (this.enabled.getValue()) {
            C_37925375.m_94091499(false);
            GL11.glEnable(2848);
            float f8 = (float)this.redOffset.getValue() / 255.0F;
            float f9 = (float)this.greenOffset.getValue() / 255.0F;
            float f10 = (float)this.blueOffset.getValue() / 255.0F;
            float f11 = C_45510667.m_08389758((float)this.alpha.getValue() / 255.0F, 0.01F, 1.0F);
            GL11.glLineWidth((float)C_45510667.m_07556073(this.lineWidth.getValue(), 0.01, 10.0));
            GL11.glBegin(3);

            for (int j = 0; j < vecs.length; j++) {
               C_94584382 vec19 = vecs[j].scale(1.0001);
               float[] floats = floatsArr[j];
               C_37925375.m_64365553(
                  C_45510667.m_08389758(floats[0] + f8, 0.0F, 1.0F),
                  C_45510667.m_08389758(floats[1] + f9, 0.0F, 1.0F),
                  C_45510667.m_08389758(floats[2] + f10, 0.0F, 1.0F),
                  f11
               );
               GL11.glVertex3d(vec19.f_96140729 + vec.f_96140729, vec19.f_95060918 + vec.f_95060918 - value3 + 0.001, vec19.f_88390642 + vec.f_88390642);
            }

            GL11.glEnd();
            C_37925375.m_94091499(true);
         }

         RenderUtil.end3DRender();
         C_37925375.m_65692258();
         RenderUtil.setGlColor(-1);
         C_37925375.m_23590488();
      }
   }

   public static C_94584382[] intersectCircleChord(C_94584382 vec, C_94584382 vec2, C_94584382 vec3, C_94584382 vec4, double d, int n, int n2) {
      double xCoord = vec.f_96140729;
      double zCoord = vec.f_88390642;
      double xCoord2 = vec2.f_96140729;
      double zCoord2 = vec2.f_88390642;
      double d2 = xCoord2 * xCoord2 + zCoord2 * zCoord2;
      double d3 = (xCoord * xCoord2 + zCoord * zCoord2) / d2;
      double d4 = xCoord * xCoord + zCoord * zCoord;
      double d5 = 0.0;
      double d6 = (d - d4) / d2 + d3 * d3;
      if (d6 > 0.0) {
         d5 = Math.sqrt(d6);
      }

      double d7 = d5 - d3;
      double d8 = -d5 - d3;
      C_94584382 vec5 = vec.m_88217972(vec2.scale(d7));
      C_94584382 vec6 = vec.m_88217972(vec2.scale(d8));
      if (n == 0) {
         vec5 = vec3;
         vec6 = vec3;
      } else if (n == n2) {
         vec5 = vec4;
         vec6 = vec4;
      }

      return new C_94584382[]{vec5, vec6};
   }

   public C_94584382 projectOntoAxis(C_94584382 vec, C_94584382 vec2) {
      C_94584382 vec3 = vec.scale(vec2.m_99608463(vec));
      C_94584382 vec4 = vec2.m_88217972(vec3);
      C_94584382 vec5 = vec2.m_70240096(vec3);
      C_94584382 vec6 = vec4;
      if (Math.abs(vec5.m_99608463(vec)) < Math.abs(vec4.m_99608463(vec))) {
         vec6 = vec5;
      }

      return vec6;
   }

   public float interpolateAngle(float f, float f2, float f3) {
      return Math.abs(f2 - f) <= 180.0F ? f + (f2 - f) * f3 : f + (360.0F - f + f2) * f3;
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      if (mc.f_58088711.f_33865429 == 0) {
         this.cameraOffset = event.getOffset();
         this.cameraEyeHeight = event.getEyeHeight();
      } else {
         this.cameraOffset = new C_94584382(0.0, 0.0, 0.0);
         this.cameraEyeHeight = ClientManagers.moduleManager.child.isToggled() && ClientManagers.moduleManager.child.editEyeHeight.getValue()
            ? 0.85F
            : mc.f_28396371.m_75246573();
      }
   }

   public static double[] hsvToRgb(double d, double d2, double d3) {
      double d4 = 0.0;
      double d5 = 0.0;
      double d6 = 0.0;
      if (d2 == 0.0) {
         d4 = d5 = d6 = (int)(d3 * 255.0 + 0.5);
      } else {
         double d7 = (d - Math.floor(d)) * 6.0;
         double d8 = d7 - Math.floor(d7);
         double d9 = d3 * (1.0 - d2);
         double d10 = d3 * (1.0 - d2 * d8);
         double d11 = d3 * (1.0 - d2 * (1.0 - d8));
         switch ((int)d7) {
            case 0:
               d4 = d3 * 255.0 + 0.5;
               d5 = d11 * 255.0 + 0.5;
               d6 = d9 * 255.0 + 0.5;
               break;
            case 1:
               d4 = d10 * 255.0 + 0.5;
               d5 = d3 * 255.0 + 0.5;
               d6 = d9 * 255.0 + 0.5;
               break;
            case 2:
               d4 = d9 * 255.0 + 0.5;
               d5 = d3 * 255.0 + 0.5;
               d6 = d11 * 255.0 + 0.5;
               break;
            case 3:
               d4 = d9 * 255.0 + 0.5;
               d5 = d10 * 255.0 + 0.5;
               d6 = d3 * 255.0 + 0.5;
               break;
            case 4:
               d4 = d11 * 255.0 + 0.5;
               d5 = d9 * 255.0 + 0.5;
               d6 = d3 * 255.0 + 0.5;
               break;
            case 5:
               d4 = d3 * 255.0 + 0.5;
               d5 = d9 * 255.0 + 0.5;
               d6 = d10 * 255.0 + 0.5;
         }
      }

      return new double[]{d4 / 255.0, d5 / 255.0, d6 / 255.0};
   }

   private boolean isAstolfoAlphaVisible() {
      return this.colorMode.getSelectedValue().equalsIgnoreCase("Astolfo");
   }

   private boolean isRainbowAlphaVisible() {
      return this.colorMode.getSelectedValue().equalsIgnoreCase("Rainbow");
   }

   private boolean isSecondaryColorVisible() {
      return this.colorMode.getSelectedValue().equalsIgnoreCase("fade");
   }

   private boolean isPrimaryColorVisible() {
      return this.colorMode.getSelectedValue().equalsIgnoreCase("fade");
   }
}
