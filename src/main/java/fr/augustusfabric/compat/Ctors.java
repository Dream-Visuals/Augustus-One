package fr.augustusfabric.compat;

import java.util.ArrayList;
import net.augustus.ui.account.AccountEntry;
import net.augustus.ui.multiplayer.ServerListHost;
import net.augustus.utils.TimeHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_09553359;
import net.minecraft.unmapped.C_10350466;
import net.minecraft.unmapped.C_20444150;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_60676429;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_77068734;
import net.minecraft.unmapped.C_81669619;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87542771;
import net.minecraft.unmapped.C_87604186;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_16311865.C_96414940;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.raphimc.minecraftauth.step.java.StepPlayerCertificates.PlayerCertificates;

public final class Ctors {
   private Ctors() {
   }

   public static C_94584382 new_Vec3d(C_94584382 v) {
      return new C_94584382(v.f_96140729, v.f_95060918, v.f_88390642);
   }

   public static C_82690114 new_Box(C_82690114 b) {
      return new C_82690114(b.f_87518512, b.f_80314167, b.f_85940458, b.f_89130367, b.f_98553650, b.f_24562106);
   }

   public static C_82690114 new_Box(C_94584382 a, C_94584382 b) {
      return new C_82690114(a.f_96140729, a.f_95060918, a.f_88390642, b.f_96140729, b.f_95060918, b.f_88390642);
   }

   public static C_24654288 new_HitResult(C_25850426 type, C_94584382 vec, C_28786548 face, C_32594356 pos, boolean ignored) {
      return new C_24654288(type, vec, face, pos);
   }

   public static C_24654288 new_HitResult(C_24654288 hit) {
      if (hit == null) {
         return new C_24654288(C_25850426.f_05942551, new C_94584382(0.0, 0.0, 0.0), C_28786548.f_59813843, C_32594356.f_39884733);
      } else {
         C_24654288 r = hit.f_38514196 != null
            ? new C_24654288(hit.f_38514196, hit.f_94083482)
            : new C_24654288(hit.f_92820457, hit.f_94083482, hit.f_72698539, hit.m_76126067());
         r.f_92820457 = hit.f_92820457;
         r.f_38514196 = hit.f_38514196;
         return r;
      }
   }

   public static C_43718703 new_Window(double w, double h, int scale) {
      C_43718703 win = new C_43718703(Minecraft.m_20213497());
      win.f_95549760 = w;
      win.f_15541299 = h;
      win.f_91462382 = scale;
      win.f_35141180 = C_45510667.m_78771816(w);
      win.f_37321290 = C_45510667.m_78771816(h);
      return win;
   }

   public static C_45915694 new_SimpleTexture(C_22168528 location, boolean useResourceManager) {
      C_45915694 t = new C_45915694(location);
      t.useResourceManager = useResourceManager;
      return t;
   }

   public static C_09553359 new_PlayerMenu(C_87542771 inv, boolean active, C_40996800 player, boolean compact) {
      return new C_09553359(inv, active, player);
   }

   public static C_60676429 new_EmitterParticle(C_64041439 world, C_42232651 entity, C_53395757 type, float yOffset) {
      C_60676429 p = new C_60676429(world, entity, type);
      p.yOffset = yOffset;
      return p;
   }

   public static C_87604186 new_Session(String username, String uuid, String accessToken, String type, PlayerCertificates certs, AccountEntry account) {
      C_87604186 s = new C_87604186(username, uuid, accessToken, type);
      s.playerCertificates = certs;
      s.accountEntry = account;
      return s;
   }

   public static C_10350466 new_DirectConnectScreen(ServerListHost host, C_91543234 entry) {
      C_10350466 s = new C_10350466(host instanceof C_85740840 ? (C_85740840)host : null, entry);
      s.timeHelper = new TimeHelper();
      s.serverListHost = host;
      s.serverData = entry;
      s.ipLookupLines = new ArrayList();
      return s;
   }

   public static C_20444150 new_ServerListEntryWidget(ServerListHost host, C_91543234 entry) {
      C_20444150 w = new C_20444150(host instanceof C_84978437 ? (C_84978437)host : null, entry);
      w.owner = host;
      w.serverData = entry;
      return w;
   }

   public static C_77068734 new_InventoryMenuConfirmC2SPacket(int menuId) {
      return new C_77068734(menuId, (short)0, false);
   }

   public static C_96414940 new_PlayerInfoComparator() {
      return new C_96414940();
   }

   public static C_81669619 new_RenderChunkRegion(C_64041439 world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, int padding) {
      return new C_81669619(world, new C_32594356(minX, minY, minZ), new C_32594356(maxX, maxY, maxZ), padding);
   }

   public static C_85125467 new_ButtonWidget(int id, int x, int y, int width, int height, String text, boolean forceVanillaStyle) {
      C_85125467 b = new C_85125467(id, x, y, width, height, text);
      b.forceVanillaStyle = forceVanillaStyle;
      return b;
   }
}
