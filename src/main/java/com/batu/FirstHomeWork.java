package com.batu;

import java.util.Scanner;
import javax.swing.JFrame;

import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.GLProfile;
import com.jogamp.opengl.awt.GLCanvas;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUquadric;
import com.jogamp.opengl.util.FPSAnimator;

public class FirstHomeWork implements GLEventListener {

    private final GLProfile glProfile = GLProfile.get(GLProfile.GL2);
    private final GLCapabilities glCapabilities = new GLCapabilities(glProfile);
    private final GLCanvas glCanvas = new GLCanvas(glCapabilities);
    private final FPSAnimator animator;

    private volatile boolean moveCube = false;
    private volatile boolean scaleSphere = false;
    private volatile boolean rotateCone = false;

    private float cubeTranslation = 0f;
    private float sphereScale = 1f;
    private float coneRotation = 0f;

    private int part = 0;

    public FirstHomeWork() {
        glCanvas.addGLEventListener(this);
        glCanvas.setSize(800, 600);

        JFrame frame = new JFrame("Homework-1");
        frame.getContentPane().add(glCanvas);
        frame.setSize(frame.getContentPane().getPreferredSize());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        animator = new FPSAnimator(glCanvas, 60, true);
        animator.start();

new Thread(() -> {
    Scanner sc = new Scanner(System.in);
    while (true) {
        String input = sc.nextLine().toLowerCase();

        switch (input) {
            case "1":
                part = 1;
                moveCube = false;
                scaleSphere = false;
                rotateCone = false;
                coneRotation = 0f;
                cubeTranslation = 0f;
                sphereScale = 1f;
                break;
            case "2":
                part = 2;
                rotateCone = false;
                moveCube = false;
                scaleSphere = false;
                coneRotation = 0f;
                break;
            case "move":
                if (part == 1) moveCube = true;
                break;
            case "scale":
                if (part == 1) scaleSphere = true;
                break;
            case "rotate":
                if (part == 2) rotateCone = true;
                break;
        }

        glCanvas.display();
    }
}).start();

    }

    @Override
    public void init(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        gl.glClearColor(0f, 0f, 0f, 1f);
        gl.glEnable(GL2.GL_DEPTH_TEST);
    }

    @Override
    public void dispose(GLAutoDrawable drawable) {
        animator.stop();
    }

    @Override
    public void display(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        GLU glu = new GLU();

        gl.glClear(GL2.GL_COLOR_BUFFER_BIT | GL2.GL_DEPTH_BUFFER_BIT);
        gl.glLoadIdentity();
        glu.gluLookAt(4.0, 4.0, 8.0, 0.0, 0.5, 0.0, 0.0, 1.0, 0.0);

        if (part == 1) {
            if (moveCube && cubeTranslation > -2.25f) cubeTranslation -= 0.01f;
            if (scaleSphere && sphereScale > 0.75f) sphereScale -= 0.01f;

            gl.glPushMatrix();
            gl.glTranslatef(0f, cubeTranslation, 0f);
            drawCube(gl);
            gl.glPopMatrix();

            gl.glPushMatrix();
            gl.glScalef(sphereScale, sphereScale, sphereScale);
            drawSphere(gl, glu);
            gl.glPopMatrix();
        }

        if (part == 2) {
            if (rotateCone && coneRotation < 90f) coneRotation += 1f;

            gl.glPushMatrix();
            gl.glRotatef(coneRotation, 0f, 0f, 1f);
            drawCone(gl, glu);
            gl.glPopMatrix();

            gl.glPushMatrix();
            drawCylinder(gl, glu);
            gl.glPopMatrix();
        }
    }

    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        GL2 gl = drawable.getGL().getGL2();
        GLU glu = new GLU();
        if (height == 0) height = 1;
        float aspect = (float) width / height;

        gl.glViewport(0, 0, width, height);
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glLoadIdentity();
        glu.gluPerspective(60.0, aspect, 0.1, 100.0);

        gl.glMatrixMode(GL2.GL_MODELVIEW);
        gl.glLoadIdentity();
    }

    private void drawCube(GL2 gl) {
        gl.glColor3f(1f, 0f, 0f);
        gl.glLineWidth(3f);

        gl.glBegin(GL2.GL_LINE_LOOP);
        gl.glVertex3f(0.5f, 0.5f, 0.5f);
        gl.glVertex3f(0.5f, 0.5f, -0.5f);
        gl.glVertex3f(0.5f, -0.5f, -0.5f);
        gl.glVertex3f(0.5f, -0.5f, 0.5f);
        gl.glEnd();

        gl.glBegin(GL2.GL_LINE_LOOP);
        gl.glVertex3f(-0.5f, 0.5f, 0.5f);
        gl.glVertex3f(-0.5f, -0.5f, 0.5f);
        gl.glVertex3f(-0.5f, -0.5f, -0.5f);
        gl.glVertex3f(-0.5f, 0.5f, -0.5f);
        gl.glEnd();

        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3f(0.5f, 0.5f, 0.5f); gl.glVertex3f(-0.5f, 0.5f, 0.5f);
        gl.glVertex3f(0.5f, 0.5f, -0.5f); gl.glVertex3f(-0.5f, 0.5f, -0.5f);
        gl.glVertex3f(0.5f, -0.5f, -0.5f); gl.glVertex3f(-0.5f, -0.5f, -0.5f);
        gl.glVertex3f(0.5f, -0.5f, 0.5f); gl.glVertex3f(-0.5f, -0.5f, 0.5f);
        gl.glEnd();
    }

    private void drawSphere(GL2 gl, GLU glu) {
        gl.glColor3f(1f, 1f, 1f);
        gl.glLineWidth(0.3f);
        GLUquadric quadric = glu.gluNewQuadric();
        glu.gluQuadricDrawStyle(quadric, GLU.GLU_LINE);

        float radius = (float) Math.sqrt(0.5f*0.5f + 0.5f*0.5f + 0.5f*0.5f);

        glu.gluSphere(quadric, radius, 16, 16); 
        glu.gluDeleteQuadric(quadric);
    }

    private void drawCone(GL2 gl, GLU glu) {
        gl.glLineWidth(1f);
        GLUquadric quadric = glu.gluNewQuadric();
        glu.gluQuadricDrawStyle(quadric, GLU.GLU_LINE);
        gl.glColor3f(1f, 1f, 1f);
        gl.glRotatef(-90, 1f, 0f, 0f);
        glu.gluCylinder(quadric, 0.5, 0f, 2f, 16, 16);
        glu.gluDeleteQuadric(quadric);
    }

    private void drawCylinder(GL2 gl, GLU glu) {
        gl.glLineWidth(1f);
        GLUquadric quadric = glu.gluNewQuadric();
        glu.gluQuadricDrawStyle(quadric, GLU.GLU_LINE);
        gl.glColor3f(1f, 0f, 0f);
        gl.glRotatef(-90, 1f, 0f, 0f);
        gl.glTranslatef(0f, 0f, 2f);
        glu.gluCylinder(quadric, 0.5, 0.5, 2f, 16, 16);
        glu.gluDeleteQuadric(quadric);
    }
}
