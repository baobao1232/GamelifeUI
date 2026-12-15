package vn.gamelife.ui.engine;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.zip.*;

/** Optional 1.21.8 core-shader experiment, separate from the ordinary assets pack. */
public final class ShaderPack {
    private ShaderPack(){}
    private static final String VERTEX="""
        #version 150
        #moj_import <minecraft:fog.glsl>
        #moj_import <minecraft:dynamictransforms.glsl>
        #moj_import <minecraft:projection.glsl>

        in vec3 Position;
        in vec4 Color;
        in vec2 UV0;
        in ivec2 UV2;
        uniform sampler2D Sampler2;
        out float sphericalVertexDistance;
        out float cylindricalVertexDistance;
        out vec4 vertexColor;
        out vec2 texCoord0;

        void main() {
            vec3 p = Position;
            ivec3 marker = ivec3(round(Color.rgb * 255.0));
            vec4 tint = Color;
            // Orthographic GUI only. The reserved red channel identifies offset text.
            // This marker convention is original to GamelifeUI, not GameUI's encoding.
            if (abs(ProjMat[3][3] - 1.0) < 0.001 && marker.r == 253) {
                p.xy += vec2(marker.gb - ivec2(128));
                tint.rgb = vec3(1.0);
            }
            gl_Position = ProjMat * ModelViewMat * vec4(p, 1.0);
            sphericalVertexDistance = fog_spherical_distance(Position);
            cylindricalVertexDistance = fog_cylindrical_distance(Position);
            vertexColor = tint * texelFetch(Sampler2, UV2 / 16, 0);
            texCoord0 = UV0;
        }
        """;
    private static void entry(ZipOutputStream zip,String name,String text)throws IOException{
        zip.putNextEntry(new ZipEntry(name));zip.write(text.getBytes(StandardCharsets.UTF_8));zip.closeEntry();
    }
    public static void build(Path dir)throws IOException{
        Files.createDirectories(dir);Path tmp=Files.createTempFile(dir,"shader-",".tmp");
        try{
            try(ZipOutputStream zip=new ZipOutputStream(Files.newOutputStream(tmp))){
                entry(zip,"pack.mcmeta","{\"pack\":{\"pack_format\":64,\"description\":\"GamelifeUI 1.21.8 experimental text shader\"}}");
                entry(zip,"assets/minecraft/shaders/core/rendertype_text.vsh",VERTEX);
            }
            Files.move(tmp,dir.resolve("gamelifeui-shader-test.zip"),StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(tmp);}
    }
}
