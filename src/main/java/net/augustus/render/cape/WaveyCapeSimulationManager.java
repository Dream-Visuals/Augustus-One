package net.augustus.render.cape;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.augustus.render.waveycape.CapeVector2f;
import net.augustus.render.waveycape.StickConstraint;
import net.augustus.render.waveycape.StickPoint;
import net.augustus.render.waveycape.StickSimulation;
import net.minecraft.unmapped.C_40996800;

public class WaveyCapeSimulationManager {
   private WaveyCapeConfig config;
   private static final WaveyCapeSimulationManager waveyCapeSimulationManager = new WaveyCapeSimulationManager();
   private final Map<Object, StickSimulation> simulationsByPlayer = new HashMap();

   private void simulate(C_40996800 player, StickSimulation stickSimulation) {
      if (!stickSimulation.points.isEmpty()) {
         ((StickPoint)stickSimulation.points.get(0)).prevPosition.copy(((StickPoint)stickSimulation.points.get(0)).position);
         double d = player.f_59999765 - player.f_78826675;
         double d2 = player.f_88346412 - player.f_97691941;
         float f = player.f_14416847 + player.f_21972499 - player.f_14416847;
         double d3 = Math.sin(f * (float) (Math.PI / 180.0));
         double d4 = -Math.cos(f * (float) (Math.PI / 180.0));
         float heightMultiplier = this.config.heightMultiplier;
         double d5 = clamp(((StickPoint)stickSimulation.points.get(0)).position.y - player.f_31030949 * heightMultiplier, 0.0, 1.0);
         CapeVector2f position2 = ((StickPoint)stickSimulation.points.get(0)).position;
         position2.x = (float)(position2.x + d * d3 + d2 * d4 + d5);
         ((StickPoint)stickSimulation.points.get(0)).position.y = (float)(player.f_31030949 * heightMultiplier + (player.m_40164672() ? -4 : 0));
         stickSimulation.simulate();
      }
   }

   private static double clamp(double value, double min, double max) {
      return value < min ? min : (value > max ? max : value);
   }

   public WaveyCapeConfig getConfig() {
      return this.config;
   }

   private WaveyCapeSimulationManager() {
      this.config = new WaveyCapeConfig();
   }

   public void removePlayer(C_40996800 player) {
      this.simulationsByPlayer.remove(player.m_90846921());
   }

   public void clearAll() {
      this.simulationsByPlayer.clear();
   }

   public void updateSimulation(C_40996800 player, int n) {
      StickSimulation orCreateSimulation = this.getOrCreateSimulation(player);
      boolean flag = false;
      if (orCreateSimulation.points.size() != n) {
         orCreateSimulation.points.clear();
         orCreateSimulation.sticks.clear();

         for (int i = 0; i < n; i++) {
            StickPoint stickPoint = new StickPoint();
            stickPoint.position.y = -i;
            stickPoint.locked = i == 0;
            orCreateSimulation.points.add(stickPoint);
            if (i > 0) {
               orCreateSimulation.sticks.add(new StickConstraint((StickPoint)orCreateSimulation.points.get(i - 1), stickPoint, 1.0F));
            }
         }

         flag = true;
      }

      if (flag) {
         for (int j = 0; j < 10; j++) {
            this.simulate(player, orCreateSimulation);
         }
      }
   }

   public static WaveyCapeSimulationManager getWaveyCapeSimulationManager() {
      return waveyCapeSimulationManager;
   }

   public void setConfig(WaveyCapeConfig waveyCapeConfig) {
      this.config = waveyCapeConfig;
   }

   public void tickPlayer(C_40996800 player) {
      this.simulate(player, this.getOrCreateSimulation(player));
   }

   public StickSimulation getOrCreateSimulation(C_40996800 player) {
      UUID uniqueID = player.m_90846921();
      return this.simulationsByPlayer.computeIfAbsent(uniqueID, obj -> new StickSimulation(this.config));
   }
}
