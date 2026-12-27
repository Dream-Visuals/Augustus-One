package net.augustus.modules.player;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.DropItemListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.math.RandomNumberGenerator;
import net.augustus.utils.player.InventoryUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_07273679;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_43232316.C_83211847;
import net.minecraft.unmapped.C_97645581.C_40495590;

public class AutoArmor extends Module implements ClickListener, TickListener, RenderListener, SilentSlotListener, MoveInputListener, DropItemListener {
   public final StringValue mode = new StringValue(this, "Mode", "OpenInv", new String[]{"OpenInv", "SpoofInv", "Basic"});
   public final BooleanValue noMove = (BooleanValue)new BooleanValue(this, "NoMove", false).withVisibility(() -> this.isNoMoveVisible());
   public final BooleanValue interactCheck = (BooleanValue)new BooleanValue(this, "InteractCheck", false).withVisibility(() -> this.isInteractCheckVisible());
   public final BooleanValue stopMovement = (BooleanValue)new BooleanValue(this, "StopMovement", false).withVisibility(() -> this.isStopMovementVisible());
   public final DoubleValue startDelay = new DoubleValue(this, "StartDelay", 200.0, 0.0, 1000.0, 0);
   public final RangeSetting delay = new RangeSetting(this, "Delay", 50.0, 100.0, 0.0, 400.0, 0);
   public final BooleanValue hotbar = (BooleanValue)new BooleanValue(this, "Hotbar", false).withVisibility(() -> this.isHotbarVisible());
   public final BooleanValue gommeQSG = (BooleanValue)new BooleanValue(this, "GommeQSG", false).withVisibility(() -> this.isGommeQsgVisible());
   public final DoubleValue hStartDelay = new DoubleValue(this, "HStartDelay", 200.0, 0.0, 1000.0, 0).visibleWhen(() -> this.isHotbarStartDelayVisible());
   public final RangeSetting hotbarDelay;
   public final BooleanValue smartDelay;
   public final BooleanValue stopOnInteraction;
   public final BooleanValue visualize;
   public final StringValue sequence;
   public final StringValue eventToClick;
   public final StringValue clickMode;
   private final TimeHelper hotbarEquipTimer;
   private final TimeHelper hotbarStartTimer;
   private final TimeHelper invStartTimer;
   private final ArrayList queuedActions;
   private ArrayList<C_88708284> chestplates;
   private ArrayList<C_88708284> helmets;
   private ArrayList<C_88708284> boots;
   private ArrayList<C_88708284> leggings;
   private boolean interactionBlocked;
   private boolean allArmorEquipped;
   public long equipDelayMs;
   private long hotbarDelayMs;
   private int currentTargetSlot;
   private int hotbarEquipSlot;

   public AutoArmor() {
      super("AutoArmor", "AutoRüstung", new Color(23, 123, 208, 255), Categorys.PLAYER);
      RangeSetting rangeSetting = new RangeSetting(this, "HotbarDelay", 70.0, 120.0, 0.0, 400.0, 0);
      SettingVisibilityCondition condition7 = () -> this.hotbar.isVisible() ? this.hotbar.getValue() : this.mode.getSelectedValue().equals("OpenInv");
      this.hotbarDelay = rangeSetting.visibleWhen(condition7);
      this.smartDelay = new BooleanValue(this, "SmartDelay", false);
      this.stopOnInteraction = new BooleanValue(this, "StopOnInteraction", false);
      this.visualize = new BooleanValue(this, "Visualize", false);
      this.sequence = new StringValue(this, "Sequence", "Basic", new String[]{"Basic", "Nearest"});
      this.eventToClick = new StringValue(this, "EventToClick", "EventTick", new String[]{"EventTick", "EventRender"});
      this.clickMode = new StringValue(this, "ClickMode", "Basic", new String[]{"Basic"});
      this.hotbarEquipTimer = new TimeHelper();
      this.hotbarStartTimer = new TimeHelper();
      this.invStartTimer = new TimeHelper();
      this.queuedActions = new ArrayList();
      this.allArmorEquipped = true;
      this.equipDelayMs = 0L;
      this.hotbarDelayMs = 0L;
      this.currentTargetSlot = -1;
      this.hotbarEquipSlot = 0;
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null) {
         mc.f_28396371.setSpoofedScreen(mc.f_70816363);
      }

