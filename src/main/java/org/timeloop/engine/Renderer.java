package org.timeloop.engine;

import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;
import org.timeloop.game.PlayerEntity;
import org.timeloop.game.WallEntity;

import java.nio.FloatBuffer;
import java.util.List;
import org.timeloop.game.GameState;
import org.timeloop.game.TerminalEntity;
import org.timeloop.game.SecurityPanelEntity;

import static org.lwjgl.opengl.GL30.*;

public class Renderer {

    private int shaderProgram;
    private int vao;
    private int vbo;
    private int ebo;

    private static final String VERTEX_SHADER = 
        "#version 330 core\n" +
        "layout (location = 0) in vec3 aPos;\n" +
        "layout (location = 1) in vec3 aNormal;\n" +
        "uniform mat4 projection;\n" +
        "uniform mat4 view;\n" +
        "uniform mat4 model;\n" +
        "out vec3 Normal;\n" +
        "void main() {\n" +
        "  gl_Position = projection * view * model * vec4(aPos, 1.0);\n" +
        "  Normal = mat3(transpose(inverse(model))) * aNormal;\n" +
        "}\n";

    private static final String FRAGMENT_SHADER = 
        "#version 330 core\n" +
        "in vec3 Normal;\n" +
        "out vec4 FragColor;\n" +
        "uniform vec4 color;\n" +
        "void main() {\n" +
        "  vec3 norm = normalize(Normal);\n" +
        "  vec3 lightDir = normalize(vec3(0.5, 1.0, 0.3));\n" +
        "  float ambient = 0.5;\n" +
        "  float diff = max(dot(norm, lightDir), 0.0);\n" +
        "  FragColor = vec4(color.rgb * (ambient + diff * 0.5), color.a);\n" +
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

        // 24 Vertices, 6 faces x 4 vertices per face. Format: x, y, z, nx, ny, nz
        float[] vertices = {
            // Front face (Z = 0.5)
            -0.5f, -0.5f,  0.5f,  0.0f,  0.0f,  1.0f,
             0.5f, -0.5f,  0.5f,  0.0f,  0.0f,  1.0f,
             0.5f,  0.5f,  0.5f,  0.0f,  0.0f,  1.0f,
            -0.5f,  0.5f,  0.5f,  0.0f,  0.0f,  1.0f,

            // Back face (Z = -0.5)
            -0.5f, -0.5f, -0.5f,  0.0f,  0.0f, -1.0f,
             0.5f, -0.5f, -0.5f,  0.0f,  0.0f, -1.0f,
             0.5f,  0.5f, -0.5f,  0.0f,  0.0f, -1.0f,
            -0.5f,  0.5f, -0.5f,  0.0f,  0.0f, -1.0f,

            // Left face (X = -0.5)
            -0.5f, -0.5f, -0.5f, -1.0f,  0.0f,  0.0f,
            -0.5f, -0.5f,  0.5f, -1.0f,  0.0f,  0.0f,
            -0.5f,  0.5f,  0.5f, -1.0f,  0.0f,  0.0f,
            -0.5f,  0.5f, -0.5f, -1.0f,  0.0f,  0.0f,

            // Right face (X = 0.5)
             0.5f, -0.5f, -0.5f,  1.0f,  0.0f,  0.0f,
             0.5f, -0.5f,  0.5f,  1.0f,  0.0f,  0.0f,
             0.5f,  0.5f,  0.5f,  1.0f,  0.0f,  0.0f,
             0.5f,  0.5f, -0.5f,  1.0f,  0.0f,  0.0f,

            // Top face (Y = 0.5)
            -0.5f,  0.5f, -0.5f,  0.0f,  1.0f,  0.0f,
             0.5f,  0.5f, -0.5f,  0.0f,  1.0f,  0.0f,
             0.5f,  0.5f,  0.5f,  0.0f,  1.0f,  0.0f,
            -0.5f,  0.5f,  0.5f,  0.0f,  1.0f,  0.0f,

            // Bottom face (Y = -0.5)
            -0.5f, -0.5f, -0.5f,  0.0f, -1.0f,  0.0f,
             0.5f, -0.5f, -0.5f,  0.0f, -1.0f,  0.0f,
             0.5f, -0.5f,  0.5f,  0.0f, -1.0f,  0.0f,
            -0.5f, -0.5f,  0.5f,  0.0f, -1.0f,  0.0f,
        };

        int[] indices = {
            0, 1, 2, 2, 3, 0,       // Front
            5, 4, 7, 7, 6, 5,       // Back
            8, 9, 10, 10, 11, 8,    // Left
            13, 12, 15, 15, 14, 13, // Right
            16, 17, 18, 18, 19, 16, // Top
            21, 20, 23, 23, 22, 21  // Bottom
        };

