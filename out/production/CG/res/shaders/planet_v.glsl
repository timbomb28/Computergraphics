#version 330 core

// Das hier macht die Planeten wieder rund!
// Es verbindet die Java-Daten (Location 0 und 1) mit dem Shader.
layout(location = 0) in vec3 aPos;
layout(location = 1) in vec2 aUV;

out vec2 uv;
out vec3 vNormal;
out vec3 vPos;

uniform mat4 uMVP;
uniform mat4 uModel;

void main() {
    uv = aUV;
    // Normale berechnen (für das Licht)
    vNormal = mat3(uModel) * aPos;
    // Weltposition berechnen
    vPos = vec3(uModel * vec4(aPos, 1.0));

    gl_Position = uMVP * vec4(aPos, 1.0);
}