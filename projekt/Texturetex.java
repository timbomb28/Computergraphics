package projekt;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

import lenz.opengl.AbstractOpenGLBase;
import lenz.opengl.Texture;
import lenz.opengl.ShaderProgram;

public class Texturetex extends AbstractOpenGLBase {

    private ShaderProgram shader;
    private int vao;
    private int vbo;
    private int ebo;
    private float angle = 0f;
    private Texture[] textures;

    // Position (x,y,z), UV (u,v)
    float[] vertices = {
            // Vorderseite
            -1, -1,  1,  0, 0, 0,
            1, -1,  1,  1, 0, 0,
            1,  1,  1,  1, 1, 0,
            -1,  1,  1,  0, 1, 0,
            // Rückseite
            -1, -1, -1,  1, 0, 1,
            1, -1, -1,  0, 0, 1,
            1,  1, -1,  0, 1, 1,
            -1,  1, -1,  1, 1, 1,
            // Rechts
            1, -1,  1,  0, 0, 2,
            1, -1, -1,  1, 0, 2,
            1,  1, -1,  1, 1, 2,
            1,  1,  1,  0, 1, 2,
            // Links
            -1, -1, -1,  0, 0, 3,
            -1, -1,  1,  1, 0, 3,
            -1,  1,  1,  1, 1, 3,
            -1,  1, -1,  0, 1, 3,
            // Oben
            -1,  1,  1,  0, 0, 4,
            1,  1,  1,  1, 0, 4,
            1,  1, -1,  1, 1, 4,
            -1,  1, -1,  0, 1, 4,
            // Unten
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
        new Texturetex().start("Texturwürfel", 1200, 900);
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
        textures[0] = new Texture("eis1.png", 2);
        textures[1] = new Texture("stein.png", 5);
        textures[2] = new Texture("fire2.png", 9);
        textures[3] = new Texture("sand.png", 10);
        textures[4] = new Texture("water1.png", 20);
        textures[5] = new Texture("dschungel.png", 100);


        for (int i = 0; i < 6; i++) {
            glActiveTexture(GL_TEXTURE0 + i);
            glBindTexture(GL_TEXTURE_2D, textures[i].getId());

            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

            glGenerateMipmap(GL_TEXTURE_2D);

            glUniform1i(glGetUniformLocation(shader.getId(), "uTextures[" + i + "]"), i);
        }

        glEnable(GL_DEPTH_TEST);

    }

    @Override
    protected void update() {
        angle += 0.01f;
    }



    @Override
    protected void render() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        Matrix4 model = new Matrix4()
                .rotateY(angle)
                .rotateX(angle * 0.7f)
                .scale(2f);
        Matrix4 view = new Matrix4().translate(0, 0, -8f);
        Matrix4 proj = new Matrix4(0.1f, 100f);

        Matrix4 mvp = new Matrix4(model).multiply(view).multiply(proj);

        int mvpLoc = glGetUniformLocation(shader.getId(), "uMVP");
        glUseProgram(shader.getId());
        glUniformMatrix4fv(mvpLoc, false, mvp.getValuesAsArray());

        glBindVertexArray(vao);

        glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);
    }
}

