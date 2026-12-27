package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.InventoryUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.item.FoodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;

public class AutoEat extends Module implements ClickListener, PacketListener, SilentSlotListener {
   private final TimeHelper timeHelper = new TimeHelper();
   private int foodHotbarSlot = -1;
   private int previousFoodHotbarSlot = -1;
   private final RandomizedRangeSettings hunger = new RandomizedRangeSettings(this, "Hunger", 20.0, 20.0, 0.0, 20.0, 0).withoutNotInARow();
   private final BooleanValue useGapple = new BooleanValue(this, "UseGapple", false);
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private final BooleanValue notWhileKillAura = new BooleanValue(this, "NotWhileKillAura", false);
   private final BooleanValue notWhileScaffold = new BooleanValue(this, "NotWhileScaffold", true);

   public AutoEat() {
      super("AutoEat", "AutomatischEssen", new Color(252, 186, 3), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      this.hunger.nextValue();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerRespawnS2CPacket || packet instanceof PlayerMoveS2CPacket) {
         this.timeHelper.reset();
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.player.inventory.selectedSlot == this.foodHotbarSlot || this.foodHotbarSlot <= -1) {
         if (this.foodHotbarSlot >= 0 && mc.isNotInGui() && mc.getTicksWithoutScreen() > 3) {
            event.setRightMouseDown(true);
         } else if (this.previousFoodHotbarSlot >= 0) {
            this.hunger.nextValue();
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      this.previousFoodHotbarSlot = this.foodHotbarSlot;
      this.foodHotbarSlot = -1;
      if (this.shouldEat()) {
         double d = -100.0;
         double d2 = -100.0;
         int n = -1;
         int n2 = -1;

         for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.playerMenu.getSlot(i + 36).getItem();
            if (stack != null && stack.getItem() instanceof FoodItem) {
               FoodItem item = (FoodItem)stack.getItem();
               double itemScore = InventoryUtil.getItemScore(stack);
               if (item.equals(Items.GOLDEN_APPLE)) {
                  if (itemScore > d2) {
                     d2 = itemScore;
                     n2 = i;
                  }
               } else if (itemScore > d) {
                  d = itemScore;
                  n = i;
               }
            }
         }

         this.foodHotbarSlot = n == -1 && this.useGapple.getValue() ? n2 : n;
         if (!this.timeHelper.reached(250L)) {
            this.foodHotbarSlot = -1;
         }

         if (this.foodHotbarSlot != -1) {
            SilentSlotManager.requestSlot(this, 3, this.foodHotbarSlot, this.silentSlotSwitching.getValue());
         }
      }
   }

   private boolean shouldEat() {
      return mc.player.getHungerManager().getFoodLevel() < this.hunger.getLastIntValue()
         && mc.player.ticks > 20
         && mc.isNotInGui()
         && mc.getTicksWithoutScreen() > 3
         && (!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null || !this.notWhileKillAura.getValue())
         && (!ClientManagers.moduleManager.scaffold.isToggled() || !this.notWhileScaffold.getValue());
   }
}
