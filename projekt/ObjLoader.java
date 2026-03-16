package projekt;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ObjLoader {

    public static class MeshData {
        public final float[] vertices; // interleaved: x,y,z,u,v
        public final int[] indices;

        public MeshData(float[] vertices, int[] indices) {
            this.vertices = vertices;
            this.indices = indices;
        }
    }

    public static MeshData load(String path) throws IOException {
        List<float[]> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();
        Map<String, Integer> indexMap = new HashMap<>();
        List<Float> verts = new ArrayList<>();

        InputStream is = ObjLoader.class.getResourceAsStream(path.startsWith("/") ? path : "/res/objects/" + path);
        if (is == null)
            throw new FileNotFoundException("Resource not found: " + path);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                if (parts[0].equals("v")) {
                    positions.add(new float[]{
                            Float.parseFloat(parts[1]),
                            Float.parseFloat(parts[2]),
                            Float.parseFloat(parts[3])
                    });
                } else if (parts[0].equals("vt")) {
                    uvs.add(new float[]{
                            Float.parseFloat(parts[1]),
                            Float.parseFloat(parts[2])
                    });
                } else if (parts[0].equals("f")) {
                    List<Integer> faceIndices = new ArrayList<>();
                    for (int i = 1; i < parts.length; i++) {
                        String ref = parts[i];
                        String[] comps = ref.split("/");
                        String key = comps[0] + "/";
                        if (comps.length > 1 && !comps[1].isEmpty()) key += comps[1];
                        Integer idx = indexMap.get(key);
                        if (idx == null) {
                            int vIdx = Integer.parseInt(comps[0]) - 1;
                            float x = positions.get(vIdx)[0];
                            float y = positions.get(vIdx)[1];
                            float z = positions.get(vIdx)[2];
                            float u = 0f, v = 0f;
                            if (comps.length > 1 && !comps[1].isEmpty()) {
                                int vtIdx = Integer.parseInt(comps[1]) - 1;
                                if (vtIdx >= 0 && vtIdx < uvs.size()) {
                                    u = uvs.get(vtIdx)[0];
                                    v = uvs.get(vtIdx)[1];
                                }
                            }
                            verts.add(x);
                            verts.add(y);
                            verts.add(z);
                            verts.add(u);
                            verts.add(v);
                            idx = (verts.size() / 5) - 1;
                            indexMap.put(key, idx);
                        }
                        faceIndices.add(idx);
                    }
                    // Triangulate face (fan)
                    for (int i = 1; i < faceIndices.size() - 1; i++) {
                        indices.add(faceIndices.get(0));
                        indices.add(faceIndices.get(i));
                        indices.add(faceIndices.get(i + 1));
                    }
                }
            }
        }

        float[] vArr = new float[verts.size()];
        for (int i = 0; i < verts.size(); i++) vArr[i] = verts.get(i);
        int[] iArr = new int[indices.size()];
        for (int i = 0; i < indices.size(); i++) iArr[i] = indices.get(i);
        return new MeshData(vArr, iArr);
    }
}
