package fr.augustusfabric.diag;

import fr.augustusfabric.AugustusMod;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.utils.rotation.YawPitchHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/**
 * Diagnostic seul (aucun effet sur le jeu) : rotations et décisions de KillAura.
 * Une ligne toutes les 10 ticks au plus quand KillAura est active, 800 lignes max par session.
 */
public final class DiagRot {
	private static int lines;
	private static int lastLoggedTick = -1;
	/** Remplis par KillAura pendant le tick, résumés dans la ligne suivante. */
	public static boolean lastCanAttack;
	public static int lastClickCount;
	public static int attacksSinceLog;
	public static int combatClicksSinceLog;

	private DiagRot() {}

	public static void log(String msg) {
		if (lines >= 800) return;
		lines++;
		AugustusMod.LOGGER.info("[diag-rot] " + msg);
	}

	/** Appelé au début de KillAura.onClick (une fois par tick). */
	public static void killAuraTick(Entity target, boolean rotationControl, boolean canOperate) {
		try {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null || lines >= 800) return;
			int t = mc.player.ticks;
			if (t == lastLoggedTick) return;
			boolean due = target != null ? t % 10 == 0 : t % 100 == 0;
			if (!due) return;
			lastLoggedTick = t;
			YawPitchHelper h = Augustus.getInstance().getYawPitchHelper();
			String cross = mc.crosshairTarget == null ? "null" : mc.crosshairTarget.type
				+ (mc.crosshairTarget.entity != null ? "(" + mc.crosshairTarget.entity.getName() + ")" : "");
			log("KillAura cible=" + (target == null ? "aucune" : target.getName() + " à " + String.format("%.2f", mc.player.distanceTo(target)))
				+ " contrôleRot=" + rotationControl + " peutAgir=" + canOperate
				+ " maître=" + ClientManagers.rotationController.getOwnerName()
				+ " prio=" + ClientManagers.rotationController.getCurrentPriority()
				+ " vise=" + cross
				+ " peutFrapper=" + lastCanAttack + " clics=" + lastClickCount
				+ " passagesCombat=" + combatClicksSinceLog + " attaques=" + attacksSinceLog
				+ " cooldown=" + mc.attackCooldown + " écran=" + (mc.screen == null ? "-" : mc.screen.getClass().getSimpleName())
				+ String.format(" rotServeur=%.1f/%.1f rotRéelle=%.1f/%.1f", mc.player.yaw, mc.player.pitch, h.realYaw, h.realPitch));
			attacksSinceLog = 0;
			combatClicksSinceLog = 0;
		} catch (Throwable ignored) {
		}
	}

	private static int ownerLines;
	private static int traceTicks;
	private static String lastOwner = "aucun";

	/**
	 * Appelé à la fin de RotationController.applyServerRotation. Quand un module lâche la rotation
	 * (Scaffold, KillAura…), trace 3 s de l'état du retour : rotation serveur, réelle, retour en cours…
	 */
	public static void rotationTick(Class prev, Class active, boolean retYaw, boolean retPitch, boolean wasRet, int hold, String snap) {
		try {
			if (ownerLines >= 3000) return;
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null) return;
			String owner = active == null ? "aucun" : active.getSimpleName();
			YawPitchHelper h = Augustus.getInstance().getYawPitchHelper();
			float ecart = net.minecraft.util.math.MathHelper.wrapDegrees(h.realYaw - mc.player.yaw);
			boolean change = !owner.equals(lastOwner);
			if (change) traceTicks = 60;
			if (change || (traceTicks > 0 && traceTicks % 5 == 0) || (active == null && Math.abs(ecart) > 15 && mc.player.ticks % 40 == 0)) {
				ownerLines++;
				AugustusMod.LOGGER.info("[diag-retour] maître " + lastOwner + "->" + owner + " retourYaw=" + retYaw + " retourPitch=" + retPitch
					+ " étaitRetour=" + wasRet + " hold=" + hold + " écran=" + (mc.screen == null ? "-" : mc.screen.getClass().getSimpleName())
					+ " ticksSansEcran=" + mc.getTicksWithoutScreen() + " horsGui=" + mc.isNotInGui()
					+ String.format(" serveur=%.1f/%.1f réelle=%.1f/%.1f écartYaw=%.1f ", mc.player.yaw, mc.player.pitch, h.realYaw, h.realPitch, ecart) + snap);
			}
			if (traceTicks > 0) traceTicks--;
			lastOwner = owner;
		} catch (Throwable ignored) {
		}
	}
}
