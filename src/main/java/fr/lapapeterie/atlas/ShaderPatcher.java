package fr.lapapeterie.atlas;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Réécrit les shaders de fragment qui lisent l'atlas pour qu'ils sachent lire les pages. */
public final class ShaderPatcher {
    private static final String HEADER = """
            uniform sampler2DArray PaAtlas;
            uniform int PaPaged;
            vec3 pa_coord(vec2 uv) {
                float layer = floor(uv.x * 0.5);
                return vec3(uv.x - 2.0 * layer, uv.y, layer);
            }
            vec4 pa_tex(sampler2D s, vec2 uv) {
                return PaPaged != 0 ? texture(PaAtlas, pa_coord(uv)) : texture(s, uv);
            }
            vec4 pa_tex(sampler2D s, vec2 uv, float bias) {
                return PaPaged != 0 ? texture(PaAtlas, pa_coord(uv), bias) : texture(s, uv, bias);
            }
            """;

    private ShaderPatcher() {}

    /** Shaders vanilla : seulement les shaders de fragment qui lisent Sampler0. */
    public static List<String> patch(List<String> src) {
        String s = String.join("", src);
        if (!s.contains("Sampler0") || !s.contains("void main")) return src;
        String out = patchSampler(s, "Sampler0");
        return out == s ? src : List.of(out);
    }

    /** Ajoute les fonctions après la déclaration du sampler et remplace ses lectures texture(...). */
    public static String patchSampler(String s, String sampler) {
        Matcher d = Pattern.compile("uniform\\s+sampler2D\\s+" + sampler + "\\s*;").matcher(s);
        Pattern use = Pattern.compile("\\btexture\\s*\\(\\s*" + sampler + "\\s*,");
        if (s.contains("pa_tex(") || !d.find() || !use.matcher(s).find(d.end())) return s;
        String rest = s.substring(d.end());
        return s.substring(0, d.end()) + "\n" + HEADER + use.matcher(rest).replaceAll("pa_tex(" + sampler + ",");
    }
}
