package projekt;

import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL20.*;

import lenz.opengl.AbstractOpenGLBase;
import lenz.opengl.ShaderProgram;

public class Projekt extends AbstractOpenGLBase {

    private ShaderProgram gouraudProgram;
    private ShaderProgram phongProgram;
    private int vao;
    private float angle = 0f;

    // Transformationen/Uniforms, werden in update() gesetzt
    private Matrix4 modelLeft, modelRight, view, projection;
    private float colorR, colorG, colorB;
    private int indexCount;

    public static void main(String[] args) {
        new Projekt().start("CG Projekt", 700, 700);
    }

    @Override
    protected void init() {
        // Lade beide Shader-Programme
        gouraudProgram = new ShaderProgram("gouraud");
        phongProgram = new ShaderProgram("phong");

        // --- Vertexdaten Pyramide: Position + RGB Farbe ---

        float[] vertices = {
                // x, y, z, r, g, b

                // Pyramide (5 Vertices)
                -0.5f, -0.5f, -0.5f, 1f,0f,0f,   // 0 Basis links hinten, rot
                0.5f, -0.5f, -0.5f, 0f,1f,0f,   // 1 Basis rechts hinten, grün
                0.5f, -0.5f,  0.5f, 0f,0f,1f,   // 2 Basis rechts vorne, blau
                -0.5f, -0.5f,  0.5f, 1f,1f,0f,   // 3 Basis links vorne, gelb
                0.0f,  0.5f,  0.0f, 1f,0f,1f,   // 4 Spitze, magenta
        };

        int[] indices = {
                // Pyramide (6 Dreiecke)
                1, 0, 2,
                2, 0, 3,
                0, 1, 4,
                1, 2, 4,
                2, 3, 4,
                3, 0, 4,
        };

        indexCount = indices.length;

        // Berechne Normalen automatisch (pro Vertex) durch Flächennormalen aufsummieren
        int vertexCount = vertices.length / 6;
        float[] normals = new float[vertexCount * 3];
        // initialisiere mit 0
        for (int i = 0; i < normals.length; i++) normals[i] = 0f;


        // Schleife über Dreiecke
        for (int i = 0; i < indices.length; i += 3) {
            int i0 = indices[i + 0];
            int i1 = indices[i + 1];
            int i2 = indices[i + 2];

            float v0x = vertices[i0*6 + 0];
            float v0y = vertices[i0*6 + 1];
            float v0z = vertices[i0*6 + 2];

            float v1x = vertices[i1*6 + 0];
            float v1y = vertices[i1*6 + 1];
            float v1z = vertices[i1*6 + 2];

            float v2x = vertices[i2*6 + 0];
            float v2y = vertices[i2*6 + 1];
            float v2z = vertices[i2*6 + 2];

            // Kanten
            float e1x = v1x - v0x;
            float e1y = v1y - v0y;
            float e1z = v1z - v0z;

            float e2x = v2x - v0x;
            float e2y = v2y - v0y;
            float e2z = v2z - v0z;

            // Flächennormale = cross(e1, e2)
            float nx = e1y * e2z - e1z * e2y;
            float ny = e1z * e2x - e1x * e2z;
            float nz = e1x * e2y - e1y * e2x;

            // addiere zu den drei Ecknormalen
            normals[i0*3 + 0] += nx; normals[i0*3 + 1] += ny; normals[i0*3 + 2] += nz;
            normals[i1*3 + 0] += nx; normals[i1*3 + 1] += ny; normals[i1*3 + 2] += nz;
            normals[i2*3 + 0] += nx; normals[i2*3 + 1] += ny; normals[i2*3 + 2] += nz;
        }

        // Normalisiere die aufsummierten Normalen
        for (int i = 0; i < vertexCount; i++) {
            float nx = normals[i*3 + 0];
            float ny = normals[i*3 + 1];
            float nz = normals[i*3 + 2];
            float len = (float)Math.sqrt(nx*nx + ny*ny + nz*nz);
            if (len == 0f) len = 1f;
            normals[i*3 + 0] = nx / len;
            normals[i*3 + 1] = ny / len;
            normals[i*3 + 2] = nz / len;
        }

        // --- OpenGL Upload ---
        vao = glGenVertexArrays();
        glBindVertexArray(vao);

        int vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);

