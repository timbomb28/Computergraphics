package projekt;

import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_TRIANGLES;
import static org.lwjgl.opengl.GL11.GL_UNSIGNED_INT;

import lenz.opengl.AbstractOpenGLBase;
import lenz.opengl.ShaderProgram;


public class Projekt2 extends AbstractOpenGLBase {

    private ShaderProgram shaderProgram;
    private int vao;
    private float angle = 0f;

    // --- MAIN METHODE ---
    public static void main(String[] args) {
        new Projekt2().start("CG Projekt - Multiple Rotations", 1400, 850);
    }



    private final int[] pyramidIndices = {
            // Basis (unten: 0, 1, 2 und 2, 3, 0)
            0, 1, 2,
            2, 3, 0,

            1, 0, 4, // Hinten links
            2, 1, 4, // Hinten rechts
            3, 2, 4, // Vorne rechts
            0, 3, 4  // Vorne links
    };


    private final int[] pyramid2Indices = {
            // Basis (unten: 0, 1, 2 und 2, 3, 0)
            0, 1, 2,
            2, 3, 0,

            1, 0, 4, // Hinten links
            2, 1, 4, // Hinten rechts
            3, 2, 4, // Vorne rechts
            0, 3, 4  // Vorne links
    };


    private final int[] pyramid3Indices = {
            // Basis (unten: 0, 1, 2 und 2, 3, 0)
            0, 1, 2,
            2, 3, 0,

            1, 0, 4, // Hinten links
            2, 1, 4, // Hinten rechts
            3, 2, 4, // Vorne rechts
            0, 3, 4  // Vorne links
    };

    private final int[] pyramid4Indices = {
            // Basis (unten: 0, 1, 2 und 2, 3, 0)
            0, 1, 2,
            2, 3, 0,

            1, 0, 4, // Hinten links
            2, 1, 4, // Hinten rechts
            3, 2, 4, // Vorne rechts
            0, 3, 4  // Vorne links
    };



    private final int[] cubeIndices = {
            // Vorne
            4, 5, 6, 6, 7, 4,
            // Hinten
            1, 0, 3, 3, 2, 1,
            // Rechts
            5, 1, 2, 2, 6, 5,
            // Links
            0, 4, 7, 7, 3, 0,
            // Oben
            3, 7, 6, 6, 2, 3,
            // Unten
            0, 1, 5, 5, 4, 0
    };


    private final int[] octaIndices = {
            // obere Spitze 16
            13, 18, 16,
            13, 15, 18,
            13, 16, 17,
            13, 17, 15,
            // untere Spitze 14
            14, 18, 15,
            14, 16, 18,
            14, 17, 16,
            14, 15, 17,
    };

    // --- Vertexdaten: Position (x,y,z) und Farbe (r,g,b) ---
    private final float[] vertices = {
            // Pyramide (0-4)
            -0.5f, -0.5f, -0.5f, 1f,0f,0f,   // 0
            0.5f, -0.5f, -0.5f, 0f,1f,0f,    // 1
            0.5f, -0.5f,  0.5f, 0f,0f,1f,    // 2
            -0.5f, -0.5f,  0.5f, 1f,1f,0f,   // 3
            0.0f,  0.5f,  0.0f, 1f,0f,1f,    // 4

            // Würfel (5-12)
            -1f, -1f, -1f, 1f, 0f, 0f,       //5
            1f, -1f, -1f, 0f, 1f, 0f,        //6
            1f,  1f, -1f, 0f, 0f, 1f,        //7
            -1f,  1f, -1f, 1f, 1f, 0f,       //8
            -1f, -1f,  1f, 1f, 0f, 1f,       //9
            1f, -1f,  1f, 0f, 1f, 1f,        // 10
            1f,  1f,  1f, 1f, 1f, 1f,        // 11
            -1f,  1f,  1f, 0f, 0f, 0f,       // 12

            //Oktaeder
            0f, 1f, 0f, 1f,0f,0f,  // 13
            0f,-1f,0f, 0f,1f,0f,   // 14
            -1f,0f,0f,0f,0f,1f,     // 15
            1f,0f,0f,1f,1f,0f,     // 16
            0f,0f,-1f,1f,0f,1f,    // 17
            0f,0f,1f,0f,1f,1f      // 18


    };


