package projekt;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.glfw.GLFW.*;

import java.util.List;
import java.util.ArrayList;
import lenz.opengl.AbstractOpenGLBase;
import lenz.opengl.Texture;
import lenz.opengl.ShaderProgram;
import org.lwjgl.glfw.GLFWVidMode;

public class Space extends AbstractOpenGLBase {

    private ShaderProgram shader;
    private ShaderProgram planetShader;
    private int vao, vbo, ebo;
    private int vaoHud, vboHud, vaoCross, vboCross, vaoRing, vboRing, vaoHelp, vboHelp, vaoInfo, vboInfo;
    private int ringVertexCount;
    private float angle = 0f;

    private Texture texture, textureSun, textureVenus, textureMerkur, textureSaturn, textureUranus, texturePluto, textureMars, textureJupiter, textureNeptun, textureMoon;
    private Texture textureOrbit, textureHelp;
    private Texture textureGlow;

    private Texture[] infoTextures;
    private Texture[] cockpitTextures;
    private Texture[] skyboxTextures;

    private int currentCockpitIndex = 0;
    private int currentSkyboxIndex = 0;
    private boolean isPaused = false;
    private boolean pKeyWasPressed = false, cKeyWasPressed = false, spaceKeyWasPressed = false;

    private static final int LAT_SEGMENTS = 32, LON_SEGMENTS = 32;
    private float[] vertices;
    private int[] indices;
    private Vec3 shipPos = new Vec3(0f, 0f, 50f);
    private float shipYaw = 0f, shipPitch = 0f;
    private double lastMouseX = 0, lastMouseY = 0;

    private sun sun;

    private static class Vec3 {
        float x, y, z;
        Vec3(float x, float y, float z) { this.x = x; this.y = y; this.z = z; }
        Vec3 add(Vec3 o) { return new Vec3(x + o.x, y + o.y, z + o.z); }
        Vec3 mul(float s) { return new Vec3(x * s, y * s, z * s); }
        float dot(Vec3 o) { return x * o.x + y * o.y + z * o.z; }
        float length() { return (float) Math.sqrt(x * x + y * y + z * z); }
        Vec3 normalize() { float l = length(); return l == 0 ? new Vec3(0,0,0) : new Vec3(x / l, y / l, z / l); }
    }

    private void generateSphereMesh() {
        List<Float> verts = new ArrayList<>();
        List<Integer> inds = new ArrayList<>();
        for (int lat = 0; lat <= LAT_SEGMENTS; lat++) {
            float theta = (float) (lat * Math.PI / LAT_SEGMENTS);
            float sinTheta = (float) Math.sin(theta), cosTheta = (float) Math.cos(theta);
            for (int lon = 0; lon <= LON_SEGMENTS; lon++) {
                float phi = (float) (lon * 2 * Math.PI / LON_SEGMENTS);
                verts.add((float)(Math.cos(phi) * sinTheta)); verts.add(cosTheta); verts.add((float)(Math.sin(phi) * sinTheta));
                verts.add((float) lon / LON_SEGMENTS); verts.add(1f - (float) lat / LAT_SEGMENTS);
            }
        }
        for (int lat = 0; lat < LAT_SEGMENTS; lat++) {
            for (int lon = 0; lon < LON_SEGMENTS; lon++) {
                int first = lat * (LON_SEGMENTS + 1) + lon, second = first + LON_SEGMENTS + 1;
                inds.add(first); inds.add(second); inds.add(first + 1);
                inds.add(second); inds.add(second + 1); inds.add(first + 1);
            }
        }
        vertices = new float[verts.size()];
        for (int i = 0; i < verts.size(); i++) vertices[i] = verts.get(i);

        // KORREKTUR HIER:
        indices = new int[inds.size()];
        for (int i = 0; i < inds.size(); i++) indices[i] = inds.get(i);
    }

    public static void main(String[] args) { new Space().start("Sonnensystem", 1400, 1000); }

    private Texture safeLoad(String path) {
        try { return new Texture(path, 2); }
        catch (Exception e) { System.err.println("WARNUNG: Konnte Textur nicht laden: " + path); return null; }
    }

