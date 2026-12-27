package net.augustus.modules.player;

import java.awt.Color;
import java.io.IOException;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Status;

public class ReverseAutoArmor extends Module implements TickListener {
   private final DoubleValue startDelay = new DoubleValue(this, "StartDelay", 200.0, 0.0, 400.0, 0);
   public final RangeSetting delay = new RangeSetting(this, "Delay", 70.0, 120.0, 0.0, 400.0, 0);
   public final BooleanValue drop = new BooleanValue(this, "Drop", false);
   public final BooleanValue bot = new BooleanValue(this, "Bot", false);
   private final TimeHelper actionTimer = new TimeHelper();
   private final TimeHelper inventoryOpenTimer = new TimeHelper();
   private long nextActionDelayMs;
   private boolean openedByBot = false;

   public ReverseAutoArmor() {
      super("ReverseAutoArmor", "RüstungAusziehen", new Color(252, 186, 3), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      if (mc.player != null
         && mc.world != null
         && Augustus.getInstance().getModuleManager() != null
         && Augustus.getInstance().getModuleManager().invManager.isToggled()) {
         this.sendChatMessage("ReverseAutoArmor only works when InvManager is disabled!");
      }

      this.nextActionDelayMs = DefaultRandomGenerator.instance.nextInt(this.delay.getMinValue(), this.delay.getMaxValue());
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEarlyTick() {
      if (mc.screen instanceof SurvivalInventoryScreen && !ClientManagers.moduleManager.invManager.isToggled()) {
         if (this.inventoryOpenTimer.reached(this.startDelay.getValue())) {
            boolean flag = true;

            for (int i = 5; i < 9; i++) {
               if (((net.minecraft.inventory.slot.InventorySlot)mc.player.playerMenu.slots.get(i)).getItem() != null) {
                  flag = false;
                  long nextActionDelayMs2 = this.nextActionDelayMs;
                  if (this.actionTimer.reached(nextActionDelayMs2)) {
                     this.nextActionDelayMs = DefaultRandomGenerator.instance.nextInt(this.delay.getMinValue(), this.delay.getMaxValue());
                     if (this.drop.getValue()) {
                        mc.interactionManager.clickSlot(mc.player.playerMenu.networkId, i, 1, 4, mc.player);
                        if (this.nextActionDelayMs != 0L) {
                           return;
                        }
                     } else {
                        SurvivalInventoryScreen currentScreen = (SurvivalInventoryScreen)mc.screen;
                        InventorySlot slot = currentScreen.menu.getSlot(i);

                        try {
                           currentScreen.forceShiftClick = true;
                           currentScreen.mouseClicked(slot.x + 2 + currentScreen.x, slot.y + 2 + currentScreen.y, 0);
                        } catch (IOException e) {
                           throw new RuntimeException(e);
                        }

                        if (this.nextActionDelayMs != 0L) {
                           return;
                        }
                     }

                     this.actionTimer.reset();
                  }
               }
            }

            if (this.bot.getValue() && flag && this.openedByBot) {
               mc.openScreen((Screen)null);
               this.openedByBot = false;
            }
         }
      } else {
         this.inventoryOpenTimer.reset();
         if (mc.screen instanceof SurvivalInventoryScreen && this.openedByBot) {
            mc.openScreen((Screen)null);
            this.openedByBot = false;
         }
      }

      if (this.bot.getValue() && mc.player.ticks == 10 && mc.isNotInGui()) {
         for (int j = 5; j < 9; j++) {
            if (((net.minecraft.inventory.slot.InventorySlot)mc.player.playerMenu.slots.get(j)).getItem() != null) {
               mc.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(Status.OPEN_INVENTORY_ACHIEVEMENT));
               mc.openScreen(new SurvivalInventoryScreen(mc.player));
               this.openedByBot = true;
               break;
            }
         }
      }
   }
}
