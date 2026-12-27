package net.augustus.modules.modes.anticheat.intave14.scaffold;

import java.util.ArrayList;
import java.util.List;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;

public class Intave14TimeBlockPlaceCheck extends ModuleMode {
   private final boolean strictMode;
   private long lastSneakTime;
   private long lastJumpTime;
   private int placeCount;
   private final boolean debugSneakTicks;
   private long lastPlaceTime;
   private final List placeIntervalHistory = new ArrayList();
   private int sneakTicks = 0;
   private final AntiCheatCheckTracker antiCheatCheckTracker;
   private long lastSprintTime;
   private final List placedBlockPositions;

   private boolean isBridgingStraight(List list) {
      boolean flag = false;
      boolean flag2 = false;
      int n = 0;
      int n2 = 0;
      int n3 = 0;
      boolean flag3 = false;

      for (Object obj : list) {
         C_32594356 pos = (C_32594356)obj;
         if (flag3) {
            if (n2 != pos.m_62825721()) {
               return false;
            }

            if (n == pos.m_32364273()) {
               flag = true;
            } else if (flag) {
               return false;
            }

            if (n3 == pos.m_23514936()) {
               flag2 = true;
            } else if (flag2) {
               return false;
            }
         }

         n = pos.m_32364273();
         n2 = pos.m_62825721();
         n3 = pos.m_23514936();
         flag3 = true;
      }

      return flag || flag2;
   }

   @Override
   public void onTick() {
   }

   private boolean isBlockDirectlyBelowPlayer(C_32594356 pos) {
      return new C_94584382(pos.m_32364273(), pos.m_62825721(), pos.m_23514936())
            .m_88858529(0.0, 1.0, 0.0)
            .distanceTo(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941)
         < 1.3;
   }

   public Intave14TimeBlockPlaceCheck(String str, AntiCheatPlayerData antiCheatPlayerData2, boolean flag) {
      super(str, antiCheatPlayerData2);
      this.lastPlaceTime = 0L;
      this.placedBlockPositions = new ArrayList();
      this.antiCheatCheckTracker = new AntiCheatCheckTracker(1337, "suspicious block-placement", AntiCheatCategory.SCAFFOLD);
      this.strictMode = false;
      this.debugSneakTicks = flag;
   }

   @Override
   public void onMoveUpdate() {
      this.lastJumpTime = System.currentTimeMillis();
   }

   private static double toDouble(Long val) {
      return val.longValue();
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }

   public double computePlaceTimeDeficit(C_32594356 pos, C_32594356 pos2) {
      if (!this.isBlockDirectlyBelowPlayer(pos)) {
         return 0.0;
      } else if (this.countAdjacentSolidBlocks(pos) >= 2) {
         return 0.0;
      } else if (mc.f_28396371.m_27258118(C_26934808.f_83121517)) {
         return 0.0;
      } else {
         ArrayList<Long> list = new ArrayList<>(this.placeIntervalHistory);
         if (list.size() >= 8) {
            list.remove(0);
         }

         if (pos.m_62825721() != pos2.m_62825721()) {
            list.add(System.currentTimeMillis() - this.lastPlaceTime + 1000L);
         } else {
            list.add(System.currentTimeMillis() - this.lastPlaceTime);
         }

         if (list.size() < 8) {
            return 0.0;
         } else {
            double d = list.stream().mapToDouble(Intave14TimeBlockPlaceCheck::toDouble).average().orElse(500.0);
            boolean isBridgingStraight = this.isBridgingStraight(this.placedBlockPositions);
            boolean flag = System.currentTimeMillis() - this.lastSprintTime > 8000L;
            boolean flag2 = System.currentTimeMillis() - this.lastSneakTime > 8000L;
            boolean flag3 = System.currentTimeMillis() - this.lastJumpTime < 750L;
            double d2;
            if (isBridgingStraight) {
               if (flag3) {
                  d2 = 450.0;
               } else if (flag) {
                  d2 = flag2 ? 500.0 : 300.0;
               } else {
                  d2 = flag2 ? 350.0 : 200.0;
               }
            } else {
               d2 = 150.0;
            }

            int n = mc.f_28396371.m_27258118(C_26934808.f_83121517) ? mc.f_28396371.m_71815087(C_26934808.f_83121517).m_93377630() + 1 : 0;
            double d3 = d2 / (0.15 * n * n + 1.0);
            return d3 <= d ? 0.0 : d3 - d;
         }
      }
   }

   private int countAdjacentSolidBlocks(C_32594356 pos) {
      int n = 0;
      if (mc.f_26407825.m_77852500(pos.m_76976825()).m_41958956().m_80029306() != C_89604096.f_74758574) {
         n++;
      }

      if (mc.f_26407825.m_77852500(pos.m_15177183()).m_41958956().m_80029306() != C_89604096.f_74758574) {
         n++;
      }

      if (mc.f_26407825.m_77852500(pos.m_10876766()).m_41958956().m_80029306() != C_89604096.f_74758574) {
         n++;
      }

      if (mc.f_26407825.m_77852500(pos.m_27527718()).m_41958956().m_80029306() != C_89604096.f_74758574) {
         n++;
      }

      return n;
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      super.onMoveInput(event);
      if (event.isSneak()) {
         this.sneakTicks++;
         if (this.sneakTicks >= 2) {
            this.lastSneakTime = System.currentTimeMillis();
         }
      } else {
         if (this.debugSneakTicks && this.sneakTicks > 0) {
            ChatUtil.sendChat("Sneakticks: " + this.sneakTicks);
         }

         this.sneakTicks = 0;
      }
   }
}
