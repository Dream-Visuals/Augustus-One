package net.augustus.modules.render;

import java.awt.Color;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiFunction;
import net.augustus.ClientManagers;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.modes.targetesp.AbstractTargetEspMode;
import net.augustus.modules.modes.targetesp.BoxTargetEspMode;
import net.augustus.modules.modes.targetesp.HitBoxTargetEspMode;
import net.augustus.modules.modes.targetesp.NoneTargetEspMode;
import net.augustus.modules.modes.targetesp.SigmaTargetEspMode;
import net.augustus.modules.render.helper.HitMarkerPopup;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.ModeSetting;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.options.TargetEspModuleOption;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;
import org.lwjgl.opengl.GL11;

public class TargetESP extends Module implements RenderListener, AttackEntityListener {
   private final MultiOptionSetting modules = new MultiOptionSetting(this, "Modules", TargetEspModuleOption.values());
   private final ModeSetting mode;
   public final BlurShadowSettings blurShadowSettings;
   private final BooleanValue critVisualizer;
   private final ColorSetting critVisualizerColor;
   private final BooleanValue bestAimPoint;
   private final DoubleValue bestAimPointSize;
   public final ColorSetting bestAimPointColor;
   private final DoubleValue duration;
   private final CopyOnWriteArrayList hitMarkerPopups;

   public TargetESP() {
      super("TargetESP", "ZielAußersinnlicheWahrnehmung", new Color(212, 133, 76), Categorys.RENDER);
      BiFunction[] biFunctions = new BiFunction[]{
         (obj, obj2) -> new NoneTargetEspMode((TargetESP)obj, (SettingGroup)obj2),
         (obj3, obj4) -> new BoxTargetEspMode((TargetESP)obj3, (SettingGroup)obj4),
         (obj5, obj6) -> new HitBoxTargetEspMode((TargetESP)obj5, (SettingGroup)obj6),
         (obj7, obj8) -> new SigmaTargetEspMode((TargetESP)obj7, (SettingGroup)obj8)
      };
      this.mode = new ModeSetting(this, "Mode", "Box", biFunctions);
      this.blurShadowSettings = ((BlurShadowSettings)new BlurShadowSettings(this)
            .withCustomShadowColor(Color.black)
            .withVisibility(() -> this.isBlurShadowVisible()))
         .disableBlurByDefault();
      this.critVisualizer = new BooleanValue(this, "CritVisualizer", true);
      ColorSetting colorSetting3 = new ColorSetting(this, "CritVisualizerColor", new Color(255, 164, 75)).withRainbowDefault(true).withDefaultRainbowSpeed(50);
      BooleanValue critVisualizer2 = this.critVisualizer;
      BooleanValue booleanValue = critVisualizer2;
      this.critVisualizerColor = (ColorSetting)colorSetting3.withVisibility(() -> booleanValue.getValue());
      this.bestAimPoint = new BooleanValue(this, "BestAimPoint", false);
      DoubleValue bestAimPointSizeSetting = new DoubleValue(this, "BestAimPointSize", 0.3, 0.01, 1.0, 2);
      critVisualizer2 = this.bestAimPoint;
      BooleanValue booleanValue2 = critVisualizer2;
      this.bestAimPointSize = bestAimPointSizeSetting.visibleWhen(() -> booleanValue2.getValue());
      ColorSetting colorSetting4 = new ColorSetting(this, "bestAimPointColor", new Color(41, 146, 222));
      final BooleanValue bestAimPoint2 = this.bestAimPoint;
      this.bestAimPointColor = (ColorSetting)colorSetting4.withVisibility(() -> bestAimPoint2.getValue());
      DoubleValue durationSetting = new DoubleValue(this, "Duration", 1000.0, 100.0, 4000.0, 0);
      final BooleanValue critVisualizer3 = this.critVisualizer;
      this.duration = durationSetting.visibleWhen(() -> critVisualizer3.getValue());
      this.hitMarkerPopups = new CopyOnWriteArrayList();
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
      this.toggleEventSubscription(1);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.getActiveTarget() != null) {
         boolean flag = mc.f_28396371.f_80036488 > 0.0F
            && !mc.f_28396371.f_47825615
            && !mc.f_28396371.m_05676876()
            && !mc.f_28396371.m_26067036()
            && !mc.f_28396371.m_27258118(C_26934808.f_80991810)
            && mc.f_28396371.f_03824457 == null
            && mc.f_81460813.f_38514196 instanceof C_74425583;
         this.hitMarkerPopups.add(new HitMarkerPopup(flag ? "Crit!" : "Hit!", mc.f_81460813.f_94083482, System.currentTimeMillis()));
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      C_74425583 activeTarget = this.getActiveTarget();
      if (activeTarget != null && this.mode.getAbstractSubMode() != null) {
         RenderUtil.begin3DRender();
         ((AbstractTargetEspMode)this.mode.getAbstractSubMode()).renderTargetEsp(activeTarget);
         RenderUtil.end3DRender();
      }

      if (this.critVisualizer.getValue()) {
         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, -1100000.0F);

         for (int i = 0; i < this.hitMarkerPopups.size(); i++) {
            HitMarkerPopup hitMarkerPopup = (HitMarkerPopup)this.hitMarkerPopups.get(i);
            int colorInt = this.critVisualizerColor.getColorInt(i);
            if (HitMarkerPopup.getCreatedAtMs(hitMarkerPopup) + this.duration.getValue() < System.currentTimeMillis()) {
               this.hitMarkerPopups.remove(hitMarkerPopup);
            } else {
               double d = HitMarkerPopup.getPosition(hitMarkerPopup).f_96140729 - mc.m_64046137().getRenderPosX();
               double d2 = HitMarkerPopup.getPosition(hitMarkerPopup).f_95060918 - mc.m_64046137().getRenderPosY();
               double d3 = HitMarkerPopup.getPosition(hitMarkerPopup).f_88390642 - mc.m_64046137().getRenderPosZ();
               C_37925375.m_55305366();
               C_37925375.m_89474766(d, d2, d3);
               C_37925375.m_51248307(-mc.m_64046137().f_72637476, 0.0F, 1.0F, 0.0F);
               Minecraft minecraft = Minecraft.m_20213497();
               float f2;
               if (minecraft.f_58088711.f_33865429 == 2) {
                  f2 = -mc.m_64046137().f_56957493;
               } else {
                  f2 = mc.m_64046137().f_56957493;
               }

               C_37925375.m_51248307(f2, 1.0F, 0.0F, 0.0F);
               C_37925375.m_55521633(-0.02, -0.02, 0.02);
               C_37925375.m_94091499(true);
               C_37925375.m_96682108();
               C_37925375.m_33736929();
               mc.f_21497584
                  .m_27673420(HitMarkerPopup.getText(hitMarkerPopup), -mc.f_21497584.m_09235706(HitMarkerPopup.getText(hitMarkerPopup)) / 2.0F, -4.0F, colorInt);
               C_37925375.m_23590488();
            }
         }

         GL11.glDisable(32823);
         GL11.glPolygonOffset(1.0F, 1100000.0F);
      }

