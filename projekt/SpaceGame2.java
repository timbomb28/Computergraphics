package projekt;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

import lenz.opengl.AbstractOpenGLBase;
import lenz.opengl.Texture;
import lenz.opengl.ShaderProgram;

public class SpaceGame2 extends AbstractOpenGLBase {


    // --- simple in-file Vec3 helper so we don't change other classes ---
    private static class Vec3 {
        float x, y, z;
        Vec3() { this(0,0,0); }
        Vec3(float x, float y, float z) { this.x=x; this.y=y; this.z=z; }
        Vec3 add(Vec3 o) { return new Vec3(x+o.x, y+o.y, z+o.z); }
        Vec3 sub(Vec3 o) { return new Vec3(x-o.x, y-o.y, z-o.z); }
        Vec3 mul(float s) { return new Vec3(x*s, y*s, z*s); }
        float length() { return (float)Math.sqrt(x*x+y*y+z*z); }
        Vec3 normalize() { float l=length(); return l==0?new Vec3(0,0,0):new Vec3(x/l,y/l,z/l); }
    }

    // small body container
    private static class Body {
        Vec3 pos; float scale; Texture tex;
        Body(Vec3 p, float s, Texture t) { pos=p; scale=s; tex=t; }
    }


    private ShaderProgram shader;
    private int vao, vbo, ebo;
    private float angle = 0f;
    private Texture texture;
    private Texture textureMoon;
    private Texture textureShip;

    // externes OBJ
    private int vaoObj, vboObj, eboObj;
    private int objIndicesCount = 0;

    private static final int LAT_SEGMENTS = 32;
    private static final int LON_SEGMENTS = 32;
    private float[] vertices;
    private int[] indices;

    // ship state
    private Vec3 shipPos = new Vec3(0f, 0f, 0f);
    private float shipYaw = 0f, shipPitch = 0f, shipRoll = 0f;

    // mouse look
    private double lastMouseX = 0.0, lastMouseY = 0.0;
    private boolean firstMouse = true;
    private float mouseSensitivity = 0.0025f;
    // model centering/scale for loaded OBJ
    private Vec3 shipModelCenter = new Vec3(0f,0f,0f);
    private float shipModelScale = 1f;

    // input state (polled)
    private boolean keyW=false, keyS=false, keyQ=false, keyE=false;
    // arrow keys and extra pitch keys


    // world
    private List<Body> bodies = new ArrayList<>();
    private Texture[] bodyTextures;

    private void generateSphereMesh() {
        List<Float> verts = new ArrayList<>();
        List<Integer> inds = new ArrayList<>();

        for (int lat = 0; lat <= LAT_SEGMENTS; lat++) {
            float theta = (float) (lat * Math.PI / LAT_SEGMENTS);
            float sinTheta = (float) Math.sin(theta);
            float cosTheta = (float) Math.cos(theta);

            for (int lon = 0; lon <= LON_SEGMENTS; lon++) {
                float phi = (float) (lon * 2 * Math.PI / LON_SEGMENTS);
                float sinPhi = (float) Math.sin(phi);
                float cosPhi = (float) Math.cos(phi);

                float x = cosPhi * sinTheta;
                float y = cosTheta;
                float z = sinPhi * sinTheta;
                float u = (float) lon / LON_SEGMENTS;
                float v = 1f - (float) lat / LAT_SEGMENTS;

                verts.add(x);
                verts.add(y);
                verts.add(z);
                verts.add(u);
                verts.add(v);
            }
        }

        for (int lat = 0; lat < LAT_SEGMENTS; lat++) {
            for (int lon = 0; lon < LON_SEGMENTS; lon++) {
                int first = lat * (LON_SEGMENTS + 1) + lon;
                int second = first + LON_SEGMENTS + 1;

                inds.add(first);
                inds.add(second);
                inds.add(first + 1);

                inds.add(second);
                inds.add(second + 1);
                inds.add(first + 1);
            }
        }

        vertices = new float[verts.size()];
        for (int i = 0; i < verts.size(); i++) vertices[i] = verts.get(i);
        indices = new int[inds.size()];
        for (int i = 0; i < inds.size(); i++) indices[i] = inds.get(i);
    }

    public static void main(String[] args) {
        new SpaceGame2().start("Space", 1400, 1000);
    }

