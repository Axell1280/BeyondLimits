#version 150

in vec3 Position;
in vec2 TexCoord;

uniform mat4 ModelViewMatrix;
uniform mat4 ProjectionMatrix;

out vec2 TexCoord;

void main() {
    TexCoordOut = TexCoord;
    gl_Position = ProjectionMatrix * ModelViewMatrix * vec4(Position, 1.0);
}
