package dev.euphoria.api.gui.shader;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.util.concurrent.ConcurrentHashMap;

public final class Shader {
    public final String name;
    public final int programId;

    private final int vertexId;
    private final int fragmentId;

    private final ConcurrentHashMap<String, Integer> uniformCache = new ConcurrentHashMap<>();

    public Shader(String name, String vertex, String fragment) {
        this.name = name;

        vertexId = compile(GL20.GL_VERTEX_SHADER, vertex);
        fragmentId = compile(GL20.GL_FRAGMENT_SHADER, fragment);

        programId = GL20.glCreateProgram();
        GL20.glAttachShader(programId, vertexId);
        GL20.glAttachShader(programId, fragmentId);
        GL20.glLinkProgram(programId);

        if (GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException("Shader link failed: " + name);
        }
    }

    private int compile(int type, String src) {
        int id = GL20.glCreateShader(type);
        GL20.glShaderSource(id, src);
        GL20.glCompileShader(id);

        if (GL20.glGetShaderi(id, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException("Shader compile failed: " + name);
        }
        return id;
    }

    public void use() {
        GL20.glUseProgram(programId);
        ShaderManager.currentShader = this;
    }

    public void release() {
        GL20.glUseProgram(0);
        ShaderManager.currentShader = null;
    }

    public void setUniform(String name, float v) {
        int loc = get(name);
        if (loc != -1) GL20.glUniform1f(loc, v);
    }

    public void setUniform(String name, float x, float y) {
        int loc = get(name);
        if (loc != -1) GL20.glUniform2f(loc, x, y);
    }

    public void setUniform(String name, float x, float y, float z, float w) {
        int loc = get(name);
        if (loc != -1) GL20.glUniform4f(loc, x, y, z, w);
    }

    private int get(String name) {
        return uniformCache.computeIfAbsent(name,
                k -> GL20.glGetUniformLocation(programId, k));
    }

    public void cleanup() {
        GL20.glDeleteProgram(programId);
        GL20.glDeleteShader(vertexId);
        GL20.glDeleteShader(fragmentId);
    }
}