    // Hilfsmethode für die Musik
    private void playBackgroundMusic(String filePath) {
        try {
            java.io.File musicPath = new java.io.File(filePath);
            if (musicPath.exists()) {
                javax.sound.sampled.AudioInputStream audioInput = javax.sound.sampled.AudioSystem.getAudioInputStream(musicPath);
                javax.sound.sampled.Clip clip = javax.sound.sampled.AudioSystem.getClip();
                clip.open(audioInput);
                clip.loop(javax.sound.sampled.Clip.LOOP_CONTINUOUSLY);
                clip.start();
            } else {
                System.err.println("Musikdatei nicht gefunden: " + filePath);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void init() {
        long window = glfwGetCurrentContext();
        GLFWVidMode vid = glfwGetVideoMode(glfwGetPrimaryMonitor());
        if (vid != null) glfwSetWindowMonitor(window, glfwGetPrimaryMonitor(), 0, 0, vid.width(), vid.height(), vid.refreshRate());

        generateSphereMesh();
        shader = new ShaderProgram("texture");
        planetShader = new ShaderProgram("planet");

        vao = glGenVertexArrays(); glBindVertexArray(vao);
        int vboId = glGenBuffers(); glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);
        int eboId = glGenBuffers(); glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboId);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 5 * 4, 0); glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 5 * 4, 3 * 4); glEnableVertexAttribArray(1);

