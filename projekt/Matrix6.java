package projekt;

import java.util.Arrays;

public class Matrix6 {
    private final float[] matrix = new float[16];

    public Matrix6() {
        Arrays.fill(matrix, 0f);
        matrix[0] = 1f;
        matrix[5] = 1f;
        matrix[10] = 1f;
        matrix[15] = 1f;
    }

    public Matrix6(Matrix6 copy) {
        System.arraycopy(copy.matrix, 0, this.matrix, 0, 16);
    }

    public Matrix6(Matrix4 copy) {
        float[] values = copy.getValuesAsArray();
        System.arraycopy(values, 0, this.matrix, 0, 16);
    }

    public Matrix6(float near, float far) {
        float distance = far - near;
        float fov = (float) Math.toRadians(Math.min(30f + distance * 10f, 100f));
        float aspect = 1.0f;
        float f = 1.0f / (float) Math.tan(fov / 2.0f);

        Arrays.fill(matrix, 0f);
        matrix[0] = f / aspect;
        matrix[5] = f;
        matrix[10] = (far + near) / (near - far);
        matrix[11] = -1f;
        matrix[14] = (2f * far * near) / (near - far);
        matrix[15] = 0f;
    }

    // Post-Multiplikation: Result = This * Other
    public Matrix6 multiply(Matrix6 other) {
        float[] a = this.matrix;
        float[] b = other.matrix;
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

    public Matrix6 translate(float x, float y, float z) {
        Matrix6 t = new Matrix6();
        t.matrix[12] = x;
        t.matrix[13] = y;
        t.matrix[14] = z;
        return multiply(t);
    }

    public Matrix6 scale(float s) {
        Matrix6 sM = new Matrix6();
        sM.matrix[0] = s;
        sM.matrix[5] = s;
        sM.matrix[10] = s;
        return multiply(sM);
    }

    public Matrix6 rotateY(float angle) {
        Matrix6 r = new Matrix6();
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        r.matrix[0] = c;
        r.matrix[8] = s;
        r.matrix[2] = -s;
        r.matrix[10] = c;
        return multiply(r);
    }

    public float[] getValuesAsArray() {
        return matrix;
    }

    public Matrix6 lookAt(float eyeX, float eyeY, float eyeZ, float targetX, float targetY, float targetZ, float upX, float upY, float upZ) {
        float zx = eyeX - targetX; float zy = eyeY - targetY; float zz = eyeZ - targetZ;
        float zlen = (float)Math.sqrt(zx*zx + zy*zy + zz*zz);
        if (zlen != 0) { zx /= zlen; zy /= zlen; zz /= zlen; }

        float xx = upY * zz - upZ * zy; float xy = upZ * zx - upX * zz; float xz = upX * zy - upY * zx;
        float xlen = (float)Math.sqrt(xx*xx + xy*xy + xz*xz);
        if (xlen != 0) { xx /= xlen; xy /= xlen; xz /= xlen; }

        float yx = zy * xz - zz * xy; float yy = zz * xx - zx * xz; float yz = zx * xy - zy * xx;

        Arrays.fill(matrix, 0f);
        matrix[0] = xx; matrix[4] = xy; matrix[8]  = xz; matrix[12] = -(xx*eyeX + xy*eyeY + xz*eyeZ);
        matrix[1] = yx; matrix[5] = yy; matrix[9]  = yz; matrix[13] = -(yx*eyeX + yy*eyeY + yz*eyeZ);
        matrix[2] = zx; matrix[6] = zy; matrix[10] = zz; matrix[14] = -(zx*eyeX + zy*eyeY + zz*eyeZ);
        matrix[3] = 0f; matrix[7] = 0f; matrix[11] = 0f; matrix[15] = 1f;
        return this;
    }
}