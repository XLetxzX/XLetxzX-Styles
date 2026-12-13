#version 330

out vec2 texCoord;

// one triangle over the whole picture (works with and without vertex data, so in every Minecraft version)
void main() {
    vec2 uv = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
    gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0);
    texCoord = uv;
}