      if (this.bestAimPoint.getValue() && activeTarget != null) {
         RenderUtil.begin3DRender();
         C_94584382 vec = RotationUtil.getInterpolatedBestHitVec(activeTarget, partialTicks, 100, 80)
            .m_88858529(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());
         float f3 = (float)this.bestAimPointSize.getValue() / 10.0F;
         RenderUtil.setGlColor(this.bestAimPointColor.getColorInt(0));
         RenderUtil.drawFilledBox(vec.f_96140729 - f3, vec.f_95060918 - f3, vec.f_88390642 - f3, vec.f_96140729 + f3, vec.f_95060918 + f3, vec.f_88390642 + f3);
         RenderUtil.end3DRender();
      }
   }

   public C_74425583 getActiveTarget() {
      C_74425583 entity;
      if (ClientManagers.moduleManager.killAura.isToggled()
         && ClientManagers.moduleManager.killAura.target != null
         && TargetEspModuleOption.KILL_AURA.isSelected()) {
         entity = ClientManagers.moduleManager.killAura.target;
      } else if (ClientManagers.moduleManager.aimBot.isToggled()
         && ClientManagers.moduleManager.aimBot.target != null
         && TargetEspModuleOption.AIM_BOT.isSelected()) {
         entity = ClientManagers.moduleManager.aimBot.target;
      } else if (ClientManagers.moduleManager.aimAssist.isToggled()
         && ClientManagers.moduleManager.aimAssist.target != null
         && TargetEspModuleOption.AIM_ASSIST.isSelected()) {
         entity = ClientManagers.moduleManager.aimAssist.target;
      } else if (TargetEspModuleOption.AUTO_ROD.isSelected()
         && ClientManagers.moduleManager.autoRod.isToggled()
         && ClientManagers.moduleManager.autoRod.getTarget() != null) {
         entity = ClientManagers.moduleManager.autoRod.getTarget();
      } else if (TargetEspModuleOption.AUTO_ROD.isSelected()
         && ClientManagers.moduleManager.autoRodNew.isToggled()
         && ClientManagers.moduleManager.autoRodNew.getTarget() != null) {
         entity = ClientManagers.moduleManager.autoRodNew.getTarget();
      } else {
         entity = this.getCrosshairTarget();
      }

      return entity;
   }

   private C_74425583 getCrosshairTarget() {
      if (!TargetEspModuleOption.LEGIT.isSelected()) {
         return null;
      } else {
         Rotation rotation = new Rotation(mc.f_28396371.f_80130373, mc.f_28396371.f_03549461);
         double d = 0.5;
         double d2 = 6.0;
         C_24654288 hit = RayTraceUtil.rayTraceEntity(1.0F, rotation, d2, d);
         return hit == null
               || !(hit.f_38514196 instanceof C_74425583)
               || hit.f_38514196 instanceof C_40996800 && CombatTargetUtil.hasProtectionEffect((C_40996800)hit.f_38514196)
            ? null
            : (C_74425583)hit.f_38514196;
      }
   }

   private boolean isBlurShadowVisible() {
      return !this.mode.getSelectedValue().equals("None");
   }
}
