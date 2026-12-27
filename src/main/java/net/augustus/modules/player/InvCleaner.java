package net.augustus.modules.player;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.DropItemListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.StringValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.InventoryUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.FoodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Status;

public class InvCleaner extends Module implements ClickListener, TickListener, RenderListener, MoveInputListener, DropItemListener, PacketListener {
   public final StringValue mode = new StringValue(this, "Mode", "OpenInv", new String[]{"OpenInv", "SpoofInv", "Basic"});
   public final BooleanValue noMove = (BooleanValue)new BooleanValue(this, "NoMove", false).withVisibility(() -> this.isNoMoveVisible());
   public final BooleanValue interactCheck = (BooleanValue)new BooleanValue(this, "InteractCheck", false).withVisibility(() -> this.isInteractCheckVisible());
   public final BooleanValue stopMovement = (BooleanValue)new BooleanValue(this, "StopMovement", false).withVisibility(() -> this.isStopMovementVisible());
   public final DoubleValue startDelay = new DoubleValue(this, "StartDelay", 100.0, 0.0, 1000.0, 0);
   public final RangeSetting sortDelay = new RangeSetting(this, "SortDelay", 70.0, 120.0, 0.0, 400.0, 0);
   public final RangeSetting dropDelay = new RangeSetting(this, "DropDelay", 70.0, 120.0, 0.0, 400.0, 0);
   public final RangeSetting delayBeforeAutoArmor = new RangeSetting(this, "DelayBeforeAutoArmor", 70.0, 120.0, 0.0, 400.0, 0);
   public final BooleanValue sort = new BooleanValue(this, "Sort", true);
   public final BooleanValue smartDelay = new BooleanValue(this, "SmartDelay", false);
   public final BooleanValue stopOnInteraction = new BooleanValue(this, "StopOnInteraction", false);
   public final BooleanValue visualize = new BooleanValue(this, "Visualize", false);
   public final DoubleValue failRate = new DoubleValue(this, "FailRate", 5.0, 0.0, 100.0, 0);
   public final StringValue sequence = new StringValue(this, "Sequence", "Basic", new String[]{"Basic", "Nearest", "Random"});
   public final StringValue eventToClick = new StringValue(this, "EventToClick", "EventTick", new String[]{"EventTick", "EventRender"});
   public final StringValue clickMode = new StringValue(this, "ClickMode", "Basic", new String[]{"Basic"});
   private final SettingGroup slots = new SettingGroup(this, "Slots");
   private final StringValue slot1 = new StringValue(this, "Slot1", "Sword", new String[]{"None", "Sword", "Bow", "Rod", "Food", "Gapple"}, this.slots);
   private final StringValue slot2 = new StringValue(this, "Slot2", "Bow", new String[]{"None", "Sword", "Bow", "Rod", "Food", "Gapple"}, this.slots);
   private final StringValue slot3 = new StringValue(this, "Slot3", "Rod", new String[]{"None", "Sword", "Bow", "Rod", "Food", "Gapple"}, this.slots);
   private final StringValue slot4 = new StringValue(this, "Slot4", "None", new String[]{"None", "Sword", "Bow", "Rod", "Food", "Gapple"}, this.slots);
   private final StringValue slot5 = new StringValue(this, "Slot5", "None", new String[]{"None", "Sword", "Bow", "Rod", "Food", "Gapple"}, this.slots);
   private final StringValue slot6 = new StringValue(this, "Slot6", "None", new String[]{"None", "Sword", "Bow", "Rod", "Food", "Gapple"}, this.slots);
   private final StringValue slot7 = new StringValue(this, "Slot7", "None", new String[]{"None", "Sword", "Bow", "Rod", "Food", "Gapple"}, this.slots);
   private final StringValue slot8 = new StringValue(this, "Slot8", "Food", new String[]{"None", "Sword", "Bow", "Rod", "Food", "Gapple"}, this.slots);
   private final StringValue slot9 = new StringValue(this, "Slot9", "Gapple", new String[]{"None", "Sword", "Bow", "Rod", "Food", "Gapple"}, this.slots);
   private final TimeHelper actionTimer = new TimeHelper();
   private final TimeHelper startDelayTimer = new TimeHelper();
   private final TimeHelper postActionTimer = new TimeHelper();
   private final TimeHelper dropTimer = new TimeHelper();
   private final ArrayList<Runnable> queuedActions = new ArrayList<>();
   private boolean interactionBlocked;
   public long nextActionDelayMs;
   private boolean closeWindowSent = false;
   private int currentTargetSlot = -1;

   public InvCleaner() {
      super("InvCleaner", "InventarLeerer", new Color(32, 94, 103), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         mc.player.setSpoofedScreen(mc.screen);
      }

      this.nextActionDelayMs = DefaultRandomGenerator.instance.nextLong(this.sortDelay.getMinValue(), this.sortDelay.getMaxValue());
   }

