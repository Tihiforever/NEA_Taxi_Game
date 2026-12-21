package io.github.tihiforever;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;

public class Car {
    protected City city;

    // standard stuff
    protected float x;
    protected float y;
    protected float width;
    protected float height;
    protected float rotation;
    protected float speed;
    protected Polygon hitbox;
    protected float turn;

    // constants
    protected float maxSpeed = 1400f;
    protected float acceleration = 400f;
    protected float friction = 300f;
    protected float turnSpeed = 220f;
    protected float breakMultiplier = 5f;
    protected float handlingMultiplier = 1f;

    // waiting times and delay
    protected float reverseTimer = 0f;
    protected float collisionTimer = 0f;
    protected final float delay = 0.25f;

    // collision stuff
    protected float previousX;
    protected float previousY;
    protected float previousRotation;
    protected float previousSpeed;

    public Car(float x, float y, City city) {
        this.x = x;
        this.y = y;
        width = 46;
        height = 82;
        this.city = city;

        hitbox = new Polygon(new float[] {8, 11, width - 8, 11, width - 8, height - 11, 8, height - 11});
        hitbox.setOrigin(width / 2f, height / 2f);
    }

    public void draw(ShapeRenderer sr, Color colour) {
        sr.getTransformMatrix().translate(x + width / 2f, y + height / 2f, 0).rotate(0, 0, 1, rotation - 90).translate(-width / 2f, -height / 2f, 0);
        sr.updateMatrices();

        sr.setColor(Color.BLACK);
        sr.rect(-5f, 13f, 10f, 17f);
        sr.rect(width - 5f, 13f, 10f, 17f);
        sr.rect(-5f, 56f, 10f, 17f);
        sr.rect(width - 5f, 56f, 10f, 17f);

        sr.setColor(colour);
        sr.rect(0, 0, width, height);

        sr.setColor(0.1f, 0.2f, 0.3f, 1f);
        sr.rect(5f, 15f, width - 10f, 13f);
        sr.rect(5f, height - 28f, width - 10f, 13f);

        sr.setColor(Color.WHITE);
        sr.rect(4f, height - 2f, 13f, 6f);
        sr.rect(width - 17f, height - 2f, 13f, 6f);

        sr.setColor(0.4f, 0f, 0f, 1f);

        if (speed < 0) sr.setColor(Color.WHITE);
        if (Math.abs(speed) < Math.abs(previousSpeed)) sr.setColor(Color.RED);

        sr.rect(4f, -4f, 13f, 6f);
        sr.rect(width - 17f, -4f, 13f, 6f);

        sr.setColor(Color.ORANGE);

        if (turn > 0) {
            sr.rect(4f, height - 2f, 13f, 6f);
            sr.rect(4f, -4f, 13f, 6f);
        }

        if (turn < 0) {
            sr.rect(width - 17f, height - 2f, 13f, 6f);
            sr.rect(width - 17f, -4f, 13f, 6f);
        }

        sr.identity();
    }

    public void bounce(float newSpeed) {
        speed = newSpeed;
        collisionTimer = delay;
    }

    protected void updateHitbox() {
        hitbox.setPosition(x, y);
        hitbox.setRotation(rotation - 90f);
    }

    public boolean collidesWith(Car other) {
        return Intersector.overlapConvexPolygons(hitbox, other.hitbox);
    }

    public void savePrevious() {
        previousX = x;
        previousY = y;
        previousRotation = rotation;
        previousSpeed = speed;
    }

    public void resolveCollision(float bounceSpeed) {
        x = previousX;
        y = previousY;
        rotation = previousRotation;
        previousSpeed = speed;

        updateHitbox();
        bounce(bounceSpeed);
    }

    public float getCollisionTimer() {
        return collisionTimer;
    }

    public void drawHitbox(ShapeRenderer sr) {
        float[] vertices = hitbox.getTransformedVertices();

        sr.setColor(Color.CYAN);

        for (int i = 0; i < vertices.length; i += 2) {
            int next = (i + 2) % vertices.length;

            sr.rectLine(vertices[i], vertices[i + 1], vertices[next], vertices[next + 1], 2f);
        }
    }

    public float getX() {return x;}
    public void setX(float x) {this.x = x;}

    public float getWidth() {return width;}
    public void setWidth(float width) {this.width = width;}

    public float getY() {return y;}
    public void setY(float y) {this.y = y;}

    public float getHeight() {return height;}
    public void setHeight(float height) {this.height = height;}

    public float getRotation() {return rotation;}
    public void setRotation(float rotation) {this.rotation = rotation;}

    public float getSpeed() {return speed;}
    public void setSpeed(float speed) {this.speed = speed;}

    public Polygon getHitbox() {return hitbox;}

    public int getRow() {return (int) (y + (height / 2f)) / city.getCellSize();}
    public int getCol() {return (int) (x + (width / 2f)) / city.getCellSize();}
}
