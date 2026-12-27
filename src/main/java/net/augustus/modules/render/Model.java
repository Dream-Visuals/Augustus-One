package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;

public class Model extends Module implements RenderListener, TickListener {
   public final DoubleValue xCoord = new DoubleValue(this, "X-Coord", 1.0, 0.0, 100.0, 2);
   public final DoubleValue yCoord = new DoubleValue(this, "Y-Coord", 8.0, 0.0, 100.0, 2);
   public final DoubleValue scale = new DoubleValue(this, "Scale", 30.0, 10.0, 100.0, 0);
   public final BooleanValue yawRot = new BooleanValue(this, "YawRot", true);
   private float currentYaw = 0.0F;
   private float previousYaw = 0.0F;

   public Model() {
      super("Model", "Model", new Color(252, 186, 3), Categorys.RENDER);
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
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      this.previousYaw = this.currentYaw;
      this.currentYaw = mc.f_28396371.f_80130373;
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      int n = (int)(1.0 * this.scale.getValue() / 2.0 + (sr.m_39119333() - 1.0 * this.scale.getValue()) / 100.0 * this.xCoord.getValue());
      int n2 = (int)(2.0 * this.scale.getValue() + (sr.m_16103615() - 2.0 * this.scale.getValue()) / 100.0 * this.yCoord.getValue());
      int value = (int)this.scale.getValue();
      C_57778754 thePlayer = mc.f_28396371;
      float f2 = 0.0F;
      this.renderPlayerModel(n, n2, value, 0.0F, f2, thePlayer);
      RenderUtil.resetGlColorState();
   }

   private void renderPlayerModel(int n, int n2, int n3, float f, float f2, C_57778754 player) {
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_55305366();
      C_37925375.m_60522809();
      C_37925375.m_55305366();
      C_37925375.m_36201038(n, n2, 50.0F);
      C_37925375.m_77345436(-n3, n3, n3);
      C_37925375.m_51248307(180.0F, 0.0F, 0.0F, 1.0F);
      float renderYawOffset = player.f_21972499;
      float rotationYaw = player.f_80130373;
      float rotationPitch = player.f_03549461;
      float prevRotationYawHead = player.f_28781883;
      float rotationYawHead = player.f_50412996;
      float rotationPitchHead = player.rotationPitchHead;
      C_37925375.m_51248307(135.0F, 0.0F, 1.0F, 0.0F);
      C_14999373.m_00064778();
      C_37925375.m_51248307(-135.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(-((float)Math.atan(f2 / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
      player.f_21972499 = (float)Math.atan(f / 40.0F) * 20.0F;
      player.f_80130373 = 0.0F + (this.yawRot.getValue() ? C_45510667.m_08389758(this.previousYaw - this.currentYaw, -8.0F, 8.0F) : 0.0F);
      player.f_03549461 = 0.0F;
      player.rotationPitchHead = 0.0F;
      player.f_50412996 = player.f_80130373;
      player.f_28781883 = player.f_80130373;
      C_37925375.m_36201038(0.0F, 0.0F, 0.0F);
      C_32232284 renderManager = Minecraft.m_20213497().m_64046137();
      float playerViewY = renderManager.f_72637476;
      renderManager.m_62091015(180.0F);
      renderManager.m_89820716(false);
      player.setRenderNameTag(false);
      renderManager.m_81887182(player, 0.0, 0.0, 0.0, 0.0F, 1.0F);
      player.setRenderNameTag(true);
      renderManager.m_89820716(true);
      renderManager.m_62091015(playerViewY);
      player.f_21972499 = renderYawOffset;
      player.rotationPitchHead = rotationPitchHead;
      player.f_80130373 = rotationYaw;
      player.f_03549461 = rotationPitch;
      player.f_28781883 = prevRotationYawHead;
      player.f_50412996 = rotationYawHead;
      C_37925375.m_23590488();
      C_14999373.m_94129982();
      C_37925375.m_73776498();
      C_37925375.m_79158255(C_16155876.f_37399854);
      C_37925375.m_52015173();
      C_37925375.m_79158255(C_16155876.f_46745136);
      C_37925375.m_23590488();
   }
}
