#version 330

// Glow Hands, first half: how far is the next pixel of the item to the left / right?
uniform sampler2D InSampler;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    ivec2 size = textureSize(InSampler, 0), p = ivec2(gl_FragCoord.xy);
    vec4 c = texelFetch(InSampler, p, 0);
    if (c.a > 0.5) { fragColor = vec4(c.rgb, 1.0); return; }
    // the empty part of the picture has the settings as its colour: red = line, green = glow (pixels)
    vec4 k = texelFetch(InSampler, ivec2(2, size.y - 3), 0);
    if (k.a > 0.5) k = texelFetch(InSampler, size - 3, 0);
    int r = int(k.r * 255.0 + 0.5) + int(k.g * 255.0 + 0.5);
    // FPS: nearly the whole screen is empty - a few far apart looks are enough to see that nothing is near
    float any = 0.0;
    for (int i = r; i > 0; i -= 4) any += texelFetch(InSampler, clamp(p + ivec2(i, 0), ivec2(0), size - 1), 0).a + texelFetch(InSampler, clamp(p - ivec2(i, 0), ivec2(0), size - 1), 0).a;
    if (any < 0.5) { fragColor = vec4(c.rgb, 0.0); return; }
    for (int i = 1; i <= r; i++) {
        vec4 a = p.x - i >= 0 ? texelFetch(InSampler, ivec2(p.x - i, p.y), 0) : vec4(0.0);
        vec4 b = p.x + i < size.x ? texelFetch(InSampler, ivec2(p.x + i, p.y), 0) : vec4(0.0);
        if (a.a > 0.5 || b.a > 0.5) { fragColor = vec4(a.a > 0.5 ? a.rgb : b.rgb, 1.0 - float(i) / float(r + 1)); return; }
    }
    fragColor = vec4(c.rgb, 0.0);
}
