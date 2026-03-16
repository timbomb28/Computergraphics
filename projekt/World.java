package projekt;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

import java.util.List;
import java.util.ArrayList;


import lenz.opengl.AbstractOpenGLBase;
import lenz.opengl.Texture;
import lenz.opengl.ShaderProgram;

public class World extends AbstractOpenGLBase {

    private ShaderProgram shader;
    private int vao, vbo, ebo;
    private float angle = 0f;
    private Texture texture;
    private Texture textureMoon;


    private static final int LAT_SEGMENTS = 32;
    private static final int LON_SEGMENTS = 32;
    private float[] vertices;
    private int[] indices;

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
        new World().start("Texturkugel", 1200, 900);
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


        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, texture.getId());
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glGenerateMipmap(GL_TEXTURE_2D);
        glUniform1i(glGetUniformLocation(shader.getId(), "uTextures[0]"), 0);

        glEnable(GL_DEPTH_TEST);
    }

    @Override
    protected void update() {
        angle += 0.01f;
    }

    @Override
    protected void render() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        Matrix4 modelEarth = new Matrix4()
                .rotateY(angle)
                //.rotateX(angle * 0.7f)
                .scale(2f);


        Matrix4 modelMoon = new Matrix4()
                .translate(3, 5, 8)
                .rotateY(-angle)
                .rotateX(angle * 0.2f)
                .rotateZ(angle * 0.3f)
                .scale(0.3f); // kleiner




        Matrix4 view = new Matrix4().translate(0, 0, -8f);
        Matrix4 proj = new Matrix4(0.1f, 100f);

        int mvpLoc = glGetUniformLocation(shader.getId(), "uMVP");
        glUseProgram(shader.getId());
        glBindVertexArray(vao);


        Matrix4 mvpEarth = new Matrix4(modelEarth).multiply(view).multiply(proj);
        Matrix4 mvpMoon = new Matrix4(modelMoon).multiply(view).multiply(proj);


        // Erde zeichnen
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, texture.getId());
        glUniformMatrix4fv(mvpLoc, false, mvpEarth.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);

// Mond zeichnen
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, textureMoon.getId());
        glUniformMatrix4fv(mvpLoc, false, mvpMoon.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);




        glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);
    }
}