        // Ring Mesh
        int segments = 64;
        ringVertexCount = (segments + 1) * 2;
        float[] ringVerts = new float[ringVertexCount * 5];
        for (int i = 0; i <= segments; i++) {
            float a = (float) (i * 2.0 * Math.PI / segments);
            float c = (float) Math.cos(a), s = (float) Math.sin(a);
            ringVerts[i * 10] = c * 3f; ringVerts[i * 10 + 2] = s * 3f; ringVerts[i * 10 + 4] = (float) i / segments;
            ringVerts[i * 10 + 5] = c * 3.7f; ringVerts[i * 10 + 7] = s * 3.7f; ringVerts[i * 10 + 8] = 1; ringVerts[i * 10 + 9] = (float) i / segments;
        }
        vaoRing = glGenVertexArrays(); glBindVertexArray(vaoRing);
        vboRing = glGenBuffers(); glBindBuffer(GL_ARRAY_BUFFER, vboRing);
        glBufferData(GL_ARRAY_BUFFER, ringVerts, GL_STATIC_DRAW);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 20, 0); glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 20, 12); glEnableVertexAttribArray(1);

        // UI Meshes
        float[] hudV = {-1,-1,0,0,1, 1,-1,0,1,1, -1,1,0,0,0, 1,1,0,1,0};
        vaoHud = glGenVertexArrays(); glBindVertexArray(vaoHud);
        int vboH = glGenBuffers(); glBindBuffer(GL_ARRAY_BUFFER, vboH); glBufferData(GL_ARRAY_BUFFER, hudV, GL_STATIC_DRAW);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 20, 0); glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 20, 12); glEnableVertexAttribArray(1);

        float iW = 0.6f, iH = 0.6f;
        float[] infoV = {-iW,-iH,0,0,1, iW,-iH,0,1,1, -iW,iH,0,0,0, iW,iH,0,1,0};
        vaoInfo = glGenVertexArrays(); glBindVertexArray(vaoInfo);
        int vboI = glGenBuffers(); glBindBuffer(GL_ARRAY_BUFFER, vboI); glBufferData(GL_ARRAY_BUFFER, infoV, GL_STATIC_DRAW);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 20, 0); glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 20, 12); glEnableVertexAttribArray(1);

        float hW = 0.2f, hH = 0.1f;
        float[] helpV = {-1, 1-hH, 0, 0, 1, -1+hW, 1-hH, 0, 1, 1, -1, 1, 0, 0, 0, -1+hW, 1, 0, 1, 0};
        vaoHelp = glGenVertexArrays(); glBindVertexArray(vaoHelp);
        int vboHelpId = glGenBuffers(); glBindBuffer(GL_ARRAY_BUFFER, vboHelpId); glBufferData(GL_ARRAY_BUFFER, helpV, GL_STATIC_DRAW);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 20, 0); glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 20, 12); glEnableVertexAttribArray(1);

        float size = 0.02f;
        float[] crossV = {-size,0,0,0,0, size,0,0,0,0, 0,-size,0,0,0, 0,size,0,0,0};
        vaoCross = glGenVertexArrays(); glBindVertexArray(vaoCross);
        int vboC = glGenBuffers(); glBindBuffer(GL_ARRAY_BUFFER, vboC); glBufferData(GL_ARRAY_BUFFER, crossV, GL_STATIC_DRAW);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 20, 0); glEnableVertexAttribArray(0);

        // Core Textures
        textureSun = safeLoad("Sonne.png");
        texture = safeLoad("erde.png");
        textureVenus = safeLoad("venus.png");
        textureMerkur = safeLoad("merkur.png");
        textureSaturn = safeLoad("saturn.png");
        textureMars = safeLoad("Mars.png");
        textureJupiter = safeLoad("jupiter.png");
        textureUranus = safeLoad("uranus.png");
        textureNeptun = safeLoad("neptun.png");
        texturePluto = safeLoad("pluto.png");
        textureMoon = safeLoad("Mond.png");
        textureOrbit = safeLoad("eis1.png");
        textureHelp = safeLoad("help.png");
        textureGlow = safeLoad("Sonne.png");

        infoTextures = new Texture[]{
                safeLoad("merkurinfo1.png"), safeLoad("venusinfo1.png"), safeLoad("erdeinfo1.png"),
                safeLoad("marsinfo1.png"), safeLoad("jupiterinfo1.png"), safeLoad("saturninfo1.png"),
                safeLoad("uranusinfo1.png"), safeLoad("neptuninfo1.png"), safeLoad("plutoinfo1.png")
        };

        skyboxTextures = new Texture[] {
                safeLoad("ship.png"), safeLoad("space.png"), safeLoad("space2.jpg"), safeLoad("space5.jpg"), safeLoad("space6.jpg"),
                safeLoad("all1.jpg"), safeLoad("all3.jpg"), safeLoad("space8.jpg"), safeLoad("space10.jpg"),
                safeLoad("space7.jpg"), safeLoad("stars.png"), safeLoad("spaceback.png"), safeLoad("spacey.jpg")
        };

        cockpitTextures = new Texture[] {
                safeLoad("cockpit.png"), safeLoad("cockpit2.png"), safeLoad("cockpit3.png"), safeLoad("cockpit4.png"),
                safeLoad("cockpit9.png"), safeLoad("cockpit6.png"), safeLoad("cockpit7.png"), safeLoad("cockpit8.png"),
                safeLoad("cockpit10.png"), safeLoad("cockpit11.png"), safeLoad("ccokpit5.png")
        };

        glEnable(GL_DEPTH_TEST); glEnable(GL_BLEND); glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
        double[] curX = new double[1], curY = new double[1];
        glfwGetCursorPos(window, curX, curY);
        lastMouseX = curX[0]; lastMouseY = curY[0];

        // Musik starten
        playBackgroundMusic("res/sounds/spacesound.wav");

        sun = new sun();
    }

    @Override
    protected void update() {
        long win = glfwGetCurrentContext();
        if (glfwGetKey(win, GLFW_KEY_ESCAPE) == GLFW_PRESS) glfwSetWindowShouldClose(win, true);

        boolean p = glfwGetKey(win, GLFW_KEY_P) == GLFW_PRESS;
        if (p && !pKeyWasPressed) isPaused = !isPaused; pKeyWasPressed = p;
        if (!isPaused) {
            angle -= 0.005f;
            sun.update();
        }

        boolean c = glfwGetKey(win, GLFW_KEY_C) == GLFW_PRESS;
        if (c && !cKeyWasPressed) currentCockpitIndex = (currentCockpitIndex + 1) % cockpitTextures.length;
        cKeyWasPressed = c;

        boolean space = glfwGetKey(win, GLFW_KEY_SPACE) == GLFW_PRESS;
        if (space && !spaceKeyWasPressed) currentSkyboxIndex = (currentSkyboxIndex + 1) % skyboxTextures.length;
        spaceKeyWasPressed = space;

        double[] curX = new double[1], curY = new double[1];
        glfwGetCursorPos(win, curX, curY);
        shipYaw -= (curX[0] - lastMouseX) * 0.0025f;
        shipPitch -= (curY[0] - lastMouseY) * 0.0025f;
        lastMouseX = curX[0]; lastMouseY = curY[0];
        if (shipPitch > 1.55f) shipPitch = 1.55f; if (shipPitch < -1.55f) shipPitch = -1.55f;

        Vec3 fwd = new Vec3((float)(Math.sin(shipYaw)*Math.cos(shipPitch)), (float)Math.sin(shipPitch), (float)(Math.cos(shipYaw)*Math.cos(shipPitch))).mul(0.3f);
        if (glfwGetKey(win, GLFW_KEY_W) == GLFW_PRESS || glfwGetKey(win, GLFW_KEY_UP) == GLFW_PRESS) shipPos = shipPos.add(fwd);
        if (glfwGetKey(win, GLFW_KEY_S) == GLFW_PRESS || glfwGetKey(win, GLFW_KEY_DOWN) == GLFW_PRESS) shipPos = shipPos.add(fwd.mul(-1f));
    }

    @Override
    protected void render() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        Vec3 camDir = new Vec3((float)(Math.sin(shipYaw)*Math.cos(shipPitch)), (float)Math.sin(shipPitch), (float)(Math.cos(shipYaw)*Math.cos(shipPitch))).normalize();
        Vec3 realCamPos = shipPos.add(camDir.mul(-10f)).add(new Vec3(0, 4f, 0));
        Matrix6 viewProj = new Matrix6(new Matrix6(0.01f, 2000f)).multiply(new Matrix6().lookAt(realCamPos.x, realCamPos.y, realCamPos.z, shipPos.x, shipPos.y, shipPos.z, 0, 1, 0));

        glUseProgram(shader.getId());
        int mvp = glGetUniformLocation(shader.getId(), "uMVP");

        // Skybox
        glDisable(GL_DEPTH_TEST); glDepthMask(false);
        if (skyboxTextures[currentSkyboxIndex] != null) draw(vao, indices.length, skyboxTextures[currentSkyboxIndex], mvp, new Matrix6(viewProj).multiply(new Matrix6().translate(realCamPos.x, realCamPos.y, realCamPos.z).scale(1000f)));
        glDepthMask(true); glEnable(GL_DEPTH_TEST);

        // Orbits & Sun
        draw(vao, indices.length, textureSun, mvp, new Matrix6(viewProj).multiply(new Matrix6().rotateY(angle * 0.2f).scale(5f)));
        sun.render(mvp, viewProj, textureGlow != null ? textureGlow : textureSun);

        float[] orbitDists = {15, 22, 30, 40, 60, 80, 110, 130, 160};
        for(float d : orbitDists) drawOrbit(d, viewProj, mvp);

        // Planeten
        glUseProgram(planetShader.getId());
        int pMvp = glGetUniformLocation(planetShader.getId(), "uMVP"), pMod = glGetUniformLocation(planetShader.getId(), "uModel");
        Vec3[] pos = { getPos(angle*1.6f, 15), getPos(angle*1.2f, 22), getPos(angle, 30), getPos(angle*0.8f, 40), getPos(angle*0.4f, 60), getPos(angle*0.3f, 80), getPos(angle*0.25f, 110), getPos(angle*0.2f, 130), getPos(angle*0.15f, 160) };
        Texture[] texs = { textureMerkur, textureVenus, texture, textureMars, textureJupiter, textureSaturn, textureUranus, textureNeptun, texturePluto };
        float[] scales = { 0.4f, 0.7f, 0.8f, 0.6f, 2.5f, 2.1f, 1.7f, 1.8f, 0.3f };

        for(int i=0; i<9; i++) {
            if(texs[i] != null) drawLit(texs[i], viewProj, pMvp, pMod, new Matrix6().translate(pos[i].x, 0, pos[i].z).scale(scales[i]));
        }
        drawLit(textureMoon, viewProj, pMvp, pMod, new Matrix6().translate(pos[2].x, 0, pos[2].z).rotateY(angle * 3f).translate(2f, 0, 0).scale(0.2f));

        // Saturn Ring
        glUseProgram(shader.getId());
        glBindVertexArray(vaoRing); glBindTexture(GL_TEXTURE_2D, textureSaturn.getId());
        glUniformMatrix4fv(mvp, false, new Matrix6(viewProj).multiply(new Matrix6().translate(pos[5].x, 0, pos[5].z)).getValuesAsArray());
        glDrawArrays(GL_TRIANGLE_STRIP, 0, ringVertexCount);

        // UI
        glDisable(GL_DEPTH_TEST);
        draw(vaoHud, 4, cockpitTextures[currentCockpitIndex], mvp, new Matrix6());
        draw(vaoHelp, 4, textureHelp, mvp, new Matrix6());

        if (isPaused) {
            for(int i=0; i<9; i++) {
                Vec3 shipToP = pos[i].add(shipPos.mul(-1f));
                float distance = shipToP.length();
                if (distance < 15.0f && camDir.dot(shipToP.normalize()) > 0.995f && infoTextures[i] != null) {
                    draw(vaoInfo, 4, infoTextures[i], mvp, new Matrix6()); break;
                }
            }
        }
        glBindVertexArray(vaoCross); glBindTexture(GL_TEXTURE_2D, 0);
        glUniformMatrix4fv(mvp, false, new Matrix6().getValuesAsArray()); glLineWidth(2f); glDrawArrays(GL_LINES, 0, 4);
        glEnable(GL_DEPTH_TEST);
    }

    private Vec3 getPos(float a, float r) { return new Vec3((float)Math.cos(a)*r, 0, (float)Math.sin(a)*r); }
    private void drawLit(Texture t, Matrix6 vp, int ml, int modl, Matrix6 m) {
        glBindVertexArray(vao); glBindTexture(GL_TEXTURE_2D, t.getId());
        glUniformMatrix4fv(modl, false, m.getValuesAsArray());
        glUniformMatrix4fv(ml, false, new Matrix6(vp).multiply(m).getValuesAsArray());
        glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);
    }
    private void draw(int vaoId, int count, Texture tex, int loc, Matrix6 mvp) {
        glBindVertexArray(vaoId); glBindTexture(GL_TEXTURE_2D, tex.getId());
        glUniformMatrix4fv(loc, false, mvp.getValuesAsArray());
        if (vaoId == vao) glDrawElements(GL_TRIANGLES, count, GL_UNSIGNED_INT, 0);
        else glDrawArrays(GL_TRIANGLE_STRIP, 0, count);
    }
    private void drawOrbit(float r, Matrix6 vp, int l) {
        int s = 128; float[] v = new float[s * 5];
        for (int i = 0; i < s; i++) {
            double a = 2 * Math.PI * i / s;
            v[i * 5] = (float) Math.cos(a) * r; v[i * 5 + 2] = (float) Math.sin(a) * r;
            v[i * 5 + 3] = (float) i / s; v[i * 5 + 4] = 0.5f;
        }
        int vo = glGenVertexArrays(); int bo = glGenBuffers();
        glBindVertexArray(vo); glBindBuffer(GL_ARRAY_BUFFER, bo);
        glBufferData(GL_ARRAY_BUFFER, v, GL_STREAM_DRAW);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 20, 0); glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 20, 12); glEnableVertexAttribArray(1);
        glBindTexture(GL_TEXTURE_2D, textureOrbit.getId());
        glLineWidth(2.0f); glUniformMatrix4fv(l, false, vp.getValuesAsArray());
        glDrawArrays(GL_LINE_LOOP, 0, s);
        glDeleteBuffers(bo); glDeleteVertexArrays(vo);
    }
}