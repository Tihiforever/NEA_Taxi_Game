package io.github.tihiforever;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.ArrayList;

public class NPCManager {

    private static ArrayList<NPC> npcs;
    private Cell[][] grid;

    public NPCManager(Graph graph, Pathfinder pathfinder, Taxi taxi, PlayerStats playerStats, UpgradeManager upgradeManager, City city, int amount) {
        grid = city.getGrid();
        npcs = new ArrayList<>();
        for (int i = 0; i < amount; i++) {
            NPC npc = new NPC(graph, pathfinder, taxi, playerStats, upgradeManager, city);
            npcs.add(npc);
            grid[npc.getRow()][npc.getCol()].getOccupants().add(npc);
        }
    }

    public void update(float dt) {
        for (NPC npc : npcs) {
            Cell prev = grid[npc.getRow()][npc.getCol()];
            npc.update(dt);

            Cell curr = grid[npc.getRow()][npc.getCol()];

            if (prev != curr) {
                prev.getOccupants().remove(npc);
                curr.getOccupants().add(npc);
            }
        }
    }

    public void draw(ShapeRenderer sr) {
        for (NPC npc : npcs) {
            npc.draw(sr);
        }
    }

    public static ArrayList<NPC> getNpcs() {
        return npcs;
    }
    public void setNpcs(ArrayList<NPC> npcs) {this.npcs = npcs;}
}
