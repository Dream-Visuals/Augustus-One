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
import net.minecraft.client.render.Window;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;
import net.minecraft.util.math.MathHelper;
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
   private final java.util.ArrayList clicksPerTickHistory = new java.util.ArrayList();
   private final java.util.ArrayList speedHistory = new java.util.ArrayList();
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

      for (int n : (Iterable<Integer>)(Iterable)this.clicksPerTickHistory) {
         this.cps += n;
      }

      this.clicksThisTick = 0;
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if ((packet instanceof ArmSwingC2SPacket || packet instanceof C0APacketSwingHand || packet instanceof PlayerUseC2SPacket)
         && !mc.interactionManager.isHittingBlock()
         && (!(packet instanceof PlayerUseC2SPacket) || ((PlayerUseC2SPacket)packet).getFace() == 255)) {
         this.clicksThisTick++;
      }

      if (packet instanceof PlayerMoveC2SPacket) {
         if (!(packet instanceof Position) && !(packet instanceof PositionAndAngles)) {
            this.updateBlocksPerSecond(0.0F);
         } else {
            PlayerMoveC2SPacket packet2 = (PlayerMoveC2SPacket)packet;
            double d = Math.abs(packet2.getX() - this.lastPosX);
            this.updateBlocksPerSecond((float)(Math.hypot(Math.abs(packet2.getZ() - this.lastPosZ), d) * 20.0));
            this.lastPosX = packet2.getX();
            this.lastPosZ = packet2.getZ();
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      GL11.glPushMatrix();
      GL11.glScaled(1.0F / sr.getScale(), 1.0F / sr.getScale(), 1.0);
      GL11.glTranslated(this.posX.getValue() / 100.0 * mc.width, this.posY.getValue() / 100.0 * mc.height, 0.0);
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

      for (float f3 : (Iterable<Float>)(Iterable)this.speedHistory) {
         f2 += f3;
      }

      this.blocksPerSecond = (float)(Math.round(f2 / this.speedHistory.size() * 100.0F) / 100.0);
   }

   private void renderDebugLines() {
      java.util.ArrayList list = new java.util.ArrayList();
      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.FPS)) {
         String str = "FPS";
         list.add(new TuplePair(this.formatLabelWithWidth(str), Minecraft.getCurrentFps()));
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.PING)) {
         String str2 = "Ping";
         list.add(
            new TuplePair(
               this.formatLabelWithWidth(str2),
               ClientManagers.moduleManager.hotbar.otherPingCalculation.getValue()
                  ? ServerPingUtil.getPing()
                  : (
                     mc.getNetworkHandler() != null && mc.getNetworkHandler().getOnlinePlayer(mc.player.getUuid()) != null
                        ? mc.getNetworkHandler().getOnlinePlayer(mc.player.getUuid()).getPing()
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
                  ? MathHelper.floor(mc.player.x) + ClientManagers.moduleManager.protector.getRandomXOffset()
                  : MathHelper.floor(mc.player.x)
            )
         );
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.POS_Y)) {
         String str5 = "Y";
         list.add(new TuplePair(this.formatLabelWithWidth(str5), MathHelper.floor(mc.player.y)));
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.POS_Z)) {
         String str6 = "Z";
         list.add(
            new TuplePair(
               this.formatLabelWithWidth(str6),
               ClientManagers.moduleManager.protector.isToggled()
                  ? MathHelper.floor(mc.player.z) + ClientManagers.moduleManager.protector.getRandomZOffset()
                  : MathHelper.floor(mc.player.z)
            )
         );
      }

      if (DebugInfoElementOption.isOptionSelected(DebugInfoElementOption.BPS)) {
         String str7 = "BPS";
         list.add(new TuplePair(this.formatLabelWithWidth(str7), this.blocksPerSecond));
      }

      ChannelHandler channelHandler = mc.getNetworkHandler().getConnection().channel.pipeline().get(NetworkStatsTrafficHandler.class);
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
         int n = i * mc.textRenderer.fontHeight;
         String first2 = (String)first.getFirst();
         this.drawStyledString(first2, 0, n, this.leftColor.getColorInt(0));
         first2 = tuplePair.getSecond() + "";
         int second = (Integer)first.getSecond();
         this.drawStyledString(first2, second, n, this.rightColor.getColorInt(0));
      }
   }

   private TuplePair formatLabelWithWidth(String str) {
      str = str + ": ";
      return new TuplePair(str, mc.textRenderer.getWidth(str));
   }

   private void drawStyledString(String str, int n, int n2, int n3) {
      if (this.fontShadow.getValue()) {
         mc.textRenderer.drawWithShadow(str, n, n2, n3);
      } else {
         mc.textRenderer.draw(str, n, n2, n3);
      }
   }
}
