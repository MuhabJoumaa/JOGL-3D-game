package jogltask;

import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.util.gl2.GLUT;
import java.util.ArrayList;
import java.util.List;

public class Task implements GLEventListener {

    private float angle = 0;
    private final int NUMBER_OF_DOTS = 150;
    private final List<Dot> dots;
    private final float CIRCLE_RADIUS = 0.8f;
    private final GLUT glut;

    public Task() {
        this.dots = new ArrayList<>();
        this.glut = new GLUT();
    }

    @Override
    public void init(GLAutoDrawable drawable) {
        for (int i = 0; i < NUMBER_OF_DOTS; i++) {
            this.dots.add(new Dot());
        }
    }

    private void drawCircle(final GL2 gl, final float radius) {
        gl.glBegin(GL.GL_LINE_LOOP);
        for (int i = 0; i < 360; i++) {
            float angle = (float) (i * Math.PI / 180);
            gl.glVertex2f((float) Math.cos(angle) * radius,
                    (float) Math.sin(angle) * radius);
        }
        gl.glEnd();
    }

    private void drawTriangle(final GL2 gl, final float[] vertices) {
        gl.glBegin(GL.GL_LINE_LOOP);
        gl.glVertex2f(vertices[0], vertices[1]);
        gl.glVertex2f(vertices[2], vertices[3]);
        gl.glVertex2f(vertices[4], vertices[5]);
        gl.glEnd();
    }

    private void drawVertex(GL2 gl, final float x, final float y) {
        // System.out.println("(" + x + ", " + y + ")");
        gl.glPointSize(4);
        gl.glBegin(GL.GL_POINTS);
        gl.glVertex2f(x, y);
        gl.glEnd();
    }

    private void drawClockwiseRotatedLetter(final GL2 gl, final String letter, final float x, final float y, final float angle) {
        gl.glPushMatrix();
        gl.glTranslatef(x, y, 0);
        gl.glRotatef(angle * 180 / (float) Math.PI, 0, 0, 1);
        this.drawLetter(gl, letter, 0.05f, 0.05f);
        gl.glPopMatrix();
    }

    private void drawCounterclockwiseRotatedLettersAndPlusSymbol(final GL2 gl, final float angle) {
        gl.glPushMatrix();
        gl.glTranslatef(0, 0, 0);
        gl.glRotatef(angle * 180 / (float) Math.PI, 0, 0, 1);
        gl.glColor3f(1, 0, 0);
        this.drawLetter(gl, "D", -0.13f, 0);
        gl.glColor3f(0, 1, 0);
        this.drawRotatedByCenterPlusSymbol(gl, angle);
        this.drawLetter(gl, "E", 0.13f, 0);
        gl.glPopMatrix();
    }

    private void drawLetter(final GL2 gl, final String letter, final float x, final float y) {
        gl.glRasterPos2f(x, y);
        this.glut.glutBitmapString(GLUT.BITMAP_TIMES_ROMAN_24, letter);
    }

    private void drawRotatedByCenterPlusSymbol(final GL2 gl, final float angle) {
        gl.glPushMatrix();
        gl.glTranslatef(0, 0, 0);
        gl.glRotatef(angle * 360 / (float) Math.PI, 0, 0, 1);
        gl.glLineWidth(2);
        gl.glBegin(GL.GL_LINES);
        gl.glVertex2f(0, 0.03f);
        gl.glVertex2f(0, -0.03f);
        gl.glEnd();
        gl.glBegin(GL.GL_LINES);
        gl.glVertex2f(-0.03f, 0);
        gl.glVertex2f(0.03f, 0);
        gl.glEnd();
        gl.glPopMatrix();
    }

    @Override
    public void dispose(GLAutoDrawable drawable) {
    }

    @Override
    public void display(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        gl.glClear(GL.GL_COLOR_BUFFER_BIT);
        gl.glLineWidth(2);
        gl.glColor3f(0.8549f, 0.8275f, 0.4157f);
        this.drawCircle(gl, this.CIRCLE_RADIUS);
        this.dots.stream().map((dot) -> {
            dot.move();
            return dot;
        }).forEachOrdered((dot) -> {
            gl.glColor3f(dot.getR(), dot.getG(), dot.getB());
            this.drawVertex(gl, dot.getX(), dot.getY());
        });
        float triangleAngle = this.angle;
        float[] vertices = new float[6];
        for (int i = 0; i < 3; i++) {
            float vertexAngle = triangleAngle + (float) (i * 2 * Math.PI / 3);
            vertices[i * 2] = this.CIRCLE_RADIUS * (float) Math.cos(vertexAngle);
            vertices[i * 2 + 1] = this.CIRCLE_RADIUS * (float) Math.sin(vertexAngle);
        }
        gl.glLineWidth(4);
        gl.glColor3f(0.0392f, 0.9176f, 0.9608f);
        this.drawTriangle(gl, vertices);
        gl.glColor3f(1, 0.0902f, 0.0039f);
        for (int i = 0; i < 3; i++) {
            this.drawVertex(gl, vertices[i * 2], vertices[i * 2 + 1]);
        }
        gl.glColor3f(1, 1, 1);
        for (int i = 0; i < 3; i++) {
            float letterAngle = triangleAngle + (float) (i * 2 * Math.PI / 3),
                    letterX = (this.CIRCLE_RADIUS + 0.05f) * (float) Math.cos(letterAngle),
                    letterY = (this.CIRCLE_RADIUS + 0.05f) * (float) Math.sin(letterAngle);
            String letter = (i == 0) ? "A" : (i == 1) ? "B" : "C";
            this.drawClockwiseRotatedLetter(gl, letter, letterX, letterY, letterAngle);
        }
        float deAngle = -this.angle * 2;
        this.drawCounterclockwiseRotatedLettersAndPlusSymbol(gl, deAngle);
        this.angle += 0.01f;
    }

    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        GL2 gl = drawable.getGL().getGL2();
        gl.glViewport(0, 0, width, height);
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glLoadIdentity();
        float aspect = (float) width / height;
        if (width > height) {
            gl.glOrtho(-aspect, aspect, -1, 1, -1, 1);
        } else {
            gl.glOrtho(-1, 1, -1 / aspect, 1 / aspect, -1, 1);
        }
        gl.glMatrixMode(GL2.GL_MODELVIEW);
    }
}
