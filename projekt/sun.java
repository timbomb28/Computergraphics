package projekt;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import java.util.Random;

public class sun {
    private int vao, vbo;
    private final int particleCount = 2000; // Mehr Partikel für feineren Look
    private Particle[] particles;
    private Random rand = new Random();
    private long lastSpawnTime;

    private static class Particle {
        float x, y, z;
        float vx, vy, vz;
        float life;
        float size;
        boolean active = false; // Neu: Partikel kann inaktiv sein

        Particle(Random r) {
            reset(r);
            active = false; // Am Anfang alle inaktiv
        }

        void reset(Random r) {
            float theta = (float) (r.nextFloat() * 2 * Math.PI);
            float phi = (float) (Math.acos(2 * r.nextFloat() - 1));
            float radius = 2.0f;

            x = (float) (radius * Math.sin(phi) * Math.cos(theta));
            y = (float) (radius * Math.cos(phi));
            z = (float) (radius * Math.sin(phi) * Math.sin(theta));

            float speed = 0.01f + r.nextFloat() * 0.02f;
            vx = (x / radius) * speed;
            vy = (y / radius) * speed;
            vz = (z / radius) * speed;

            life = 1.0f;
            size = 0.2f + r.nextFloat() * 0.5f; // Deutlich kleinere Partikel
            active = true;
        }

        void update(Random r) {
            if (!active) return;
            x += vx; y += vy; z += vz;
            life -= 0.005f; // Langsameres Sterben für längere Schweife
            if (life <= 0) reset(r);
        }
    }

    public sun() {
        particles = new Particle[particleCount];
        for (int i = 0; i < particleCount; i++) particles[i] = new Particle(rand);
        lastSpawnTime = System.currentTimeMillis();

        float[] quad = { -1f, -1f, 0f, 0f, 1f, 1f, -1f, 0f, 1f, 1f, -1f, 1f, 0f, 0f, 0f, 1f, 1f, 0f, 1f, 0f };
        vao = glGenVertexArrays();
        vbo = glGenBuffers();
        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, quad, GL_STATIC_DRAW);
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 20, 0); glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 20, 12); glEnableVertexAttribArray(1);
    }

    public void update() {
        long currentTime = System.currentTimeMillis();

        // Alle 100ms (0.1 sek) aktivieren wir 10 neue Partikel, falls noch inaktive da sind
        if (currentTime - lastSpawnTime > 1) {
            int activated = 0;
            for (Particle p : particles) {
                if (!p.active) {
                    p.active = true;
                    activated++;
                }
                if (activated >= 10) break; // Gruppe von 10
            }
            lastSpawnTime = currentTime;
        }

        for (Particle p : particles) p.update(rand);
    }

    public void render(int mvpLocation, Matrix6 viewProj, lenz.opengl.Texture particleTex) {
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE);
        glDepthMask(false);
        glBindVertexArray(vao);
        glBindTexture(GL_TEXTURE_2D, particleTex.getId());

        for (Particle p : particles) {
            if (!p.active) continue;
            // Kleinerer Scale-Faktor direkt hier eingebaut
            Matrix6 model = new Matrix6().translate(p.x, p.y, p.z).scale(p.size * p.life);
            Matrix6 mvp = new Matrix6(viewProj).multiply(model);
            glUniformMatrix4fv(mvpLocation, false, mvp.getValuesAsArray());
            glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
        }
        glDepthMask(true);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
    }
}