        int ebo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);

        // Position Attribute (location = 0)
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 6 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);
        // Color Attribute (location = 1)
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 6 * Float.BYTES, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);

        // Normalen als separates VBO (location = 2)
        int normalVbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, normalVbo);
        glBufferData(GL_ARRAY_BUFFER, normals, GL_STATIC_DRAW);
        glVertexAttribPointer(2, 3, GL_FLOAT, false, 3 * Float.BYTES, 0);
        glEnableVertexAttribArray(2);

        glFrontFace(GL_CW);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);

    }

    @Override
    public void update() {
        angle += 0.02f;

        // dynamische Farben
        colorR = (float)Math.abs(Math.sin(angle));
        colorG = (float)Math.abs(Math.sin(angle + Math.PI/3));
        colorB = (float)Math.abs(Math.sin(angle + 2*Math.PI/3));

        // Transformationen: Modell links und rechts
        Matrix4 baseRotation = new Matrix4()
                //.rotateX(angle * 0.5f)
                .rotateY(angle);

        modelLeft = new Matrix4(baseRotation).translate(-1.5f, 0f, 0f);
        modelRight = new Matrix4(baseRotation).translate(1.5f, 0f, 0f);

        view = new Matrix4().translate(0f, 0f, -3f);
        projection = new Matrix4(0.1f, 100f);
    }


    @Override

    protected void render() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        glBindVertexArray(vao);


        // --- Draw Gouraud (links) ---
        glUseProgram(gouraudProgram.getId());
        int locModel = glGetUniformLocation(gouraudProgram.getId(), "uModel");
        int locView = glGetUniformLocation(gouraudProgram.getId(), "uView");
        int locProj = glGetUniformLocation(gouraudProgram.getId(), "uProjection");
        int locLight = glGetUniformLocation(gouraudProgram.getId(), "uLightPos");
        int locViewPos = glGetUniformLocation(gouraudProgram.getId(), "uViewPos");
        int locColorShift = glGetUniformLocation(gouraudProgram.getId(), "uColorShift");


        glUniformMatrix4fv(locModel, false, modelLeft.getValuesAsArray());
        glUniformMatrix4fv(locView, false, view.getValuesAsArray());
        glUniformMatrix4fv(locProj, false, projection.getValuesAsArray());
        glUniform3f(locLight, -4f, 2f, 0f);
        glUniform3f(locViewPos, 0f, 0f, 6f);
        glUniform3f(locColorShift, colorR, colorG, colorB);

        glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0);



        // --- Draw Phong (rechts) ---
        glUseProgram(phongProgram.getId());
        locModel = glGetUniformLocation(phongProgram.getId(), "uModel");
        locView = glGetUniformLocation(phongProgram.getId(), "uView");
        locProj = glGetUniformLocation(phongProgram.getId(), "uProjection");
        locLight = glGetUniformLocation(phongProgram.getId(), "uLightPos");
        locViewPos = glGetUniformLocation(phongProgram.getId(), "uViewPos");
        locColorShift = glGetUniformLocation(phongProgram.getId(), "uColorShift");


        glUniformMatrix4fv(locModel, false, modelRight.getValuesAsArray());
        glUniformMatrix4fv(locView, false, view.getValuesAsArray());
        glUniformMatrix4fv(locProj, false, projection.getValuesAsArray());
        glUniform3f(locLight, 4f, 2f, 0f);
        glUniform3f(locViewPos, 0f, 0f, 3f);
        glUniform3f(locColorShift, colorR, colorG, colorB);

        glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0);
    }


}
