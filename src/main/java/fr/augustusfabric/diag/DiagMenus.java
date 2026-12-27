package fr.augustusfabric.diag;

import fr.augustusfabric.AugustusMod;

/**
 * Journal de diagnostic des menus (coffres, PNJ, inventaire) : ouvertures reçues, fermetures envoyées,
 * paquets retenus par PacketHandler. Limité à 300 lignes par session pour ne pas remplir le log.
 */
public final class DiagMenus {
	private static int lines;

	private DiagMenus() {}

	public static void log(String msg) {
		if (lines >= 600) return;
		lines++;
		AugustusMod.LOGGER.info("[diag-menus] " + msg + " (thread " + Thread.currentThread().getName() + ")");
	}

	public static void logWithStack(String msg) {
		if (lines >= 600) return;
		StringBuilder sb = new StringBuilder(msg);
		StackTraceElement[] st = new Throwable().getStackTrace();
		for (int i = 2; i < Math.min(st.length, 14); i++) sb.append("\n    at ").append(st[i]);
		log(sb.toString());
	}

	public static boolean isMenuPacket(Object packet) {
		if (packet == null) return false;
		String n = packet.getClass().getSimpleName();
		return n.contains("InventoryMenu") || n.contains("OpenInventory") || n.contains("Respawn") || n.contains("Login");
	}
}
