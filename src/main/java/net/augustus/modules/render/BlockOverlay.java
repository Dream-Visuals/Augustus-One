package net.augustus.modules.render;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import java.awt.Color;
import net.augustus.events.EventBlockOverlay;
import net.augustus.events.listeners.BlockOverlayListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_24654288.C_25850426;
import org.lwjgl.opengl.GL11;

public class BlockOverlay extends Module implements BlockOverlayListener {
   public final ColorSetting color2 = new ColorSetting(this, "Color", new Color(21, 121, 230, 65));
   public final BooleanValue blackLine = new BooleanValue(this, "BlackLine", false);
   public final BooleanValue blockFill = new BooleanValue(this, "BlockFill", true);
   public final DoubleValue lineWidth = new DoubleValue(this, "LineWidth", 5.0, 0.0, 10.0, 2);
   public final BooleanValue inAdventureMode = new BooleanValue(this, "InAdventureMode", true);
   public final BooleanValue onlyBlockFace = new BooleanValue(this, "OnlyBlockFace", false);
   public final DoubleValue blockExpand = new DoubleValue(this, "BlockExpand", 2.0, 0.8, 20.0, 2);
   public final BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this).disableBothByDefault();

   public BlockOverlay() {
      super("BlockOverlay", "Blocküberlag", new Color(26, 124, 173), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(4);
   }

   @Override
   public void onBlockOverlay(EventBlockOverlay event) {
      if (mc.f_81460813.f_92820457 == C_25850426.f_13890456) {
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_64365553(0.0F, 0.0F, 0.0F, 0.4F);
         GL11.glLineWidth(2.0F);
         C_37925375.m_52015173();
         if (Config.isShaderPackLoaded()) {
            Shaders.disableTexture2D();
         }

         C_37925375.m_94091499(false);
         float f = 0.002F;
         C_32594356 blockPos = mc.f_81460813.m_76126067();
         C_81592558 block = mc.f_26407825.m_77852500(blockPos).m_41958956();
         if (block.m_80029306() != C_89604096.f_74758574 && mc.f_26407825.m_03846112().m_17500029(blockPos)) {
            block.setBlockBoundsBasedOnState(mc.f_26407825, blockPos.m_32364273(), blockPos.m_62825721(), blockPos.m_23514936());
            int colorInt = this.color2.getColorInt(0);
            block.setBlockBoundsBasedOnState(mc.f_26407825, blockPos.m_32364273(), blockPos.m_62825721(), blockPos.m_23514936());
            double d = mc.f_28396371.f_09368719 + (mc.f_28396371.f_78826675 - mc.f_28396371.f_09368719) * mc.getTimer().f_09102819;
            double d2 = mc.f_28396371.f_93723721 + (mc.f_28396371.f_31030949 - mc.f_28396371.f_93723721) * mc.getTimer().f_09102819;
            double d3 = mc.f_28396371.f_84066837 + (mc.f_28396371.f_97691941 - mc.f_28396371.f_84066837) * mc.getTimer().f_09102819;
            double d4 = this.blockExpand.getValue() / 1000.0;
            C_82690114 box = block.m_25332652(mc.f_26407825, blockPos).m_76425512(d4, d4, d4).m_64578311(-d, -d2, -d3);
            if (this.onlyBlockFace.getValue()) {
               box = getFaceBoundingBox(box, mc.f_81460813.f_72698539);
            }

            BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
            C_82690114 box2 = box;
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderOverlayPass(box2, colorInt, shaderRenderPass));
            event.cancel();
         }

         C_37925375.m_94091499(true);
         C_37925375.m_33736929();
         if (Config.isShaderPackLoaded()) {
            Shaders.enableTexture2D();
         }

         C_37925375.m_72824863();
      }
   }

   public static C_82690114 getFaceBoundingBox(C_82690114 box, C_28786548 facing) {
      switch (facing) {
         case f_69435489:
            return new C_82690114(box.f_87518512, box.f_80314167, box.f_24562106, box.f_89130367, box.f_98553650, box.f_24562106);
         case f_85894169:
            return new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_85940458);
         case f_13837784:
            return new C_82690114(box.f_89130367, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
         case f_22873477:
            return new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_87518512, box.f_98553650, box.f_24562106);
         case f_59813843:
            return new C_82690114(box.f_87518512, box.f_98553650, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
         case f_49145803:
            return new C_82690114(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_80314167, box.f_24562106);
         default:
            return null;
      }
   }

   public void renderBoundingBoxOverlay(C_82690114 box, int n) {
      if (this.blockFill.getValue()) {
         RenderUtil.setGlColor(n);
         RenderUtil.drawFilledBox(box);
      }

      if (this.lineWidth.getValue() > 0.0) {
         if (this.blackLine.getValue()) {
            C_37925375.m_64365553(0.0F, 0.0F, 0.0F, 1.0F);
         } else {
            RenderUtil.setGlColorWithAlpha(n, 1.0F);
         }

         GL11.glLineWidth((float)this.lineWidth.getValue() / 2.0F);
         GL11.glEnable(2848);
         C_24384787.m_15065293(box);
         GL11.glDisable(2848);
         GL11.glLineWidth(1.0F);
      }

      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderOverlayPass(C_82690114 box, int n, ShaderRenderPass shaderRenderPass) {
      this.renderBoundingBoxOverlay(box, this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n)));
   }
}
