#version 330

// Glow Hands (fast way), first half: how far is the next pixel of the item to the left / right?
// Only run inside small boxes around the held items (scissor), never over the whole screen.
uniform sampler2D InSampler;

layout(std140) uniform HandGlow {
    float Line;
    float Glow;
};

in vec2 texCoord;
out vec4 fragColor;

void main() {
    ivec2 size = textureSize(InSampler, 0), p = ivec2(gl_FragCoord.xy);
    vec4 c = texelFetch(InSampler, p, 0);
    if (c.a > 0.5) { fragColor = vec4(c.rgb, 1.0); return; }
    int r = int(Line + Glow + 0.5);
    float any = 0.0;
    for (int i = r; i > 0; i -= 4) any += texelFetch(InSampler, clamp(p + ivec2(i, 0), ivec2(0), size - 1), 0).a + texelFetch(InSampler, clamp(p - ivec2(i, 0), ivec2(0), size - 1), 0).a;
    if (any < 0.5) { fragColor = vec4(0.0); return; }
    for (int i = 1; i <= r; i++) {
        vec4 a = p.x - i >= 0 ? texelFetch(InSampler, ivec2(p.x - i, p.y), 0) : vec4(0.0);
        vec4 b = p.x + i < size.x ? texelFetch(InSampler, ivec2(p.x + i, p.y), 0) : vec4(0.0);
        if (a.a > 0.5 || b.a > 0.5) { fragColor = vec4(a.a > 0.5 ? a.rgb : b.rgb, 1.0 - float(i) / float(r + 1)); return; }
    }
    fragColor = vec4(0.0);
}