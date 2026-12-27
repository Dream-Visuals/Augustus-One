package net.augustus.modules.world;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.RotationModule;
import net.augustus.modules.combat.killaura.HitVecCandidate;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RayCastUtil;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.world.BlockUtil;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class Fucker extends RotationModule implements ClickListener, PacketDelayListener, TickListener, PacketListener, SilentSlotListener {
   public final StringValue block = new StringValue(this, "Block", "Bed", new String[]{"Bed", "Cake", "Custom"});
   public final StringValue action = new StringValue(this, "Action", "Break", new String[]{"Break", "Click", "Use"});
   public final DoubleValue delay = new DoubleValue(this, "Delay", 500.0, 0.0, 1000.0, 0);
   public final DoubleValue aimRange = new DoubleValue(this, "AimRange", 5.5, 0.0, 6.0, 1);
   public final DoubleValue range = new DoubleValue(this, "Range", 4.5, 0.0, 6.0, 1);
   public final BooleanValue breakOnlyFreeBeds = new BooleanValue(this, "Break only free beds", false);
   public final BooleanValue throughWall;
   public final BooleanValue surrounding;
   public final BooleanValue instant;
   public final BooleanValue friendMyBlock;
   public final DoubleValue customID;
   private final BooleanValue silentSlotSwitching;
   public final BooleanValue bedBlink;
   public final DoubleValue bedBlinkTime;
   private final TimeHelper actionDelayTimer;
   private final TimeHelper bedBlinkTimer;
   private final TimeHelper postBreakTimer;
   public BlockPos targetBlockPos;
   private Direction targetFacing;
   public HitResult throughWallRayTrace;
   private boolean surroundingCleared;

   public Fucker() {
      super("Fucker", "Ficker", new Color(161, 17, 51), Categorys.WORLD);
      BooleanValue booleanValue = new BooleanValue(this, "ThroughWall", true);
      SettingVisibilityCondition condition = () -> !this.breakOnlyFreeBeds.getValue();
      this.throughWall = (BooleanValue)booleanValue.withVisibility(condition);
      this.surrounding = (BooleanValue)new BooleanValue(this, "Surrounding", false).withVisibility(() -> this.isSurroundingSettingVisible());
      this.instant = (BooleanValue)new BooleanValue(this, "Instant", true).withVisibility(() -> this.isInstantSettingVisible());
      this.friendMyBlock = new BooleanValue(this, "FriendMyBlock", true);
      this.customID = new DoubleValue(this, "CustomID", 26.0, 0.0, 400.0, 0).visibleWhen(() -> false);
      this.silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
      this.bedBlink = new BooleanValue(this, "BedBlink", false);
      DoubleValue bedBlinkTimeSetting = new DoubleValue(this, "BedBlinkTime", 10000.0, 0.0, 20000.0, 0);
      BooleanValue bedBlink2 = this.bedBlink;
      this.bedBlinkTime = bedBlinkTimeSetting.visibleWhen(() -> bedBlink2.getValue());
      this.actionDelayTimer = new TimeHelper();
      this.bedBlinkTimer = new TimeHelper();
      this.postBreakTimer = new TimeHelper();
      this.surroundingCleared = false;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (mc.player != null) {
         this.targetBlockPos = null;
         this.targetFacing = null;
         this.bedBlinkTimer.reset();
         this.surroundingCleared = false;
         this.throughWallRayTrace = null;
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerHandActionC2SPacket) {
         PlayerHandActionC2SPacket packet2 = (PlayerHandActionC2SPacket)packet;
         if (packet2.getAction() == Action.STOP_DESTROY_BLOCK
            || mc.interactionManager.hasCreativeInventory() && packet2.getAction() == Action.START_DESTROY_BLOCK) {
            BlockPos position = packet2.getPos();
            if (this.surrounding.getValue() && !this.surroundingCleared) {
               this.surroundingCleared = true;
            }

            if (position != null && this.isTargetBlockPos(position, this.getTargetBlockId())) {
               this.postBreakTimer.reset();
            }
         }
      }
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      LocalClientPlayerEntity thePlayer = mc.player;
      HitResult objectMouseOver = mc.crosshairTarget;
      BlockPos targetBlockPos2 = this.targetBlockPos;
      if (targetBlockPos2 != null
         && thePlayer != null
         && !thePlayer.removed
         && this.bedBlink.getValue()
         && (
            thePlayer.getLastGroundPos() == null
               || thePlayer.getLastGroundPos()
                     .distanceTo(new Vec3d(objectMouseOver.getPos().getX(), objectMouseOver.getPos().getY(), objectMouseOver.getPos().getZ()))
                  > 20.0
               || !this.friendMyBlock.getValue()
         )
         && thePlayer.getEyePosition(1.0F).distanceTo(new Vec3d(targetBlockPos2.getX() + 0.5, targetBlockPos2.getY() + 0.5, targetBlockPos2.getZ() + 0.5))
            < 4.5
         && !this.bedBlinkTimer.reached((long)this.bedBlinkTime.getValue())
         && this.postBreakTimer.reached(500L)) {
         event.setDelayed(true);
      } else {
         this.bedBlinkTimer.reset();
         event.setDelayed(false);
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.breakOnlyFreeBeds.getValue()) {
         this.throughWall.setValue(false);
      }

      this.setSuffix(this.block.getSelectedValue());
      Object obj = null;
      if ((!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null) && !BlockUtil.isScaffoldActiveAndValid()
         )
       {
         obj = this.findNearestTargetBlock();
         this.targetBlockPos = obj == null ? null : new BlockPos((Vec3d)obj);
      } else {
         this.targetBlockPos = null;
      }

      if (this.targetBlockPos != null) {
         Box blockBoundingBox = this.getBlockBoundingBox(this.targetBlockPos);
         Vec3d positionEyes = mc.player.getEyePosition(1.0F);
         double d = MathHelper.clamp(positionEyes.x, blockBoundingBox.minX + 0.1, blockBoundingBox.maxX - 0.1);
         double d2 = MathHelper.clamp(positionEyes.y, blockBoundingBox.minY + 0.1, blockBoundingBox.maxY - 0.1);
         double d3 = MathHelper.clamp(positionEyes.z, blockBoundingBox.minZ + 0.1, blockBoundingBox.maxZ - 0.1);
         Rotation rotation = this.calculateRotationToPos(d, d2, d3);
         HitResult hit = RayCastUtil.rayCast(1.0F, rotation);
         Rotation rotation2 = rotation.absDelta(ClientManagers.rotationController.getPreviousRotation());
         boolean value = this.breakOnlyFreeBeds.getValue();
         if (this.breakOnlyFreeBeds.getValue()) {
            Rotation previousRotation2 = ClientManagers.rotationController.getPreviousRotation();
            float f = 180.0F;
            Rotation rotationsToPos = RotationUtil.getRotationsToPos(d, d2, d3, previousRotation2, 180.0F, f, false);
            HitResult hit2 = RayCastUtil.rayCast(1.0F, rotationsToPos);
            if (hit2 != null && hit2.type == Type.BLOCK && this.isTargetBlockPos(hit2.getPos(), this.getTargetBlockId())) {
               value = false;
            }
         }

         if (!this.isThroughWallActive() && hit != null && hit.type == Type.BLOCK && !this.isTargetBlockPos(hit.getPos(), this.getTargetBlockId())) {
            HitVecCandidate hitVecCandidate = new HitVecCandidate(
               this.targetBlockPos.getX() + 0.5 - mc.player.x, mc.player.y + mc.player.getEyeHeight(), this.targetBlockPos.getZ() + 0.5 - mc.player.z
            );
            List list = MathStatisticsUtil.sampleBoxSurfacePoints(blockBoundingBox, hitVecCandidate);
            Vec3d vec = this.selectBestVisibleHitVec(list);
            if (this.breakOnlyFreeBeds.getValue()) {
               value = this.selectDirectVisibleHitVec(list) == null;
            }

            if (vec != null) {
               rotation = this.calculateRotationToVec(vec);
            }
         }

         if (value) {
            this.targetBlockPos = null;
         } else {
            ClientManagers.rotationController.requestRotation(rotation, 3, this);
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.rotating = this.targetBlockPos != null && ClientManagers.rotationController.isOwnedBy(this);
      if ((!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && !BlockUtil.isScaffoldActiveAndValid()
         && this.targetBlockPos != null) {
         event.setIgnoreVanillaClicks(true);
         event.setRightMouseDown(false);
         event.setLeftMouseDown(false);
         if (this.isThroughWallActive()) {
            HitResult hit = RayTraceUtil.rayTraceBlock(
               this.targetBlockPos,
               ClientManagers.rotationController.getPreviousRotation().yaw,
               ClientManagers.rotationController.getPreviousRotation().pitch,
               this.range.getValue()
            );
            if (hit == null) {
               return;
            }

            this.throughWallRayTrace = hit;
            if (hit.type == Type.BLOCK) {
               switch (this.action.getSelectedValue()) {
                  case "Break":
                     if (this.instant.getValue()) {
                        Direction sideHit = mc.crosshairTarget.face;
                        this.sendInstantBreakPackets(this.targetBlockPos, sideHit);
                     } else {
                        if (!mc.interactionManager.isMiningBlock) {
                           event.addLeftClicks(1);
                           Runnable runnable = () -> {
                              if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)) {
                                 mc.player.swingArm();
                              }

                              mc.interactionManager.startMiningBlock(this.targetBlockPos, hit.face);
                              if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
                                 mc.player.swingArm();
                              }
                           };
                           event.setLeftClickAction(runnable);
                        }

                        Runnable runnable2 = () -> {
                           boolean flag4 = mc.screen == null && mc.focused;
                           int currentItem = mc.player.inventory.selectedSlot;
                           BlockPos targetBlockPos4 = this.targetBlockPos;
                           mc.sendClickBlockToControllerWithSlot(flag4, hit, targetBlockPos4, currentItem);
                        };
                        event.setBlockBreakAction(runnable2);
                        this.targetFacing = hit.face;
                     }
                     break;
                  case "Use":
                     if (this.actionDelayTimer.reached((long)this.delay.getValue())
                        && mc.world.getBlockState(this.targetBlockPos).getBlock().getMaterial() != Material.AIR) {
                        event.addRightClicks(1);
                        Runnable runnable3 = () -> {
                           ItemStack heldItem = mc.player.getDisplayItemInHand();
                           int n = heldItem != null ? heldItem.size : 0;
                           if (mc.interactionManager.useBlock(mc.player, mc.world, heldItem, this.targetBlockPos, hit.face, hit.facePos)) {
                              mc.player.swingArm();
                              this.actionDelayTimer.reset();
                           }

                           if (heldItem != null) {
                              if (heldItem.size == 0) {
                                 mc.player.inventory.items[mc.player.inventory.selectedSlot] = null;
                              } else if (heldItem.size != n || mc.interactionManager.hasCreativeInventory()) {
                                 mc.gameRenderer.itemInHandRenderer.onBlockUsed();
                              }
                           }
                        };
                        event.setRightClickAction(runnable3);
                     }
                     break;
                  default:
                     if (this.actionDelayTimer.reached((long)this.delay.getValue())) {
                        event.addLeftClicks(1);
                        Runnable runnable4 = () -> {
                           if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)) {
                              mc.player.swingArm();
                           }

                           mc.interactionManager.startMiningBlock(this.targetBlockPos, hit.face);
                           if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
                              mc.player.swingArm();
                           }
                        };
                        event.setLeftClickAction(runnable4);
                        this.actionDelayTimer.reset();
                     }
               }
            }
         } else if (mc.crosshairTarget.type == Type.BLOCK && !mc.crosshairTarget.getPos().equals(this.targetBlockPos)) {
            if (this.instant.getValue()) {
               Direction sideHit2 = mc.crosshairTarget.face;
               this.sendInstantBreakPackets(mc.crosshairTarget.getPos(), sideHit2);
            } else {
               event.setLeftMouseDown(true);
            }
         } else if (mc.crosshairTarget != null && mc.crosshairTarget.type == Type.BLOCK) {
            switch (this.action.getSelectedValue()) {
               case "Break":
                  if (this.instant.getValue()) {
                     Direction sideHit3 = mc.crosshairTarget.face;
                     this.sendInstantBreakPackets(mc.crosshairTarget.getPos(), sideHit3);
                  } else {
                     this.targetFacing = mc.crosshairTarget.face;
                     event.setLeftMouseDown(true);
                  }
                  break;
               case "Use":
                  if (this.actionDelayTimer.reached((long)this.delay.getValue())) {
                     event.addRightClicks(1);
                     this.actionDelayTimer.reset();
                  }
                  break;
               default:
                  if (this.actionDelayTimer.reached((long)this.delay.getValue())) {
                     event.addLeftClicks(1);
                     this.actionDelayTimer.reset();
                  }
            }
         }
      }
   }

   private Box getBlockBoundingBox(BlockPos pos) {
      Block block2 = mc.world.getBlockState(pos).getBlock();
      Box box = new Box(
         pos.getX() + block2.getMinX(),
         pos.getY() + block2.getMinY(),
         pos.getZ() + block2.getMinZ(),
         pos.getX() + block2.getMaxX(),
         pos.getY() + block2.getMaxY(),
         pos.getZ() + block2.getMaxZ()
      );
      if (block2 instanceof BedBlock) {
         for (Direction facing : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            Block block3 = mc.world.getBlockState(pos.offset(facing, 1)).getBlock();
            if (block3 instanceof BedBlock) {
               BlockPos pos2 = pos.offset(facing, 1);
               Box box2 = new Box(
                  pos2.getX() + block3.getMinX(),
                  pos2.getY() + block3.getMinY(),
                  pos2.getZ() + block3.getMinZ(),
                  pos2.getX() + block3.getMaxX(),
                  pos2.getY() + block3.getMaxY(),
                  pos2.getZ() + block3.getMaxZ()
               );
               box = box.union(box2);
               break;
            }
         }
      }

      return box;
   }

   private Vec3d findBestAimPoint(BlockPos pos, Box box) {
      List list = MathStatisticsUtil.sampleBoxSurfacePoints(
         box, new HitVecCandidate(pos.getX() + 0.5 - mc.player.x, mc.player.y + mc.player.getEyeHeight(), pos.getZ() + 0.5 - mc.player.z)
      );
      return this.selectBestVisibleHitVec(list);
   }

   private Vec3d selectBestVisibleHitVec(List list) {
      Vec3d vec = null;
      double d = 15.0;

      for (HitVecCandidate hitVecCandidate : (Iterable<HitVecCandidate>)(Iterable)list) {
         double d2 = hitVecCandidate.z;
         double d3 = hitVecCandidate.y;
         Rotation rotation = this.calculateRotationToPos(hitVecCandidate.x, d3, d2);
         HitResult hit = mc.player.rayTraceCustom(mc.interactionManager.getReach(), 1.0F, rotation.yaw, rotation.pitch);
         if (hit != null && hit.type == Type.BLOCK && this.isTargetBlockPos(hit.getPos(), this.getTargetBlockId())) {
            double d5 = Math.sqrt(
               Math.pow(hitVecCandidate.x - mc.player.x, 2.0)
                  + Math.pow(hitVecCandidate.y - (mc.player.y + mc.player.getEyeHeight()), 2.0)
                  + Math.pow(hitVecCandidate.z - mc.player.z, 2.0)
            );
            if (d5 <= d) {
               d = d5;
               vec = new Vec3d(hitVecCandidate.x, hitVecCandidate.y, hitVecCandidate.z);
            }
         }
      }

      return vec;
   }

   private Vec3d findDirectVisibleAimPoint(BlockPos pos, Box box) {
      List list = MathStatisticsUtil.sampleBoxSurfacePoints(
         box, new HitVecCandidate(pos.getX() + 0.5 - mc.player.x, mc.player.y + mc.player.getEyeHeight(), pos.getZ() + 0.5 - mc.player.z)
      );
      return this.selectDirectVisibleHitVec(list);
   }

   private Vec3d selectDirectVisibleHitVec(List list) {
      Vec3d vec = null;
      double d = 15.0;

      for (HitVecCandidate hitVecCandidate : (Iterable<HitVecCandidate>)(Iterable)list) {
         double d2 = hitVecCandidate.x;
         double d3 = hitVecCandidate.y;
         double d4 = hitVecCandidate.z;
         Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
         float f = 180.0F;
         Rotation rotationsToPos = RotationUtil.getRotationsToPos(d2, d3, d4, previousRotation, 180.0F, f, false);
         HitResult hit = mc.player.rayTraceCustom(mc.interactionManager.getReach(), 1.0F, rotationsToPos.yaw, rotationsToPos.pitch);
         if (hit != null && hit.type == Type.BLOCK && this.isTargetBlockPos(hit.getPos(), this.getTargetBlockId())) {
            double d5 = Math.sqrt(
               Math.pow(hitVecCandidate.x - mc.player.x, 2.0)
                  + Math.pow(hitVecCandidate.y - (mc.player.y + mc.player.getEyeHeight()), 2.0)
                  + Math.pow(hitVecCandidate.z - mc.player.z, 2.0)
            );
            if (d5 <= d) {
               d = d5;
               vec = new Vec3d(hitVecCandidate.x, hitVecCandidate.y, hitVecCandidate.z);
            }
         }
      }

      return vec;
   }

   private int findBestToolSlot() {
      double d = 1.0;
      int n = -1;
      HitResult hit = this.isThroughWallActive() && this.surrounding.getValue() ? this.throughWallRayTrace : mc.crosshairTarget;
      if (hit != null && hit.type == Type.BLOCK) {
         for (int i = 36; i < mc.player.playerMenu.slots.size(); i++) {
            ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
            if (stack != null && (stack.getItem() instanceof ToolItem || stack.getItem() instanceof ShearsItem) && this.scoreToolForBlock(stack, hit) > d) {
               d = this.scoreToolForBlock(stack, hit);
               n = i - 36;
            }
         }
      }

      return n;
   }

   private double scoreToolForBlock(ItemStack stack, HitResult hit) {
      double d = 0.0;
      if (stack != null && (stack.getItem() instanceof ToolItem || stack.getItem() instanceof SwordItem || stack.getItem() instanceof ShearsItem)) {
         double strVsBlock = stack.getItem().getMiningSpeed(stack, mc.world.getBlockState(hit.getPos()).getBlock());
         Item item = stack.getItem();
         if (!(item instanceof AxeItem) && !(item instanceof PickaxeItem) && !(stack.getItem() instanceof ShovelItem)) {
            d = strVsBlock;
         } else {
            d += strVsBlock + (strVsBlock > 1.0 ? EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack) : 0);
         }

         d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 11.0;
         d += EnchantmentHelper.getLevel(Enchantment.SILK_TOUCH.id, stack) / 11.0;
         d += EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) / 33.0;
         return d - stack.getDamage() / 10000.0;
      } else {
         return 1.0;
      }
   }

   private Vec3d findNearestTargetBlock() {
      BlockPos pos = new BlockPos(mc.player.x, mc.player.y, mc.player.z);
      ArrayList list = new ArrayList();
      int targetBlockId = this.getTargetBlockId();
      int value = (int)this.aimRange.getValue();

      for (int i = pos.getX() - value; i < pos.getX() + value; i++) {
         for (int j = pos.getY() - value; j < pos.getY() + value; j++) {
            for (int k = pos.getZ() - value; k < pos.getZ() + value; k++) {
               if (this.isTargetBlockAt(i, j, k, targetBlockId)) {
                  Vec3d vec = new Vec3d(i, j, k);
                  if (this.friendMyBlock.getValue() && mc.player.getLastGroundPos() != null) {
                     if (mc.player.getLastGroundPos().distanceTo(vec) > 30.0) {
                        list.add(vec);
                     }
                  } else {
                     list.add(vec);
                  }
               }
            }
         }
      }

      list.sort(Comparator.comparingDouble(obj -> mc.player.distanceTo(((Vec3d)obj).x, ((Vec3d)obj).y, ((Vec3d)obj).z)));
      if (list.isEmpty()) {
         this.surroundingCleared = false;
         return null;
      }

      Vec3d vec2 = (Vec3d)list.get(0);
      if (this.surrounding.getValue() && !this.surroundingCleared && vec2 != null) {
         BlockPos pos2 = new BlockPos(vec2.x, vec2.y, vec2.z);
         if (this.findBestAimPoint(pos2, this.getBlockBoundingBox(pos2)) == null) {
            ArrayList list2 = new ArrayList();

            for (Direction facing : Direction.ALL) {
               if (facing != Direction.DOWN) {
                  BlockPos pos3 = pos2.offset(facing);
                  if (!this.isTargetBlockPos(pos3, targetBlockId) && mc.world.getBlockState(pos3).getBlock().getMaterial() != Material.AIR) {
                     list2.add(new Vec3d(pos3.getX() + 0.5, pos3.getY() + 0.5, pos3.getZ() + 0.5));
                  }
               }
            }

            list2.sort(Comparator.comparingDouble(obj2 -> mc.player.distanceTo(((Vec3d)obj2).x, ((Vec3d)obj2).y, ((Vec3d)obj2).z)));
            if (!list2.isEmpty()) {
               return (Vec3d)list2.get(0);
            }
         }
      }

      return vec2;
   }

   private int getTargetBlockId() {
      String selectedValue = this.block.getSelectedValue();
      int n;
      switch (selectedValue) {
         case "Bed":
            n = 26;
            break;
         case "Cake":
            n = 92;
            break;
         default:
            n = (int)this.customID.getValue();
      }

      return n;
   }

   private boolean isTargetBlockAt(int n, int n2, int n3, int n4) {
      return mc.world.getBlockState2(n, n2, n3).getBlock().equals(Block.byId(n4));
   }

   private boolean isTargetBlockPos(BlockPos pos, int n) {
      if (pos != null) {
         int x = pos.getX();
         int z = pos.getZ();
         return this.isTargetBlockAt(x, pos.getY(), z, n);
      } else {
         return false;
      }
   }

   private void sendInstantBreakPackets(BlockPos pos, Direction facing) {
      if (this.actionDelayTimer.reached((long)this.delay.getValue())) {
         mc.player.swingArm();
         mc.player.networkHandler.sendPacket(new PlayerHandActionC2SPacket(Action.START_DESTROY_BLOCK, pos, facing));
         mc.player.networkHandler.sendPacket(new PlayerHandActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, facing));
         this.actionDelayTimer.reset();
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (this.targetBlockPos != null
         && (!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null)
         && !BlockUtil.isScaffoldActiveAndValid()) {
         int n = this.findBestToolSlot();
         if (n != -1) {
            SilentSlotManager.requestSlot(this, 0, n, this.silentSlotSwitching.getValue());
         }
      }
   }

   public Direction getTargetFacing() {
      return this.targetFacing;
   }

   private boolean isThroughWallActive() {
      return this.throughWall.getValue() && !this.breakOnlyFreeBeds.getValue();
   }

   public HitResult overrideRayTraceResult(HitResult hit) {
      return this.isToggled() && this.isThroughWallActive() && this.surrounding.getValue() && this.throughWallRayTrace != null ? this.throughWallRayTrace : hit;
   }

   private boolean isInstantSettingVisible() {
      return this.action.getSelectedValue().equals("Break");
   }

   private boolean isSurroundingSettingVisible() {
      return !this.breakOnlyFreeBeds.getValue() && this.throughWall.getValue();
   }
}
