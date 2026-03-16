#version 330

out vec4 pixelFarbe;

/*
void main() {
    // Rechteck rotiert
    float xMin = 200.0;
    float xMax = 400.0;
    float yMin = 150.0;
    float yMax = 300.0;


    float w = 0.3;
    mat2 r = mat2(cos(w), -sin(w), sin(w), cos(w));
    vec2 p = gl_FragCoord.xy;
    p = r * p;


    if (p.x >= xMin && p.x <= xMax && p.y >= yMin && p.y <= yMax)
    pixelFarbe = vec4(1.0, 0.0, 0.0, 1.0);
    else
    pixelFarbe = vec4(0.0, 0.0, 1.0, 1.0);
}
/*  // Nur Kreis
    float px = gl_FragCoord.x;
    float py = gl_FragCoord.y;

    // Kreis: Mittelpunkt und Radius
    float cx = 550.0;
    float cy = 550.0;
    float r = 100.0;


    float dx = px - cx;
    float dy = py - cy;

    if (dx*dx + dy*dy <= r*r)
    pixelFarbe = vec4(0.0, 1.0, 0.0, 1.0); // Grün
    else
    pixelFarbe = vec4(0.0, 0.0, 1.0, 1.0); // Blau
}

// Kreis + Rechteck
void main() {
    vec2 p = gl_FragCoord.xy;


    float xMin = 200.0;
    float xMax = 400.0;
    float yMin = 150.0;
    float yMax = 300.0;


    float cx = 550.0;
    float cy = 550.0;
    float r = 100.0;

    bool imRechteck = (p.x >= xMin && p.x <= xMax && p.y >= yMin && p.y <= yMax);
    bool imKreis = distance(p, vec2(cx, cy)) <= r;

    if (imRechteck)
    pixelFarbe = vec4(1.0, 0.0, 0.0, 1.0);
    else if (imKreis)
    pixelFarbe = vec4(0.0, 1.0, 0.0, 1.0);
    else
    pixelFarbe = vec4(0.0, 0.0, 1.0, 1.0);
} */

// Linie
bool istAufLinie(vec2 p, vec2 a, vec2 b, float d) {
    vec2 ab = b - a;
    vec2 ap = p - a;
    float abLen = length(ab);

    // Richtiger senkrechter Abstand Punkt–Linie
    float dist = abs(ab.x * (p.y - a.y) - ab.y * (p.x - a.x)) / abLen;

    // Projektion von p auf die Linie (0 = Start, 1 = Ende)
    float t = dot(ap, ab) / dot(ab, ab);

    // Punkt muss zwischen a und b liegen
    return dist <= d * 0.5 && t >= 0.0 && t <= 1.0;
}

void main() {
    vec2 p = gl_FragCoord.xy;
    vec2 a = vec2(500.0, 900.0);
    vec2 b = vec2(400.0, 100.0);
    float linienDicke = 5.0;

    if (istAufLinie(p, a, b, linienDicke))
    pixelFarbe = vec4(1.0, 1.0, 0.0, 1.0);
    else pixelFarbe = vec4(0.0, 0.0, 0.2, 1.0);
}