        vao = glGenVertexArrays();
        vbo = glGenBuffers();
        ebo = glGenBuffers();

        glBindVertexArray(vao);

        FloatBuffer verticesBuffer = MemoryUtil.memAllocFloat(vertices.length);
        verticesBuffer.put(vertices).flip();

        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, verticesBuffer, GL_STATIC_DRAW);

        java.nio.IntBuffer indicesBuffer = MemoryUtil.memAllocInt(indices.length);
        indicesBuffer.put(indices).flip();

        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indicesBuffer, GL_STATIC_DRAW);

        // Position attribute
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 6 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        // Normal attribute
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 6 * Float.BYTES, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);

        MemoryUtil.memFree(verticesBuffer);
        MemoryUtil.memFree(indicesBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        // Do NOT unbind EBO while VAO is active
        glBindVertexArray(0);
    }

    public void render(Window window, Camera camera, PlayerEntity playerEntity, GameState gameState) {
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

        // Draw Floor Grid (large flat quad technically built from a 3D cube scaled super thin)
        Matrix4f floorModel = new Matrix4f().identity().scale(40f, 0.1f, 40f).translate(0, -0.5f, 0);
        glUniformMatrix4fv(modelLoc, false, floorModel.get(matrixBuffer));
        glUniform4f(colorLoc, 0.3f, 0.3f, 0.3f, 1.0f); // Gray floor
        glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);

        // Draw Player (cube standing on floor)
        // Unit cube is from Y -0.5 to 0.5. To place the bottom on Y=0, we translate Y by +0.5.
        Matrix4f playerModel = new Matrix4f().identity()
                .translate(playerEntity.getPosition().x, 0.5f, playerEntity.getPosition().z)
                .scale(1.0f, 1.0f, 1.0f);
        glUniformMatrix4fv(modelLoc, false, playerModel.get(matrixBuffer));
        glUniform4f(colorLoc, 1.0f, 0.0f, 0.0f, 1.0f); // Red player
        glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);

        // Draw Walls (tall walls blocks in back, cutaway blocks in front)
        List<WallEntity> walls = gameState.getWalls();
        if (walls != null) {
            glUniform4f(colorLoc, 0.0f, 0.0f, 1.0f, 1.0f); // Blue walls
            for (WallEntity wall : walls) {
                // In our isometric projection (rotateY(45)), the front camera-facing walls forming the bottom 'V' are West(-X) and South(+Z).
                float wallHeight = 3.0f;
                if (wall.getPosition().x < 0 || wall.getPosition().z > 0) {
                    wallHeight = 0.2f;
                }
                
                Matrix4f wallModel = new Matrix4f().identity()
                        // Ensure visual bottom exactly matches Y=0 (bottom of cube translated up by half its height)
                        .translate(wall.getPosition().x, wallHeight / 2.0f, wall.getPosition().z)
                        .scale(wall.getWidth(), wallHeight, wall.getDepth());
                glUniformMatrix4fv(modelLoc, false, wallModel.get(matrixBuffer));
                glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);
            }
        }

        // Draw Terminal
        TerminalEntity terminal = gameState.getTerminal();
        if (terminal != null) {
            glUniform4f(colorLoc, 0.0f, 1.0f, 0.0f, 1.0f); // Green terminal
            Matrix4f termModel = new Matrix4f().identity()
                    .translate(terminal.getPosition().x, terminal.getWidth() / 2.0f, terminal.getPosition().z)
                    .scale(terminal.getWidth(), 1.0f, terminal.getDepth());
            glUniformMatrix4fv(modelLoc, false, termModel.get(matrixBuffer));
            glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);
        }

        // Draw Security Panel
        SecurityPanelEntity securityPanel = gameState.getSecurityPanel();
        if (securityPanel != null) {
            if (securityPanel.isOverridden()) {
                glUniform4f(colorLoc, 0.0f, 1.0f, 0.0f, 1.0f); // Green
            } else {
                glUniform4f(colorLoc, 1.0f, 0.8f, 0.0f, 1.0f); // Yellow-Orange
            }
            Matrix4f secModel = new Matrix4f().identity()
                    .translate(securityPanel.getPosition().x, securityPanel.getWidth() / 2.0f, securityPanel.getPosition().z)
                    .scale(securityPanel.getWidth(), 1.0f, securityPanel.getDepth());
            glUniformMatrix4fv(modelLoc, false, secModel.get(matrixBuffer));
            glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);
        }

        glBindVertexArray(0);
        glUseProgram(0);
    }

    public void cleanup() {
        if (shaderProgram != 0) {
            glDeleteProgram(shaderProgram);
        }
        glDeleteBuffers(ebo);
        glDeleteVertexArrays(vao);
    }
}