    @Override
    protected void init() {
        shaderProgram = new ShaderProgram("projekt");
        glUseProgram(shaderProgram.getId());


        // --- Kombiniertes Index-Array (EBO-Daten) erstellen ---
        int totalIndices = pyramidIndices.length + pyramid2Indices.length + pyramid3Indices.length + pyramid4Indices.length
                + cubeIndices.length + octaIndices.length;
        int[] combinedIndices = new int[totalIndices];

        int offset = 0;

// 1. Pyramide
        System.arraycopy(pyramidIndices, 0, combinedIndices, offset, pyramidIndices.length);
        offset += pyramidIndices.length;

// 2. Pyramide
        System.arraycopy(pyramid2Indices, 0, combinedIndices, offset, pyramid2Indices.length);
        offset += pyramid2Indices.length;

// 3. Pyramide
        System.arraycopy(pyramid3Indices, 0, combinedIndices, offset, pyramid3Indices.length);
        offset += pyramid3Indices.length;

// 4. Pyramide
        System.arraycopy(pyramid4Indices, 0, combinedIndices, offset, pyramid4Indices.length);
        offset += pyramid4Indices.length;

// Nun den Würfel: die Würfel-Indizes müssen um 5 erhöht werden, weil deren Vertices bei Index 5 beginnen
        int cubeStartInCombined = offset;
        int cubeOffset = 5;
        for (int i = 0; i < cubeIndices.length; i++) {
            combinedIndices[cubeStartInCombined + i] = cubeIndices[i] + cubeOffset;
        }
        offset += cubeIndices.length;

// Oktaeder (absolute Indizes in deinen octaIndices passen direkt)
        int octaStartInCombined = offset;
        System.arraycopy(octaIndices, 0, combinedIndices, octaStartInCombined, octaIndices.length);
        offset += octaIndices.length;

        vao = glGenVertexArrays();
        glBindVertexArray(vao);

        int vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);

