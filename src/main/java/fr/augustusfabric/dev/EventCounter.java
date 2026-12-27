package fr.augustusfabric.dev;

import java.util.Map;
import java.util.TreeMap;
import fr.augustusfabric.AugustusMod;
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

/** Client de dev uniquement : compte les événements d'Augustus pour vérifier que les crochets les déclenchent. */
public final class EventCounter implements MotionListener, UpdateListener, MoveListener, MoveEntityListener, PacketListener, MoveInputListener {
	private final Map<String, Integer> counts = new TreeMap<>();

	private void hit(String k) { counts.merge(k, 1, Integer::sum); }

	public void start() {
		int[] ids = {18, 43, 28, 20, 26, 21};
		for (int id : ids) EventManager.getEventBus().subscribe(id, this);
	}

	public void report() {
		AugustusMod.LOGGER.info("[dev] événements : " + counts);
	}

	@Override public void onPreMotion(EventMotion e) { hit("motion.pre"); }
	@Override public void onPostMotion() { hit("motion.post"); }
	@Override public void onPreUpdate(EventUpdate e) { hit("update.pre"); }
	@Override public void onPostUpdate(EventUpdate e) { hit("update.post"); }
	@Override public void onMoveFlying(EventMove e) { hit("move.flying"); }
	@Override public void onJumpMove(EventMove e) { hit("move.jump"); }
	@Override public void onPreMoveEntity(EventMoveEntity e) { hit("moveEntity.pre"); }
	@Override public void onPostMoveEntity(EventMoveEntity e) { hit("moveEntity.post"); }
	@Override public void onPacketSend(EventPacket e) { hit("packet.send"); if (e.getPacket() != null) hit("envoi." + e.getPacket().getClass().getSimpleName()); }
	@Override public void onPacketReceive(EventPacket e) { hit("packet.receive"); }
	@Override public void onPreMoveInput(EventMoveInput e) { hit("moveInput.pre"); }
	@Override public void onPostMoveInput(EventMoveInput e) { hit("moveInput.post"); }
}
