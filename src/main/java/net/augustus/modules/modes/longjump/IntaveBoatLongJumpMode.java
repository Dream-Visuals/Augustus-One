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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_21479319;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37334942;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_96603444;
import net.minecraft.unmapped.C_94816707.C_11587539;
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
   private C_42232651 targetVehicle;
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
      if (mc.f_28396371 != null && this.helpMessage.getValue()) {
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
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (this.displayDirection.getValue()) {
         boolean flag = true;
         if (this.targetVehicle != null && this.click.getValue() && mc.f_28396371.m_22973163(this.targetVehicle) < this.clickRange.getValue()) {
            flag = false;
         } else if (!this.click.getValue() && this.targetVehicle != null && mc.f_81460813 != null && mc.f_81460813.f_38514196 instanceof C_13860305) {
            flag = false;
         }

         if (flag) {
            mc.f_21497584
               .m_83960853(
                  "Vehicle out of range",
                  sr.m_39119333() / 2.0F - mc.f_21497584.m_09235706("Vehicle out of range") / 2.0F,
                  sr.m_16103615() / 2.0F,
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
         C_94584382 vec = new C_94584382(
            mc.f_28396371.f_09368719 + (mc.f_28396371.f_78826675 - mc.f_28396371.f_09368719) * partialTicks,
            mc.f_28396371.f_93723721 + (mc.f_28396371.f_31030949 - mc.f_28396371.f_93723721) * partialTicks + mc.f_28396371.m_75246573() - 0.2,
            mc.f_28396371.f_84066837 + (mc.f_28396371.f_97691941 - mc.f_28396371.f_84066837) * partialTicks
         );
         C_94584382 vec2 = RotationUtil.getInterpolatedNearestPoint(this.targetVehicle, partialTicks).m_70240096(vec);
         vec2 = vec2.scale(-1.0);
         System.out.println(vec2.toString());
         ArrayList<C_94584382> list = new ArrayList(2);
         list.add(vec);
         list.add(vec.m_88217972(vec2.scale(20.0)));
         double xCoord = vec2.f_96140729;
         double yCoord = vec2.f_95060918;
         double zCoord = vec2.f_88390642;
         Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
         float f2 = 180.0F;
         Rotation rotationsToPos = RotationUtil.getRotationsToPos(xCoord, yCoord, zCoord, previousRotation, 180.0F, f2, false);
         rotationsToPos.yaw -= 180.0F;
         RenderUtil.setGlColor(Color.green);
         GL11.glLineWidth(4.0F);
         C_37925375.m_55656894(770, 771, 1, 0);
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         worldRenderer.m_90389466(3, C_90362304.f_63729920);

         for (C_94584382 vec3 : list) {
            worldRenderer.m_07150154(
                  (float)vec3.f_96140729 - mc.m_64046137().getRenderPosX(),
                  (float)vec3.f_95060918 - mc.m_64046137().getRenderPosY(),
                  (float)vec3.f_88390642 - mc.m_64046137().getRenderPosZ()
               )
               .m_27858740();
         }

         instance.m_70070273();
         RenderUtil.end3DRender();
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_37334942) {
         C_37334942 packet2 = (C_37334942)packet;
         if (mc.f_28396371 == null || packet2.m_36732517() == mc.f_28396371.m_27036738()) {
            event.cancel();
            this.attachedToBoat = true;
         }
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.intaveLonger.getValue()) {
         if (mc.f_28396371.f_35148123 < -0.15 && this.glideFloorY < -1000.0 && this.attachedTicks > 0) {
            this.glideFloorY = mc.f_28396371.f_31030949 - 0.5;
         }

         if (event.getBlockPos().m_62825721() < this.glideFloorY) {
            C_32594356 blockPos = event.getBlockPos();
            event.setBoundingBox(
               new C_82690114(
                  blockPos.m_32364273(),
                  blockPos.m_62825721(),
                  blockPos.m_23514936(),
                  blockPos.m_32364273() + 1,
                  blockPos.m_62825721() + 1,
                  blockPos.m_23514936() + 1
               )
            );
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
      if (!mc.f_28396371.f_47825615 && this.attachedTicks > 0) {
         this.glideFloorY = -1337.0;
      }

      if (this.attachedToBoat) {
         this.attachedTicks++;
         if (PlayerUtil.predictPlayerPosition(0, mc.f_28396371)[9] == 1.0 && !mc.f_28396371.f_47825615 && this.boostTicks > 3) {
            this.boostTicks = 1000;
         }

         if (this.boostTicks < 9 && this.boostTicks > 1 + C_45510667.m_42950628((int)this.intaveStrength.getValue(), 1, 3)) {
            event.setJump(true);
         }

         if (this.boostTicks > 1010 && mc.f_28396371.f_47825615) {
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
         && mc.f_28396371.m_22973163(this.targetVehicle) < this.clickRange.getValue()
         && !this.hasInteracted
         && MouseInputUtil.isButtonDown(0)
         && this.click.getValue()) {
         event.setBlockAllClicks(true);
         event.setIgnoreVanillaClicks(true);
         this.hasInteracted = true;
         C_94584382 nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(this.targetVehicle);
         C_94584382 vec = new C_94584382(
            nearestPointOnEntity.f_96140729 - this.targetVehicle.f_78826675,
            nearestPointOnEntity.f_95060918 - this.targetVehicle.f_31030949,
            nearestPointOnEntity.f_88390642 - this.targetVehicle.f_97691941
         );
         mc.m_55181026().m_43500316(new C_94816707(this.targetVehicle, vec));
         mc.m_55181026().m_43500316(new C_94816707(this.targetVehicle, C_11587539.f_02452394));
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.targetVehicle == null) {
         Object[] array = mc.f_26407825
            .f_97717459
            .stream()
            .filter(obj -> (obj instanceof C_13860305 || obj instanceof C_21479319) && obj.getDistanceToEntityBox(mc.f_28396371) < 8.0F)
            .sorted(Comparator.comparingDouble(obj2 -> mc.f_28396371.getDistanceToEntityBox(obj2)))
            .toArray();
         if (array.length > 0) {
            this.targetVehicle = (C_13860305)array[0];
         }
      } else if (this.rotate.getValue()) {
         C_94584382 nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(this.targetVehicle);
         RotationController rotationController = ClientManagers.rotationController;
         double xCoord = nearestPointOnEntity.f_96140729;
         double yCoord = nearestPointOnEntity.f_95060918;
         double zCoord = nearestPointOnEntity.f_88390642;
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