    @Override
    protected void init() {


        generateSphereMesh();

        shader = new ShaderProgram("texture");
        glUseProgram(shader.getId());

        vao = glGenVertexArrays();
        glBindVertexArray(vao);

        vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);

        ebo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);

        int stride = 5 * Float.BYTES;
        glVertexAttribPointer(0, 3, GL_FLOAT, false, stride, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, stride, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);



        texture = new Texture("erde.png", 2);
        textureMoon = new Texture("Mond.png", 2);
        textureShip = new Texture("eis2.png", 2);

        // load textures for bodies
        bodyTextures = new Texture[] { texture, textureMoon, new Texture("eis1.png",2), new Texture("eis2.png",2), new Texture("fire1.png",2), new Texture("yellowp.png", 2), new Texture("günp.png", 2), new Texture("lilap.png", 2), new Texture("pinkp.png", 2) };

        // Optional: externes OBJ laden (falls vorhanden)
        try {
            ObjLoader.MeshData mesh = ObjLoader.load("SpaceshipCG_fixed.obj");
            if (mesh != null && mesh.indices != null && mesh.vertices != null) {
                objIndicesCount = mesh.indices.length;

                // compute bounding box and center from mesh.vertices (x,y,z,u,v interleaved)
                float minx = Float.POSITIVE_INFINITY, miny = Float.POSITIVE_INFINITY, minz = Float.POSITIVE_INFINITY;
                float maxx = Float.NEGATIVE_INFINITY, maxy = Float.NEGATIVE_INFINITY, maxz = Float.NEGATIVE_INFINITY;
                float[] mv = mesh.vertices;
                for (int i = 0; i < mv.length; i += 5) {
                    float x = mv[i];
                    float y = mv[i+1];
                    float z = mv[i+2];
                    if (x < minx) minx = x; if (y < miny) miny = y; if (z < minz) minz = z;
                    if (x > maxx) maxx = x; if (y > maxy) maxy = y; if (z > maxz) maxz = z;
                }
                float sizeX = maxx - minx;
                float sizeY = maxy - miny;
                float sizeZ = maxz - minz;
                float maxSize = Math.max(sizeX, Math.max(sizeY, sizeZ));
                if (maxSize <= 0f) maxSize = 1f;
                // desired ship size in world units (increase so OBJ is big enough)
                float desired = 10f; // visible size
                shipModelScale = desired / maxSize;
                shipModelCenter = new Vec3((minx+maxx)/2f, (miny+maxy)/2f, (minz+maxz)/2f);

                vaoObj = glGenVertexArrays();
                glBindVertexArray(vaoObj);

                vboObj = glGenBuffers();
                glBindBuffer(GL_ARRAY_BUFFER, vboObj);
                glBufferData(GL_ARRAY_BUFFER, mesh.vertices, GL_STATIC_DRAW);

                eboObj = glGenBuffers();
                glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboObj);
                glBufferData(GL_ELEMENT_ARRAY_BUFFER, mesh.indices, GL_STATIC_DRAW);

                // gleiche Attribs wie Kugel: pos(3), uv(2)
                glVertexAttribPointer(0, 3, GL_FLOAT, false, stride, 0);
                glEnableVertexAttribArray(0);
                glVertexAttribPointer(1, 2, GL_FLOAT, false, stride, 3 * Float.BYTES);
                glEnableVertexAttribArray(1);
            }
        } catch (IOException e) {
            e.printStackTrace();
            objIndicesCount = 0;
        }
        // debug: report whether OBJ was loaded
        if (objIndicesCount > 0) {
            System.out.println("Loaded OBJ 'SpaceshipCG_fixed.obj' with indices=" + objIndicesCount);
            System.out.println(" shipModelScale=" + shipModelScale + " shipModelCenter=(" + shipModelCenter.x + "," + shipModelCenter.y + "," + shipModelCenter.z + ")");
        } else {
            System.out.println("No OBJ loaded - using sphere fallback for ship rendering.");
        }

        // populate world with planets and asteroids
        Random rnd = new Random(42);

        // -- Clear any previous heavy sampling and create a lighter, readable scene --
        bodies.clear();



        // Distant glitter points: many tiny bodies with very small scale to simulate stars
        for (int i = 0; i < 1800; i++) {
            float rx = (rnd.nextFloat() * 2f - 1f) * 400f;
            float ry = (rnd.nextFloat() * 2f - 1f) * 400f;
            float rz = (rnd.nextFloat() * 2f - 1f) * 400f;
            float scale = 0.5f + rnd.nextFloat() * 100.5f; // 0.5 .. 2.0 (very small)
            Texture t = bodyTextures[rnd.nextInt(bodyTextures.length)];
            bodies.add(new Body(new Vec3(rx, ry, rz), scale, t));
        }



        for (int i = 0; i < 1800; i++) {
            float rx = (rnd.nextFloat() * 2f - 1f) * 1300f;
            float ry = (rnd.nextFloat() * 2f - 1f) * 1300f;
            float rz = (rnd.nextFloat() * 2f - 1f) * 1300f;
            float scale = 0.5f + rnd.nextFloat() * 1.5f; // 0.5 .. 2.0 (very small)
            Texture t = bodyTextures[rnd.nextInt(bodyTextures.length)];
            bodies.add(new Body(new Vec3(rx, ry, rz), scale, t));
        }


        for (int i = 0; i < 1800; i++) {
            float rx = (rnd.nextFloat() * 2f - 1f) * 200f;
            float ry = (rnd.nextFloat() * 2f - 1f) * 200f;
            float rz = (rnd.nextFloat() * 2f - 1f) * 200f;
            float scale = 80.5f + rnd.nextFloat() * 500.5f; // 0.5 .. 2.0 (very small)
            Texture t = bodyTextures[rnd.nextInt(bodyTextures.length)];
            bodies.add(new Body(new Vec3(rx, ry, rz), scale, t));
        }



        // A couple of nearby landmarks for orientation
        bodies.add(new Body(new Vec3(150f, -30f, 800f), 250f, texture));
        bodies.add(new Body(new Vec3(-600f, 120f, -900f), 180f, textureMoon));

        glActiveTexture(GL_TEXTURE0);
        glUniform1i(glGetUniformLocation(shader.getId(), "uTextures[0]"), 0);

        glEnable(GL_DEPTH_TEST);

        // --- Mouse look setup ---
        long windowMouse = glfwGetCurrentContext();
        if (windowMouse != 0L) {
            glfwSetInputMode(windowMouse, GLFW_CURSOR, GLFW_CURSOR_DISABLED);

            glfwSetCursorPosCallback(windowMouse, (win, xpos, ypos) -> {
                if (firstMouse) {
                    lastMouseX = xpos;
                    lastMouseY = ypos;
                    firstMouse = false;
                    return;
                }

                double dx = xpos - lastMouseX;
                double dy = ypos - lastMouseY;

                lastMouseX = xpos;
                lastMouseY = ypos;

                shipYaw   -= dx * mouseSensitivity;
                shipPitch -= dy * mouseSensitivity;

                // clamp pitch to avoid flipping
                float limit = (float)Math.toRadians(89.0);
                if (shipPitch > limit) shipPitch = limit;
                if (shipPitch < -limit) shipPitch = -limit;
            });
        }

        // register a key callback for reliable input (keeps other classes unchanged)
        long window = glfwGetCurrentContext();
        if (window != 0L) {
            glfwSetKeyCallback(window, (win, key, scancode, action, mods) -> {
                boolean pressed = action != GLFW_RELEASE;
                if (key == GLFW_KEY_W) keyW = pressed;
                if (key == GLFW_KEY_S) keyS = pressed;
                if (key == GLFW_KEY_Q) keyQ = pressed;
                if (key == GLFW_KEY_E) keyE = pressed;
                if (key == GLFW_KEY_ESCAPE && action == GLFW_PRESS) glfwSetWindowShouldClose(win, true);
            });
        }
    }

    @Override
    protected void update() {
        angle += 0.01f;

        // --- NEW third-person flight controls: ship always moves with camera ---
        float dt = 1f/60f; // fixed-step for simplicity

        // roll controlled by Q/E
        float rollSpeed = 1.6f;
        if (keyQ) shipRoll += rollSpeed * dt;
        if (keyE) shipRoll -= rollSpeed * dt;

        // compute forward vector based on current yaw/pitch
        Vec3 forward = new Vec3(
                (float)Math.sin(shipYaw)*(float)Math.cos(shipPitch),
                (float)Math.sin(shipPitch),
                (float)Math.cos(shipYaw)*(float)Math.cos(shipPitch)
        ).normalize();

        // move forward along camera direction
        float speed = 1000f;
        if (keyW) {
            shipPos = shipPos.add(forward.mul(speed * dt));
        }

        // optional: backwards
        if (keyS) {
            shipPos = shipPos.add(forward.mul(-speed * dt * 0.6f));
        }

        // no strafing or vertical movement to keep ship aligned with camera
    }

    @Override
    protected void render() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        // --- Third-person camera behind ship, always aligned with ship orientation ---
        float camBack = (objIndicesCount > 0) ? 12f : 18f;
        float camUp = (objIndicesCount > 0) ? 5f : 7f;

        // camera behind ship
        Vec3 camForward = new Vec3(
                (float)Math.sin(shipYaw)*(float)Math.cos(shipPitch),
                (float)Math.sin(shipPitch),
                (float)Math.cos(shipYaw)*(float)Math.cos(shipPitch)
        ).normalize();
        Vec3 camPos = shipPos.add(camForward.mul(-camBack)).add(new Vec3(0, camUp, 0));

        // view and projection
        Matrix4 view = new Matrix4().lookAt(
                camPos.x, camPos.y, camPos.z,
                shipPos.x, shipPos.y, shipPos.z,
                0f, 1f, 0f
        );
        Matrix4 proj = new Matrix4(0.01f, 50000f);

        int mvpLoc = glGetUniformLocation(shader.getId(), "uMVP");
        glUseProgram(shader.getId());


        // draw bodies
        glBindVertexArray(vao);
        for (Body b : bodies) {
            Matrix4 model = new Matrix4().translate(b.pos.x, b.pos.y, b.pos.z).scale(b.scale);
            Matrix4 mvp = new Matrix4(model).multiply(view).multiply(proj);
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, b.tex.getId());
            glUniformMatrix4fv(mvpLoc, false, mvp.getValuesAsArray());
            glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);
        }

        // draw some rotating planets as before
        Matrix4 modelEarth = new Matrix4().rotateY(angle).scale(2f);
        Matrix4 modelMoon = new Matrix4().translate(3,5,8).rotateY(-angle).rotateX(angle*0.2f).rotateZ(angle*0.3f).scale(0.3f);

        Matrix4 mvpEarth = new Matrix4(modelEarth).multiply(view).multiply(proj);
        Matrix4 mvpMoon = new Matrix4(modelMoon).multiply(view).multiply(proj);

        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, texture.getId());
        glUniformMatrix4fv(mvpLoc, false, mvpEarth.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);

        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, textureMoon.getId());
        glUniformMatrix4fv(mvpLoc, false, mvpMoon.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);


        float effectiveScale = (objIndicesCount > 0) ? shipModelScale : 0.6f;



