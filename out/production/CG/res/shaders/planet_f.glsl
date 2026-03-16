#version 330 core

in vec2 uv;
in vec3 vNormal;
in vec3 vPos;
out vec4 fragColor;

uniform sampler2D tex;

void main() {
    vec3 lightPos = vec3(0.0, 0.0, 0.0); // Sonne in der Mitte
    vec3 n = normalize(vNormal);
    vec3 l = normalize(lightPos - vPos);

    // Lichtberechnung (Lambert)
    float diff = max(dot(n, l), 0.0);

    // Ambient Licht (0.1 = dunkle Seite ist leicht sichtbar)
    float ambient = 0.1;

    vec4 texColor = texture(tex, uv);
    fragColor = vec4(texColor.rgb * (diff + ambient), texColor.a);
}