        int ebo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, combinedIndices, GL_STATIC_DRAW);

        // Attribute Pointer Definition (Position und Farbe)
        int stride = 6 * Float.BYTES;
        glVertexAttribPointer(0, 3, GL_FLOAT, false, stride, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, stride, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);

        // OpenGL Zustände
        //glFrontFace(GL_CW); // CW ist nun konsistent für alle Objekte
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
    }


    @Override
    public void update() {
        angle += 0.005f;

        // Dynamische Farben
        float r = (float)Math.abs(Math.sin(angle));
        float g = (float)Math.abs(Math.sin(angle + Math.PI/3));
        float b = (float)Math.abs(Math.sin(angle + 2*Math.PI/3));

        int colorLoc = glGetUniformLocation(shaderProgram.getId(), "uColorShift");
        glUseProgram(shaderProgram.getId());
        glUniform3f(colorLoc, r, g, b);
    }


    @Override
    protected void render() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        // Allgemeine Matrizen (View/Projection)
        Matrix4 view = new Matrix4().translate(0, 0, -7f);
        Matrix4 projection = new Matrix4(0.1f, 100f);

        int mvpLoc = glGetUniformLocation(shaderProgram.getId(), "uMVP");
        glBindVertexArray(vao);

        long offset = 0L;

        // 1. Pyramide
        Matrix4 modelPyramid = new Matrix4()

                .rotateY(angle * 5f)
                .rotateX(angle * 0.5f)
                .rotateZ(angle * 0.5f)
                .translate(6f, 0f, 0f)
                ;

        Matrix4 mvpPyramid = new Matrix4(modelPyramid).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvpPyramid.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, pyramidIndices.length, GL_UNSIGNED_INT, offset);
        offset += (long)pyramidIndices.length * Integer.BYTES;


        // 1. Pyramide links
        Matrix4 model2Pyramid = new Matrix4()

                .rotateY(-angle * 5f)
                .rotateX(-angle * 0.5f)
                .rotateZ(-angle * 0.5f)
                .translate(-6f, 0f, 0f)
                ;

        Matrix4 mvp2Pyramid = new Matrix4(model2Pyramid).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvp2Pyramid.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, pyramid2Indices.length, GL_UNSIGNED_INT, offset);
        offset += (long)pyramid2Indices.length * Integer.BYTES;

        // 1. Pyramide Unten
        Matrix4 model3Pyramid = new Matrix4()

                .rotateY(angle * 15f)
                //.rotateX(-angle * 0.5f)
                //.rotateZ(-angle * 0.5f)
                .translate(0f, -6f, 0f)
                ;

        Matrix4 mvp3Pyramid = new Matrix4(model3Pyramid).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvp3Pyramid.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, pyramid3Indices.length, GL_UNSIGNED_INT, offset);
        offset += (long)pyramid3Indices.length * Integer.BYTES;


        // 1. Pyramide oben
        Matrix4 model4Pyramid = new Matrix4()

                .rotateY(-angle * 5f)
                .rotateX(angle * 0.5f)
                .rotateZ(angle * 0.5f)
                .translate(0f, 6f, 0f)
                ;

        Matrix4 mvp4Pyramid = new Matrix4(model4Pyramid).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvp4Pyramid.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, pyramid4Indices.length, GL_UNSIGNED_INT, offset);
        offset += (long)pyramid4Indices.length * Integer.BYTES;



        // 2. Würfel
        Matrix4 modelCube = new Matrix4()
                .translate(2.0f, 4f, 0f)
                .rotateX(angle * 1.5f)
                .rotateZ(angle * 0.5f)
                .rotateY(angle * 2.7f)
                .scale(0.5f);

        Matrix4 mvpCube = new Matrix4(modelCube).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvpCube.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, cubeIndices.length, GL_UNSIGNED_INT, offset);
        offset += (long)cubeIndices.length * Integer.BYTES;


        // --- Oktaeder 1 ---
        Matrix4 modelOcta1 = new Matrix4()

                .rotateY(angle * 0.4f)
                .rotateZ(angle * 0.5f)
                .rotateX(angle * 0.5f)
                .translate(0f, 0f, 0f)
                .scale(1.5f);
                //.rotateZ(angle * 0.5f);
        Matrix4 mvpOcta1 = new Matrix4(modelOcta1).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvpOcta1.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, octaIndices.length, GL_UNSIGNED_INT, offset);

// --- Oktaeder 2 rechts unten ---
        Matrix4 modelOcta2 = new Matrix4()
                //.rotateZ(angle * 0.7f)
                .rotateY(angle * 5f)
                .translate(3f, -4f, -2f)

                .scale(1.7f);
        Matrix4 mvpOcta2 = new Matrix4(modelOcta2).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvpOcta2.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, octaIndices.length, GL_UNSIGNED_INT, offset);

// --- Oktaeder 3 links oben---
        Matrix4 modelOcta3 = new Matrix4()

                .rotateY(-angle * 5f)
                //.rotateX(-angle)
                //.rotateZ(angle * 0.3f)
                .translate(-3f, 4f, -2f)
                .scale(1.7f);
        Matrix4 mvpOcta3 = new Matrix4(modelOcta3).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvpOcta3.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, octaIndices.length, GL_UNSIGNED_INT, offset);

// --- Oktaeder 4 rechts oben---
        Matrix4 modelOcta4 = new Matrix4()

                .rotateY(angle * 5f)
                //.rotateX(angle * 0.5f)
                //.rotateZ(-angle)
                .translate(3f, 4f, -2f)
                .scale(1.7f);
        Matrix4 mvpOcta4 = new Matrix4(modelOcta4).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvpOcta4.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, octaIndices.length, GL_UNSIGNED_INT, offset);

// --- Oktaeder 5 links unten ---
        Matrix4 modelOcta5 = new Matrix4()

                .rotateY(-angle * 5f)
                //.rotateX(angle * 1.3f)
                //.rotateZ(angle * 0.4f)
                .translate(-3f, -4f, -2f)
                .scale(1.7f);
        Matrix4 mvpOcta5 = new Matrix4(modelOcta5).multiply(view).multiply(projection);
        glUniformMatrix4fv(mvpLoc, false, mvpOcta5.getValuesAsArray());
        glDrawElements(GL_TRIANGLES, octaIndices.length, GL_UNSIGNED_INT, offset);


    }
}