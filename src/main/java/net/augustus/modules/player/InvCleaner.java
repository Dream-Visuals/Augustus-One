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
import net.minecraft.unmapped.C_07273679;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_13378080;
import net.minecraft.unmapped.C_16776552;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_50456764;
import net.minecraft.unmapped.C_53672520;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_75759956;
import net.minecraft.unmapped.C_76154632;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85721786;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_90405103;
import net.minecraft.unmapped.C_92086655;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_43232316.C_83211847;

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
      if (mc.f_28396371 != null) {
         mc.f_28396371.setSpoofedScreen(mc.f_70816363);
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
      if (mc.f_70816363 == null && this.mode.getSelectedValue().equals("SpoofInv") && mc.f_28396371.getSpoofedScreen() != null && this.stopMovement.getValue()) {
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
            mc.f_58088711.f_49149367.m_70603120()
               || mc.f_58088711.f_16700522.m_70603120()
               || mc.f_58088711.f_16700522.getPressTime() != 0
               || mc.f_58088711.f_49149367.getPressTime() != 0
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
         if (mc.f_28396371.getSpoofedScreen() instanceof C_85589673) {
            if (mc.f_70816363 != null) {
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
      if (event.getPacket() instanceof C_07273679) {
         this.closeWindowSent = true;
      }
   }

   private void processInventory() {
      ArrayList<C_88708284> list = new ArrayList();
      ArrayList<C_88708284> list2 = new ArrayList();
      ArrayList<C_88708284> list3 = new ArrayList();
      ArrayList<C_88708284> list4 = new ArrayList();
      ArrayList<C_88708284> list5 = new ArrayList();
      ArrayList list6 = new ArrayList();
      ArrayList<C_88708284> list7 = new ArrayList();
      ArrayList<C_88708284> list8 = new ArrayList();
      ArrayList<C_88708284> list9 = new ArrayList();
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
      C_88708284 stack = null;
      C_88708284 stack2 = null;
      C_88708284 stack3 = null;
      C_88708284 stack4 = null;
      C_88708284 stack5 = null;
      C_88708284 stack6 = null;
      C_88708284 stack7 = null;
      C_88708284 stack8 = null;
      C_88708284 stack9 = null;
      C_88708284 stack10 = null;
      C_88708284 stack11 = null;
      C_88708284 stack12 = null;
      C_88708284 stack13 = null;
      C_88708284 stack14 = null;
      C_88708284 stack15 = null;
      C_88708284 stack16 = null;
      double value = this.startDelay.getValue();
      long l3 = (long)Math.max(value + DefaultRandomGenerator.instance.nextLong(-35L, 35L), 0.0);
      boolean flag = mc.f_70816363 instanceof C_85589673
         || !this.mode.getSelectedValue().equalsIgnoreCase("OpenInv")
            && (mc.f_70816363 == null || mc.f_70816363 instanceof C_85589673)
            && (!this.noMove.getValue() || this.noMove.getValue() && !MoveUtil.isMoving() || !this.mode.getSelectedValue().equals("SpoofInv"));
      if (flag && !this.interactionBlocked) {
         for (int i = 0; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
            C_88708284 stack17 = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack17 != null) {
               if (stack17.m_23235460() instanceof C_64104387) {
                  stack17.setSlotIndex(i);
                  list.add(stack17);
                  if (i == n + 36) {
                     stack17.setSlotIndex(i);
                     stack = stack17;
                  }
               } else if (stack17.m_23235460() instanceof C_85721786) {
                  stack17.setSlotIndex(i);
                  list7.add(stack17);
                  if (i == n + 36) {
                     stack17.setSlotIndex(i);
                     stack6 = stack17;
                  }
               } else if (stack17.m_23235460() instanceof C_50456764) {
                  stack17.setSlotIndex(i);
                  list8.add(stack17);
               } else if (stack17.m_23235460() instanceof C_75759956) {
                  stack17.setSlotIndex(i);
                  list9.add(stack17);
               } else if (stack17.m_23235460() instanceof C_71827890) {
                  if (this.isUsefulItem(stack17)) {
                     stack17.setSlotIndex(i);
                     list10.add(stack17);
                  }
               } else if (stack17.m_23235460() instanceof C_76154632) {
                  stack17.setSlotIndex(i);
                  list2.add(stack17);
                  if (i == n2 + 36) {
                     stack17.setSlotIndex(i);
                     stack2 = stack17;
                  }
               } else if (stack17.m_23235460() instanceof C_90405103) {
                  stack17.setSlotIndex(i);
                  list3.add(stack17);
                  if (i == n3 + 36) {
                     stack17.setSlotIndex(i);
                     stack3 = stack17;
                  }
               } else if (stack17.m_23235460() instanceof C_16776552) {
                  if (stack17.m_23235460() == C_98888256.m_57542431("golden_apple")) {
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
               } else if (stack17.m_23235460() instanceof C_92086655) {
                  C_92086655 item = (C_92086655)stack17.m_23235460();
                  if (!item.m_91904504(stack17).isEmpty()) {
                     C_30281404 potionEffect = (C_30281404)item.m_91904504(stack17).get(0);
                     if (!C_26934808.f_21633586[potionEffect.m_18765928()].m_95943216()) {
                        stack17.setSlotIndex(i);
                        list6.add(stack17);
                        list10.add(stack17);
                     }
                  }
               } else if (stack17.m_23235460() instanceof C_53672520) {
                  if (this.isUsefulItem(stack17)) {
                     stack17.setSlotIndex(i);
                     list10.add(stack17);
                  }
               } else if (this.isKeepableMiscItem(stack17)) {
                  stack17.setSlotIndex(i);
                  list10.add(stack17);
               } else if (!(stack17.m_23235460() instanceof C_97645581) && this.isUsefulItem(stack17)) {
                  stack17.setSlotIndex(i);
                  list10.add(stack17);
               }
            }
         }

         for (C_88708284 stack18 : list) {
            if (stack18.getSlotIndex() != n + 36) {
               if (stack == null) {
                  if (stack9 != null) {
                     if (this.scoreSword(stack18) > this.scoreSword(stack9)) {
                        stack9 = stack18;
                     } else if (this.scoreSword(stack18) == this.scoreSword(stack9) && stack18.m_30227787() < stack9.m_30227787()) {
                        stack9 = stack18;
                     }
                  } else {
                     stack9 = stack18;
                  }
               } else if (stack.m_23235460() instanceof C_64104387) {
                  if (stack9 != null) {
                     if (this.scoreSword(stack18) > this.scoreSword(stack9)) {
                        stack9 = stack18;
                     } else if (this.scoreSword(stack18) == this.scoreSword(stack9) && stack18.m_30227787() < stack9.m_30227787()) {
                        stack9 = stack18;
                     }
                  } else if (this.scoreSword(stack18) > this.scoreSword(stack)) {
                     stack9 = stack18;
                  } else if (this.scoreSword(stack18) == this.scoreSword(stack) && stack18.m_30227787() < stack.m_30227787()) {
                     stack9 = stack18;
                  }
               }
            }
         }

         for (C_88708284 stack19 : list7) {
            if (stack6 == null) {
               if (stack14 != null) {
                  if (this.scoreCombatTool(stack19) > this.scoreCombatTool(stack14)) {
                     stack14 = stack19;
                  } else if (this.scoreCombatTool(stack19) == this.scoreCombatTool(stack14) && stack19.m_30227787() < stack14.m_30227787()) {
                     stack14 = stack19;
                  }
               } else {
                  stack14 = stack19;
               }
            } else if (stack6.m_23235460() instanceof C_85721786) {
               if (stack14 != null) {
                  if (this.scoreCombatTool(stack19) > this.scoreCombatTool(stack14)) {
                     stack14 = stack19;
                  } else if (this.scoreCombatTool(stack19) == this.scoreCombatTool(stack14) && stack19.m_30227787() < stack14.m_30227787()) {
                     stack14 = stack19;
                  }
               } else if (this.scoreCombatTool(stack19) > this.scoreCombatTool(stack6)) {
                  stack14 = stack19;
               } else if (this.scoreCombatTool(stack19) == this.scoreCombatTool(stack6) && stack19.m_30227787() < stack6.m_30227787()) {
                  stack14 = stack19;
               }
            }
         }

         for (C_88708284 stack20 : list8) {
            if (stack7 == null) {
               if (stack15 != null) {
                  value = this.scoreMiningTool(stack20);
                  if (value > this.scoreMiningTool(stack15)) {
                     stack15 = stack20;
                  } else {
                     value = this.scoreMiningTool(stack20);
                     if (value == this.scoreMiningTool(stack15) && stack20.m_30227787() < stack15.m_30227787()) {
                        stack15 = stack20;
                     }
                  }
               } else {
                  stack15 = stack20;
               }
            } else if (stack7.m_23235460() instanceof C_50456764) {
               if (stack15 != null) {
                  value = this.scoreMiningTool(stack20);
                  if (value > this.scoreMiningTool(stack15)) {
                     stack15 = stack20;
                  } else {
                     value = this.scoreMiningTool(stack20);
                     if (value == this.scoreMiningTool(stack15) && stack20.m_30227787() < stack15.m_30227787()) {
                        stack15 = stack20;
                     }
                  }
               } else {
                  value = this.scoreMiningTool(stack20);
                  if (value > this.scoreMiningTool(stack7)) {
                     stack15 = stack20;
                  } else {
                     value = this.scoreMiningTool(stack20);
                     if (value == this.scoreMiningTool(stack7) && stack20.m_30227787() < stack7.m_30227787()) {
                        stack15 = stack20;
                     }
                  }
               }
            }
         }

         for (C_88708284 stack21 : list9) {
            if (stack8 == null) {
               if (stack16 != null) {
                  value = this.scoreMiningTool(stack21);
                  if (value > this.scoreMiningTool(stack16)) {
                     stack16 = stack21;
                  } else {
                     value = this.scoreMiningTool(stack21);
                     if (value == this.scoreMiningTool(stack16) && stack21.m_30227787() < stack16.m_30227787()) {
                        stack16 = stack21;
                     }
                  }
               } else {
                  stack16 = stack21;
               }
            } else if (stack8.m_23235460() instanceof C_75759956) {
               if (stack16 != null) {
                  value = this.scoreMiningTool(stack21);
                  if (value > this.scoreMiningTool(stack16)) {
                     stack16 = stack21;
                  } else {
                     value = this.scoreMiningTool(stack21);
                     if (value == this.scoreMiningTool(stack16) && stack21.m_30227787() < stack16.m_30227787()) {
                        stack16 = stack21;
                     }
                  }
               } else {
                  value = this.scoreMiningTool(stack21);
                  if (value > this.scoreMiningTool(stack8)) {
                     stack16 = stack21;
                  } else {
                     value = this.scoreMiningTool(stack21);
                     if (value == this.scoreMiningTool(stack8) && stack21.m_30227787() < stack8.m_30227787()) {
                        stack16 = stack21;
                     }
                  }
               }
            }
         }

         for (C_88708284 stack22 : list2) {
            if (stack2 == null) {
               if (stack10 != null) {
                  if (this.scoreBow(stack22) > this.scoreBow(stack10)) {
                     stack10 = stack22;
                  }
               } else {
                  stack10 = stack22;
               }
            } else if (stack2.m_23235460() instanceof C_76154632) {
               if (stack10 != null) {
                  if (this.scoreBow(stack22) > this.scoreBow(stack10)) {
                     stack10 = stack22;
                  }
               } else if (this.scoreBow(stack22) > this.scoreBow(stack2)) {
                  stack10 = stack22;
               }
            }
         }

         for (C_88708284 stack23 : list3) {
            if (stack23.getSlotIndex() != n3 + 36) {
               if (stack3 == null) {
                  if (stack11 != null) {
                     if (stack23.m_30227787() < stack11.m_30227787()) {
                        stack11 = stack23;
                     }
                  } else {
                     stack11 = stack23;
                  }
               } else if (stack3.m_23235460() instanceof C_90405103) {
                  if (stack11 != null) {
                     if (stack23.m_30227787() < stack11.m_30227787()) {
                        stack11 = stack23;
                     }
                  } else if (stack23.m_30227787() < stack3.m_30227787()) {
                     stack11 = stack23;
                  }
               }
            }
         }

         for (C_88708284 stack24 : list4) {
            if (stack24.getSlotIndex() != n4 + 36) {
               if (stack4 == null) {
                  if (stack12 != null) {
                     C_16776552 item2 = (C_16776552)stack24.m_23235460();
                     C_16776552 item3 = (C_16776552)stack12.m_23235460();
                     if (item2.m_47882524(stack24) > item3.m_47882524(stack12)) {
                        stack12 = stack24;
                     } else if (item2.m_47882524(stack24) == item3.m_47882524(stack12) && item2.m_86436817(stack24) > item3.m_86436817(stack12)) {
                        stack12 = stack24;
                     }
                  } else {
                     stack12 = stack24;
                  }
               } else if (stack4.m_23235460() instanceof C_16776552) {
                  C_16776552 item4 = (C_16776552)stack24.m_23235460();
                  C_16776552 item5 = (C_16776552)stack4.m_23235460();
                  if (stack12 != null) {
                     C_16776552 item6 = (C_16776552)stack12.m_23235460();
                     if (item4.m_47882524(stack24) > item6.m_47882524(stack12)) {
                        stack12 = stack24;
                     } else if (item4.m_47882524(stack24) == item6.m_47882524(stack12) && item4.m_86436817(stack24) > item6.m_86436817(stack12)) {
                        stack12 = stack24;
                     }
                  } else if (item4.m_47882524(stack24) > item5.m_47882524(stack4)) {
                     stack12 = stack24;
                  } else if (item4.m_47882524(stack24) == item5.m_47882524(stack4) && item4.m_86436817(stack24) > item5.m_86436817(stack4)) {
                     stack12 = stack24;
                  }
               }
            }
         }

         for (C_88708284 stack25 : list5) {
            if (stack25.getSlotIndex() != n5 + 36) {
               if (stack5 == null) {
                  if (stack13 != null) {
                     if (stack25.f_60602012 > stack13.f_60602012) {
                        stack13 = stack25;
                     }
                  } else {
                     stack13 = stack25;
                  }
               } else if (stack5.m_23235460() instanceof C_16776552) {
                  if (stack13 != null) {
                     if (stack25.f_60602012 > stack13.f_60602012) {
                        stack13 = stack25;
                     }
                  } else if (stack25.f_60602012 > stack5.f_60602012) {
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
      C_85589673 currentScreen = (C_85589673)mc.f_70816363;
      C_12356698 slot = currentScreen.f_76651046.m_89372629(n2);
      C_12356698 slot10 = currentScreen.f_76651046.m_89372629(n);
      double d = Math.abs(slot.f_95205544 + 2 + currentScreen.f_86721753 - (slot10.f_95205544 + 2 + currentScreen.f_86721753));
      double d2 = Math.abs(slot.f_40293340 + 2 + currentScreen.f_86953664 - (slot10.f_40293340 + 2 + currentScreen.f_86953664));
      return Math.sqrt(d * d + d2 * d2);
   }

   private double getDistanceFromCursor(double[] doubles, int n) {
      C_85589673 currentScreen = (C_85589673)mc.f_70816363;
      C_12356698 slot = currentScreen.f_76651046.m_89372629(n);
      double d = Math.abs(slot.f_95205544 + 2 + currentScreen.f_86721753 - doubles[0]);
      double d2 = Math.abs(slot.f_40293340 + 2 + currentScreen.f_86953664 - doubles[1]);
      return Math.sqrt(d * d + d2 * d2);
   }

   private void closeSpoofedInventory() {
      if (mc.f_28396371.getSpoofedScreen() != null && this.mode.getSelectedValue().equals("SpoofInv") && mc.f_70816363 == null) {
         mc.f_28396371.f_92520382.m_43500316(new C_07273679(mc.f_28396371.f_67740326.f_66294390));
         mc.f_28396371.setSpoofedScreen(null);
      }
   }

   private void openSpoofedInventory() {
      if (this.mode.getSelectedValue().equals("SpoofInv") && mc.f_28396371.getSpoofedScreen() == null && mc.f_70816363 == null) {
         mc.f_28396371.f_92520382.m_43500316(new C_43232316(C_83211847.f_80764515));
         mc.f_28396371.setSpoofedScreen(new C_85589673(mc.f_28396371));
      }
   }

   private boolean isKeepableMiscItem(C_88708284 stack) {
      C_98888256 item = stack.m_23235460();
      return item.equals(C_98888256.m_06629599(288)) || item.equals(C_98888256.m_06629599(289));
   }

   private boolean isUsefulItem(C_88708284 stack) {
      C_98888256 item = stack.m_23235460();

      for (int i = 183; i < 192; i++) {
         if (item.equals(C_98888256.m_06629599(i))) {
            return false;
         }
      }

      for (int j = 290; j < 295; j++) {
         if (item.equals(C_98888256.m_06629599(j))) {
            return false;
         }
      }

      if (!item.equals(C_98888256.m_06629599(39)) && !item.equals(C_98888256.m_06629599(40))) {
         return item.equals(C_98888256.m_06629599(287))
            ? ClientManagers.moduleManager.autoRod.isToggled()
            : !item.equals(C_98888256.m_06629599(289))
               && !item.equals(C_98888256.m_06629599(289))
               && !item.equals(C_98888256.m_57542431("tallgrass"))
               && !item.equals(C_98888256.m_57542431("deadbush"))
               && !item.equals(C_98888256.m_57542431("red_flower"))
               && !item.equals(C_98888256.m_06629599(53))
               && !item.equals(C_98888256.m_06629599(66))
               && !item.equals(C_98888256.m_06629599(67))
               && !item.equals(C_98888256.m_06629599(70))
               && !item.equals(C_98888256.m_06629599(72))
               && !item.equals(C_98888256.m_06629599(77))
               && !item.equals(C_98888256.m_06629599(85))
               && !item.equals(C_98888256.m_06629599(81))
               && !item.equals(C_98888256.m_06629599(96))
               && !item.equals(C_98888256.m_06629599(101))
               && !item.equals(C_98888256.m_06629599(102))
               && !item.equals(C_98888256.m_06629599(106))
               && !item.equals(C_98888256.m_06629599(107))
               && !item.equals(C_98888256.m_06629599(108))
               && !item.equals(C_98888256.m_06629599(109))
               && !item.equals(C_98888256.m_06629599(111))
               && !item.equals(C_98888256.m_06629599(113))
               && !item.equals(C_98888256.m_06629599(114))
               && !item.equals(C_98888256.m_06629599(128))
               && !item.equals(C_98888256.m_06629599(131))
               && !item.equals(C_98888256.m_06629599(134))
               && !item.equals(C_98888256.m_06629599(135))
               && !item.equals(C_98888256.m_06629599(136))
               && !item.equals(C_98888256.m_06629599(143))
               && !item.equals(C_98888256.m_06629599(136))
               && !item.equals(C_98888256.m_06629599(147))
               && !item.equals(C_98888256.m_06629599(148))
               && !item.equals(C_98888256.m_06629599(151))
               && !item.equals(C_98888256.m_06629599(154))
               && !item.equals(C_98888256.m_06629599(156))
               && !item.equals(C_98888256.m_06629599(157))
               && !item.equals(C_98888256.m_06629599(163))
               && !item.equals(C_98888256.m_06629599(164))
               && !item.equals(C_98888256.m_06629599(167))
               && !item.equals(C_98888256.m_06629599(180))
               && !item.equals(C_98888256.m_06629599(287))
               && !item.equals(C_98888256.m_06629599(287))
               && !item.equals(C_98888256.m_06629599(318))
               && !item.equals(C_98888256.m_06629599(321))
               && !item.equals(C_98888256.m_06629599(337))
               && !item.equals(C_98888256.m_06629599(338))
               && !item.equals(C_98888256.m_06629599(323))
               && !item.equals(C_98888256.m_06629599(348))
               && !item.equals(C_98888256.m_06629599(352))
               && !item.equals(C_98888256.m_06629599(353))
               && !item.equals(C_98888256.m_06629599(354))
               && !item.equals(C_98888256.m_06629599(356))
               && !item.equals(C_98888256.m_06629599(361))
               && !item.equals(C_98888256.m_06629599(259))
               && !item.equals(C_98888256.m_06629599(362))
               && !item.equals(C_98888256.m_06629599(367))
               && !item.equals(C_98888256.m_06629599(370))
               && !item.equals(C_98888256.m_06629599(371))
               && !item.equals(C_98888256.m_06629599(372))
               && !item.equals(C_98888256.m_06629599(373))
               && !item.equals(C_98888256.m_06629599(334))
               && !item.equals(C_98888256.m_57542431("snow_layer"))
               && !item.equals(C_98888256.m_57542431("wooden_slab"))
               && !item.equals(C_98888256.m_57542431("cobblestone_wall"))
               && !item.equals(C_98888256.m_57542431("anvil"))
               && !item.equals(C_98888256.m_57542431("stained_glass_pane"))
               && !item.equals(C_98888256.m_57542431("carpet"))
               && !item.equals(C_98888256.m_57542431("double_plant"))
               && !item.equals(C_98888256.m_57542431("stone_slab2"))
               && !item.equals(C_98888256.m_57542431("sapling"));
      } else {
         return ClientManagers.moduleManager.autoSoup.isToggled();
      }
   }

   private void queueHotbarSwap(C_88708284 stack, int n) {
      if (!(DefaultRandomGenerator.instance.nextInt(1, 100) < this.failRate.getValue())) {
         this.openSpoofedInventory();
         if (this.mode.getSelectedValue().equals("SpoofInv") && this.eventToClick.getSelectedValue().equals("EventTick")) {
            this.queuedActions.add(() -> this.executeQueuedHotbarSwap(stack, n));
         } else {
            this.swapToHotbarSlot(stack, n);
         }
      }
   }

   private void swapToHotbarSlot(C_88708284 stack, int n) {
      if (mc.f_70816363 instanceof C_85589673) {
         C_85589673 currentScreen = (C_85589673)mc.f_70816363;
         C_12356698 slot = currentScreen.f_76651046.m_89372629(stack.getSlotIndex());
         if (this.smartDelay.getValue()) {
            double d = Math.abs(slot.f_95205544 + 2 + currentScreen.f_86721753 - InventoryUtil.getLastCursorPos().x);
            double d2 = Math.abs(slot.f_40293340 + 2 + currentScreen.f_86953664 - InventoryUtil.getLastCursorPos().y);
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

         InventoryUtil.setLastCursorPos(slot.f_95205544 + 2 + currentScreen.f_86721753, slot.f_40293340 + 2 + currentScreen.f_86953664);
      }

      this.resetActionTimers();
      String str = this.clickMode.getSelectedValue();
      switch (str) {
         case "Basic":
         case "Other":
            mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, stack.getSlotIndex(), n, 2, mc.f_28396371);
         case "Exploit":
         default:
            C_88708284 stack2 = mc.f_28396371.f_67740326.m_89372629(stack.getSlotIndex()).m_96527510();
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
      if (mc.f_70816363 instanceof C_85589673) {
         C_85589673 currentScreen = (C_85589673)mc.f_70816363;
         C_12356698 slot = currentScreen.f_76651046.m_89372629(n);
         if (this.smartDelay.getValue()) {
            double d = Math.abs(slot.f_95205544 + 2 + currentScreen.f_86721753 - InventoryUtil.getLastCursorPos().x);
            double d2 = Math.abs(slot.f_40293340 + 2 + currentScreen.f_86953664 - InventoryUtil.getLastCursorPos().y);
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

         InventoryUtil.setLastCursorPos(slot.f_95205544 + 2 + currentScreen.f_86721753, slot.f_40293340 + 2 + currentScreen.f_86953664);
      }

      this.resetActionTimers();
      String str = this.clickMode.getSelectedValue();
      switch (str) {
         case "Basic":
            mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, n, 1, 4, mc.f_28396371);
         case "Other":
         case "Exploit":
      }
   }

   private double scoreSword(C_88708284 stack) {
      double d = 0.0;
      if (stack.m_23235460() instanceof C_64104387) {
         d += InventoryUtil.swordDamage((C_64104387)stack.m_23235460()) + C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) * 1.25F;
         d += C_47465897.m_17657909(C_24720596.f_92040376.f_24269289, stack) / 11.0;
         d += C_47465897.m_17657909(C_24720596.f_91803515.f_24269289, stack) / 11.0;
         d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 11.0;
      }

      return d;
   }

   private double scoreCombatTool(C_88708284 stack) {
      double d = 0.0;
      if (stack.m_23235460() instanceof C_85721786) {
         d += stack.m_23235460().m_08058187(stack, new C_81592558(C_89604096.f_60980542, C_13378080.f_58387843))
            + C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack) / 11.0;
      } else if (stack.m_23235460() instanceof C_50456764) {
         d += stack.m_23235460().m_08058187(stack, new C_81592558(C_89604096.f_64385500, C_13378080.f_48498748))
            + C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack) / 11.0;
      } else if (stack.m_23235460() instanceof C_75759956) {
         d += stack.m_23235460().m_08058187(stack, new C_81592558(C_89604096.f_63222177, C_13378080.f_37302207))
            + C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack) / 11.0;
      }

      d += stack.m_23235460().m_03852834() + C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) * 1.25F;
      d += C_47465897.m_17657909(C_24720596.f_92040376.f_24269289, stack) / 11.0;
      d += C_47465897.m_17657909(C_24720596.f_91803515.f_24269289, stack) / 11.0;
      return d + C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 11.0;
   }

   private double scoreMiningTool(C_88708284 stack) {
      double d = 0.0;
      if (stack.m_23235460() instanceof C_53672520) {
         if (stack.m_23235460() instanceof C_85721786) {
            d += stack.m_23235460().m_08058187(stack, new C_81592558(C_89604096.f_60980542, C_13378080.f_58387843))
               + C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack);
         } else if (stack.m_23235460() instanceof C_50456764) {
            d += stack.m_23235460().m_08058187(stack, new C_81592558(C_89604096.f_64385500, C_13378080.f_48498748))
               + C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack);
         } else if (stack.m_23235460() instanceof C_75759956) {
            d += stack.m_23235460().m_08058187(stack, new C_81592558(C_89604096.f_63222177, C_13378080.f_37302207))
               + C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack);
         }

         d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 11.0;
         d += C_47465897.m_17657909(C_24720596.f_62021520.f_24269289, stack) / 11.0;
         d += C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) / 33.0;
      }

      return d;
   }

   private double scoreBow(C_88708284 stack) {
      double d = 10.0;
      if (stack != null && stack.m_23235460() instanceof C_76154632) {
         d += C_47465897.m_17657909(C_24720596.f_08820866.f_24269289, stack) / 5.0;
         d += C_47465897.m_17657909(C_24720596.f_37018649.f_24269289, stack) / 11.0;
         d += C_47465897.m_17657909(C_24720596.f_30727397.f_24269289, stack) / 5.0;
         d += C_47465897.m_17657909(C_24720596.f_06138247.f_24269289, stack) / 11.0;
         d -= stack.m_30227787() / 10000.0;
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

   private void executeQueuedHotbarSwap(C_88708284 stack, int n) {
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
