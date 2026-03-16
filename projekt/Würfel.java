package projekt;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

import lenz.opengl.AbstractOpenGLBase;
import lenz.opengl.Texture;
import lenz.opengl.ShaderProgram;

public class Würfel extends AbstractOpenGLBase {

    private ShaderProgram shader;
    private int vao;
    private int vbo;
    private int ebo;
    private float angleX = 0f;
    private float angleY = 0f;
    private Texture[] textures;
    private float cameraZ = -8f; // zoom distance

    // Position (x,y,z), UV (u,v), faceIndex
    float[] vertices = {
            // Vorderseite (Face 0): schach.png, UV 0-8 (Oversampling)
            -1, -1,  1,  0, 0, 0,
             1, -1,  1,  8, 0, 0,
             1,  1,  1,  8, 8, 0,
            -1,  1,  1,  0, 8, 0,
            // Rückseite (Face 1): schachlow.png, UV 0-1 (Undersampling)
            -1, -1, -1,  0, 0, 1,
             1, -1, -1,  1, 0, 1,
             1,  1, -1,  1, 1, 1,
            -1,  1, -1,  0, 1, 1,
            // Rechts (Face 2): linie.png, UV 0-1
             1, -1,  1,  0, 0, 2,
             1, -1, -1,  1, 0, 2,
             1,  1, -1,  1, 1, 2,
             1,  1,  1,  0, 1, 2,
            // Links (Face 3): bunt.png, UV 0-1
            -1, -1, -1,  0, 0, 3,
            -1, -1,  1,  1, 0, 3,
            -1,  1,  1,  1, 1, 3,
            -1,  1, -1,  0, 1, 3,
            // Oben (Face 4): bunt.png, UV 0-1
            -1,  1,  1,  0, 0, 4,
             1,  1,  1,  1, 0, 4,
             1,  1, -1,  1, 1, 4,
            -1,  1, -1,  0, 1, 4,
            // Unten (Face 5): cloud.png, UV 0-1
            -1, -1, -1,  0, 0, 5,
             1, -1, -1,  1, 0, 5,
             1, -1,  1,  1, 1, 5,
            -1, -1,  1,  0, 1, 5,
    };

    int[] indices = {
            0, 1, 2, 2, 3, 0,       // Vorderseite
            4, 5, 6, 6, 7, 4,       // Rückseite
            8, 9,10,10,11, 8,       // Rechts
            12,13,14,14,15,12,      // Links
            16,17,18,18,19,16,      // Oben
            20,21,22,22,23,20       // Unten
    };

    public static void main(String[] args) {
        new Würfel().start("Texturwürfel", 1200, 900);
    }

    @Override
    protected void init() {
        shader = new ShaderProgram("texture"); // Lädt texture_v.glsl und texture_f.glsl
        glUseProgram(shader.getId());

        vao = glGenVertexArrays();
        glBindVertexArray(vao);

        vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);

        ebo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);

        int stride = 6 * Float.BYTES;
        glVertexAttribPointer(0, 3, GL_FLOAT, false, stride, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, stride, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(2, 1, GL_FLOAT, false, stride, 5 * Float.BYTES);
        glEnableVertexAttribArray(2);



        // Texturen laden und binden
        textures = new Texture[6];
        textures[0] = new Texture("schach.png", 2);
        textures[1] = new Texture("schachlow.png", 5);
        textures[2] = new Texture("linie.png", 9);
        textures[3] = new Texture("bunt.png", 10);
        textures[4] = new Texture("bunt.png", 20);
        textures[5] = new Texture("cloud.png", 100);


        for (int i = 0; i < 6; i++) {
            glActiveTexture(GL_TEXTURE0 + i);
            glBindTexture(GL_TEXTURE_2D, textures[i].getId());

            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);

            // Filtereinstellungen je Face:
            if (i == 0) {
                // Face 0: schach.png, Oversampling demonstrieren (GL_NEAREST)
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            } else if (i == 1) {
                // Face 1: schachlow.png, Undersampling demonstrieren (GL_LINEAR)
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            } else if (i == 2) {
                // Face 2: linie.png, Pixel-Art Vergleich (GL_NEAREST oder GL_LINEAR)
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            } else if (i == 3) {
                // Face 3: bunt.png, harte Pixelkanten (GL_NEAREST)
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            } else if (i == 4) {
                // Face 4: bunt.png, weich/Mipmap (GL_LINEAR_MIPMAP_LINEAR)
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            } else {
                // Face 5: cloud.png, Mipmap-Effekte zeigen
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            }

            glGenerateMipmap(GL_TEXTURE_2D);

            glUniform1i(glGetUniformLocation(shader.getId(), "uTextures[" + i + "]"), i);
        }

        glEnable(GL_DEPTH_TEST);

    }

    @Override
    protected void update() {
        long window = glfwGetCurrentContext();
        if (glfwGetKey(window, GLFW_KEY_UP) == GLFW_PRESS) {
            angleX -= 0.02f;
        }
        if (glfwGetKey(window, GLFW_KEY_DOWN) == GLFW_PRESS) {
            angleX += 0.02f;
        }
        if (glfwGetKey(window, GLFW_KEY_LEFT) == GLFW_PRESS) {
            angleY -= 0.02f;
        }
        if (glfwGetKey(window, GLFW_KEY_RIGHT) == GLFW_PRESS) {
            angleY += 0.02f;
        }
        if (glfwGetKey(window, GLFW_KEY_W) == GLFW_PRESS) {
            cameraZ += 0.1f; // zoom in
        }
        if (glfwGetKey(window, GLFW_KEY_S) == GLFW_PRESS) {
            cameraZ -= 0.1f; // zoom out
        }
    }



    @Override
    protected void render() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        Matrix4 model = new Matrix4()
                .rotateY(angleY)
                .rotateX(angleX)
                .scale(2f);
        Matrix4 view = new Matrix4().translate(0, 0, cameraZ);
        Matrix4 proj = new Matrix4(0.1f, 100f);

        Matrix4 mvp = new Matrix4(model).multiply(view).multiply(proj);

        int mvpLoc = glGetUniformLocation(shader.getId(), "uMVP");
        glUseProgram(shader.getId());
        glUniformMatrix4fv(mvpLoc, false, mvp.getValuesAsArray());

        glBindVertexArray(vao);

        glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);
    }
}
