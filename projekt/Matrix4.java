package projekt;

import java.util.Arrays;

public class Matrix4 {

    private final float[] matrix = new float[16];

    // Konstruktor: Identitätsmatrix
    public Matrix4() {
        Arrays.fill(matrix, 0f);
        matrix[0] = 1f;
        matrix[5] = 1f;
        matrix[10] = 1f;
        matrix[15] = 1f;
    }

    // Konstruktor: Kopie
    public Matrix4(Matrix4 copy) {
        System.arraycopy(copy.matrix, 0, this.matrix, 0, 16);
    }

    // Konstruktor: Perspektivprojektion, dynamischer FOV abhängig von near/far
    public Matrix4(float near, float far) {
        if (near <= 0f || far <= 0f || near == far) {
            throw new IllegalArgumentException("near und far müssen größer 0 und unterschiedlich sein");
        }

        // Dynamischer FOV: kleiner Winkel bei Nähe, größer bei weiter Entfernung
        float distance = far - near;
        float fov = (float) Math.toRadians(Math.min(30f + distance * 10f, 100f));
        float aspect = 1.0f;
        float f = 1.0f / (float) Math.tan(fov / 2.0f);

        Arrays.fill(matrix, 0f);
        matrix[0] = f / aspect;                     // m00
        matrix[5] = f;                              // m11
        matrix[10] = (far + near) / (near - far);  // m22
        matrix[11] = -1f;                           // m23
        matrix[14] = (2f * far * near) / (near - far); // m32
        matrix[15] = 0f;
    }

    // Matrixmultiplikation: this = other * this
    public Matrix4 multiply(Matrix4 other) {
        float[] a = other.matrix;
        float[] b = this.matrix;
        float[] r = new float[16];

        for (int col = 0; col < 4; col++) {
            for (int row = 0; row < 4; row++) {
                float sum = 0f;
                for (int k = 0; k < 4; k++) {
                    sum += a[k * 4 + row] * b[col * 4 + k];
                }
                r[col * 4 + row] = sum;
            }
        }

        System.arraycopy(r, 0, this.matrix, 0, 16);
        return this;
    }

    // Translation hinzufügen
    public Matrix4 translate(float x, float y, float z) {
        Matrix4 t = new Matrix4();
        t.matrix[12] = x;
        t.matrix[13] = y;
        t.matrix[14] = z;
        multiply(t);
        return this;
    }

    // Gleichmäßige Skalierung
    public Matrix4 scale(float uniformFactor) {
        scale(uniformFactor, uniformFactor, uniformFactor);
        return this;
    }


    // Ungleichmäßige Skalierung
    public Matrix4 scale(float sx, float sy, float sz) {
        Matrix4 s = new Matrix4();
        s.matrix[0] = sx;
        s.matrix[5] = sy;
        s.matrix[10] = sz;
        multiply(s);
        return this;
    }

    // Rotation um X-Achse
    public Matrix4 rotateX(float angle) {
        Matrix4 r = new Matrix4();
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        r.matrix[5] = c;
        r.matrix[9] = -s;
        r.matrix[6] = s;
        r.matrix[10] = c;
        multiply(r);
        return this;
    }

    // Rotation um Y-Achse
    public Matrix4 rotateY(float angle) {
        Matrix4 r = new Matrix4();
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        r.matrix[0] = c;
        r.matrix[8] = s;
        r.matrix[2] = -s;
        r.matrix[10] = c;
        multiply(r);
        return this;
    }

    // Rotation um Z-Achse
    public Matrix4 rotateZ(float angle) {
        Matrix4 r = new Matrix4();
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        r.matrix[0] = c;
        r.matrix[4] = -s;
        r.matrix[1] = s;
        r.matrix[5] = c;
        multiply(r);
        return this;
    }

    // Matrix als float-Array ausgeben (spaltenweise)
    public float[] getValuesAsArray() {
        float[] copy = new float[16];
        System.arraycopy(matrix, 0, copy, 0, 16);
        return copy;
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < 4; r++) {
            sb.append(String.format("[%.3f %.3f %.3f %.3f]\n",
                    matrix[0 + r], matrix[4 + r], matrix[8 + r], matrix[12 + r]));
        }
        return sb.toString();
    }

    // Build a view matrix looking from eye towards target with the given up vector.
    // This writes the matrix in column-major order compatible with OpenGL.
    public Matrix4 lookAt(float eyeX, float eyeY, float eyeZ,
                          float targetX, float targetY, float targetZ,
                          float upX, float upY, float upZ) {
        // z axis = normalize(eye - target)
        float zx = eyeX - targetX;
        float zy = eyeY - targetY;
        float zz = eyeZ - targetZ;
        float zlen = (float)Math.sqrt(zx*zx + zy*zy + zz*zz);
        if (zlen == 0f) { zz = 1f; zlen = 1f; }
        zx /= zlen; zy /= zlen; zz /= zlen;

        // x axis = normalize(cross(up, z))
        float xx = upY * zz - upZ * zy;
        float xy = upZ * zx - upX * zz;
        float xz = upX * zy - upY * zx;
        float xlen = (float)Math.sqrt(xx*xx + xy*xy + xz*xz);
        if (xlen == 0f) { xx = 1f; xlen = 1f; }
        xx /= xlen; xy /= xlen; xz /= xlen;

        // y axis = cross(z, x)
        float yx = zy * xz - zz * xy;
        float yy = zz * xx - zx * xz;
        float yz = zx * xy - zy * xx;

        // fill matrix column-major
        Arrays.fill(matrix, 0f);
        matrix[0] = xx; matrix[4] = xy; matrix[8]  = xz; matrix[12] = -(xx*eyeX + xy*eyeY + xz*eyeZ);
        matrix[1] = yx; matrix[5] = yy; matrix[9]  = yz; matrix[13] = -(yx*eyeX + yy*eyeY + yz*eyeZ);
        matrix[2] = zx; matrix[6] = zy; matrix[10] = zz; matrix[14] = -(zx*eyeX + zy*eyeY + zz*eyeZ);
        matrix[3] = 0f; matrix[7] = 0f; matrix[11] = 0f; matrix[15] = 1f;
        return this;
    }
}
