package io.github.tihiforever;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Random;

public class NPC extends Car {
    private Taxi taxi;
    private Graph graph;
    private Pathfinder pathfinder;
    private PlayerStats playerStats;
    private UpgradeManager upgradeManager;
    private City city;
    private Random random = new Random();

    private Node currentNode;
    private Node destinationNode;

    private ArrayList<Node> path;
    private int currentWaypoint;
    private final float laneOffset = 50f;

    private boolean isPoPo;
    private boolean hasBeenSeen;
    private float fineCooldown;
    private final float detectionRadius = 400f;

    private float stuckTimer = 0;
    private float knockbackX;
    private float knockbackY;

    public NPC(Graph graph, Pathfinder pathfinder, Taxi taxi, PlayerStats playerStats, UpgradeManager upgradeManager, City city) {
        super(0, 0, city);

        this.graph = graph;
        this.pathfinder = pathfinder;
        this.city = city;
        this.taxi = taxi;
        this.playerStats = playerStats;
        this.upgradeManager = upgradeManager;
        speed = 300f;

        currentNode = graph.getNodes().get(random.nextInt(graph.getNodes().size()));

        x = currentNode.getX();
        y = currentNode.getY();


        chooseDestination();
        updateHitbox();

        isPoPo = random.nextFloat() < 0.05f;
        hasBeenSeen = false;
    }

    private void chooseDestination() {
        do {
            destinationNode = graph.getNodes().get(random.nextInt(graph.getNodes().size()));
        } while (destinationNode == currentNode || destinationNode.isBlocked());

        path = pathfinder.findPath(currentNode, destinationNode);
        currentWaypoint = 0;
    }

    public void update(float dt) {
        if (path == null || path.isEmpty()) return;
        if (fineCooldown > 0) fineCooldown -=dt;

        savePrevious();

        if (collisionTimer > 0) {
            collisionTimer -= dt;

            x += knockbackX * dt;
            y += knockbackY * dt;

            updateHitbox();
            return;
        }

        tileTypes road = city.roadType(getRow(), getCol());

        if (road == null) speed = 300f;
        else speed = road.speedLimit * 0.3f;

        if (path.get(currentWaypoint).isBlocked()) {
            if (destinationNode.isBlocked()) {
                chooseDestination();
            } else {
                path = pathfinder.findPath(currentNode, destinationNode);
                if (path.isEmpty()) chooseDestination();
                else currentWaypoint = 1;
            }
            return;
        }

        Node target = path.get(currentWaypoint);

        float tx = target.getX() - width / 2f;
        float ty = target.getY() - height / 2f;

        if (currentWaypoint > 0) {
            Node previous = path.get(currentWaypoint - 1);

            if (target.getY() > previous.getY()) tx -= laneOffset;
            if (target.getY() < previous.getY()) tx += laneOffset;
            if (target.getX() > previous.getX()) ty += laneOffset;
            if (target.getX() < previous.getX()) ty -= laneOffset;
        }

        if (currentWaypoint < path.size() - 1) {
            Node next = path.get(currentWaypoint + 1);

            if (next.getY() > target.getY()) tx = target.getX() - width / 2f - laneOffset;
            if (next.getY() < target.getY()) tx = target.getX() - width / 2f + laneOffset;
            if (next.getX() > target.getX()) ty = target.getY() - height / 2f + laneOffset;
            if (next.getX() < target.getX()) ty = target.getY() - height / 2f - laneOffset;
        }

        float dx = tx - x;
        float dy = ty - y;

        float gap = carInFront(dx, dy);
        speed *= MathUtils.clamp((gap - 100) / 100, 0, 1);

        if (speed < 1) stuckTimer += dt;
        else stuckTimer = 0;

        if (stuckTimer >= 3) {
            do {
                currentNode = graph.getNodes().get(random.nextInt(graph.getNodes().size()));
            } while (currentNode.isBlocked());

            x = currentNode.getX();
            y = currentNode.getY();

            stuckTimer = 0;
            chooseDestination();
            updateHitbox();
            return;
        }

        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        turn = 0;

        if (currentWaypoint > 0 && currentWaypoint < path.size() - 1) {
            Node previous = path.get(currentWaypoint - 1);
            Node next = path.get(currentWaypoint + 1);

            if (previous.getRow() != next.getRow() && previous.getCol() != next.getCol()) speed *= MathUtils.clamp(distance / 200f, 0.4f, 1f);

            if (distance < 350f) turn = (target.getX() - previous.getX()) * (next.getY() - target.getY()) - (target.getY() - previous.getY()) * (next.getX() - target.getX());
        }

        if (currentWaypoint == 0 || distance <= speed * dt) {
            x = tx;
            y = ty;

            currentNode = target;
            currentWaypoint++;

            if (currentWaypoint >= path.size()) chooseDestination();
        } else {
            rotation = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;

            x += dx / distance * speed * dt;
            y += dy / distance * speed * dt;
        }

        updateHitbox();

        tileTypes taxiRoad = city.roadType(taxi.getRow(), taxi.getCol());

        int speedLimit;
        if (taxiRoad == null) speedLimit = 1000;
        else speedLimit = taxiRoad.speedLimit;

        if (isPoPo && fineCooldown <=0 && taxi.getSpeed() > speedLimit) {
            float dpx = (taxi.getX() + (taxi.getWidth() / 2f)) - (x + width / 2f);
            float dpy = (taxi.getY() + (taxi.getHeight() / 2f)) - (y + height / 2f);

            if (dpx * dpx + dpy * dpy <= detectionRadius * detectionRadius) {

                int fine = (int)(taxi.getSpeed() - speedLimit);
                if (upgradeManager.hasUpgrade(Upgrades.DISPATCH3)) fine *= 0.8f;

                playerStats.addMoney(-Math.min(fine, playerStats.getMoney()));
                playerStats.addfine();

                hasBeenSeen = true;

                if (upgradeManager.hasUpgrade(Upgrades.DISPATCH3)) fineCooldown = 10f;
                else fineCooldown = 7f;
            }
        }
    }

