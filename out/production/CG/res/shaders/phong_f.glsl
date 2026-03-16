#version 330 core

in vec3 vColor;
in vec3 vNormal;
in vec3 vWorldPos;

out vec4 fragColor;

uniform vec3 uLightPos;
uniform vec3 uViewPos;
uniform vec3 uColorShift;

void main() {
    // Normale und Licht-/View-Vektoren normalisieren
    vec3 N = normalize(vNormal);
    vec3 L = normalize(uLightPos - vWorldPos);
    vec3 V = normalize(uViewPos - vWorldPos);
    vec3 R = reflect(-L, N);

    // Ambientanteil
    float ambientStrength = 1.2;
    vec3 ambient = ambientStrength * vColor;

    // Diffusanteil
    float diff = max(dot(N, L), 0.0);
    vec3 diffuse = diff * vColor;

    // Spekularanteil
    float specularStrength = 0.6;
    float shininess = 64.0;
    float spec = pow(max(dot(R, V), 0.0), shininess);
    vec3 specular = specularStrength * spec * vec3(1.0);

    // Gesamtes Licht anwenden
    vec3 result = (ambient + diffuse + specular) * uColorShift;
    fragColor = vec4(result, 1.0);
}
