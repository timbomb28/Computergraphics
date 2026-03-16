#version 330 core
in vec2 vUV;
flat in int vFace;
out vec4 fragColor;

uniform sampler2D uTextures[6];

void main() {
    fragColor = texture(uTextures[vFace], vUV);
}
