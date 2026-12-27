package net.augustus.modules.render;

import io.netty.channel.ChannelHandler;
import java.awt.Color;
import java.text.DateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.DebugInfoElementOption;
import net.augustus.utils.ByteSizeFormatter;
import net.augustus.utils.TuplePair;
import net.augustus.utils.network.NetworkStatsTrafficHandler;
import net.augustus.utils.network.ServerPingUtil;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_48895263;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_20099658.C_80598010;
import org.lwjgl.opengl.GL11;

public class DebugInformation extends Module implements RenderListener, PacketListener, TickListener {
   private final MultiOptionSetting debugInformation = new MultiOptionSetting(this, "Debug information", DebugInfoElementOption.values());
   private final DoubleValue scale = new DoubleValue(this, "Scale", 2.0, 0.5, 4.0, 2);
   private final DoubleValue posX = new DoubleValue(this, "PosX", 0.0, 0.0, 100.0, 2);
   private final DoubleValue posY = new DoubleValue(this, "PosY", 0.0, 0.0, 100.0, 2);
   private final BooleanValue fontShadow = new BooleanValue(this, "FontShadow", true);
   private final ColorSetting leftColor = new ColorSetting(this, "LeftColor", Color.white);
   private final ColorSetting rightColor = new ColorSetting(this, "RightColor", Color.lightGray);
   private final GregorianCalendar calendar = new GregorianCalendar();
   private final java.util.ArrayList<Integer> clicksPerTickHistory = new java.util.ArrayList();
   private final java.util.ArrayList<Float> speedHistory = new java.util.ArrayList();
   private int clicksThisTick = 0;
   public int cps = 0;
   private double lastPosX;
   private double lastPosZ;
   public float blocksPerSecond;

