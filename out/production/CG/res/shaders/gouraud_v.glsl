#version 330 core
layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec3 aColor;
layout(location = 2) in vec3 aNormal;

uniform mat4 uModel;
uniform mat4 uView;
uniform mat4 uProjection;

out vec3 vColor;

uniform vec3 uLightPos;
uniform vec3 uViewPos;
uniform vec3 uColorShift;

void main() {
    // transform position
    vec4 worldPos = uModel * vec4(aPosition, 1.0);
    gl_Position = uProjection * uView * worldPos;

    // normal matrix: inverse transpose of model
    mat3 normalMatrix = transpose(inverse(mat3(uModel)));
    vec3 N = normalize(normalMatrix * aNormal);

    // lighting (Gouraud): compute in vertex shader using uLightPos
    // L: Lichtvektor von Punkt zur Lichtquelle (korrekt: Lichtposition - Punktposition)
    vec3 L = normalize(uLightPos - worldPos.xyz);
    vec3 V = normalize(uViewPos - worldPos.xyz);
    vec3 R = reflect(-L, N);

    float ambientStrength = 1.2;
    vec3 ambient = ambientStrength * aColor;

    float diff = max(dot(N, L), 0.0);
    vec3 diffuse = diff * aColor;

    float specularStrength = 4.8;
    float shininess = 86.0;
    float spec = pow(max(dot(R, V), 0.0), shininess);
    vec3 specular = specularStrength * spec * vec3(1.0);

    vec3 result = (ambient + diffuse + specular) * uColorShift;
    vColor = result;
}