// Modell zuerst zentrieren + skalieren, dann in der gleichen Konvention rotieren wie die Bewegungsrichtung,
// zuletzt in Weltposition verschieben — so zeigt das Schiff exakt in Kamerarichtung.
        Matrix4 modelObj = new Matrix4()
                .translate(-shipModelCenter.x, -shipModelCenter.y, -shipModelCenter.z)
                .scale(effectiveScale)
                // yaw -> pitch -> roll (ohne Negationen, damit Bewegung und Modell übereinstimmen)
                .rotateY(shipYaw)
                .rotateX(shipPitch)
                .rotateZ(shipRoll)
                .translate(shipPos.x, shipPos.y, shipPos.z);

        Matrix4 mvpObj = new Matrix4(modelObj).multiply(view).multiply(proj);


        if (objIndicesCount > 0) {
            glBindVertexArray(vaoObj);
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, textureShip.getId());
            glUniformMatrix4fv(mvpLoc, false, mvpObj.getValuesAsArray());
            glDrawElements(GL_TRIANGLES, objIndicesCount, GL_UNSIGNED_INT, 0);
        } else {
            // fallback: draw the sphere mesh as a placeholder ship so you can see movement
            glBindVertexArray(vao);
            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, textureShip.getId());
            glUniformMatrix4fv(mvpLoc, false, mvpObj.getValuesAsArray());
            glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);
        }
    }


}