   public DebugInformation() {
      super("DebugInformation", "DebugInformation", new Color(235, 122, 52), Categorys.RENDER);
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
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      this.clicksPerTickHistory.add(this.clicksThisTick);

      while (this.clicksPerTickHistory.size() > 20) {
         this.clicksPerTickHistory.remove(0);
      }

      this.cps = 0;

      for (int n : this.clicksPerTickHistory) {
         this.cps += n;
      }

      this.clicksThisTick = 0;
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if ((packet instanceof C_48895263 || packet instanceof C0APacketSwingHand || packet instanceof C_18902094)
         && !mc.f_17639899.isHittingBlock()
         && (!(packet instanceof C_18902094) || ((C_18902094)packet).m_16292275() == 255)) {
         this.clicksThisTick++;
      }

      if (packet instanceof C_20099658) {
         if (!(packet instanceof C_80598010) && !(packet instanceof C_12465969)) {
            this.updateBlocksPerSecond(0.0F);
         } else {
            C_20099658 packet2 = (C_20099658)packet;
            double d = Math.abs(packet2.m_45198588() - this.lastPosX);
            this.updateBlocksPerSecond((float)(Math.hypot(Math.abs(packet2.m_66475275() - this.lastPosZ), d) * 20.0));
            this.lastPosX = packet2.m_45198588();
            this.lastPosZ = packet2.m_66475275();
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      GL11.glPushMatrix();
      GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
      GL11.glTranslated(this.posX.getValue() / 100.0 * mc.f_31800787, this.posY.getValue() / 100.0 * mc.f_74192110, 0.0);
      GL11.glScaled(this.scale.getValue(), this.scale.getValue(), 1.0);
      this.renderDebugLines();
      GL11.glPopMatrix();
      RenderUtil.resetGlColorState();
   }

   private void updateBlocksPerSecond(float f) {
      this.speedHistory.add(f);

      while (this.speedHistory.size() > 5) {
         this.speedHistory.remove(0);
      }

      float f2 = 0.0F;

      for (float f3 : this.speedHistory) {
         f2 += f3;
      }

      this.blocksPerSecond = (float)(Math.round(f2 / this.speedHistory.size() * 100.0F) / 100.0);
   }

   private void renderDebugLines() {
      java.util.ArrayList list = new java.util.ArrayList();
      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.FPS)) {
         String str = "FPS";
         list.add(new TuplePair(this.formatLabelWithWidth(str), Minecraft.m_10005242()));
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.PING)) {
         String str2 = "Ping";
         list.add(
            new TuplePair(
               this.formatLabelWithWidth(str2),
               ClientManagers.moduleManager.hotbar.otherPingCalculation.getValue()
                  ? ServerPingUtil.getPing()
                  : (
                     mc.m_55181026() != null && mc.m_55181026().m_00890679(mc.f_28396371.m_90846921()) != null
                        ? mc.m_55181026().m_00890679(mc.f_28396371.m_90846921()).m_77971615()
                        : 0
                  )
            )
         );
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.CPS)) {
         String str3 = "CPS";
         list.add(new TuplePair(this.formatLabelWithWidth(str3), this.cps));
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.POS_X)) {
         String str4 = "X";
         list.add(
            new TuplePair(
               this.formatLabelWithWidth(str4),
               ClientManagers.moduleManager.protector.isToggled()
                  ? C_45510667.m_80489169(mc.f_28396371.f_78826675) + ClientManagers.moduleManager.protector.getRandomXOffset()
                  : C_45510667.m_80489169(mc.f_28396371.f_78826675)
            )
         );
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.POS_Y)) {
         String str5 = "Y";
         list.add(new TuplePair(this.formatLabelWithWidth(str5), C_45510667.m_80489169(mc.f_28396371.f_31030949)));
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.POS_Z)) {
         String str6 = "Z";
         list.add(
            new TuplePair(
               this.formatLabelWithWidth(str6),
               ClientManagers.moduleManager.protector.isToggled()
                  ? C_45510667.m_80489169(mc.f_28396371.f_97691941) + ClientManagers.moduleManager.protector.getRandomZOffset()
                  : C_45510667.m_80489169(mc.f_28396371.f_97691941)
            )
         );
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.BPS)) {
         String str7 = "BPS";
         list.add(new TuplePair(this.formatLabelWithWidth(str7), this.blocksPerSecond));
      }

      ChannelHandler channelHandler = mc.m_55181026().m_35397109().f_32499547.pipeline().get(NetworkStatsTrafficHandler.class);
      if (channelHandler instanceof NetworkStatsTrafficHandler) {
         NetworkStatsTrafficHandler handler = (NetworkStatsTrafficHandler)channelHandler;
         if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.RX)) {
            String str8 = "RX";
            list.add(new TuplePair(this.formatLabelWithWidth(str8), Math.round(handler.getIncomingPacketsPerSecond()) + "/s"));
         }

         if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.TX)) {
            String str9 = "TX";
            list.add(new TuplePair(this.formatLabelWithWidth(str9), Math.round(handler.getOutgoingPacketsPerSecond()) + "/s"));
         }

         if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.DOWNLOAD)) {
            String str10 = "Download";
            list.add(new TuplePair(this.formatLabelWithWidth(str10), ByteSizeFormatter.formatBytes(handler.getReadBytesPerSecond()) + "/s"));
         }

         if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.UPLOAD)) {
            String str11 = "Upload";
            list.add(new TuplePair(this.formatLabelWithWidth(str11), ByteSizeFormatter.formatBytes(handler.getWriteBytesPerSecond()) + "/s"));
         }
      }

      Date date = null;
      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.DATE)) {
         String str12 = "Date";
         list.add(new TuplePair(this.formatLabelWithWidth(str12), DateFormat.getDateInstance(2).format(date = new Date())));
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.TIME)) {
         String str13 = "Time";
         list.add(new TuplePair(this.formatLabelWithWidth(str13), DateFormat.getTimeInstance(3).format(date == null ? new Date() : date)));
      }

      for (int i = 0; i < list.size(); i++) {
         TuplePair tuplePair = (TuplePair)list.get(i);
         TuplePair first = (TuplePair)tuplePair.getFirst();
         int n = i * mc.f_21497584.f_30706543;
         String first2 = (String)first.getFirst();
         this.drawStyledString(first2, 0, n, this.leftColor.getColorInt(0));
         first2 = tuplePair.getSecond() + "";
         int second = (Integer)first.getSecond();
         this.drawStyledString(first2, second, n, this.rightColor.getColorInt(0));
      }
   }

   private TuplePair formatLabelWithWidth(String str) {
      str = str + ": ";
      return new TuplePair(str, mc.f_21497584.m_09235706(str));
   }

   private void drawStyledString(String str, int n, int n2, int n3) {
      if (this.fontShadow.getValue()) {
         mc.f_21497584.m_27673420(str, n, n2, n3);
      } else {
         mc.f_21497584.m_72964882(str, n, n2, n3);
      }
   }
}
