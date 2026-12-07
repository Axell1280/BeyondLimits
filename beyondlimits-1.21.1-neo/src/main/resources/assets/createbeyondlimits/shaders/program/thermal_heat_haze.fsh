#version 150

in vec2 TexCoord;
out vec4 FragColor;

uniform sampler2D DiffuseSampler0;
uniform vec4 uColor;
uniform float uIntensity;

void main() {
    vec4 baseColor = texture(DiffuseSampler0, TexCoord);
    vec4 tint = uColor * uIntensity * 0.5;
    FragColor = mix(baseColor, baseColor + tint, 0.6);
}
