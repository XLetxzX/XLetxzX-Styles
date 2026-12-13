#version 330

// Glow Hands, second half: real distance to the item -> line and glow around it
uniform sampler2D InSampler;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    ivec2 size = textureSize(InSampler, 0), p = ivec2(gl_FragCoord.xy);
    vec4 k = texelFetch(InSampler, ivec2(2, size.y - 3), 0);
    if (k.a > 0.0) k = texelFetch(InSampler, size - 3, 0);
    vec4 c = texelFetch(InSampler, p, 0);
    if (c.a > 0.99) { fragColor = vec4(c.rgb, 0.0); return; }   // the item itself stays exactly as it is
    float line = floor(k.r * 255.0 + 0.5), glow = floor(k.g * 255.0 + 0.5);
    int r = int(line + glow);
    float any = c.a;
    for (int i = r; i > 0; i -= 4) any += texelFetch(InSampler, clamp(p + ivec2(0, i), ivec2(0), size - 1), 0).a + texelFetch(InSampler, clamp(p - ivec2(0, i), ivec2(0), size - 1), 0).a;
    if (any <= 0.0) { fragColor = vec4(0.0); return; }   // nothing near (most of the screen)
    float best = 1.0e9;
    vec3 col = vec3(0.0);
    for (int i = -r; i <= r; i++) {
        int y = p.y + i;
        if (y < 0 || y >= size.y) continue;
        vec4 s = texelFetch(InSampler, ivec2(p.x, y), 0);
        if (s.a <= 0.0) continue;
        float dx = (1.0 - s.a) * float(r + 1), d = dx * dx + float(i * i);
        if (d < best) { best = d; col = s.rgb; }
    }
    float d = sqrt(best);
    float a = clamp(line + 1.0 - d, 0.0, 1.0);
    if (glow > 0.0) {
        float g = clamp(1.0 - (d - line) / (glow + 1.0), 0.0, 1.0);
        a = max(a, g * g * 0.85);
    }
    fragColor = vec4(col, a);
}
