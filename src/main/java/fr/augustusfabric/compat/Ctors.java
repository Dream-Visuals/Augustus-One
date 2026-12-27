package fr.augustusfabric.compat;

import net.augustus.ui.account.AccountEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.overlay.PlayerTabOverlay;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.multiplayer.DirectConnectScreen;
import net.minecraft.client.gui.screen.menu.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.world.RenderChunkRegion;
import net.minecraft.network.packet.c2s.play.InventoryMenuConfirmC2SPacket;
import net.augustus.ui.multiplayer.ServerListHost;
import net.augustus.utils.TimeHelper;
import net.minecraft.client.entity.particle.EmitterParticle;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.texture.SimpleTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.raphimc.minecraftauth.step.java.StepPlayerCertificates.PlayerCertificates;

/**
 * Constructeurs qu'Augustus avait ajoutés à des classes de Minecraft.
 * Mixin ne sait pas ajouter de constructeur : les appels « new X(...) » du client
 * sont réécrits en bytecode vers ces fabriques (voir outils-build/GenAdded.java).
 */
public final class Ctors {
	private Ctors() {}

	public static Vec3d new_Vec3d(Vec3d v) { return new Vec3d(v.x, v.y, v.z); }

	public static Box new_Box(Box b) { return new Box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ); }

	public static Box new_Box(Vec3d a, Vec3d b) { return new Box(a.x, a.y, a.z, b.x, b.y, b.z); }

	public static HitResult new_HitResult(HitResult.Type type, Vec3d vec, Direction face, BlockPos pos, boolean ignored) {
		return new HitResult(type, vec, face, pos);
	}

	public static HitResult new_HitResult(HitResult hit) {
		if (hit == null) return new HitResult(HitResult.Type.MISS, new Vec3d(0, 0, 0), Direction.UP, BlockPos.ORIGIN);
		HitResult r = hit.entity != null ? new HitResult(hit.entity, hit.facePos) : new HitResult(hit.type, hit.facePos, hit.face, hit.getPos());
		r.type = hit.type;
		r.entity = hit.entity;
		return r;
	}

	public static Window new_Window(double w, double h, int scale) {
		Window win = new Window(Minecraft.getInstance());
		win.scaledWidth = w;
		win.scaledHeight = h;
		win.scale = scale;
		win.width = MathHelper.ceil(w);
		win.height = MathHelper.ceil(h);
		return win;
	}

	public static SimpleTexture new_SimpleTexture(Identifier location, boolean useResourceManager) {
		SimpleTexture t = new SimpleTexture(location);
		t.useResourceManager = useResourceManager;
		return t;
	}

	public static PlayerMenu new_PlayerMenu(PlayerInventory inv, boolean active, PlayerEntity player, boolean compact) {
		// Le mode « compact » d'Augustus (Hotbar) n'a pas d'équivalent vanilla : menu standard.
		return new PlayerMenu(inv, active, player);
	}

	public static EmitterParticle new_EmitterParticle(World world, Entity entity, ParticleType type, float yOffset) {
		EmitterParticle p = new EmitterParticle(world, entity, type);
		p.yOffset = yOffset;
		return p;
	}

	public static Session new_Session(String username, String uuid, String accessToken, String type, PlayerCertificates certs, AccountEntry account) {
		Session s = new Session(username, uuid, accessToken, type);
		s.playerCertificates = certs;
		s.accountEntry = account;
		return s;
	}

	public static DirectConnectScreen new_DirectConnectScreen(ServerListHost host, ServerListEntry entry) {
		DirectConnectScreen s = new DirectConnectScreen(host instanceof Screen ? (Screen) host : null, entry);
		s.timeHelper = new TimeHelper();
		s.serverListHost = host;
		s.serverData = entry;
		s.ipLookupLines = new java.util.ArrayList();
		return s;
	}

	public static ServerListEntryWidget new_ServerListEntryWidget(ServerListHost host, ServerListEntry entry) {
		ServerListEntryWidget w = new ServerListEntryWidget(host instanceof MultiplayerScreen ? (MultiplayerScreen) host : null, entry);
		w.owner = host;
		w.serverData = entry;
		return w;
	}

	public static InventoryMenuConfirmC2SPacket new_InventoryMenuConfirmC2SPacket(int menuId) {
		return new InventoryMenuConfirmC2SPacket(menuId, (short) 0, false);
	}

	/** Augustus passait une entrée inutilisée : on garde le comparateur vanilla (arguments ignorés par GenAdded). */
	public static PlayerTabOverlay.PlayerInfoComparator new_PlayerInfoComparator() {
		return new PlayerTabOverlay.PlayerInfoComparator();
	}

	/** Variante OptiFine (bornes min/max) traduite vers le constructeur vanilla. */
	public static RenderChunkRegion new_RenderChunkRegion(World world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, int padding) {
		return new RenderChunkRegion(world, new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ), padding);
	}

	public static ButtonWidget new_ButtonWidget(int id, int x, int y, int width, int height, String text, boolean forceVanillaStyle) {
		ButtonWidget b = new ButtonWidget(id, x, y, width, height, text);
		b.forceVanillaStyle = forceVanillaStyle;
		return b;
	}
}
