package net.augustus.utils.world;

import java.util.HashSet;
import net.augustus.Augustus;
import net.augustus.utils.interfaces.MC;
import net.minecraft.block.AirBlock;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWithBlockEntity;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.CakeBlock;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.DaylightDetectorBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.block.EnchantingTableBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.SignBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.item.BannerItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.LeavesItem;
import net.minecraft.item.SlabItem;
import net.minecraft.item.SnowLayerItem;
import net.minecraft.util.math.BlockPos;

public class BlockUtil implements MC {
   private static final HashSet INVALID_SCAFFOLD_ITEMS = new HashSet();
   private static final HashSet INTERACTABLE_BLOCKS = new HashSet();

   public static boolean isScaffoldActiveAndValid() {
      return Augustus.getInstance().getModuleManager().scaffold.isToggled();
   }

   public static boolean hasCollisionBox(int n, int n2, int n3) {
      BlockState blockState2 = mc.world.getBlockState2(n, n2, n3);
      return blockState2.getBlock().getCollisionBoundingBox(mc.world, blockState2, n, n2, n3) != null;
   }

   public static boolean hasCollisionBox(BlockPos pos) {
      BlockState blockState = mc.world.getBlockState(pos);
      return blockState.getBlock().getCollisionBoundingBox(mc.world, blockState, pos.getX(), pos.getY(), pos.getZ()) != null;
   }

   public static boolean isSolidBlock(double d, double d2, double d3) {
      Block block = Minecraft.getInstance().world.getBlockState(d, d2, d3).getBlock();
      return !(block instanceof LiquidBlock) && !(block instanceof AirBlock) && !(block instanceof BlockWithBlockEntity) && !isInteractableBlock(block);
   }

   public static boolean isValidScaffoldBlock(ItemStack stack) {
      return isValidScaffoldBlock(stack, false);
   }

   public static boolean isWalkableBlock(BlockPos pos) {
      BlockState blockState = mc.world.getBlockState(pos);
      Block block = blockState.getBlock();
      return block.getCollisionBoundingBox(mc.world, blockState, pos.getX(), pos.getY(), pos.getZ()) != null
         && block.getMaxY() > 0.2
         && mc.player.velocityY > -0.8;
   }

   public static boolean isValidScaffoldBlock(ItemStack stack, boolean flag) {
      if (stack == null) {
         return false;
      }

      Item item = stack.getItem();
      if (item instanceof BlockItem
         && !(item instanceof SlabItem)
         && !(item instanceof LeavesItem)
         && !(item instanceof SnowLayerItem)
         && !(item instanceof BannerItem)
         && !(item instanceof FlintAndSteelItem)) {
         for (Item item2 : (Iterable<Item>)(Iterable)INVALID_SCAFFOLD_ITEMS) {
            if (item.equals(item2) && (!flag || !item.equals(Item.byId(145)))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean isSolidBlock(BlockPos pos) {
      return isSolidBlock(pos.getX(), pos.getY(), pos.getZ());
   }

   public static boolean isAirBlock(BlockPos pos) {
      return Minecraft.getInstance().world.getBlockState(pos).getBlock() instanceof AirBlock;
   }

   public static boolean isInteractableBlock(Block block) {
      return INTERACTABLE_BLOCKS.contains(block.getClass());
   }

   static {
      INTERACTABLE_BLOCKS.add(AnvilBlock.class);
      INTERACTABLE_BLOCKS.add(BeaconBlock.class);
      INTERACTABLE_BLOCKS.add(BedBlock.class);
      INTERACTABLE_BLOCKS.add(BrewingStandBlock.class);
      INTERACTABLE_BLOCKS.add(ButtonBlock.class);
      INTERACTABLE_BLOCKS.add(CakeBlock.class);
      INTERACTABLE_BLOCKS.add(CauldronBlock.class);
      INTERACTABLE_BLOCKS.add(ChestBlock.class);
      INTERACTABLE_BLOCKS.add(DaylightDetectorBlock.class);
      INTERACTABLE_BLOCKS.add(DispenserBlock.class);
      INTERACTABLE_BLOCKS.add(DoorBlock.class);
      INTERACTABLE_BLOCKS.add(DragonEggBlock.class);
      INTERACTABLE_BLOCKS.add(EnchantingTableBlock.class);
      INTERACTABLE_BLOCKS.add(EnderChestBlock.class);
      INTERACTABLE_BLOCKS.add(FenceGateBlock.class);
      INTERACTABLE_BLOCKS.add(FurnaceBlock.class);
      INTERACTABLE_BLOCKS.add(HopperBlock.class);
      INTERACTABLE_BLOCKS.add(JukeboxBlock.class);
      INTERACTABLE_BLOCKS.add(LeverBlock.class);
      INTERACTABLE_BLOCKS.add(NoteBlock.class);
      INTERACTABLE_BLOCKS.add(ComparatorBlock.class);
      INTERACTABLE_BLOCKS.add(RepeaterBlock.class);
      INTERACTABLE_BLOCKS.add(SignBlock.class);
      INTERACTABLE_BLOCKS.add(TrapdoorBlock.class);
      INTERACTABLE_BLOCKS.add(CraftingTableBlock.class);
      INTERACTABLE_BLOCKS.add(CommandBlock.class);
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(86));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(138));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(137));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(91));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(30));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(66));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(58));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(116));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(158));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(23));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(6));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(54));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(146));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(130));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(26));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(50));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(76));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(46));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(37));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(77));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(38));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(12));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(13));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(157));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(390));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(65));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(175));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(425));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(81));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(96));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(165));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(70));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(72));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(147));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(148));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(106));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(111));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(69));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(40));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(39));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(101));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(102));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(160));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(107));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(131));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(143));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(151));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(154));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(167));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(183));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(184));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(185));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(186));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(187));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(31));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(32));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(61));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(84));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(85));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(113));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(120));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(145));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(171));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(188));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(189));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(190));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(191));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(192));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(27));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(28));
      INVALID_SCAFFOLD_ITEMS.add(Item.byId(139));
   }
}
