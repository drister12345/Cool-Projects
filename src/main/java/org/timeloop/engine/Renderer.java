package org.timeloop.engine;

import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;
import org.timeloop.game.PlayerEntity;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL30.*;

public class Renderer {

    private int shaderProgram;
    private int vao;
    private int vbo;

    private static final String VERTEX_SHADER = 
        "#version 330 core\n" +
        "layout (location = 0) in vec3 aPos;\n" +
        "uniform mat4 projection;\n" +
        "uniform mat4 view;\n" +
        "uniform mat4 model;\n" +
        "void main() {\n" +
        "  gl_Position = projection * view * model * vec4(aPos, 1.0);\n" +
        "}\n";

    private static final String FRAGMENT_SHADER = 
        "#version 330 core\n" +
        "out vec4 FragColor;\n" +
        "uniform vec4 color;\n" +
        "void main() {\n" +
        "  FragColor = color;\n" +
        "}\n";

    public Renderer() {
    }

    public void init(Window window) throws Exception {
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        int vertexShader = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vertexShader, VERTEX_SHADER);
        glCompileShader(vertexShader);

        int fragmentShader = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fragmentShader, FRAGMENT_SHADER);
        glCompileShader(fragmentShader);

        shaderProgram = glCreateProgram();
        glAttachShader(shaderProgram, vertexShader);
        glAttachShader(shaderProgram, fragmentShader);
        glLinkProgram(shaderProgram);

        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);

        float[] vertices = {
             -0.5f,  0.0f, -0.5f,
              0.5f,  0.0f, -0.5f,
              0.5f,  0.0f,  0.5f,
             -0.5f,  0.0f,  0.5f
        };

        vao = glGenVertexArrays();
        vbo = glGenBuffers();

        glBindVertexArray(vao);

        FloatBuffer verticesBuffer = MemoryUtil.memAllocFloat(vertices.length);
        verticesBuffer.put(vertices).flip();

        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, verticesBuffer, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
        glEnableVertexAttribArray(0);

        MemoryUtil.memFree(verticesBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
    }

    public void render(Window window, Camera camera, PlayerEntity playerEntity) {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        if (window.isResized()) {
            glViewport(0, 0, window.getWidth(), window.getHeight());
            window.setResized(false);
        }

        glUseProgram(shaderProgram);

        // Aspect ratio handling for ortho
        float aspectRatio = (float) window.getWidth() / window.getHeight();
        camera.setOrthographicProjection(-10f * aspectRatio, 10f * aspectRatio, -10f, 10f, -50f, 50f);
        camera.updateViewMatrix();

        float[] matrixBuffer = new float[16];

        // Projection
        int projLoc = glGetUniformLocation(shaderProgram, "projection");
        glUniformMatrix4fv(projLoc, false, camera.getProjectionMatrix().get(matrixBuffer));

        // View
        int viewLoc = glGetUniformLocation(shaderProgram, "view");
        glUniformMatrix4fv(viewLoc, false, camera.getViewMatrix().get(matrixBuffer));

        int modelLoc = glGetUniformLocation(shaderProgram, "model");
        int colorLoc = glGetUniformLocation(shaderProgram, "color");

        glBindVertexArray(vao);

        // Draw Floor Grid (large quad)
        Matrix4f floorModel = new Matrix4f().identity().scale(20f, 1f, 20f);
        glUniformMatrix4fv(modelLoc, false, floorModel.get(matrixBuffer));
        glUniform4f(colorLoc, 0.3f, 0.3f, 0.3f, 1.0f); // Gray floor
        glDrawArrays(GL_TRIANGLE_FAN, 0, 4);

        // Draw Player (small quad/cube slightly elevated to fix Z-fighting or represent height)
        Matrix4f playerModel = new Matrix4f().identity()
                .translate(playerEntity.getPosition().x, playerEntity.getPosition().y + 0.1f, playerEntity.getPosition().z)
                .scale(1.0f, 1.0f, 1.0f);
        glUniformMatrix4fv(modelLoc, false, playerModel.get(matrixBuffer));
        glUniform4f(colorLoc, 1.0f, 0.0f, 0.0f, 1.0f); // Red player
        glDrawArrays(GL_TRIANGLE_FAN, 0, 4);

        glBindVertexArray(0);
        glUseProgram(0);
    }

    public void cleanup() {
        if (shaderProgram != 0) {
            glDeleteProgram(shaderProgram);
        }
        glDeleteBuffers(vbo);
        glDeleteVertexArrays(vao);
    }
}