    public void draw(ShapeRenderer sr) {
        if (isPoPo && (hasBeenSeen || upgradeManager.hasUpgrade(Upgrades.DISPATCH3))) super.draw(sr, Color.BLUE);
        else super.draw(sr, Color.FIREBRICK);
    }

    private float carInFront(float dx, float dy){
        Cell curr = city.getGrid()[getRow()][getCol()];
        float closest = 200f;

        float tx = taxi.getX() - x;
        float ty = taxi.getY() - y;

        if (Math.abs(ty) < 40 && dx * tx > 0) closest = Math.min(closest, Math.abs(tx));

        if (Math.abs(tx) < 40 && dy * ty > 0) closest = Math.min(closest, Math.abs(ty));

        for (NPC other : curr.getOccupants()){
            if (other == this) continue;

            if (dx != 0 && Math.abs(other.getY() - y) > 40) continue;
            if (dy != 0 && Math.abs(other.getX() - x) > 40) continue;

            if(dx > 0 && other.getX() <= x) continue;
            if(dx < 0 && other.getX() >= x) continue;
            if(dy > 0 && other.getY() <= y) continue;
            if(dy < 0 && other.getY() >= y) continue;

            float dist = Vector2.dst(x, y, other.getX(), other.getY());

            if (dist < closest) closest = dist;
        }

        return closest;
    }

    public void knockback(float dx, float dy, float force) {
        float distance = Vector2.len(dx, dy);
        if (distance == 0) return;

        knockbackX = dx / distance * force;
        knockbackY = dy / distance * force;
        collisionTimer = 0.25f;
        stuckTimer = 0;
    }

    public boolean isPoPo() {return isPoPo;}
    public boolean hasBeenSeen() {return hasBeenSeen;}
}
