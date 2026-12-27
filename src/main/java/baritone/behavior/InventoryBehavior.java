package baritone.behavior;

import baritone.Baritone;
import baritone.api.event.events.TickEvent;
import baritone.api.utils.Helper;
import baritone.utils.ToolSet;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_50456764;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;

public final class InventoryBehavior extends Behavior implements Helper {
   public int ticksSinceLastInventoryMove;
   public int[] lastTickRequestedMove;

   public boolean swapWithHotBar(int n, Predicate predicate) {
      OptionalInt validHotbarSlot = this.getValidHotbarSlot(predicate);
      return !validHotbarSlot.isPresent() || this.requestSwapWithHotBar(n, validHotbarSlot.getAsInt());
   }

   public InventoryBehavior(Baritone baritone2) {
      super(baritone2);
   }

   public boolean throwaway(boolean flag, Predicate<C_88708284> predicate) {
      return this.throwaway(flag, predicate, (Boolean)Baritone.settings().allowInventory.value);
   }

   public OptionalInt getValidHotbarSlot(Predicate predicate) {
      ArrayList list = new ArrayList();

      for (int j = 1; j < 8; j++) {
         if (this.ctx.player().f_29439708.f_35249023[j] == null && !predicate.test(j)) {
            list.add(j);
         }
      }

      if (list.isEmpty()) {
         for (int k = 1; k < 8; k++) {
            if (!predicate.test(k)) {
               list.add(k);
            }
         }
      }

      return list.isEmpty() ? OptionalInt.empty() : OptionalInt.of((Integer)list.get(new Random().nextInt(list.size())));
   }

   private int bestToolAgainst(C_81592558 block, Class clazz) {
      int n = -1;
      double d = -1.0;

      for (int j = 0; j < this.ctx.player().f_29439708.f_35249023.length; j++) {
         C_88708284 stack = this.ctx.player().f_29439708.f_35249023[j];
         if (stack != null
            && (!(Boolean)Baritone.settings().itemSaver.value || stack.m_30227787() < stack.m_74550539() || stack.m_74550539() <= 1)
            && clazz.isInstance(stack.m_23235460())) {
            double d2 = ToolSet.calculateSpeedVsBlock(stack, block.m_52891069());
            if (d2 > d) {
               d = d2;
               n = j;
            }
         }
      }

      return n;
   }

   public boolean hasGenericThrowaway() {
      for (C_98888256 item : (List<C_98888256>)Baritone.settings().acceptableThrowawayItems.value) {
         if (this.throwaway(false, stack -> stack != null && item.equals(stack.m_23235460()))) {
            return true;
         }
      }

      return false;
   }

   public boolean throwaway(boolean flag, int n, int n2, int n3) {
      C_15815210 state = this.baritone.getBuilderProcess2().placeAt(n, n2, n3, this.baritone.bsi.get0(n, n2, n3));
      if (state != null
         && this.throwaway(
            flag,
            stack -> stack.m_23235460() instanceof C_71827890
               && state.equals(
                  ((C_71827890)stack.m_23235460())
                     .m_96251309()
                     .m_05287994(
                        this.ctx.world(),
                        this.ctx.playerFeet(),
                        C_28786548.f_59813843,
                        (float)this.ctx.player().f_78826675,
                        (float)this.ctx.player().f_31030949,
                        (float)this.ctx.player().f_97691941,
                        stack.m_23235460().m_65403122(stack.m_21098843()),
                        this.ctx.player()
                     )
               )
         )) {
         return true;
      } else if (state != null
         && this.throwaway(
            flag, stack2 -> stack2.m_23235460() instanceof C_71827890 && ((C_71827890)stack2.m_23235460()).m_96251309().equals(state.m_41958956())
         )) {
         return true;
      } else {
         for (C_98888256 item : (List<C_98888256>)Baritone.settings().acceptableThrowawayItems.value) {
            if (this.throwaway(flag, stack3 -> item.equals(stack3.m_23235460()))) {
               return true;
            }
         }

         return false;
      }
   }

   @Override
   public void onTick(TickEvent tickEvent) {
      if ((Boolean)Baritone.settings().allowInventory.value
         && tickEvent.getType() != TickEvent.Type.OUT
         && this.ctx.player().f_25936683 == this.ctx.player().f_67740326) {
         this.ticksSinceLastInventoryMove++;
         if (this.firstValidThrowaway() >= 9) {
            this.requestSwapWithHotBar(this.firstValidThrowaway(), 8);
         }

         int n = this.bestToolAgainst(C_53524147.f_55862445, C_50456764.class);
         if (n >= 9) {
            this.requestSwapWithHotBar(n, 0);
         }

         if (this.lastTickRequestedMove != null) {
            this.logDebug("Remembering to move " + this.lastTickRequestedMove[0] + " " + this.lastTickRequestedMove[1] + " from a previous tick");
            this.requestSwapWithHotBar(this.lastTickRequestedMove[0], this.lastTickRequestedMove[1]);
         }
      }
   }

   private boolean requestSwapWithHotBar(int n, int n2) {
      this.lastTickRequestedMove = new int[]{n, n2};
      if (this.ticksSinceLastInventoryMove < (Integer)Baritone.settings().ticksBetweenInventoryMoves.value) {
         this.logDebug("Inventory move requested but delaying " + this.ticksSinceLastInventoryMove + " " + Baritone.settings().ticksBetweenInventoryMoves.value);
         return false;
      } else if ((Boolean)Baritone.settings().inventoryMoveOnlyIfStationary.value && !this.baritone.getInventoryPauserProcess().stationaryForInventoryMove()) {
         this.logDebug("Inventory move requested but delaying until stationary");
         return false;
      } else {
         this.ctx.playerController().windowClick(this.ctx.player().f_67740326.f_66294390, n < 9 ? n + 36 : n, n2, 2, this.ctx.player());
         this.ticksSinceLastInventoryMove = 0;
         this.lastTickRequestedMove = null;
         return true;
      }
   }

   private int firstValidThrowaway() {
      for (int j = 0; j < this.ctx.player().f_29439708.f_35249023.length; j++) {
         C_88708284 stack = this.ctx.player().f_29439708.f_35249023[j];
         if (stack != null && ((List)Baritone.settings().acceptableThrowawayItems.value).contains(stack.m_23235460())) {
            return j;
         }
      }

      return -1;
   }

   public boolean throwaway(boolean flag, Predicate predicate, boolean flag2) {
      C_57778754 player = this.ctx.player();
      C_88708284[] mainInventory = player.f_29439708.f_35249023;

      for (int j = 0; j < 9; j++) {
         C_88708284 stack = mainInventory[j];
         if (stack != null && stack.m_23235460() != null && predicate.test(stack)) {
            if (flag) {
               player.f_29439708.f_13682807 = j;
            }

            return true;
         }
      }

      if (flag2) {
         for (int k = 9; k < 36; k++) {
            if (predicate.test(mainInventory[k])) {
               if (flag) {
                  this.requestSwapWithHotBar(k, 7);
                  player.f_29439708.f_13682807 = 7;
               }

               return true;
            }
         }
      }

      return false;
   }
}
