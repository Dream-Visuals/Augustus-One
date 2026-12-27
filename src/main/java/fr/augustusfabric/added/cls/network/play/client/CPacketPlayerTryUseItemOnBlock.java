package fr.augustusfabric.added.cls.network.play.client;

import fr.augustusfabric.added.cls.util.EnumHand;
import java.io.IOException;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_72786824;

public class CPacketPlayerTryUseItemOnBlock implements C_03562565 {
   private float facingX;
   private C_28786548 placedBlockDirection;
   private float facingY;
   private float facingZ;
   private EnumHand hand;
   private C_32594356 position;

   public float getFacingX() {
      return this.facingX;
   }

   public float getFacingY() {
      return this.facingY;
   }

   public void m_13296744(C_04635774 buf) throws IOException {
      this.position = buf.m_35101074();
      this.placedBlockDirection = (C_28786548)buf.m_61859641(C_28786548.class);
      this.hand = (EnumHand)buf.m_61859641(EnumHand.class);
      this.facingX = buf.readFloat();
      this.facingY = buf.readFloat();
      this.facingZ = buf.readFloat();
   }

   public void m_17566769(C_04635774 buf) throws IOException {
      buf.m_43718714(this.position);
      buf.m_54378485(this.placedBlockDirection);
      buf.m_54378485(this.hand);
      buf.writeFloat(this.facingX);
      buf.writeFloat(this.facingY);
      buf.writeFloat(this.facingZ);
   }

   public CPacketPlayerTryUseItemOnBlock() {
   }

   public EnumHand getHand() {
      return this.hand;
   }

   public CPacketPlayerTryUseItemOnBlock(C_32594356 pos, C_28786548 facing, EnumHand enumHand, float f, float f2, float f3) {
      this.position = pos;
      this.placedBlockDirection = facing;
      this.hand = enumHand;
      this.facingX = f;
      this.facingY = f2;
      this.facingZ = f3;
   }

   public C_28786548 getPlacedBlockDirection() {
      return this.placedBlockDirection;
   }

   public float getFacingZ() {
      return this.facingZ;
   }

   public void processPacket2(C_72786824 netHandlerPlayServer) {
      netHandlerPlayServer.processTryUseItemOnBlock(this);
   }

   public void m_04853589(C_10918870 handler) {
      this.processPacket2((C_72786824)handler);
   }

   public C_32594356 getPosition() {
      return this.position;
   }
}
