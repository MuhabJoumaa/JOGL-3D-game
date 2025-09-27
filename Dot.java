package jogltask;

public class Dot {

    private float x, y, dx, dy, r, g, b;
    private final float CIRCLE_RADIUS = 0.8f;

    public Dot() {
        double r = Math.random() * this.CIRCLE_RADIUS,
                theta = Math.random() * 2 * Math.PI;
        this.x = (float) (r * Math.cos(theta));
        this.y = (float) (r * Math.sin(theta));
        this.dx = (float) (Math.random() * 0.02 - 0.01);
        this.dy = (float) (Math.random() * 0.02 - 0.01);
        this.r = (float) Math.random();
        this.g = (float) Math.random();
        this.b = (float) Math.random();
    }

    public void move() {
        this.x += this.dx;
        this.y += this.dy;
        float distance = (float) Math.sqrt(this.x * this.x + this.y * this.y);
        if (distance > this.CIRCLE_RADIUS) {
            this.x = this.x * this.CIRCLE_RADIUS / distance;
            this.y = this.y * this.CIRCLE_RADIUS / distance;
            float nx = this.x / distance, ny = this.y / distance, dot = this.dx * nx + this.dy * ny;
            this.dx = this.dx - 2 * dot * nx;
            this.dy = this.dy - 2 * dot * ny;
        }
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }
    
    public float getR() {
        return this.r;
    }

    public float getG() {
        return this.g;
    }
    
    public float getB() {
        return this.b;
    }
}