      RandomNumberGenerator instance = DefaultRandomGenerator.instance;
      double minValue = this.delay.getMinValue();
      this.equipDelayMs = instance.nextLong(minValue, this.delay.getMaxValue());
      RandomNumberGenerator instance2 = DefaultRandomGenerator.instance;
      minValue = this.hotbarDelay.getMinValue();
      this.hotbarDelayMs = instance2.nextLong(minValue, this.hotbarDelay.getMaxValue());
   }

   @Override
   public void onDisable() {
      this.currentTargetSlot = -1;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(9);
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
         this.hotbarEquipTimer.reset();
      }

      if (this.mode.getSelectedValue().equalsIgnoreCase("OpenInv") && this.hotbar.getValue() && mc.f_70816363 == null && this.hotbarEquipSlot >= 0) {
         event.addRightClicks(1);
         this.hotbarEquipSlot = -11;
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (this.mode.getSelectedValue().equalsIgnoreCase("OpenInv") && this.hotbar.getValue() && mc.f_70816363 == null) {
         this.updateHotbarArmor();
         if (this.hotbar.getValue() && this.hotbarEquipSlot >= 0) {
            SilentSlotManager.requestSlot(this, 6, this.hotbarEquipSlot);
         }
      }
   }

   @Override
   public void onEarlyTick() {
      this.setSuffix(this.mode.getSelectedValue());
      if (mc.f_70816363 != null) {
         this.hotbarStartTimer.reset();
      }

      if (this.eventToClick.getSelectedValue().equals("EventTick") && !this.mode.getSelectedValue().equals("SpoofInv")) {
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
      }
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

   public void updateHotbarArmor() {
      this.chestplates = new ArrayList();
      this.helmets = new ArrayList();
      this.leggings = new ArrayList();
      this.boots = new ArrayList();
      long l3 = (long)(this.hStartDelay.getValue() + DefaultRandomGenerator.instance.nextLong(-35L, 35L));
      C_88708284 stack = null;
      C_88708284 stack2 = null;
      C_88708284 stack3 = null;
      C_88708284 stack4 = null;
      C_88708284 stack5 = null;
      C_88708284 stack6 = null;
      C_88708284 stack7 = null;
      C_88708284 stack8 = null;
      if (this.hotbar.getValue() && mc.f_70816363 == null) {
         boolean value2 = this.gommeQSG.getValue();

         for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
            C_88708284 stack9 = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack9 != null && stack9.m_23235460() instanceof C_97645581) {
               if (((C_97645581)stack9.m_23235460()).f_17168120 == 0) {
                  stack9.setSlotIndex(i);
                  this.helmets.add(stack9);
               } else if (((C_97645581)stack9.m_23235460()).f_17168120 == 1) {
                  stack9.setSlotIndex(i);
                  this.chestplates.add(stack9);
               } else if (((C_97645581)stack9.m_23235460()).f_17168120 == 2) {
                  stack9.setSlotIndex(i);
                  this.leggings.add(stack9);
               } else if (((C_97645581)stack9.m_23235460()).f_17168120 == 3) {
                  stack9.setSlotIndex(i);
                  this.boots.add(stack9);
               }
            }
         }

         for (int j = 0; j < mc.f_28396371.f_67740326.f_84566804.size(); j++) {
            C_88708284 stack10 = mc.f_28396371.f_67740326.m_89372629(j).m_96527510();
            if (stack10 != null && stack10.m_23235460() instanceof C_97645581) {
               if (j == 5) {
                  stack10.setSlotIndex(j);
                  stack = stack10;
               }

               if (j == 6) {
                  stack10.setSlotIndex(j);
                  stack3 = stack10;
               }

               if (j == 7) {
                  stack10.setSlotIndex(j);
                  stack4 = stack10;
               }

               if (j == 8) {
                  stack10.setSlotIndex(j);
                  stack2 = stack10;
               }
            }
         }

         for (C_88708284 stack11 : this.helmets) {
            if (stack == null) {
               if (stack5 != null) {
                  if (this.scoreArmor(stack11) > this.scoreArmor(stack5)) {
                     stack5 = stack11;
                  }
               } else {
                  stack5 = stack11;
               }
            } else if (stack.m_23235460() instanceof C_97645581 && value2) {
               if (stack5 != null) {
                  if (this.scoreArmor(stack11) > this.scoreArmor(stack5)) {
                     stack5 = stack11;
                  }
               } else if (this.scoreArmor(stack11) > this.scoreArmor(stack)) {
                  stack5 = stack11;
               }
            }
         }

         for (C_88708284 stack12 : this.chestplates) {
            if (stack3 == null) {
               if (stack7 != null) {
                  if (this.scoreArmor(stack12) > this.scoreArmor(stack7)) {
                     stack7 = stack12;
                  }
               } else {
                  stack7 = stack12;
               }
            } else if (stack3.m_23235460() instanceof C_97645581 && value2) {
               if (stack7 != null) {
                  if (this.scoreArmor(stack12) > this.scoreArmor(stack7)) {
                     stack7 = stack12;
                  }
               } else if (this.scoreArmor(stack12) > this.scoreArmor(stack3)) {
                  stack7 = stack12;
               }
            }
         }

         for (C_88708284 stack13 : this.leggings) {
            if (stack4 == null) {
               if (stack8 != null) {
                  if (this.scoreArmor(stack13) > this.scoreArmor(stack8)) {
                     stack8 = stack13;
                  }
               } else {
                  stack8 = stack13;
               }
            } else if (stack4.m_23235460() instanceof C_97645581 && value2) {
               if (stack8 != null) {
                  if (this.scoreArmor(stack13) > this.scoreArmor(stack8)) {
                     stack8 = stack13;
                  }
               } else if (this.scoreArmor(stack13) > this.scoreArmor(stack4)) {
                  stack8 = stack13;
               }
            }
         }

         for (C_88708284 stack14 : this.boots) {
            if (stack2 == null) {
               if (stack6 != null) {
                  if (this.scoreArmor(stack14) > this.scoreArmor(stack6)) {
                     stack6 = stack14;
                  }
               } else {
                  stack6 = stack14;
               }
            } else if (stack2.m_23235460() instanceof C_97645581 && value2) {
               if (stack6 != null) {
                  if (this.scoreArmor(stack14) > this.scoreArmor(stack6)) {
                     stack6 = stack14;
                  }
               } else if (this.scoreArmor(stack14) > this.scoreArmor(stack2)) {
                  stack6 = stack14;
               }
            }
         }

         if (this.hotbarStartTimer.reached(l3)) {
            long hotbarDelayMs2 = this.hotbarDelayMs;
            if (this.hotbarEquipTimer.reached(hotbarDelayMs2)
               && (
                  mc.f_81460813 == null
                     || mc.f_81460813.f_92820457 == C_25850426.f_05942551
                     || mc.f_81460813.f_92820457 == C_25850426.f_13890456 && !mc.f_26407825.m_77852500(mc.f_81460813.m_76126067()).m_41958956().m_48193954()
               )) {
               this.hotbarDelayMs = DefaultRandomGenerator.instance.nextLong(this.hotbarDelay.getMinValue(), this.hotbarDelay.getMaxValue());
               if (stack6 == null && stack8 == null && stack7 == null && stack5 == null) {
                  this.hotbarStartTimer.reset();
               } else {
                  if (stack7 != null) {
                     if (stack3 == null || value2) {
                        this.selectHotbarArmorSlot(stack7.getSlotIndex());
                     }

                     this.hotbarEquipTimer.reset();
                     return;
                  }

                  if (stack8 != null) {
                     if (stack4 == null || value2) {
                        this.selectHotbarArmorSlot(stack8.getSlotIndex());
                     }

                     this.hotbarEquipTimer.reset();
                     return;
                  }

                  if (stack5 != null) {
                     if (stack == null || value2) {
                        this.selectHotbarArmorSlot(stack5.getSlotIndex());
                     }

                     this.hotbarEquipTimer.reset();
                     return;
                  }

                  if (stack6 != null) {
                     if (stack2 == null || value2) {
                        this.selectHotbarArmorSlot(stack6.getSlotIndex());
                     }

                     this.hotbarEquipTimer.reset();
                     return;
                  }
               }

               this.hotbarEquipSlot = -11;
            }
         } else {
            this.hotbarEquipSlot = -11;
         }
      } else {
         this.hotbarEquipSlot = -11;
      }
   }

   public void updateInventoryArmor(boolean flag, ArrayList list) {
      this.chestplates = new ArrayList();
      this.helmets = new ArrayList();
      this.leggings = new ArrayList();
      this.boots = new ArrayList();
      long l3 = DefaultRandomGenerator.instance.nextLong(-25L, 25L);
      long l4 = 0L;
      if (flag) {
         l4 = (long)(this.startDelay.getValue() + l3);
      }

      C_88708284 stack = null;
      C_88708284 stack2 = null;
      C_88708284 stack3 = null;
      C_88708284 stack4 = null;
      C_88708284 stack5 = null;
      C_88708284 stack6 = null;
      C_88708284 stack7 = null;
      C_88708284 stack8 = null;
      boolean flag2 = mc.f_70816363 instanceof C_85589673
         || !this.mode.getSelectedValue().equalsIgnoreCase("OpenInv")
            && (mc.f_70816363 == null || mc.f_70816363 instanceof C_85589673)
            && (!this.noMove.getValue() || this.noMove.getValue() && !MoveUtil.isMoving() || !this.mode.getSelectedValue().equals("SpoofInv"));
      if (flag2 && !this.interactionBlocked) {
         for (int i = 0; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
            C_88708284 stack9 = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
            if (stack9 != null && stack9.m_23235460() instanceof C_97645581) {
               if (((C_97645581)stack9.m_23235460()).f_17168120 == 0) {
                  stack9.setSlotIndex(i);
                  this.helmets.add(stack9);
               } else if (((C_97645581)stack9.m_23235460()).f_17168120 == 1) {
                  stack9.setSlotIndex(i);
                  this.chestplates.add(stack9);
               } else if (((C_97645581)stack9.m_23235460()).f_17168120 == 2) {
                  stack9.setSlotIndex(i);
                  this.leggings.add(stack9);
               } else if (((C_97645581)stack9.m_23235460()).f_17168120 == 3) {
                  stack9.setSlotIndex(i);
                  this.boots.add(stack9);
               }

               if (stack9.getSlotIndex() == 5) {
                  stack9.setSlotIndex(i);
                  stack = stack9;
               }

               if (stack9.getSlotIndex() == 6) {
                  stack9.setSlotIndex(i);
                  stack3 = stack9;
               }

               if (stack9.getSlotIndex() == 7) {
                  stack9.setSlotIndex(i);
                  stack4 = stack9;
               }

               if (stack9.getSlotIndex() == 8) {
                  stack9.setSlotIndex(i);
                  stack2 = stack9;
               }
            }
         }

         for (C_88708284 stack10 : this.helmets) {
            if (stack == null) {
               if (stack5 != null) {
                  if (this.scoreArmor(stack10) > this.scoreArmor(stack5)) {
                     stack5 = stack10;
                  } else if (this.scoreArmor(stack10) == this.scoreArmor(stack5) && stack10.m_30227787() < stack5.m_30227787()) {
                     stack5 = stack10;
                  }
               } else {
                  stack5 = stack10;
               }
            } else if (stack.m_23235460() instanceof C_97645581) {
               if (stack5 != null) {
                  if (this.scoreArmor(stack10) > this.scoreArmor(stack5)) {
                     stack5 = stack10;
                  } else if (this.scoreArmor(stack10) == this.scoreArmor(stack5) && stack10.m_30227787() < stack5.m_30227787()) {
                     stack5 = stack10;
                  }
               } else if (this.scoreArmor(stack10) > this.scoreArmor(stack)) {
                  stack5 = stack10;
               } else if (this.scoreArmor(stack10) == this.scoreArmor(stack) && stack10.m_30227787() < stack.m_30227787()) {
                  stack5 = stack10;
               }
            }
         }

         for (C_88708284 stack11 : this.chestplates) {
            if (stack3 == null) {
               if (stack7 != null) {
                  if (this.scoreArmor(stack11) > this.scoreArmor(stack7)) {
                     stack7 = stack11;
                  } else if (this.scoreArmor(stack11) == this.scoreArmor(stack7) && stack11.m_30227787() < stack7.m_30227787()) {
                     stack7 = stack11;
                  }
               } else {
                  stack7 = stack11;
               }
            } else if (stack3.m_23235460() instanceof C_97645581) {
               if (stack7 != null) {
                  if (this.scoreArmor(stack11) > this.scoreArmor(stack7)) {
                     stack7 = stack11;
                  } else if (this.scoreArmor(stack11) == this.scoreArmor(stack7) && stack11.m_30227787() < stack7.m_30227787()) {
                     stack7 = stack11;
                  }
               } else if (this.scoreArmor(stack11) > this.scoreArmor(stack3)) {
                  stack7 = stack11;
               } else if (this.scoreArmor(stack11) == this.scoreArmor(stack3) && stack11.m_30227787() < stack3.m_30227787()) {
                  stack7 = stack11;
               }
            }
         }

         for (C_88708284 stack12 : this.leggings) {
            if (stack4 == null) {
               if (stack8 != null) {
                  if (this.scoreArmor(stack12) > this.scoreArmor(stack8)) {
                     stack8 = stack12;
                  } else if (this.scoreArmor(stack12) == this.scoreArmor(stack8) && stack12.m_30227787() < stack8.m_30227787()) {
                     stack8 = stack12;
                  }
               } else {
                  stack8 = stack12;
               }
            } else if (stack4.m_23235460() instanceof C_97645581) {
               if (stack8 != null) {
                  if (this.scoreArmor(stack12) > this.scoreArmor(stack8)) {
                     stack8 = stack12;
                  } else if (this.scoreArmor(stack12) == this.scoreArmor(stack8) && stack12.m_30227787() < stack8.m_30227787()) {
                     stack8 = stack12;
                  }
               } else if (this.scoreArmor(stack12) > this.scoreArmor(stack4)) {
                  stack8 = stack12;
               } else if (this.scoreArmor(stack12) == this.scoreArmor(stack4) && stack12.m_30227787() < stack4.m_30227787()) {
                  stack8 = stack12;
               }
            }
         }

         for (C_88708284 stack13 : this.boots) {
            if (stack2 == null) {
               if (stack6 != null) {
                  if (this.scoreArmor(stack13) > this.scoreArmor(stack6)) {
                     stack6 = stack13;
                  } else if (this.scoreArmor(stack13) == this.scoreArmor(stack6) && stack13.m_30227787() < stack6.m_30227787()) {
                     stack6 = stack13;
                  }
               } else {
                  stack6 = stack13;
               }
            } else if (stack2.m_23235460() instanceof C_97645581) {
               if (stack6 != null) {
                  if (this.scoreArmor(stack13) > this.scoreArmor(stack6)) {
                     stack6 = stack13;
                  } else if (this.scoreArmor(stack13) == this.scoreArmor(stack6) && stack13.m_30227787() < stack6.m_30227787()) {
                     stack6 = stack13;
                  }
               } else if (this.scoreArmor(stack13) > this.scoreArmor(stack2)) {
                  stack6 = stack13;
               } else if (this.scoreArmor(stack13) == this.scoreArmor(stack2) && stack13.m_30227787() < stack2.m_30227787()) {
                  stack6 = stack13;
               }
            }
         }

         this.allArmorEquipped = stack6 == null && stack8 == null && stack7 == null && stack5 == null;
         if (this.invStartTimer.reached(l4)) {
         }

         if (flag && this.allArmorEquipped) {
            this.currentTargetSlot = -1;
         }
      } else {
         this.invStartTimer.reset();
      }
   }

   private double getSlotDistance(int n, int n2) {
      C_85589673 currentScreen = (C_85589673)mc.f_70816363;
      C_12356698 slot = currentScreen.f_76651046.m_89372629(n2);
      C_12356698 slot2 = currentScreen.f_76651046.m_89372629(n);
      double d = Math.abs(slot.f_95205544 + 2 + currentScreen.f_86721753 - (slot2.f_95205544 + 2 + currentScreen.f_86721753));
      double d2 = Math.abs(slot.f_40293340 + 2 + currentScreen.f_86953664 - (slot2.f_40293340 + 2 + currentScreen.f_86953664));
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

   private double scoreArmor(C_88708284 stack) {
      double d = 0.0;
      if (stack.m_23235460() instanceof C_97645581) {
         d += (
               ((C_97645581)stack.m_23235460()).f_40879031
                  + (6 + C_47465897.m_17657909(C_24720596.f_88357557.f_24269289, stack) * C_47465897.m_17657909(C_24720596.f_88357557.f_24269289, stack))
                     / 3.0F
            )
            * 2.0F;
         d += C_47465897.m_17657909(C_24720596.f_40568055.f_24269289, stack) / 50.0;
         d += C_47465897.m_17657909(C_24720596.f_88792096.f_24269289, stack) / 50.0;
         d += C_47465897.m_17657909(C_24720596.f_67989039.f_24269289, stack) / 50.0;
         d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 69.0;
         d += C_47465897.m_17657909(C_24720596.f_56779549.f_24269289, stack) / 50.0;
         d += C_47465897.m_17657909(C_24720596.f_71526056.f_24269289, stack) / 50.0;
         if (((C_97645581)stack.m_23235460()).f_17168120 == 0 && ((C_97645581)stack.m_23235460()).m_71370362() == C_40495590.f_55142482) {
            d -= 0.01;
         }
      }

      return d;
   }

   private void queueShiftClick(int n, ArrayList<Runnable> list) {
      this.openSpoofedInventory();
      if (this.mode.getSelectedValue().equals("SpoofInv") && this.eventToClick.getSelectedValue().equals("EventTick")) {
         list.add(() -> this.executeQueuedShiftClick(n));
      } else {
         this.shiftClickSlot(n);
      }
   }

   private void shiftClickSlot(int n) {
      if (mc.f_70816363 instanceof C_85589673) {
         try {
            C_12356698 slot = mc.f_28396371.f_67740326.m_89372629(n);
            C_85589673 currentScreen = (C_85589673)mc.f_70816363;
            if (this.smartDelay.getValue()) {
               double d = Math.abs(slot.f_95205544 + 2 + currentScreen.f_86721753 - InventoryUtil.getLastCursorPos().x);
               double d2 = Math.abs(slot.f_40293340 + 2 + currentScreen.f_86953664 - InventoryUtil.getLastCursorPos().y);
               double d3 = Math.sqrt(d * d + d2 * d2);
               double d4 = this.delay.getMinValue() + this.delay.getMaxValue() - this.delay.getMinValue() / 2.0;
               double d5 = d3 / 30.0;
            }

            InventoryUtil.setLastCursorPos(slot.f_95205544 + 2 + currentScreen.f_86721753, slot.f_40293340 + 2 + currentScreen.f_86953664);
            String str = this.clickMode.getSelectedValue();
            switch (str) {
               case "Basic":
                  currentScreen.forceShiftClick = true;
                  currentScreen.m_23755539(slot.f_95205544 + 2 + currentScreen.f_86721753, slot.f_40293340 + 2 + currentScreen.f_86953664, 0);
               case "Other":
               case "Exploit":
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      } else {
         String str2 = this.clickMode.getSelectedValue();
         switch (str2) {
            case "Basic":
               mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, n, 0, 1, mc.f_28396371);
            case "Other":
            case "Exploit":
         }
      }

      this.onActionComplete();
   }

   private void queueDropSlot(int n, ArrayList<Runnable> list) {
      this.openSpoofedInventory();
      if (this.mode.getSelectedValue().equals("SpoofInv") && this.eventToClick.getSelectedValue().equals("EventTick")) {
         list.add(() -> this.executeQueuedDrop(n));
      } else {
         this.dropSlot(n);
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
            double d4 = this.delay.getMinValue() + this.delay.getMaxValue() - this.delay.getMinValue() / 2.0;
            double d5 = d3 / 30.0;
         }

         InventoryUtil.setLastCursorPos(slot.f_95205544 + 2 + currentScreen.f_86721753, slot.f_40293340 + 2 + currentScreen.f_86953664);
      }

      String str = this.clickMode.getSelectedValue();
      switch (str) {
         case "Basic":
            mc.f_17639899.m_01117962(mc.f_28396371.f_67740326.f_66294390, n, 1, 4, mc.f_28396371);
         case "Other":
         case "Exploit":
         default:
            this.onActionComplete();
      }
   }

   private void selectHotbarArmorSlot(int n) {
      this.hotbarEquipSlot = n - 36;
      this.hotbarEquipTimer.reset();
   }

   public boolean isAllArmorEquipped() {
      return this.allArmorEquipped;
   }

   public void setAllArmorEquipped(boolean flag) {
      this.allArmorEquipped = flag;
   }

   public void onActionComplete() {
   }

   public int getCurrentTargetSlot() {
      return this.currentTargetSlot;
   }

   private void executeQueuedDrop(int n) {
      this.dropSlot(n);
   }

   private void executeQueuedShiftClick(int n) {
      this.shiftClickSlot(n);
   }

   private boolean isHotbarStartDelayVisible() {
      return this.hotbar.isVisible() ? this.hotbar.getValue() : this.mode.getSelectedValue().equals("OpenInv");
   }

   private boolean isGommeQsgVisible() {
      return this.hotbar.isVisible() ? this.hotbar.getValue() : this.mode.getSelectedValue().equals("OpenInv");
   }

   private boolean isHotbarVisible() {
      return this.mode.getSelectedValue().equals("OpenInv");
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
