#version 330 core
in vec3 vColor;
out vec4 fragColor;
uniform vec3 uColorShift;

void main() {
    fragColor = vec4(vColor * uColorShift, 1.0);
}