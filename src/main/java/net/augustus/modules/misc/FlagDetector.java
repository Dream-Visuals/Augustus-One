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
import net.minecraft.client.gui.screen.game.inventory.CraftingTableScreen;
import net.minecraft.client.render.Window;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;
import net.minecraft.network.packet.s2c.play.InventoryMenuContentS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.util.math.Vec3d;

public class FlagDetector extends Module implements ClickListener, PacketListener, RenderListener {
   private final BooleanValue teleportFix = (BooleanValue)new BooleanValue(this, "TeleportFix", true).markVisualOnly();
   private final BooleanValue flagCounter = (BooleanValue)new BooleanValue(this, "FlagCounter", true).markVisualOnly();
   private final BooleanValue sendChatMessage = (BooleanValue)new BooleanValue(this, "SendChatMessage", true).markVisualOnly();
   private final BooleanValue showOverHotbar = (BooleanValue)new BooleanValue(this, "ShowOverHotbar", false).markVisualOnly();
   private final BooleanValue inventoryFlags = (BooleanValue)new BooleanValue(this, "InventoryFlags", false).markVisualOnly();
   private final BooleanValue textShadow = (BooleanValue)new BooleanValue(this, "TextShadow", false).markVisualOnly();
   private final DoubleValue xCoord;
   private final DoubleValue yCoord;
   private Vec3d lastSentPosition;
   public final TimeHelper enderPearlTimer;
   private long flagCount;
   private final TimeHelper windowClickTimer;

   public FlagDetector() {
      super("FlagDetector", "Flaggendetektor", new Color(232, 180, 135), Categorys.MISC);
      DoubleValue xCoordSetting = new DoubleValue(this, "X-Coord", 50.0, 0.0, 100.0, 2);
      BooleanValue showOverHotbar2 = this.showOverHotbar;
      BooleanValue booleanValue = showOverHotbar2;
      this.xCoord = (DoubleValue)xCoordSetting.visibleWhen(() -> booleanValue.getValue()).markVisualOnly();
      DoubleValue yCoordSetting = new DoubleValue(this, "Y-Coord", 0.0, 0.0, 100.0, 2);
      showOverHotbar2 = this.showOverHotbar;
      BooleanValue booleanValue2 = showOverHotbar2;
      this.yCoord = (DoubleValue)yCoordSetting.visibleWhen(() -> booleanValue2.getValue()).markVisualOnly();
      this.lastSentPosition = new Vec3d(0.0, 0.0, 0.0);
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
      Packet packet = event.getPacket();
      if (packet instanceof PlayerMoveS2CPacket) {
         PlayerMoveS2CPacket packet2 = (PlayerMoveS2CPacket)packet;
         boolean isTeleportIgnored = this.teleportFix.getValue()
            && (this.lastSentPosition.distanceTo(new Vec3d(packet2.getX(), packet2.getY(), packet2.getZ())) >= 40.0 || !this.enderPearlTimer.reached(4000L));
         if (!isTeleportIgnored) {
            this.flagCount++;
            if (this.sendChatMessage.getValue()) {
               this.sendChatMessage("§cFlag Detected" + (this.flagCounter.getValue() ? ": §7" + this.flagCount : ""));
            }
         }
      }

      if (packet instanceof InventoryMenuContentS2CPacket
         && this.inventoryFlags.getValue()
         && !this.windowClickTimer.reached(150L)
         && mc.screen != null
         && !(mc.screen instanceof CraftingTableScreen)) {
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
         && mc.player.getItemInHand() != null
         && mc.player.getItemInHand().getItem() instanceof EnderPearlItem
         && mc.options.useKey.getPressTime() > 0) {
         this.enderPearlTimer.reset();
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      if (this.showOverHotbar.getValue()) {
         Window sr2 = new Window(mc);
         String str = "§cFlag Detected" + (this.flagCounter.getValue() ? ": §7" + this.flagCount : "");
         int n = (int)((sr2.getHeight() - mc.textRenderer.fontHeight) / 100.0 * this.yCoord.getValue());
         int n2 = (int)((sr2.getWidth() - mc.textRenderer.getWidth(str)) / 100.0 * this.xCoord.getValue());
         mc.textRenderer.drawStringInt(str, n2, n, Color.white.getRGB(), this.textShadow.getValue());
      }

      RenderUtil.resetGlColorState();
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof Position) {
         Position packet2 = (Position)packet;
         this.lastSentPosition = new Vec3d(packet2.getX(), packet2.getMinY(), packet2.getZ());
      }

      if (packet instanceof PositionAndAngles) {
         PositionAndAngles packet3 = (PositionAndAngles)packet;
         this.lastSentPosition = new Vec3d(packet3.getX(), packet3.getMinY(), packet3.getZ());
      }

      if (packet instanceof InventoryMenuClickSlotC2SPacket) {
         this.windowClickTimer.reset();
      }
   }
}