   @Override
   public void onDisable() {
      this.currentTargetSlot = -1;
      this.queuedActions.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(9);
      this.toggleEventSubscription(21, 100000);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (mc.screen == null && this.mode.getSelectedValue().equals("SpoofInv") && mc.player.getSpoofedScreen() != null && this.stopMovement.getValue()) {
         event.setJump(false);
         event.setSneak(false);
         event.setMoveForward(0.0F);
         event.setMoveStrafe(0.0F);
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.interactionBlocked = false;
      if (this.mode.getSelectedValue().equals("SpoofInv")
         && this.interactCheck.getValue()
         && (
            mc.options.useKey.isPressed()
               || mc.options.attackKey.isPressed()
               || mc.options.attackKey.getPressTime() != 0
               || mc.options.useKey.getPressTime() != 0
               || ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
               || BlockUtil.isScaffoldActiveAndValid()
         )) {
         this.closeSpoofedInventory();
         this.interactionBlocked = true;
         this.startDelayTimer.reset();
      }
   }

   @Override
   public void onEarlyTick() {
      this.setSuffix(this.mode.getSelectedValue());
      if (this.eventToClick.getSelectedValue().equals("EventTick") && !this.mode.getSelectedValue().equals("SpoofInv")) {
         this.processInventory();
      }

      if (this.eventToClick.getSelectedValue().equals("EventTick") && this.mode.getSelectedValue().equals("SpoofInv")) {
         if (mc.player.getSpoofedScreen() instanceof SurvivalInventoryScreen) {
            if (mc.screen != null) {
               this.processInventory();
            }

            this.queuedActions.forEach(Runnable::run);
            this.queuedActions.clear();
            this.closeSpoofedInventory();
         } else if (!this.queuedActions.isEmpty()) {
            this.openSpoofedInventory();
         } else {
            this.processInventory();
         }
      }
   }

   @Override
   public void onDropItem() {
      if (this.eventToClick.getSelectedValue().equals("EventTick") && this.mode.getSelectedValue().equals("SpoofInv")) {
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.eventToClick.getSelectedValue().equals("EventRender")) {
         this.processInventory();
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      if (event.getPacket() instanceof CloseInventoryMenuC2SPacket) {
         this.closeWindowSent = true;
      }
   }

   private void processInventory() {
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();
      ArrayList list3 = new ArrayList();
      ArrayList list4 = new ArrayList();
      ArrayList list5 = new ArrayList();
      ArrayList list6 = new ArrayList();
      ArrayList list7 = new ArrayList();
      ArrayList list8 = new ArrayList();
      ArrayList list9 = new ArrayList();
      ArrayList list10 = new ArrayList();
      int n = this.slot1.getSelectedValue().equals("Sword")
         ? 0
         : (
            this.slot2.getSelectedValue().equals("Sword")
               ? 1
               : (
                  this.slot3.getSelectedValue().equals("Sword")
                     ? 2
                     : (
                        this.slot4.getSelectedValue().equals("Sword")
                           ? 3
                           : (
                              this.slot5.getSelectedValue().equals("Sword")
                                 ? 4
                                 : (
                                    this.slot6.getSelectedValue().equals("Sword")
                                       ? 5
                                       : (
                                          this.slot7.getSelectedValue().equals("Sword")
                                             ? 6
                                             : (this.slot8.getSelectedValue().equals("Sword") ? 7 : (this.slot9.getSelectedValue().equals("Sword") ? 8 : -1))
                                       )
                                 )
                           )
                     )
               )
         );
      int n2 = this.slot1.getSelectedValue().equals("Bow")
         ? 0
         : (
            this.slot2.getSelectedValue().equals("Bow")
               ? 1
               : (
                  this.slot3.getSelectedValue().equals("Bow")
                     ? 2
                     : (
                        this.slot4.getSelectedValue().equals("Bow")
                           ? 3
                           : (
                              this.slot5.getSelectedValue().equals("Bow")
                                 ? 4
                                 : (
                                    this.slot6.getSelectedValue().equals("Bow")
                                       ? 5
                                       : (
                                          this.slot7.getSelectedValue().equals("Bow")
                                             ? 6
                                             : (this.slot8.getSelectedValue().equals("Bow") ? 7 : (this.slot9.getSelectedValue().equals("Bow") ? 8 : -1))
                                       )
                                 )
                           )
                     )
               )
         );
      int n3 = this.slot1.getSelectedValue().equals("Rod")
         ? 0
         : (
            this.slot2.getSelectedValue().equals("Rod")
               ? 1
               : (
                  this.slot3.getSelectedValue().equals("Rod")
                     ? 2
                     : (
                        this.slot4.getSelectedValue().equals("Rod")
                           ? 3
                           : (
                              this.slot5.getSelectedValue().equals("Rod")
                                 ? 4
                                 : (
                                    this.slot6.getSelectedValue().equals("Rod")
                                       ? 5
                                       : (
                                          this.slot7.getSelectedValue().equals("Rod")
                                             ? 6
                                             : (this.slot8.getSelectedValue().equals("Rod") ? 7 : (this.slot9.getSelectedValue().equals("Rod") ? 8 : -1))
                                       )
                                 )
                           )
                     )
               )
         );
      int n4 = this.slot1.getSelectedValue().equals("Food")
         ? 0
         : (
            this.slot2.getSelectedValue().equals("Food")
               ? 1
               : (
                  this.slot3.getSelectedValue().equals("Food")
                     ? 2
                     : (
                        this.slot4.getSelectedValue().equals("Food")
                           ? 3
                           : (
                              this.slot5.getSelectedValue().equals("Food")
                                 ? 4
                                 : (
                                    this.slot6.getSelectedValue().equals("Food")
                                       ? 5
                                       : (
                                          this.slot7.getSelectedValue().equals("Food")
                                             ? 6
                                             : (this.slot8.getSelectedValue().equals("Food") ? 7 : (this.slot9.getSelectedValue().equals("Food") ? 8 : -1))
                                       )
                                 )
                           )
                     )
               )
         );
      int n5 = this.slot1.getSelectedValue().equals("Gapple")
         ? 0
         : (
            this.slot2.getSelectedValue().equals("Gapple")
               ? 1
               : (
                  this.slot3.getSelectedValue().equals("Gapple")
                     ? 2
                     : (
                        this.slot4.getSelectedValue().equals("Gapple")
                           ? 3
                           : (
                              this.slot5.getSelectedValue().equals("Gapple")
                                 ? 4
                                 : (
                                    this.slot6.getSelectedValue().equals("Gapple")
                                       ? 5
                                       : (
                                          this.slot7.getSelectedValue().equals("Gapple")
                                             ? 6
                                             : (this.slot8.getSelectedValue().equals("Gapple") ? 7 : (this.slot9.getSelectedValue().equals("Gapple") ? 8 : -1))
                                       )
                                 )
                           )
                     )
               )
         );
      ItemStack stack = null;
      ItemStack stack2 = null;
      ItemStack stack3 = null;
      ItemStack stack4 = null;
      ItemStack stack5 = null;
      ItemStack stack6 = null;
      ItemStack stack7 = null;
      ItemStack stack8 = null;
      ItemStack stack9 = null;
      ItemStack stack10 = null;
      ItemStack stack11 = null;
      ItemStack stack12 = null;
      ItemStack stack13 = null;
      ItemStack stack14 = null;
      ItemStack stack15 = null;
      ItemStack stack16 = null;
      double value = this.startDelay.getValue();
      long l3 = (long)Math.max(value + DefaultRandomGenerator.instance.nextLong(-35L, 35L), 0.0);
      boolean flag = mc.screen instanceof SurvivalInventoryScreen
         || !this.mode.getSelectedValue().equalsIgnoreCase("OpenInv")
            && (mc.screen == null || mc.screen instanceof SurvivalInventoryScreen)
            && (!this.noMove.getValue() || this.noMove.getValue() && !MoveUtil.isMoving() || !this.mode.getSelectedValue().equals("SpoofInv"));
      if (flag && !this.interactionBlocked) {
         for (int i = 0; i < mc.player.playerMenu.slots.size(); i++) {
            ItemStack stack17 = mc.player.playerMenu.getSlot(i).getItem();
            if (stack17 != null) {
               if (stack17.getItem() instanceof SwordItem) {
                  stack17.setSlotIndex(i);
                  list.add(stack17);
                  if (i == n + 36) {
                     stack17.setSlotIndex(i);
                     stack = stack17;
                  }
               } else if (stack17.getItem() instanceof AxeItem) {
                  stack17.setSlotIndex(i);
                  list7.add(stack17);
                  if (i == n + 36) {
                     stack17.setSlotIndex(i);
                     stack6 = stack17;
                  }
               } else if (stack17.getItem() instanceof PickaxeItem) {
                  stack17.setSlotIndex(i);
                  list8.add(stack17);
               } else if (stack17.getItem() instanceof ShovelItem) {
                  stack17.setSlotIndex(i);
                  list9.add(stack17);
               } else if (stack17.getItem() instanceof BlockItem) {
                  if (this.isUsefulItem(stack17)) {
                     stack17.setSlotIndex(i);
                     list10.add(stack17);
                  }
               } else if (stack17.getItem() instanceof BowItem) {
                  stack17.setSlotIndex(i);
                  list2.add(stack17);
                  if (i == n2 + 36) {
                     stack17.setSlotIndex(i);
                     stack2 = stack17;
                  }
               } else if (stack17.getItem() instanceof FishingRodItem) {
                  stack17.setSlotIndex(i);
                  list3.add(stack17);
                  if (i == n3 + 36) {
                     stack17.setSlotIndex(i);
                     stack3 = stack17;
                  }
               } else if (stack17.getItem() instanceof FoodItem) {
                  if (stack17.getItem() == Item.byKey("golden_apple")) {
                     stack17.setSlotIndex(i);
                     list5.add(stack17);
                     list10.add(stack17);
                     if (i == n5 + 36) {
                        stack17.setSlotIndex(i);
                        stack5 = stack17;
                     }
                  } else if (this.isUsefulItem(stack17)) {
                     stack17.setSlotIndex(i);
                     list4.add(stack17);
                     list10.add(stack17);
                     if (i == n4 + 36) {
                        stack17.setSlotIndex(i);
                        stack4 = stack17;
                     }
                  }
               } else if (stack17.getItem() instanceof PotionItem) {
                  PotionItem item = (PotionItem)stack17.getItem();
                  if (!item.getPotionEffects(stack17).isEmpty()) {
                     StatusEffectInstance potionEffect = (StatusEffectInstance)item.getPotionEffects(stack17).get(0);
                     if (!StatusEffect.BY_ID[potionEffect.getId()].isHarmful()) {
                        stack17.setSlotIndex(i);
                        list6.add(stack17);
                        list10.add(stack17);
                     }
                  }
               } else if (stack17.getItem() instanceof ToolItem) {
                  if (this.isUsefulItem(stack17)) {
                     stack17.setSlotIndex(i);
                     list10.add(stack17);
                  }
               } else if (this.isKeepableMiscItem(stack17)) {
                  stack17.setSlotIndex(i);
                  list10.add(stack17);
               } else if (!(stack17.getItem() instanceof ArmorItem) && this.isUsefulItem(stack17)) {
                  stack17.setSlotIndex(i);
                  list10.add(stack17);
               }
            }
         }

         for (ItemStack stack18 : (Iterable<ItemStack>)(Iterable)list) {
            if (stack18.getSlotIndex() != n + 36) {
               if (stack == null) {
                  if (stack9 != null) {
                     if (this.scoreSword(stack18) > this.scoreSword(stack9)) {
                        stack9 = stack18;
                     } else if (this.scoreSword(stack18) == this.scoreSword(stack9) && stack18.getDamage() < stack9.getDamage()) {
                        stack9 = stack18;
                     }
                  } else {
                     stack9 = stack18;
                  }
               } else if (stack.getItem() instanceof SwordItem) {
                  if (stack9 != null) {
                     if (this.scoreSword(stack18) > this.scoreSword(stack9)) {
                        stack9 = stack18;
                     } else if (this.scoreSword(stack18) == this.scoreSword(stack9) && stack18.getDamage() < stack9.getDamage()) {
                        stack9 = stack18;
                     }
                  } else if (this.scoreSword(stack18) > this.scoreSword(stack)) {
                     stack9 = stack18;
                  } else if (this.scoreSword(stack18) == this.scoreSword(stack) && stack18.getDamage() < stack.getDamage()) {
                     stack9 = stack18;
                  }
               }
            }
         }

         for (ItemStack stack19 : (Iterable<ItemStack>)(Iterable)list7) {
            if (stack6 == null) {
               if (stack14 != null) {
                  if (this.scoreCombatTool(stack19) > this.scoreCombatTool(stack14)) {
                     stack14 = stack19;
                  } else if (this.scoreCombatTool(stack19) == this.scoreCombatTool(stack14) && stack19.getDamage() < stack14.getDamage()) {
                     stack14 = stack19;
                  }
               } else {
                  stack14 = stack19;
               }
            } else if (stack6.getItem() instanceof AxeItem) {
               if (stack14 != null) {
                  if (this.scoreCombatTool(stack19) > this.scoreCombatTool(stack14)) {
                     stack14 = stack19;
                  } else if (this.scoreCombatTool(stack19) == this.scoreCombatTool(stack14) && stack19.getDamage() < stack14.getDamage()) {
                     stack14 = stack19;
                  }
               } else if (this.scoreCombatTool(stack19) > this.scoreCombatTool(stack6)) {
                  stack14 = stack19;
               } else if (this.scoreCombatTool(stack19) == this.scoreCombatTool(stack6) && stack19.getDamage() < stack6.getDamage()) {
                  stack14 = stack19;
               }
            }
         }

         for (ItemStack stack20 : (Iterable<ItemStack>)(Iterable)list8) {
            if (stack7 == null) {
               if (stack15 != null) {
                  value = this.scoreMiningTool(stack20);
                  if (value > this.scoreMiningTool(stack15)) {
                     stack15 = stack20;
                  } else {
                     value = this.scoreMiningTool(stack20);
                     if (value == this.scoreMiningTool(stack15) && stack20.getDamage() < stack15.getDamage()) {
                        stack15 = stack20;
                     }
                  }
               } else {
                  stack15 = stack20;
               }
            } else if (stack7.getItem() instanceof PickaxeItem) {
               if (stack15 != null) {
                  value = this.scoreMiningTool(stack20);
                  if (value > this.scoreMiningTool(stack15)) {
                     stack15 = stack20;
                  } else {
                     value = this.scoreMiningTool(stack20);
                     if (value == this.scoreMiningTool(stack15) && stack20.getDamage() < stack15.getDamage()) {
                        stack15 = stack20;
                     }
                  }
               } else {
                  value = this.scoreMiningTool(stack20);
                  if (value > this.scoreMiningTool(stack7)) {
                     stack15 = stack20;
                  } else {
                     value = this.scoreMiningTool(stack20);
                     if (value == this.scoreMiningTool(stack7) && stack20.getDamage() < stack7.getDamage()) {
                        stack15 = stack20;
                     }
                  }
               }
            }
         }

         for (ItemStack stack21 : (Iterable<ItemStack>)(Iterable)list9) {
            if (stack8 == null) {
               if (stack16 != null) {
                  value = this.scoreMiningTool(stack21);
                  if (value > this.scoreMiningTool(stack16)) {
                     stack16 = stack21;
                  } else {
                     value = this.scoreMiningTool(stack21);
                     if (value == this.scoreMiningTool(stack16) && stack21.getDamage() < stack16.getDamage()) {
                        stack16 = stack21;
                     }
                  }
               } else {
                  stack16 = stack21;
               }
            } else if (stack8.getItem() instanceof ShovelItem) {
               if (stack16 != null) {
                  value = this.scoreMiningTool(stack21);
                  if (value > this.scoreMiningTool(stack16)) {
                     stack16 = stack21;
                  } else {
                     value = this.scoreMiningTool(stack21);
                     if (value == this.scoreMiningTool(stack16) && stack21.getDamage() < stack16.getDamage()) {
                        stack16 = stack21;
                     }
                  }
               } else {
                  value = this.scoreMiningTool(stack21);
                  if (value > this.scoreMiningTool(stack8)) {
                     stack16 = stack21;
                  } else {
                     value = this.scoreMiningTool(stack21);
                     if (value == this.scoreMiningTool(stack8) && stack21.getDamage() < stack8.getDamage()) {
                        stack16 = stack21;
                     }
                  }
               }
            }
         }

         for (ItemStack stack22 : (Iterable<ItemStack>)(Iterable)list2) {
            if (stack2 == null) {
               if (stack10 != null) {
                  if (this.scoreBow(stack22) > this.scoreBow(stack10)) {
                     stack10 = stack22;
                  }
               } else {
                  stack10 = stack22;
               }
            } else if (stack2.getItem() instanceof BowItem) {
               if (stack10 != null) {
                  if (this.scoreBow(stack22) > this.scoreBow(stack10)) {
                     stack10 = stack22;
                  }
               } else if (this.scoreBow(stack22) > this.scoreBow(stack2)) {
                  stack10 = stack22;
               }
            }
         }

         for (ItemStack stack23 : (Iterable<ItemStack>)(Iterable)list3) {
            if (stack23.getSlotIndex() != n3 + 36) {
               if (stack3 == null) {
                  if (stack11 != null) {
                     if (stack23.getDamage() < stack11.getDamage()) {
                        stack11 = stack23;
                     }
                  } else {
                     stack11 = stack23;
                  }
               } else if (stack3.getItem() instanceof FishingRodItem) {
                  if (stack11 != null) {
                     if (stack23.getDamage() < stack11.getDamage()) {
                        stack11 = stack23;
                     }
                  } else if (stack23.getDamage() < stack3.getDamage()) {
                     stack11 = stack23;
                  }
               }
            }
         }

         for (ItemStack stack24 : (Iterable<ItemStack>)(Iterable)list4) {
            if (stack24.getSlotIndex() != n4 + 36) {
               if (stack4 == null) {
                  if (stack12 != null) {
                     FoodItem item2 = (FoodItem)stack24.getItem();
                     FoodItem item3 = (FoodItem)stack12.getItem();
                     if (item2.getHungerPoints(stack24) > item3.getHungerPoints(stack12)) {
                        stack12 = stack24;
                     } else if (item2.getHungerPoints(stack24) == item3.getHungerPoints(stack12) && item2.getSaturation(stack24) > item3.getSaturation(stack12)
                        )
                      {
                        stack12 = stack24;
                     }
                  } else {
                     stack12 = stack24;
                  }
               } else if (stack4.getItem() instanceof FoodItem) {
                  FoodItem item4 = (FoodItem)stack24.getItem();
                  FoodItem item5 = (FoodItem)stack4.getItem();
                  if (stack12 != null) {
                     FoodItem item6 = (FoodItem)stack12.getItem();
                     if (item4.getHungerPoints(stack24) > item6.getHungerPoints(stack12)) {
                        stack12 = stack24;
                     } else if (item4.getHungerPoints(stack24) == item6.getHungerPoints(stack12) && item4.getSaturation(stack24) > item6.getSaturation(stack12)
                        )
                      {
                        stack12 = stack24;
                     }
                  } else if (item4.getHungerPoints(stack24) > item5.getHungerPoints(stack4)) {
                     stack12 = stack24;
                  } else if (item4.getHungerPoints(stack24) == item5.getHungerPoints(stack4) && item4.getSaturation(stack24) > item5.getSaturation(stack4)) {
                     stack12 = stack24;
                  }
               }
            }
         }

         for (ItemStack stack25 : (Iterable<ItemStack>)(Iterable)list5) {
            if (stack25.getSlotIndex() != n5 + 36) {
               if (stack5 == null) {
                  if (stack13 != null) {
                     if (stack25.size > stack13.size) {
                        stack13 = stack25;
                     }
                  } else {
                     stack13 = stack25;
                  }
               } else if (stack5.getItem() instanceof FoodItem) {
                  if (stack13 != null) {
                     if (stack25.size > stack13.size) {
                        stack13 = stack25;
                     }
                  } else if (stack25.size > stack5.size) {
                     stack13 = stack25;
                  }
               }
            }
         }

         if (stack9 != null) {
            list10.add(stack9);
         }

         if (stack != null) {
            list10.add(stack);
         }

         if (stack10 != null) {
            list10.add(stack10);
         }

         if (stack2 != null) {
            list10.add(stack2);
         }

         if (stack11 != null) {
            list10.add(stack11);
         }

         if (stack3 != null) {
            list10.add(stack3);
         }

         if (stack12 != null) {
            list10.add(stack12);
         }

         if (stack4 != null) {
            list10.add(stack4);
         }

         if (stack13 != null) {
            list10.add(stack13);
         }

         if (stack5 != null) {
            list10.add(stack5);
         }

         if (stack6 != null) {
            list10.add(stack6);
         }

         if (stack14 != null) {
            list10.add(stack14);
         }

         if (stack7 != null) {
            list10.add(stack7);
         }

         if (stack15 != null) {
            list10.add(stack15);
         }

         if (stack8 != null) {
            list10.add(stack8);
         }

         if (stack16 != null) {
            list10.add(stack16);
         }

         if (this.startDelayTimer.reached(l3)) {
            long nextActionDelayMs2 = this.nextActionDelayMs;
            if (this.actionTimer.reached(nextActionDelayMs2) && this.sort.getValue()) {
               if (stack9 != null && n >= 0) {
                  this.queueHotbarSwap(stack9, n);
                  this.postActionTimer.reset();
                  if (this.sortDelay.getMinValue() != 0.0) {
                     return;
                  }

                  if (this.sortDelay.getMaxValue() != 0.0) {
                     return;
                  }
               }

               if (stack == null && stack6 == null && stack14 != null && n > 0) {
                  this.queueHotbarSwap(stack14, n);
                  this.postActionTimer.reset();
                  if (this.sortDelay.getMinValue() != 0.0) {
                     return;
                  }

                  if (this.sortDelay.getMaxValue() != 0.0) {
                     return;
                  }
               }

               if (stack10 != null && n2 >= 0) {
                  this.queueHotbarSwap(stack10, n2);
                  this.postActionTimer.reset();
                  if (this.sortDelay.getMinValue() != 0.0) {
                     return;
                  }

                  if (this.sortDelay.getMaxValue() != 0.0) {
                     return;
                  }
               }

               if (stack11 != null && n3 >= 0) {
                  this.queueHotbarSwap(stack11, n3);
                  this.postActionTimer.reset();
                  if (this.sortDelay.getMinValue() != 0.0) {
                     return;
                  }

                  if (this.sortDelay.getMaxValue() != 0.0) {
                     return;
                  }
               }

               if (stack12 != null && n4 >= 0) {
                  this.queueHotbarSwap(stack12, n4);
                  this.postActionTimer.reset();
                  if (this.sortDelay.getMinValue() != 0.0) {
                     return;
                  }

                  if (this.sortDelay.getMaxValue() != 0.0) {
                     return;
                  }
               }

               if (stack13 != null && n5 >= 0) {
                  this.queueHotbarSwap(stack13, n5);
                  this.postActionTimer.reset();
                  if (this.sortDelay.getMinValue() == 0.0 && this.sortDelay.getMaxValue() == 0.0) {
                     return;
                  }

                  return;
               }
            }
         }
      } else {
         this.startDelayTimer.reset();
         this.actionTimer.reset();
      }
   }

   private double getSlotDistance(int n, int n2) {
      SurvivalInventoryScreen currentScreen = (SurvivalInventoryScreen)mc.screen;
      InventorySlot slot = currentScreen.menu.getSlot(n2);
      InventorySlot slot10 = currentScreen.menu.getSlot(n);
      double d = Math.abs(slot.x + 2 + currentScreen.x - (slot10.x + 2 + currentScreen.x));
      double d2 = Math.abs(slot.y + 2 + currentScreen.y - (slot10.y + 2 + currentScreen.y));
      return Math.sqrt(d * d + d2 * d2);
   }

   private double getDistanceFromCursor(double[] doubles, int n) {
      SurvivalInventoryScreen currentScreen = (SurvivalInventoryScreen)mc.screen;
      InventorySlot slot = currentScreen.menu.getSlot(n);
      double d = Math.abs(slot.x + 2 + currentScreen.x - doubles[0]);
      double d2 = Math.abs(slot.y + 2 + currentScreen.y - doubles[1]);
      return Math.sqrt(d * d + d2 * d2);
   }

   private void closeSpoofedInventory() {
      if (mc.player.getSpoofedScreen() != null && this.mode.getSelectedValue().equals("SpoofInv") && mc.screen == null) {
         mc.player.networkHandler.sendPacket(new CloseInventoryMenuC2SPacket(mc.player.playerMenu.networkId));
         mc.player.setSpoofedScreen(null);
      }
   }

   private void openSpoofedInventory() {
      if (this.mode.getSelectedValue().equals("SpoofInv") && mc.player.getSpoofedScreen() == null && mc.screen == null) {
         mc.player.networkHandler.sendPacket(new ClientStatusC2SPacket(Status.OPEN_INVENTORY_ACHIEVEMENT));
         mc.player.setSpoofedScreen(new SurvivalInventoryScreen(mc.player));
      }
   }

   private boolean isKeepableMiscItem(ItemStack stack) {
      Item item = stack.getItem();
      return item.equals(Item.byId(288)) || item.equals(Item.byId(289));
   }

   private boolean isUsefulItem(ItemStack stack) {
      Item item = stack.getItem();

      for (int i = 183; i < 192; i++) {
         if (item.equals(Item.byId(i))) {
            return false;
         }
      }

      for (int j = 290; j < 295; j++) {
         if (item.equals(Item.byId(j))) {
            return false;
         }
      }

      if (!item.equals(Item.byId(39)) && !item.equals(Item.byId(40))) {
         return item.equals(Item.byId(287))
            ? ClientManagers.moduleManager.autoRod.isToggled()
            : !item.equals(Item.byId(289))
               && !item.equals(Item.byId(289))
               && !item.equals(Item.byKey("tallgrass"))
               && !item.equals(Item.byKey("deadbush"))
               && !item.equals(Item.byKey("red_flower"))
               && !item.equals(Item.byId(53))
               && !item.equals(Item.byId(66))
               && !item.equals(Item.byId(67))
               && !item.equals(Item.byId(70))
               && !item.equals(Item.byId(72))
               && !item.equals(Item.byId(77))
               && !item.equals(Item.byId(85))
               && !item.equals(Item.byId(81))
               && !item.equals(Item.byId(96))
               && !item.equals(Item.byId(101))
               && !item.equals(Item.byId(102))
               && !item.equals(Item.byId(106))
               && !item.equals(Item.byId(107))
               && !item.equals(Item.byId(108))
               && !item.equals(Item.byId(109))
               && !item.equals(Item.byId(111))
               && !item.equals(Item.byId(113))
               && !item.equals(Item.byId(114))
               && !item.equals(Item.byId(128))
               && !item.equals(Item.byId(131))
               && !item.equals(Item.byId(134))
               && !item.equals(Item.byId(135))
               && !item.equals(Item.byId(136))
               && !item.equals(Item.byId(143))
               && !item.equals(Item.byId(136))
               && !item.equals(Item.byId(147))
               && !item.equals(Item.byId(148))
               && !item.equals(Item.byId(151))
               && !item.equals(Item.byId(154))
               && !item.equals(Item.byId(156))
               && !item.equals(Item.byId(157))
               && !item.equals(Item.byId(163))
               && !item.equals(Item.byId(164))
               && !item.equals(Item.byId(167))
               && !item.equals(Item.byId(180))
               && !item.equals(Item.byId(287))
               && !item.equals(Item.byId(287))
               && !item.equals(Item.byId(318))
               && !item.equals(Item.byId(321))
               && !item.equals(Item.byId(337))
               && !item.equals(Item.byId(338))
               && !item.equals(Item.byId(323))
               && !item.equals(Item.byId(348))
               && !item.equals(Item.byId(352))
               && !item.equals(Item.byId(353))
               && !item.equals(Item.byId(354))
               && !item.equals(Item.byId(356))
               && !item.equals(Item.byId(361))
               && !item.equals(Item.byId(259))
               && !item.equals(Item.byId(362))
               && !item.equals(Item.byId(367))
               && !item.equals(Item.byId(370))
               && !item.equals(Item.byId(371))
               && !item.equals(Item.byId(372))
               && !item.equals(Item.byId(373))
               && !item.equals(Item.byId(334))
               && !item.equals(Item.byKey("snow_layer"))
               && !item.equals(Item.byKey("wooden_slab"))
               && !item.equals(Item.byKey("cobblestone_wall"))
               && !item.equals(Item.byKey("anvil"))
               && !item.equals(Item.byKey("stained_glass_pane"))
               && !item.equals(Item.byKey("carpet"))
               && !item.equals(Item.byKey("double_plant"))
               && !item.equals(Item.byKey("stone_slab2"))
               && !item.equals(Item.byKey("sapling"));
      } else {
         return ClientManagers.moduleManager.autoSoup.isToggled();
      }
   }

   private void queueHotbarSwap(ItemStack stack, int n) {
      if (!(DefaultRandomGenerator.instance.nextInt(1, 100) < this.failRate.getValue())) {
         this.openSpoofedInventory();
         if (this.mode.getSelectedValue().equals("SpoofInv") && this.eventToClick.getSelectedValue().equals("EventTick")) {
            this.queuedActions.add(() -> this.executeQueuedHotbarSwap(stack, n));
         } else {
            this.swapToHotbarSlot(stack, n);
         }
      }
   }

   private void swapToHotbarSlot(ItemStack stack, int n) {
      if (mc.screen instanceof SurvivalInventoryScreen) {
         SurvivalInventoryScreen currentScreen = (SurvivalInventoryScreen)mc.screen;
         InventorySlot slot = currentScreen.menu.getSlot(stack.getSlotIndex());
         if (this.smartDelay.getValue()) {
            double d = Math.abs(slot.x + 2 + currentScreen.x - InventoryUtil.getLastCursorPos().x);
            double d2 = Math.abs(slot.y + 2 + currentScreen.y - InventoryUtil.getLastCursorPos().y);
            double d3 = Math.sqrt(d * d + d2 * d2);
            double d4 = this.sortDelay.getMinValue() + this.sortDelay.getMaxValue() - this.sortDelay.getMinValue() / 2.0;
            double d5 = d3 / 30.0;
            if (d3 > 36.0) {
               long l = (long)(d4 * d5);
               if (!this.actionTimer.reached(l)) {
                  return;
               }
            }
         }

         InventoryUtil.setLastCursorPos(slot.x + 2 + currentScreen.x, slot.y + 2 + currentScreen.y);
      }

      this.resetActionTimers();
      switch (this.clickMode.getSelectedValue()) {
         case "Basic":
         case "Other":
            mc.interactionManager.clickSlot(mc.player.playerMenu.networkId, stack.getSlotIndex(), n, 2, mc.player);
         case "Exploit":
         default:
            ItemStack stack2 = mc.player.playerMenu.getSlot(stack.getSlotIndex()).getItem();
            if (stack2 != null) {
               stack2.setSlotIndex(stack.getSlotIndex());
            }

            stack.setSlotIndex(n + 36);
            this.nextActionDelayMs = DefaultRandomGenerator.instance.nextLong(this.sortDelay.getMinValue(), this.sortDelay.getMaxValue());
      }
   }

   private void queueDropSlot(int n) {
      if (!(DefaultRandomGenerator.instance.nextInt(1, 100) < this.failRate.getValue())) {
         this.openSpoofedInventory();
         if (this.mode.getSelectedValue().equals("SpoofInv") && this.eventToClick.getSelectedValue().equals("EventTick")) {
            this.queuedActions.add(() -> this.dropSlot(n));
         } else {
            this.dropSlot(n);
            this.nextActionDelayMs = DefaultRandomGenerator.instance.nextLong(this.dropDelay.getMinValue(), this.dropDelay.getMaxValue());
         }
      }
   }

   private void dropSlot(int n) {
      if (mc.screen instanceof SurvivalInventoryScreen) {
         SurvivalInventoryScreen currentScreen = (SurvivalInventoryScreen)mc.screen;
         InventorySlot slot = currentScreen.menu.getSlot(n);
         if (this.smartDelay.getValue()) {
            double d = Math.abs(slot.x + 2 + currentScreen.x - InventoryUtil.getLastCursorPos().x);
            double d2 = Math.abs(slot.y + 2 + currentScreen.y - InventoryUtil.getLastCursorPos().y);
            double d3 = Math.sqrt(d * d + d2 * d2);
            double d4 = this.dropDelay.getMinValue() + this.dropDelay.getMaxValue() - this.dropDelay.getMinValue() / 2.0;
            double d5 = d3 / 30.0;
            if (d3 > 36.0) {
               long l = (long)(d4 * d5);
               if (!this.actionTimer.reached(l)) {
                  return;
               }
            }
         }

         InventoryUtil.setLastCursorPos(slot.x + 2 + currentScreen.x, slot.y + 2 + currentScreen.y);
      }

      this.resetActionTimers();
      switch (this.clickMode.getSelectedValue()) {
         case "Basic":
            mc.interactionManager.clickSlot(mc.player.playerMenu.networkId, n, 1, 4, mc.player);
         case "Other":
         case "Exploit":
      }
   }

   private double scoreSword(ItemStack stack) {
      double d = 0.0;
      if (stack.getItem() instanceof SwordItem) {
         d += net.augustus.utils.player.InventoryUtil.swordDamage((net.minecraft.item.SwordItem)stack.getItem()) + EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) * 1.25F;
         d += EnchantmentHelper.getLevel(Enchantment.FIRE_ASPECT.id, stack) / 11.0;
         d += EnchantmentHelper.getLevel(Enchantment.KNOCKBACK.id, stack) / 11.0;
         d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 11.0;
      }

      return d;
   }

   private double scoreCombatTool(ItemStack stack) {
      double d = 0.0;
      if (stack.getItem() instanceof AxeItem) {
         d += stack.getItem().getMiningSpeed(stack, new Block(Material.WOOD, MapColor.WOOD))
            + EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack) / 11.0;
      } else if (stack.getItem() instanceof PickaxeItem) {
         d += stack.getItem().getMiningSpeed(stack, new Block(Material.STONE, MapColor.STONE))
            + EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack) / 11.0;
      } else if (stack.getItem() instanceof ShovelItem) {
         d += stack.getItem().getMiningSpeed(stack, new Block(Material.SAND, MapColor.SAND))
            + EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack) / 11.0;
      }

      d += stack.getItem().getMaxDamage() + EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) * 1.25F;
      d += EnchantmentHelper.getLevel(Enchantment.FIRE_ASPECT.id, stack) / 11.0;
      d += EnchantmentHelper.getLevel(Enchantment.KNOCKBACK.id, stack) / 11.0;
      return d + EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 11.0;
   }

   private double scoreMiningTool(ItemStack stack) {
      double d = 0.0;
      if (stack.getItem() instanceof ToolItem) {
         if (stack.getItem() instanceof AxeItem) {
            d += stack.getItem().getMiningSpeed(stack, new Block(Material.WOOD, MapColor.WOOD)) + EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack);
         } else if (stack.getItem() instanceof PickaxeItem) {
            d += stack.getItem().getMiningSpeed(stack, new Block(Material.STONE, MapColor.STONE))
               + EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack);
         } else if (stack.getItem() instanceof ShovelItem) {
            d += stack.getItem().getMiningSpeed(stack, new Block(Material.SAND, MapColor.SAND)) + EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack);
         }

         d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 11.0;
         d += EnchantmentHelper.getLevel(Enchantment.SILK_TOUCH.id, stack) / 11.0;
         d += EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) / 33.0;
      }

      return d;
   }

   private double scoreBow(ItemStack stack) {
      double d = 10.0;
      if (stack != null && stack.getItem() instanceof BowItem) {
         d += EnchantmentHelper.getLevel(Enchantment.POWER.id, stack) / 5.0;
         d += EnchantmentHelper.getLevel(Enchantment.PUNCH.id, stack) / 11.0;
         d += EnchantmentHelper.getLevel(Enchantment.INFINITY.id, stack) / 5.0;
         d += EnchantmentHelper.getLevel(Enchantment.FLAME.id, stack) / 11.0;
         d -= stack.getDamage() / 10000.0;
      }

      return d;
   }

   public void resetActionTimers() {
      this.actionTimer.reset();
      this.postActionTimer.reset();
   }

   public TimeHelper getPostActionTimer() {
      return this.postActionTimer;
   }

   public TimeHelper getActionTimer() {
      return this.actionTimer;
   }

   public int getCurrentTargetSlot() {
      return this.currentTargetSlot;
   }

   private void executeQueuedHotbarSwap(ItemStack stack, int n) {
      this.swapToHotbarSlot(stack, n);
   }

   private boolean isStopMovementVisible() {
      return this.mode.getSelectedValue().equals("SpoofInv");
   }

   private boolean isInteractCheckVisible() {
      return this.mode.getSelectedValue().equals("SpoofInv");
   }

   private boolean isNoMoveVisible() {
      return this.mode.getSelectedValue().equals("SpoofInv");
   }
}
