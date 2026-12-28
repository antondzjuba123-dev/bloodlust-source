#version 330

uniform sampler2D InSampler;
uniform sampler2D PreviousSampler;

layout(std140) uniform MotionConfig {
    float Amount;
};

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec3 current = texture(InSampler, texCoord).rgb;
    vec3 previous = texture(PreviousSampler, texCoord).rgb;
    fragColor = vec4(mix(current, previous, Amount), 1.0);
}
