package a2;

import static org.lwjgl.opengl.GL30.*;

import lenz.opengl.AbstractOpenGLBase;
import lenz.opengl.ShaderProgram;



public class Aufgabe2 extends AbstractOpenGLBase {

	private float angle = 0.0f; // Winkel für die Rotation des ersten Dreiecks

	public static void main(String[] args) {
		new Aufgabe2().start("CG Aufgabe 2", 700, 700);
	}

	@Override
	protected void init() {
		// folgende Zeile laed automatisch "aufgabe2_v.glsl" (vertex) und "aufgabe2_f.glsl" (fragment)
		ShaderProgram shaderProgram = new ShaderProgram("aufgabe2");
		glUseProgram(shaderProgram.getId());




		// Koordinaten, VAO, VBO, ... hier anlegen und im Grafikspeicher ablegen
		float [] dreiecke = new float[]{
				0.5f, 0.25f, -0.5f, 0.5f, -0.25f, -0.5f, // Dreieck 1
				0f, 1f, 1f, 1f, 1f, 0f, // Dreieck 2
				1f, 0f, 1f, -1f, 0f, -1f, //Dreieck 5
				0f, -1f, -1f, -1f, -1f, 0f,// Dreieck 3
				-1f, 0f, -1f, 1f, 0f, 1f, // Dreieck 4

				-1f, 0.1f, -1f, -0.1f, -0.8f, 0f,
				1f, 0.1f, 1f, -0.1f, 0.8f, 0f,
				0.1f, 1f, -0.1f, 1f, 0f, 0.8f,
				0.1f, -1f, -0.1f, -1f, 0f, -0.8f,

        };


		float[] farbe = new float[]{

				1.0f, 0.0f, 0.0f, //Dreieck 1
				0.0f, 1.0f, 0.0f,
				0.0f, 0.0f, 1.0f,

				1.0f, 1.0f, 0.0f, //Gelb
				0f, 0f, 1f, //Türkis
				1.0f, 0.0f, 1.0f, //Rosa

				1.0f, 0.0f, 1.0f,
				0f, 1f, 0f,
				1.0f, 0.5f, 0.0f,

				1.0f, 0.5f, 0.0f,
				0f, 0.0f, 0.0f,
				0.2f, 0.8f, 0.3f,

				0.2f, 0.8f, 0.3f,
				1f, 0f, 0f,
				1.0f, 1.0f, 0.0f, //Dreieck 2

				1.0f, 0.0f, 0.0f, //Dreieck 1
				0.0f, 1.0f, 0.0f,
				0.0f, 0.0f, 1.0f,

				1.0f, 0.0f, 0.0f, //Dreieck 1
				0.0f, 1.0f, 0.0f,
				0.0f, 0.0f, 1.0f,

				1.0f, 0.0f, 0.0f, //Dreieck 1
				0.0f, 1.0f, 0.0f,
				0.0f, 0.0f, 1.0f,

				1.0f, 0.0f, 0.0f, //Dreieck 1
				0.0f, 1.0f, 0.0f,
				0.0f, 0.0f, 1.0f,

		};

		int vaold = glGenVertexArrays();
		glBindVertexArray(vaold);



		int vboPos = glGenBuffers();
		glBindBuffer(GL_ARRAY_BUFFER, vboPos);
		glBufferData(GL_ARRAY_BUFFER, dreiecke, GL_STATIC_DRAW);
		glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, 0);
		glEnableVertexAttribArray(0);

		int vboFarbe = glGenBuffers();
		glBindBuffer(GL_ARRAY_BUFFER, vboFarbe);
		glBufferData(GL_ARRAY_BUFFER, farbe, GL_STATIC_DRAW);
		glVertexAttribPointer(1, 3, GL_FLOAT, false, 0, 0);
		glEnableVertexAttribArray(1);
	}

	@Override
	public void update() {
		angle += 0.01f; // pro Frame etwas hochzählen
		if(angle > 2*Math.PI) angle -= 2*Math.PI; // auf 0 zurücksetzen nach Vollkreis
	}


	@Override
	protected void render() {
		glClear(GL_COLOR_BUFFER_BIT); // Zeichenflaeche leeren

		// hier vorher erzeugte VAOs zeichnen


		glDrawArrays(GL_TRIANGLES, 0, 27);



	}
}
