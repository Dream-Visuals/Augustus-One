package net.augustus.utils.world;

import java.util.HashSet;
import net.augustus.Augustus;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03839261;
import net.minecraft.unmapped.C_06250119;
import net.minecraft.unmapped.C_11176054;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34320098;
import net.minecraft.unmapped.C_39027719;
import net.minecraft.unmapped.C_41649100;
import net.minecraft.unmapped.C_47884049;
import net.minecraft.unmapped.C_52610529;
import net.minecraft.unmapped.C_54274409;
import net.minecraft.unmapped.C_55673389;
import net.minecraft.unmapped.C_57247398;
import net.minecraft.unmapped.C_62418920;
import net.minecraft.unmapped.C_63498166;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_64125631;
import net.minecraft.unmapped.C_64823218;
import net.minecraft.unmapped.C_66522575;
import net.minecraft.unmapped.C_69518741;
import net.minecraft.unmapped.C_69835601;
import net.minecraft.unmapped.C_70629407;
import net.minecraft.unmapped.C_71405804;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_73034413;
import net.minecraft.unmapped.C_73452336;
import net.minecraft.unmapped.C_75648698;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_76558927;
import net.minecraft.unmapped.C_79298269;
import net.minecraft.unmapped.C_81168785;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_83152105;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_88996113;
import net.minecraft.unmapped.C_89496465;
import net.minecraft.unmapped.C_98888256;

public class BlockUtil implements MC {
   private static final HashSet<C_98888256> INVALID_SCAFFOLD_ITEMS = new HashSet();
   private static final HashSet INTERACTABLE_BLOCKS = new HashSet();

   public static boolean isScaffoldActiveAndValid() {
      return Augustus.getInstance().getModuleManager().scaffold.isToggled();
   }

   public static boolean hasCollisionBox(int n, int n2, int n3) {
      C_15815210 blockState2 = mc.f_26407825.getBlockState2(n, n2, n3);
      return blockState2.m_41958956().getCollisionBoundingBox(mc.f_26407825, blockState2, n, n2, n3) != null;
   }

   public static boolean hasCollisionBox(C_32594356 pos) {
      C_15815210 blockState = mc.f_26407825.m_77852500(pos);
      return blockState.m_41958956().getCollisionBoundingBox(mc.f_26407825, blockState, pos.m_32364273(), pos.m_62825721(), pos.m_23514936()) != null;
   }

   public static boolean isSolidBlock(double d, double d2, double d3) {
      C_81592558 block = Minecraft.m_20213497().f_26407825.getBlockState(d, d2, d3).m_41958956();
      return !(block instanceof C_13709197) && !(block instanceof C_63816781) && !(block instanceof C_73452336) && !isInteractableBlock(block);
   }

   public static boolean isValidScaffoldBlock(C_88708284 stack) {
      return isValidScaffoldBlock(stack, false);
   }

   public static boolean isWalkableBlock(C_32594356 pos) {
      C_15815210 blockState = mc.f_26407825.m_77852500(pos);
      C_81592558 block = blockState.m_41958956();
      return block.getCollisionBoundingBox(mc.f_26407825, blockState, pos.m_32364273(), pos.m_62825721(), pos.m_23514936()) != null
         && block.m_34246495() > 0.2
         && mc.f_28396371.f_35148123 > -0.8;
   }

   public static boolean isValidScaffoldBlock(C_88708284 stack, boolean flag) {
      if (stack == null) {
         return false;
      } else {
         C_98888256 item = stack.m_23235460();
         if (item instanceof C_71827890
            && !(item instanceof C_47884049)
            && !(item instanceof C_52610529)
            && !(item instanceof C_69518741)
            && !(item instanceof C_64125631)
            && !(item instanceof C_76558927)) {
            for (C_98888256 item2 : INVALID_SCAFFOLD_ITEMS) {
               if (item.equals(item2) && (!flag || !item.equals(C_98888256.m_06629599(145)))) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public static boolean isSolidBlock(C_32594356 pos) {
      return isSolidBlock(pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   public static boolean isAirBlock(C_32594356 pos) {
      return Minecraft.m_20213497().f_26407825.m_77852500(pos).m_41958956() instanceof C_63816781;
   }

   public static boolean isInteractableBlock(C_81592558 block) {
      return INTERACTABLE_BLOCKS.contains(block.getClass());
   }

   static {
      INTERACTABLE_BLOCKS.add(C_41649100.class);
      INTERACTABLE_BLOCKS.add(C_79298269.class);
      INTERACTABLE_BLOCKS.add(C_75957563.class);
      INTERACTABLE_BLOCKS.add(C_71405804.class);
      INTERACTABLE_BLOCKS.add(C_66522575.class);
      INTERACTABLE_BLOCKS.add(C_64823218.class);
      INTERACTABLE_BLOCKS.add(C_89496465.class);
      INTERACTABLE_BLOCKS.add(C_57247398.class);
      INTERACTABLE_BLOCKS.add(C_39027719.class);
      INTERACTABLE_BLOCKS.add(C_75648698.class);
      INTERACTABLE_BLOCKS.add(C_23969718.class);
      INTERACTABLE_BLOCKS.add(C_11176054.class);
      INTERACTABLE_BLOCKS.add(C_34320098.class);
      INTERACTABLE_BLOCKS.add(C_63498166.class);
      INTERACTABLE_BLOCKS.add(C_19120995.class);
      INTERACTABLE_BLOCKS.add(C_83152105.class);
      INTERACTABLE_BLOCKS.add(C_06250119.class);
      INTERACTABLE_BLOCKS.add(C_88996113.class);
      INTERACTABLE_BLOCKS.add(C_03839261.class);
      INTERACTABLE_BLOCKS.add(C_62418920.class);
      INTERACTABLE_BLOCKS.add(C_81168785.class);
      INTERACTABLE_BLOCKS.add(C_73034413.class);
      INTERACTABLE_BLOCKS.add(C_55673389.class);
      INTERACTABLE_BLOCKS.add(C_69835601.class);
      INTERACTABLE_BLOCKS.add(C_70629407.class);
      INTERACTABLE_BLOCKS.add(C_54274409.class);
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(86));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(138));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(137));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(91));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(30));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(66));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(58));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(116));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(158));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(23));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(6));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(54));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(146));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(130));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(26));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(50));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(76));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(46));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(37));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(77));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(38));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(12));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(13));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(157));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(390));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(65));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(175));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(425));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(81));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(96));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(165));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(70));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(72));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(147));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(148));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(106));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(111));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(69));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(40));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(39));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(101));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(102));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(160));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(107));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(131));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(143));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(151));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(154));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(167));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(183));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(184));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(185));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(186));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(187));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(31));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(32));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(61));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(84));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(85));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(113));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(120));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(145));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(171));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(188));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(189));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(190));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(191));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(192));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(27));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(28));
      INVALID_SCAFFOLD_ITEMS.add(C_98888256.m_06629599(139));
   }
}
