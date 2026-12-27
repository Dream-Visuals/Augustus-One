package fr.augustusfabric.dev;

import fr.augustusfabric.AugustusMod;
import java.util.Map;
import java.util.TreeMap;
import net.augustus.events.EventManager;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventUpdate;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.UpdateListener;

public final class EventCounter implements MotionListener, UpdateListener, MoveListener, MoveEntityListener, PacketListener, MoveInputListener {
   private final Map<String, Integer> counts = new TreeMap<>();

   private void hit(String k) {
      this.counts.merge(k, 1, Integer::sum);
   }

   public void start() {
      int[] ids = new int[]{18, 43, 28, 20, 26, 21};

      for (int id : ids) {
         EventManager.getEventBus().subscribe(id, this);
      }
   }

   public void report() {
      AugustusMod.LOGGER.info("[dev] événements : " + this.counts);
   }

   @Override
   public void onPreMotion(EventMotion e) {
      this.hit("motion.pre");
   }

   @Override
   public void onPostMotion() {
      this.hit("motion.post");
   }

   @Override
   public void onPreUpdate(EventUpdate e) {
      this.hit("update.pre");
   }

   @Override
   public void onPostUpdate(EventUpdate e) {
      this.hit("update.post");
   }

   @Override
   public void onMoveFlying(EventMove e) {
      this.hit("move.flying");
   }

   @Override
   public void onJumpMove(EventMove e) {
      this.hit("move.jump");
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity e) {
      this.hit("moveEntity.pre");
   }

   @Override
   public void onPostMoveEntity(EventMoveEntity e) {
      this.hit("moveEntity.post");
   }

   @Override
   public void onPacketSend(EventPacket e) {
      this.hit("packet.send");
      if (e.getPacket() != null) {
         this.hit("envoi." + e.getPacket().getClass().getSimpleName());
      }
   }

   @Override
   public void onPacketReceive(EventPacket e) {
      this.hit("packet.receive");
   }

   @Override
   public void onPreMoveInput(EventMoveInput e) {
      this.hit("moveInput.pre");
   }

   @Override
   public void onPostMoveInput(EventMoveInput e) {
      this.hit("moveInput.post");
   }
}
