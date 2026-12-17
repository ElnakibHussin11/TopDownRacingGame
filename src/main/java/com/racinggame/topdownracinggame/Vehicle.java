package com.racinggame.topdownracinggame;

/**
 * Abstract base class for all vehicles. Pure game logic: no JavaFX in here.
 * Heading: 0 degrees = facing up, increasing clockwise.
 */
public abstract class Vehicle {
    private final String name;
    private final double maxSpeed;
    private final double acceleration;
    private final double brakePower;
    private final double handling;

    private double x, y, angle, speed;
    private double boostMultiplier = 1.0;
    private double boostTimeLeft = 0;
    private double controlLostTimeLeft = 0;

    // Stops one obstacle from triggering onCollision() every single frame.
    private double hitCooldown = 0;

    protected Vehicle(String name, double maxSpeed, double acceleration,
                      double brakePower, double handling) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.brakePower = brakePower;
        this.handling = handling;
    }

    public abstract void onCollision();

    public abstract String getSpecialEffect();

    public abstract double[] getBodyShape();

    public void drive(boolean gas, boolean brake, int steer, double dt) {
        if (hitCooldown > 0) hitCooldown -= dt;

        boolean sliding = controlLostTimeLeft > 0;
        if (sliding) {
            controlLostTimeLeft -= dt;
            steer = 0;
        }
        double top = getEffectiveMaxSpeed();

        if (sliding) {
            double slip = acceleration * 0.1 * dt;
            if (speed > slip) speed -= slip;
            else if (speed < -slip) speed += slip;
        } else if (gas) {
            speed += acceleration * dt;
        } else if (brake) {
            speed -= brakePower * dt;
        } else {
            double friction = acceleration * 0.6 * dt;
            if (speed > friction) speed -= friction;
            else if (speed < -friction) speed += friction;
            else speed = 0;
        }
        if (speed > top) speed = Math.max(top, speed - brakePower * dt);
        if (speed < -top * 0.3) speed = -top * 0.3;

        if (steer != 0 && Math.abs(speed) > 5) {
            double factor = Math.min(1.0, Math.abs(speed) / (maxSpeed * 0.5));
            double dir = speed >= 0 ? 1 : -1;
            angle += steer * dir * handling * factor * dt;
        }

        double rad = Math.toRadians(angle);
        x += Math.sin(rad) * speed * dt;
        y -= Math.cos(rad) * speed * dt;

        if (boostTimeLeft > 0) {
            boostTimeLeft -= dt;
            if (boostTimeLeft <= 0) { boostTimeLeft = 0; boostMultiplier = 1.0; }
        }
    }

    /**
     * Called by obstacles. Applies this vehicle's own onCollision() reaction,
     * but at most once per second.
     */
    public void hitObstacle() {
        if (hitCooldown <= 0) {
            onCollision();
            hitCooldown = 1.0;
        }
    }

    public void applyBoost(double multiplier, double seconds) {
        boostMultiplier = multiplier;
        boostTimeLeft = seconds;
    }

    public void loseControl(double seconds) {
        controlLostTimeLeft = Math.max(controlLostTimeLeft, seconds);
    }

    protected void loseSpeed(double fraction) {
        speed *= (1.0 - fraction);
    }

    public void slowDown(double fraction) {
        loseSpeed(fraction);
    }

    public void setPosition(double x, double y, double angle) {
        this.x = x;
        this.y = y;
        this.angle = angle;
    }

    public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getAngle() { return angle; }
    public double getSpeed() { return speed; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getEffectiveMaxSpeed() { return maxSpeed * boostMultiplier; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public boolean isBoosted() { return boostTimeLeft > 0; }
    public boolean isSliding() { return controlLostTimeLeft > 0; }

    public double getWidth() {
        double[] s = getBodyShape();
        double max = 0;
        for (int i = 0; i < s.length; i += 2) max = Math.max(max, Math.abs(s[i]));
        return max * 2;
    }

    public double getLength() {
        double[] s = getBodyShape();
        double max = 0;
        for (int i = 1; i < s.length; i += 2) max = Math.max(max, Math.abs(s[i]));
        return max * 2;
    }
}