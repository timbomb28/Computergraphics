#version 410 core

layout(location = 0) in vec2 position;
layout(location = 1) in vec3 color;

out vec3 vColor;

uniform float uAngle;

void main() {
    float angle;

    // Beispiel: die ersten 3 Vertices = inneres Dreieck
    if (gl_VertexID < 3) {
        angle = -uAngle;  // inneres Dreieck entgegengesetzt drehen
    } else {
        angle = uAngle;   // restliche Dreiecke normal drehen
    }

    mat2 rot = mat2(
    cos(angle), -sin(angle),
    sin(angle), cos(angle)
    );

    vec2 rotatedPos = rot * position;
    gl_Position = vec4(rotatedPos, 0.0, 1.0);
    vColor = color;
}