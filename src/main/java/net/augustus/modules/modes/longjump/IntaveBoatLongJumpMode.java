package net.augustus.modules.modes.longjump;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.BiFunction;
import net.augustus.ClientManagers;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.movement.LongJump;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.input.MouseInputUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class IntaveBoatLongJumpMode
   extends AbstractLongJumpMode
   implements RenderListener,
   PacketListener,
   BlockBoundingBoxListener,
   PacketDelayListener,
   ClickListener,
   TickListener {
   private final BooleanValue intaveLonger;
   private final BooleanValue displayDirection;
   private final BooleanValue rotate;
   private final BooleanValue click;
   private final DoubleValue clickRange;
   private final DoubleValue intaveStrength;
   private final BooleanValue helpMessage;
   private boolean attachedToBoat;
   private int boostTicks;
   private double glideFloorY;
   private int attachedTicks;
   private Entity targetVehicle;
   private boolean hasInteracted;

   public IntaveBoatLongJumpMode(LongJump longJump, SettingGroup doubleValue) {
      super(longJump, doubleValue, "IntaveBoat");
      BooleanValue booleanValue = new BooleanValue(this.parentModule, "IntaveLonger", true, this.modeSetting);
      this.intaveLonger = (BooleanValue)booleanValue.withVisibility(() -> this.isSelected());
      booleanValue = new BooleanValue(this.parentModule, "DisplayDirection", true, this.modeSetting);
      this.displayDirection = (BooleanValue)booleanValue.withVisibility(() -> this.isSelected());
      booleanValue = new BooleanValue(this.parentModule, "Rotate", false, this.modeSetting);
      this.rotate = (BooleanValue)booleanValue.withVisibility(() -> this.isSelected());
      booleanValue = new BooleanValue(this.parentModule, "Click", true, this.modeSetting);
      this.click = (BooleanValue)booleanValue.withVisibility(() -> this.isSelected());
      this.clickRange = new DoubleValue(this.parentModule, "ClickRange", 6.0, 3.0, 6.0, 2, this.modeSetting).visibleWhen(() -> this.isClickRangeVisible());
      this.intaveStrength = new DoubleValue(this.parentModule, "IntaveStrength", 3.0, 1.0, 3.0, 0, this.modeSetting).visibleWhen(() -> this.isSelected());
      booleanValue = new BooleanValue(this.parentModule, "HelpMessage", true, this.modeSetting);
      this.helpMessage = (BooleanValue)booleanValue.withVisibility(() -> this.isSelected());
      this.attachedToBoat = false;
      this.boostTicks = 0;
      this.glideFloorY = -1337.0;
      this.attachedTicks = 0;
      this.targetVehicle = null;
      this.hasInteracted = false;
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(3);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new IntaveBoatLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onEnable() {
      this.glideFloorY = -1337.0;
      this.attachedTicks = 0;
      this.targetVehicle = null;
      this.hasInteracted = false;
      this.attachedToBoat = false;
      this.boostTicks = 0;
      if (mc.player != null && this.helpMessage.getValue()) {
         LongJump parentModule2 = (LongJump)this.parentModule;
         parentModule2.sendChatMessage("1. Toggle Longjump");
         if (this.click.getValue()) {
            parentModule2 = (LongJump)this.parentModule;
            parentModule2.sendChatMessage("2. Left click (stay from boat as far away as possible)");
         } else {
            parentModule2 = (LongJump)this.parentModule;
            parentModule2.sendChatMessage("2. Right click boat from far away as possible");
         }

         parentModule2 = (LongJump)this.parentModule;
         parentModule2.sendChatMessage("3. Enjoy longjumping");
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      if (this.displayDirection.getValue()) {
         boolean flag = true;
         if (this.targetVehicle != null && this.click.getValue() && mc.player.distanceTo(this.targetVehicle) < this.clickRange.getValue()) {
            flag = false;
         } else if (!this.click.getValue() && this.targetVehicle != null && mc.crosshairTarget != null && mc.crosshairTarget.entity instanceof BoatEntity) {
            flag = false;
         }

         if (flag) {
            mc.textRenderer
               .drawLayer(
                  "Vehicle out of range",
                  sr.getWidth() / 2.0F - mc.textRenderer.getWidth("Vehicle out of range") / 2.0F,
                  sr.getHeight() / 2.0F,
                  Color.red.getRGB(),
                  true
               );
         }

         RenderUtil.resetGlColorState();
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.targetVehicle != null && this.displayDirection.getValue()) {
         RenderUtil.begin3DRender();
         Vec3d vec = new Vec3d(
            mc.player.prevX + (mc.player.x - mc.player.prevX) * partialTicks,
            mc.player.prevY + (mc.player.y - mc.player.prevY) * partialTicks + mc.player.getEyeHeight() - 0.2,
            mc.player.prevZ + (mc.player.z - mc.player.prevZ) * partialTicks
         );
         Vec3d vec2 = RotationUtil.getInterpolatedNearestPoint(this.targetVehicle, partialTicks).subtract(vec);
         vec2 = vec2.scale(-1.0);
         System.out.println(vec2.toString());
         ArrayList list = new ArrayList(2);
         list.add(vec);
         list.add(vec.add(vec2.scale(20.0)));
         double xCoord = vec2.x;
         double yCoord = vec2.y;
         double zCoord = vec2.z;
         Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
         float f2 = 180.0F;
         Rotation rotationsToPos = RotationUtil.getRotationsToPos(xCoord, yCoord, zCoord, previousRotation, 180.0F, f2, false);
         rotationsToPos.yaw -= 180.0F;
         RenderUtil.setGlColor(Color.green);
         GL11.glLineWidth(4.0F);
         GlStateManager.blendFuncSeparate(770, 771, 1, 0);
         Tesselator instance = Tesselator.getInstance();
         BufferBuilder worldRenderer = instance.getBuffer();
         worldRenderer.begin(3, DefaultVertexFormat.POSITION);

         for (Vec3d vec3 : (Iterable<Vec3d>)(Iterable)list) {
            worldRenderer.vertex(
                  (float)vec3.x - mc.getEntityRenderDispatcher().getRenderPosX(),
                  (float)vec3.y - mc.getEntityRenderDispatcher().getRenderPosY(),
                  (float)vec3.z - mc.getEntityRenderDispatcher().getRenderPosZ()
               )
               .nextVertex();
         }

         instance.end();
         RenderUtil.end3DRender();
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof AttachEntityS2CPacket) {
         AttachEntityS2CPacket packet2 = (AttachEntityS2CPacket)packet;
         if (mc.player == null || packet2.getId() == mc.player.getNetworkId()) {
            event.cancel();
            this.attachedToBoat = true;
         }
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.intaveLonger.getValue()) {
         if (mc.player.velocityY < -0.15 && this.glideFloorY < -1000.0 && this.attachedTicks > 0) {
            this.glideFloorY = mc.player.y - 0.5;
         }

         if (event.getBlockPos().getY() < this.glideFloorY) {
            BlockPos blockPos = event.getBlockPos();
            event.setBoundingBox(new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1));
         }
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      if (this.attachedToBoat && this.boostTicks > 1 && this.boostTicks != 1001) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (!mc.player.onGround && this.attachedTicks > 0) {
         this.glideFloorY = -1337.0;
      }

      if (this.attachedToBoat) {
         this.attachedTicks++;
         if (PlayerUtil.predictPlayerPosition(0, mc.player)[9] == 1.0 && !mc.player.onGround && this.boostTicks > 3) {
            this.boostTicks = 1000;
         }

         if (this.boostTicks < 9 && this.boostTicks > 1 + MathHelper.clamp((int)this.intaveStrength.getValue(), 1, 3)) {
            event.setJump(true);
         }

         if (this.boostTicks > 1010 && mc.player.onGround) {
            this.attachedToBoat = false;
            this.boostTicks = 0;
            this.setEnabled(false);
            return;
         }

         this.boostTicks++;
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.targetVehicle != null
         && mc.player.distanceTo(this.targetVehicle) < this.clickRange.getValue()
         && !this.hasInteracted
         && MouseInputUtil.isButtonDown(0)
         && this.click.getValue()) {
         event.setBlockAllClicks(true);
         event.setIgnoreVanillaClicks(true);
         this.hasInteracted = true;
         Vec3d nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(this.targetVehicle);
         Vec3d vec = new Vec3d(
            nearestPointOnEntity.x - this.targetVehicle.x, nearestPointOnEntity.y - this.targetVehicle.y, nearestPointOnEntity.z - this.targetVehicle.z
         );
         mc.getNetworkHandler().sendPacket(new PlayerInteractEntityC2SPacket(this.targetVehicle, vec));
         mc.getNetworkHandler().sendPacket(new PlayerInteractEntityC2SPacket(this.targetVehicle, Action.INTERACT));
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.targetVehicle == null) {
         Object[] array = ((java.util.List<net.minecraft.entity.Entity>)(java.util.List)mc.world.entities).stream()
            .filter(obj -> (obj instanceof BoatEntity || obj instanceof MinecartEntity) && obj.getDistanceToEntityBox(mc.player) < 8.0F)
            .sorted(Comparator.comparingDouble(obj2 -> mc.player.getDistanceToEntityBox((Entity)obj2)))
            .toArray();
         if (array.length > 0) {
            this.targetVehicle = (BoatEntity)array[0];
         }
      } else if (this.rotate.getValue()) {
         Vec3d nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(this.targetVehicle);
         RotationController rotationController = ClientManagers.rotationController;
         double xCoord = nearestPointOnEntity.x;
         double yCoord = nearestPointOnEntity.y;
         double zCoord = nearestPointOnEntity.z;
         Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
         float f = 180.0F;
         rotationController.requestRotation(
            RotationUtil.applyGcdFix(
               RotationUtil.getRotationsToPos(xCoord, yCoord, zCoord, previousRotation, 180.0F, f, false),
               ClientManagers.rotationController.getPreviousRotation()
            ),
            -10,
            this.parentModule
         );
      }
   }

   private boolean isClickRangeVisible() {
      return this.isSelected() && this.click.getValue();
   }
}
