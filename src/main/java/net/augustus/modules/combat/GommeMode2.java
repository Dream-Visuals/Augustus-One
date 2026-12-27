package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Status;
import net.minecraft.network.packet.s2c.play.OpenInventoryMenuS2CPacket;

public class GommeMode2 extends Module implements TickListener, MoveInputListener, MotionListener, RenderListener, PacketListener {
   private final TimeHelper activationDelayTimer = new TimeHelper();
   private final TimeHelper windowListenTimer = new TimeHelper();
   public StringValue mode = new StringValue(this, "Mode", "New", new String[]{"NewNew", "New", "Old"});
   public DoubleValue startDelay = new DoubleValue(this, "StartDelay", 2000.0, 0.0, 10000.0, 0);
   public BooleanValue sameStack = new BooleanValue(this, "SameStack", true);
   public BooleanValue noStopMove = new BooleanValue(this, "NoStopMove", true);
   public BooleanValue debugMessage = new BooleanValue(this, "DebugMessage", true);
   private boolean activated;
   private int lastHotbarSlot;
   private ItemStack lastHeldItem;
   private ClientWorld lastWorld;
   private int pendingWindowId;

   public GommeMode2() {
      super("GommeMode", "GommeModus", Color.RED, Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
      this.activated = false;
      this.lastWorld = null;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPreMotion(EventMotion event) {
      ItemStack currentEquippedItem = mc.player.getItemInHand();
      if (this.activated
         && (
            mc.player.inventory.selectedSlot != this.lastHotbarSlot
               || mc.player.isSwordBlocking()
               || mc.world != this.lastWorld
               || this.lastHeldItem != mc.player.getItemInHand() && this.sameStack.getValue()
         )
         && currentEquippedItem != null
         && currentEquippedItem.getItem() instanceof SwordItem) {
         this.activated = false;
         this.activationDelayTimer.reset();
      }

      if (!this.mode.getSelectedValue().equals("NewNew")
         && currentEquippedItem != null
         && currentEquippedItem.getItem() instanceof SwordItem
         && !this.activated) {
         TimeHelper activationDelayTimer2 = this.activationDelayTimer;
         long l;
         if (this.startDelay.getValue() == 0.0) {
            l = 0L;
         } else {
            l = (long)(this.startDelay.getValue() + DefaultRandomGenerator.instance.nextLong(0L, 200L));
         }

         if (activationDelayTimer2.reached(l) && mc.isNotInGui()) {
            mc.interactionManager.useItem(mc.player, mc.world, currentEquippedItem);
            mc.player.setItemInUse(null, 0);
            mc.player.sendChat("/language");
            this.activated = true;
            this.windowListenTimer.reset();
            if (this.debugMessage.getValue()) {
               this.sendChatMessage("Gomme mode activated");
            }
         }
      }

      if (this.mode.getSelectedValue().equals("NewNew") && currentEquippedItem != null && currentEquippedItem.getItem() instanceof SwordItem && !this.activated
         )
       {
         TimeHelper activationDelayTimer3 = this.activationDelayTimer;
         long l;
         if (this.startDelay.getValue() == 0.0) {
            l = 0L;
         } else {
            l = (long)(this.startDelay.getValue() + DefaultRandomGenerator.instance.nextLong(0L, 200L));
         }

         if (activationDelayTimer3.reached(l) && mc.isNotInGui()) {
            mc.interactionManager.useItem(mc.player, mc.world, currentEquippedItem);
            mc.player.networkHandler.addToSendQueueUnchecked(new ClientStatusC2SPacket(Status.OPEN_INVENTORY_ACHIEVEMENT));
            mc.openScreen(new SurvivalInventoryScreen(mc.player));
            mc.player.closeMenu();
            this.activated = true;
            this.windowListenTimer.reset();
            if (this.debugMessage.getValue()) {
               this.sendChatMessage("Gomme mode activated");
            }
         }
      }

      this.lastHeldItem = mc.player.getItemInHand();
      this.lastHotbarSlot = mc.player.inventory.selectedSlot;
      this.lastWorld = mc.world;
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (mc.isNotInGui() && this.noStopMove.getValue() && this.mode.getSelectedValue().equals("New")) {
         KeyBinding.set(mc.options.forwardKey.getKeyCode(), KeyboardInputUtil.isKeyDown(mc.options.forwardKey.getKeyCode()));
         KeyBinding.set(mc.options.backKey.getKeyCode(), KeyboardInputUtil.isKeyDown(mc.options.backKey.getKeyCode()));
         KeyBinding.set(mc.options.rightKey.getKeyCode(), KeyboardInputUtil.isKeyDown(mc.options.rightKey.getKeyCode()));
         KeyBinding.set(mc.options.leftKey.getKeyCode(), KeyboardInputUtil.isKeyDown(mc.options.leftKey.getKeyCode()));
         KeyBinding.set(mc.options.sneakKey.getKeyCode(), KeyboardInputUtil.isKeyDown(mc.options.sneakKey.getKeyCode()));
         KeyBinding.set(mc.options.jumpKey.getKeyCode(), KeyboardInputUtil.isKeyDown(mc.options.jumpKey.getKeyCode()));
         KeyBinding.set(mc.options.sprintKey.getKeyCode(), KeyboardInputUtil.isKeyDown(mc.options.sprintKey.getKeyCode()));
         if (ClientManagers.moduleManager.sprint.isToggled()) {
            KeyBinding.set(mc.options.sprintKey.getKeyCode(), true);
         }
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.mode.getSelectedValue().equals("New") && mc.player.menu.networkId == this.pendingWindowId) {
         mc.openScreen((Screen)null);
         mc.player.networkHandler.sendPacket(new CloseInventoryMenuC2SPacket(mc.player.menu.networkId));
         this.pendingWindowId = -1337;
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (mc.player.menu.networkId == this.pendingWindowId && this.mode.getSelectedValue().equals("New")) {
         mc.openScreen((Screen)null);
         mc.player.networkHandler.sendPacket(new CloseInventoryMenuC2SPacket(mc.player.menu.networkId));
         this.pendingWindowId = -1337;
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof OpenInventoryMenuS2CPacket && !this.windowListenTimer.reached(5000L)) {
         OpenInventoryMenuS2CPacket packet2 = (OpenInventoryMenuS2CPacket)packet;
         if (packet2.getSize() == 45) {
            this.pendingWindowId = packet2.getMenuId();
            if (this.mode.getSelectedValue().equals("Old")) {
               event.cancel();
               mc.player.networkHandler.sendPacket(new CloseInventoryMenuC2SPacket(packet2.getMenuId()));
            }
         }
      }
   }
}
