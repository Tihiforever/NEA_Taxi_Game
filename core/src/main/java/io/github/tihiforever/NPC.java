package io.github.tihiforever;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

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

    private boolean isPoPo;
    private boolean hasBeenSeen;
    private float fineCooldown;
    private final float detectionRadius = 400f;

    public NPC(Graph graph, Pathfinder pathfinder, Taxi taxi, PlayerStats playerStats, UpgradeManager upgradeManager, City city) {
        super(0, 0);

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

        savePreviousPosition();

        if (collisionTimer > 0) {
            collisionTimer -= dt;

            x += MathUtils.cosDeg(rotation) * speed * dt;
            y += MathUtils.sinDeg(rotation) * speed * dt;

            updateHitbox();
            return;
        }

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

        float tx = target.getX() - x;
        float ty = target.getY() - y;

        float distance = (float)Math.sqrt(tx * tx + ty * ty);

        if (distance <= 5) {
            currentNode = target;
            currentWaypoint++;

            if (currentWaypoint >= path.size()) {
                currentNode = destinationNode;
                x = currentNode.getX();
                y = currentNode.getY();
                chooseDestination();
                return;
            }

            target = path.get(currentWaypoint);
            tx = target.getX() - x;
            ty = target.getY() - y;
        }

        rotation = MathUtils.atan2(ty, tx) * MathUtils.radiansToDegrees;

        x += MathUtils.cosDeg(rotation) * speed * dt;
        y += MathUtils.sinDeg(rotation) * speed * dt;

        updateHitbox();

        if (isPoPo && fineCooldown <=0 && taxi.getSpeed() > 800) {
            float dx = (taxi.getX() + (taxi.getWidth() / 2f)) - (x + width / 2f);
            float dy = (taxi.getY() + (taxi.getHeight() / 2f)) - (y + height / 2f);

            if (dx * dx + dy * dy <= detectionRadius * detectionRadius) {
                int speedLimit;
                if (city.roadType(graph.getClosestNode(taxi.getX(), taxi.getY()).getRow(), graph.getClosestNode(taxi.getX(), taxi.getY()).getCol()) == tileTypes.ROAD) speedLimit = 1000;
                if (city.roadType(graph.getClosestNode(taxi.getX(), taxi.getY()).getRow(), graph.getClosestNode(taxi.getX(), taxi.getY()).getCol()) == tileTypes.MOTORWAY) speedLimit = 1300;
                if (city.roadType(graph.getClosestNode(taxi.getX(), taxi.getY()).getRow(), graph.getClosestNode(taxi.getX(), taxi.getY()).getCol()) == tileTypes.DIRT_ROAD) speedLimit = 700;
                else speedLimit = 1000;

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

    public boolean isPoPo() {return isPoPo;}
    public boolean hasBeenSeen() {return hasBeenSeen;}
}
