package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.events.EventClick;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_28000924;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_75579916;
import net.minecraft.unmapped.C_78726810;
import net.minecraft.unmapped.C_88033048;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_20099658.C_80598010;

public class FlagDetector extends Module implements ClickListener, PacketListener, RenderListener {
   private final BooleanValue teleportFix = (BooleanValue)new BooleanValue(this, "TeleportFix", true).markVisualOnly();
   private final BooleanValue flagCounter = (BooleanValue)new BooleanValue(this, "FlagCounter", true).markVisualOnly();
   private final BooleanValue sendChatMessage = (BooleanValue)new BooleanValue(this, "SendChatMessage", true).markVisualOnly();
   private final BooleanValue showOverHotbar = (BooleanValue)new BooleanValue(this, "ShowOverHotbar", false).markVisualOnly();
   private final BooleanValue inventoryFlags = (BooleanValue)new BooleanValue(this, "InventoryFlags", false).markVisualOnly();
   private final BooleanValue textShadow = (BooleanValue)new BooleanValue(this, "TextShadow", false).markVisualOnly();
   private final DoubleValue xCoord;
   private final DoubleValue yCoord;
   private C_94584382 lastSentPosition;
   public final TimeHelper enderPearlTimer;
   private long flagCount;
   private final TimeHelper windowClickTimer;

   public FlagDetector() {
      super("FlagDetector", "Flaggendetektor", new Color(232, 180, 135), Categorys.MISC);
      DoubleValue xCoordSetting = new DoubleValue(this, "X-Coord", 50.0, 0.0, 100.0, 2);
      final BooleanValue showOverHotbar2 = this.showOverHotbar;
      this.xCoord = (DoubleValue)xCoordSetting.visibleWhen(() -> showOverHotbar2.getValue()).markVisualOnly();
      DoubleValue yCoordSetting = new DoubleValue(this, "Y-Coord", 0.0, 0.0, 100.0, 2);
      final BooleanValue showOverHotbar3 = this.showOverHotbar;
      this.yCoord = (DoubleValue)yCoordSetting.visibleWhen(() -> showOverHotbar3.getValue()).markVisualOnly();
      this.lastSentPosition = new C_94584382(0.0, 0.0, 0.0);
      this.enderPearlTimer = new TimeHelper();
      this.flagCount = 0L;
      this.windowClickTimer = new TimeHelper();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(32);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_24866764) {
         C_24866764 packet2 = (C_24866764)packet;
         boolean isTeleportIgnored = this.teleportFix.getValue()
            && (
               this.lastSentPosition.m_74339345(new C_94584382(packet2.m_08637855(), packet2.m_74552989(), packet2.m_29318203())) >= 40.0
                  || !this.enderPearlTimer.reached(4000L)
            );
         if (!isTeleportIgnored) {
            this.flagCount++;
            if (this.sendChatMessage.getValue()) {
               this.sendChatMessage("§cFlag Detected" + (this.flagCounter.getValue() ? ": §7" + this.flagCount : ""));
            }
         }
      }

      if (packet instanceof C_78726810
         && this.inventoryFlags.getValue()
         && !this.windowClickTimer.reached(150L)
         && mc.f_70816363 != null
         && !(mc.f_70816363 instanceof C_28000924)) {
         this.flagCount++;
         if (this.sendChatMessage.getValue()) {
            StringBuilder sb2 = new StringBuilder();
            short s = 16752;
            this.sendChatMessage(sb2.append("§cInventory flag detected").append(this.flagCounter.getValue() ? ": §7" + this.flagCount : "").toString());
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.teleportFix.getValue()
         && mc.f_28396371.m_01577449() != null
         && mc.f_28396371.m_01577449().m_23235460() instanceof C_75579916
         && mc.f_58088711.f_49149367.getPressTime() > 0) {
         this.enderPearlTimer.reset();
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (this.showOverHotbar.getValue()) {
         C_43718703 sr2 = new C_43718703(mc);
         String str = "§cFlag Detected" + (this.flagCounter.getValue() ? ": §7" + this.flagCount : "");
         int n = (int)((sr2.m_16103615() - mc.f_21497584.f_30706543) / 100.0 * this.yCoord.getValue());
         int n2 = (int)((sr2.m_39119333() - mc.f_21497584.m_09235706(str)) / 100.0 * this.xCoord.getValue());
         mc.f_21497584.drawStringInt(str, n2, n, Color.white.getRGB(), this.textShadow.getValue());
      }

      RenderUtil.resetGlColorState();
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_80598010) {
         C_80598010 packet2 = (C_80598010)packet;
         this.lastSentPosition = new C_94584382(packet2.m_45198588(), packet2.m_73525502(), packet2.m_66475275());
      }

      if (packet instanceof C_12465969) {
         C_12465969 packet3 = (C_12465969)packet;
         this.lastSentPosition = new C_94584382(packet3.m_45198588(), packet3.m_73525502(), packet3.m_66475275());
      }

      if (packet instanceof C_88033048) {
         this.windowClickTimer.reset();
      }
   }
}
