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
import org.timeloop.game.EnemyEntity;
import org.timeloop.game.GameStatus;
import org.joml.Vector3f;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class Renderer {

    private int shaderProgram;
    private int vao;
    private int vbo;
    private int ebo;

    // UI rendering specifics
    private int uiVao;
    private int uiVbo;

    private int textVao;
    private int textVbo;

    private int gameOverTexture = -1;
    private int victoryTexture = -1;
    private int wallTextureId = -1;
    private int playerTextureId = -1;
    private int saboteurTextureId = -1;
    private int panelTextureId = -1;

    private String lastUiMessage = "";
    private int uiMessageTexture = -1;
    private int titleTexture = -1;
    private int promptTexture = -1;
    private int returnPromptTexture = -1;

    private static final String VERTEX_SHADER = "#version 330 core\n" +
            "layout (location = 0) in vec3 aPos;\n" +
            "layout (location = 1) in vec3 aNormal;\n" +
            "layout (location = 2) in vec2 aTexCoords;\n" +
            "uniform mat4 projection;\n" +
            "uniform mat4 view;\n" +
            "uniform mat4 model;\n" +
            "out vec3 Normal;\n" +
            "out vec2 TexCoords;\n" +
            "void main() {\n" +
            "  gl_Position = projection * view * model * vec4(aPos, 1.0);\n" +
            "  Normal = mat3(transpose(inverse(model))) * aNormal;\n" +
            "  TexCoords = aTexCoords;\n" +
            "}\n";

    private static final String FRAGMENT_SHADER = "#version 330 core\n" +
            "in vec3 Normal;\n" +
            "in vec2 TexCoords;\n" +
            "out vec4 FragColor;\n" +
            "uniform vec4 color;\n" +
            "uniform sampler2D textTexture;\n" +
            "uniform bool useTexture;\n" +
            "void main() {\n" +
            "  if (useTexture) {\n" +
            "    FragColor = texture(textTexture, TexCoords) * color;\n" +
            "  } else {\n" +
            "    vec3 norm = normalize(Normal);\n" +
            "    vec3 lightDir = normalize(vec3(0.5, 1.0, 0.3));\n" +
            "    float ambient = 0.5;\n" +
            "    float diff = max(dot(norm, lightDir), 0.0);\n" +
            "    FragColor = vec4(color.rgb * (ambient + diff * 0.5), color.a);\n" +
            "  }\n" +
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

        // 24 Vertices, 6 faces x 4 vertices per face. Format: x, y, z, nx, ny, nz, u, v
        float[] vertices = {
                // Front face (Z = 0.5)
                -0.5f, -0.5f, 0.5f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f,
                0.5f, -0.5f, 0.5f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f,
                0.5f, 0.5f, 0.5f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f,
                -0.5f, 0.5f, 0.5f, 0.0f, 0.0f, 1.0f, 0.0f, 1.0f,

                // Back face (Z = -0.5)
                -0.5f, -0.5f, -0.5f, 0.0f, 0.0f, -1.0f, 0.0f, 0.0f,
                0.5f, -0.5f, -0.5f, 0.0f, 0.0f, -1.0f, 1.0f, 0.0f,
                0.5f, 0.5f, -0.5f, 0.0f, 0.0f, -1.0f, 1.0f, 1.0f,
                -0.5f, 0.5f, -0.5f, 0.0f, 0.0f, -1.0f, 0.0f, 1.0f,

                // Left face (X = -0.5)
                -0.5f, -0.5f, -0.5f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f,
                -0.5f, -0.5f, 0.5f, -1.0f, 0.0f, 0.0f, 1.0f, 0.0f,
                -0.5f, 0.5f, 0.5f, -1.0f, 0.0f, 0.0f, 1.0f, 1.0f,
                -0.5f, 0.5f, -0.5f, -1.0f, 0.0f, 0.0f, 0.0f, 1.0f,

                // Right face (X = 0.5)
                0.5f, -0.5f, -0.5f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f,
                0.5f, -0.5f, 0.5f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f,
                0.5f, 0.5f, 0.5f, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f,
                0.5f, 0.5f, -0.5f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f,

                // Top face (Y = 0.5)
                -0.5f, 0.5f, -0.5f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f,
                0.5f, 0.5f, -0.5f, 0.0f, 1.0f, 0.0f, 1.0f, 0.0f,
                0.5f, 0.5f, 0.5f, 0.0f, 1.0f, 0.0f, 1.0f, 1.0f,
                -0.5f, 0.5f, 0.5f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f,

                // Bottom face (Y = -0.5)
                -0.5f, -0.5f, -0.5f, 0.0f, -1.0f, 0.0f, 0.0f, 0.0f,
                0.5f, -0.5f, -0.5f, 0.0f, -1.0f, 0.0f, 1.0f, 0.0f,
                0.5f, -0.5f, 0.5f, 0.0f, -1.0f, 0.0f, 1.0f, 1.0f,
                -0.5f, -0.5f, 0.5f, 0.0f, -1.0f, 0.0f, 0.0f, 1.0f,
        };

        int[] indices = {
                0, 1, 2, 2, 3, 0, // Front
                5, 4, 7, 7, 6, 5, // Back
                8, 9, 10, 10, 11, 8, // Left
                13, 12, 15, 15, 14, 13, // Right
                16, 17, 18, 18, 19, 16, // Top
                21, 20, 23, 23, 22, 21 // Bottom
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
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 8 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        // Normal attribute
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 8 * Float.BYTES, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);

        // Texture coordinates attribute
        glVertexAttribPointer(2, 2, GL_FLOAT, false, 8 * Float.BYTES, 6 * Float.BYTES);
        glEnableVertexAttribArray(2);

        MemoryUtil.memFree(verticesBuffer);
        MemoryUtil.memFree(indicesBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        // Do NOT unbind EBO while VAO is active
        glBindVertexArray(0);

        // Setup UI Quad (2D unit square from 0,0 to 1,1)
        float[] uiVertices = {
                // x, y (2D only, drawing over entire screen depth-wise disabled)
                0.0f, 1.0f, // Top-left
                0.0f, 0.0f, // Bottom-left
                1.0f, 0.0f, // Bottom-right
                0.0f, 1.0f, // Top-left
                1.0f, 0.0f, // Bottom-right
                1.0f, 1.0f // Top-right
        };

        uiVao = glGenVertexArrays();
        uiVbo = glGenBuffers();
        glBindVertexArray(uiVao);

        // Ensure shader receives padded Z component (0.0) through glVertexAttribPointer
        // if using vec3 aPos.
        // Or if we define a simpler shader for UI. For now we reuse the 3d shader which
        // needs 3 floats.
        // Wait, the 3D shader needs aNormal. A dedicated UI shader is better or we must
        // provide full 6-float stride.
        // Let's modify the 3D shader's layout locally, or just provide full stride.
        // Better: let's pad the uiVertices to 6 float stride.
        float[] paddedUiVertices = {
                // x, y, z, nx, ny, nz
                0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, // Top-left
                0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, // Bottom-left
                1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, // Bottom-right
                0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, // Top-left
                1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, // Bottom-right
                1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f // Top-right
        };

        FloatBuffer uiBuffer = MemoryUtil.memAllocFloat(paddedUiVertices.length);
        uiBuffer.put(paddedUiVertices).flip();

        glBindBuffer(GL_ARRAY_BUFFER, uiVbo);
        glBufferData(GL_ARRAY_BUFFER, uiBuffer, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 6 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 6 * Float.BYTES, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);

        MemoryUtil.memFree(uiBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);

        // Setup Text Quad with UV coords (standard OpenGL quad)
        float[] textVertices = {
                // x, y, z, nx, ny, nz, u, v
                -0.5f, -0.5f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, // Top-left (u=0, v=0)
                -0.5f, 0.5f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 1.0f, // Bottom-left (u=0, v=1)
                0.5f, 0.5f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f, // Bottom-right (u=1, v=1)
                -0.5f, -0.5f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, // Top-left
                0.5f, 0.5f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f, // Bottom-right
                0.5f, -0.5f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f // Top-right
        };

        textVao = glGenVertexArrays();
        textVbo = glGenBuffers();
        glBindVertexArray(textVao);

        FloatBuffer textBuffer = MemoryUtil.memAllocFloat(textVertices.length);
        textBuffer.put(textVertices).flip();

        glBindBuffer(GL_ARRAY_BUFFER, textVbo);
        glBufferData(GL_ARRAY_BUFFER, textBuffer, GL_STATIC_DRAW);

        // Stride is 8 floats now (x,y,z, nx,ny,nz, u,v)
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 8 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 8 * Float.BYTES, 3 * Float.BYTES);
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(2, 2, GL_FLOAT, false, 8 * Float.BYTES, 6 * Float.BYTES);
        glEnableVertexAttribArray(2);

        MemoryUtil.memFree(textBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
    }

    public void render(Window window, Camera camera, PlayerEntity playerEntity, GameState gameState) {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        if (window.isResized()) {
            glViewport(0, 0, window.getWidth(), window.getHeight());
            window.setResized(false);
        }

        glUseProgram(shaderProgram);

        int useTexLoc = glGetUniformLocation(shaderProgram, "useTexture");
        glUniform1i(useTexLoc, 0); // Disable texture for 3D world by default

        // Aspect ratio handling for ortho
        float aspectRatio = (float) window.getWidth() / window.getHeight();
        camera.setOrthographicProjection(-10f * aspectRatio, 10f * aspectRatio, -10f, 10f, -50f, 50f);
        camera.updateViewMatrix();

        float[] matrixBuffer = new float[16];

        // Distance-based lighting settings
        float maxLightDistance = 6.0f;
        Vector3f playerPos = playerEntity.getPosition();

        // Projection
        int projLoc = glGetUniformLocation(shaderProgram, "projection");
        glUniformMatrix4fv(projLoc, false, camera.getProjectionMatrix().get(matrixBuffer));

        // View
        int viewLoc = glGetUniformLocation(shaderProgram, "view");
        glUniformMatrix4fv(viewLoc, false, camera.getViewMatrix().get(matrixBuffer));

        int modelLoc = glGetUniformLocation(shaderProgram, "model");
        int colorLoc = glGetUniformLocation(shaderProgram, "color");

        glBindVertexArray(vao);

        // Draw Floor Grid (large flat quad technically built from a 3D cube scaled
        // super thin)
        float floorDist = new Vector3f(0.0f, -0.5f, 0.0f).distance(playerPos);
        float floorBrightness = Math.max(0.0f, Math.min(1.0f, 1.0f - (floorDist / maxLightDistance)));
        Matrix4f floorModel = new Matrix4f().identity().scale(40f, 0.1f, 40f).translate(0, -0.5f, 0);
        glUniformMatrix4fv(modelLoc, false, floorModel.get(matrixBuffer));
        glUniform4f(colorLoc, 0.3f * floorBrightness, 0.3f * floorBrightness, 0.3f * floorBrightness, 1.0f); // Gray
                                                                                                             // floor
                                                                                                             // attenuated
        glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);

        // Draw Player (cube standing on floor)
        // Unit cube is from Y -0.5 to 0.5. To place the bottom on Y=0, we translate Y
        // by +0.5.
        Matrix4f playerModel = new Matrix4f().identity()
                .translate(playerEntity.getPosition().x, 0.5f, playerEntity.getPosition().z)
                .scale(1.0f, 1.0f, 1.0f);
        glUniformMatrix4fv(modelLoc, false, playerModel.get(matrixBuffer));

        glUniform1i(useTexLoc, playerTextureId != -1 ? 1 : 0);
        if (playerTextureId != -1) {
            glBindTexture(GL_TEXTURE_2D, playerTextureId);
            glUniform4f(colorLoc, 1.0f, 1.0f, 1.0f, 1.0f); // Full brightness for player
        } else {
            glUniform4f(colorLoc, 1.0f, 0.0f, 0.0f, 1.0f); // Red player fallback
        }

        glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);
        glUniform1i(useTexLoc, 0);
        glBindTexture(GL_TEXTURE_2D, 0);

        // Draw Walls (tall walls blocks in back, cutaway blocks in front)
        List<WallEntity> walls = gameState.getWalls();
        if (walls != null && walls.size() > 0) {
            glUniform1i(useTexLoc, wallTextureId != -1 ? 1 : 0);
            if (wallTextureId != -1) {
                glBindTexture(GL_TEXTURE_2D, wallTextureId);
            }

            for (WallEntity wall : walls) {
                float dist = wall.getPosition().distance(playerPos);
                float brightness = Math.max(0.0f, Math.min(1.0f, 1.0f - (dist / maxLightDistance)));

                if (wallTextureId != -1) {
                    glUniform4f(colorLoc, brightness, brightness, brightness, 1.0f);
                } else {
                    glUniform4f(colorLoc, 0.0f, 0.0f, brightness, 1.0f); // Blue walls fallback attenuated
                }

                // In our isometric projection (rotateY(45)), the front camera-facing walls
                // forming the bottom 'V' are West(-X) and South(+Z).
                float wallHeight = 3.0f;
                if (wall.getPosition().x < 0 || wall.getPosition().z > 0) {
                    wallHeight = 0.2f;
                }

                Matrix4f wallModel = new Matrix4f().identity()
                        // Ensure visual bottom exactly matches Y=0 (bottom of cube translated up by
                        // half its height)
                        .translate(wall.getPosition().x, wallHeight / 2.0f, wall.getPosition().z)
                        .scale(wall.getWidth(), wallHeight, wall.getDepth());
                glUniformMatrix4fv(modelLoc, false, wallModel.get(matrixBuffer));
                glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);
            }
            glUniform1i(useTexLoc, 0);
            glBindTexture(GL_TEXTURE_2D, 0);
        }

        // Draw Terminals
        List<TerminalEntity> terminals = gameState.getTerminals();
        if (terminals != null) {
            glUniform1i(useTexLoc, panelTextureId != -1 ? 1 : 0);
            if (panelTextureId != -1) {
                glBindTexture(GL_TEXTURE_2D, panelTextureId);
            }

            float pulse = (float) (Math.sin(System.currentTimeMillis() / 200.0) * 0.2 + 0.8);

            for (TerminalEntity terminal : terminals) {
                if (panelTextureId != -1) {
                    glUniform4f(colorLoc, pulse, pulse, pulse, 1.0f); // Pulsing emissive glow
                } else {
                    glUniform4f(colorLoc, 0.0f, pulse, 0.0f, 1.0f); // Green terminal fallback emissive pulse
                }

                Matrix4f termModel = new Matrix4f().identity()
                        .translate(terminal.getPosition().x, terminal.getWidth() / 2.0f, terminal.getPosition().z)
                        .scale(terminal.getWidth(), 1.0f, terminal.getDepth());
                glUniformMatrix4fv(modelLoc, false, termModel.get(matrixBuffer));
                glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);
            }
            glUniform1i(useTexLoc, 0);
            glBindTexture(GL_TEXTURE_2D, 0);
        }

        // Draw Security Panels
        List<SecurityPanelEntity> securityPanels = gameState.getSecurityPanels();
        if (securityPanels != null) {
            glUniform1i(useTexLoc, panelTextureId != -1 ? 1 : 0);
            if (panelTextureId != -1) {
                glBindTexture(GL_TEXTURE_2D, panelTextureId);
            }

            float pulse = (float) (Math.sin(System.currentTimeMillis() / 200.0) * 0.2 + 0.8);

            for (SecurityPanelEntity securityPanel : securityPanels) {
                if (panelTextureId != -1) {
                    if (securityPanel.isOverridden()) {
                        glUniform4f(colorLoc, 0.5f * pulse, 1.0f * pulse, 0.5f * pulse, 1.0f); // Tinted Green
                    } else {
                        glUniform4f(colorLoc, pulse, pulse, pulse, 1.0f); // No tint
                    }
                } else {
                    if (securityPanel.isOverridden()) {
                        glUniform4f(colorLoc, 0.0f, pulse, 0.0f, 1.0f); // Green fallback
                    } else {
                        glUniform4f(colorLoc, pulse, 0.8f * pulse, 0.0f, 1.0f); // Yellow-Orange fallback
                    }
                }

                Matrix4f secModel = new Matrix4f().identity()
                        .translate(securityPanel.getPosition().x, securityPanel.getWidth() / 2.0f,
                                securityPanel.getPosition().z)
                        .scale(securityPanel.getWidth(), 1.0f, securityPanel.getDepth());
                glUniformMatrix4fv(modelLoc, false, secModel.get(matrixBuffer));
                glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);
            }
            glUniform1i(useTexLoc, 0);
            glBindTexture(GL_TEXTURE_2D, 0);
        }

        // Draw Saboteur Enemies
        List<EnemyEntity> enemies = gameState.getEnemies();
        if (enemies != null) {
            for (EnemyEntity enemy : enemies) {
                float dist = enemy.getPosition().distance(playerPos);
                float brightness = Math.max(0.0f, Math.min(1.0f, 1.0f - (dist / maxLightDistance)));

                Matrix4f enemyModel = new Matrix4f().identity()
                        // Ensure visual bottom exactly matches Y=0
                        .translate(enemy.getPosition().x, 0.5f, enemy.getPosition().z)
                        .scale(1.0f, 1.0f, 1.0f);
                glUniformMatrix4fv(modelLoc, false, enemyModel.get(matrixBuffer));

                // 1. X-Ray Silhouette Pass (Only draw where geometry OCCLUDES the enemy)
                glDepthFunc(GL_GREATER); // Pass depth test if further away than existing pixels
                glDepthMask(false); // DO NOT write this to the depth buffer

                glUniform1i(useTexLoc, saboteurTextureId != -1 ? 1 : 0);
                if (saboteurTextureId != -1) {
                    glBindTexture(GL_TEXTURE_2D, saboteurTextureId);
                    glUniform4f(colorLoc, brightness, (enemy.isEnraged ? 0.3f : 0.5f) * brightness,
                            (enemy.isEnraged ? 0.0f : 1.0f) * brightness, 0.3f); // Tinted Magenta Silhouette or Enraged
                                                                                 // Orange
                } else {
                    glUniform4f(colorLoc, brightness, (enemy.isEnraged ? 0.3f : 0.5f) * brightness,
                            (enemy.isEnraged ? 0.0f : 1.0f) * brightness, 0.3f); // Bright Pink Silhouette fallback
                }
                glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);

                // 2. Normal Pass (Draw normally on top of geometry, write to depth buffer)
                glDepthFunc(GL_LESS); // Revert to standard depth testing
                glDepthMask(true); // Re-enable depth writes

                glUniform1i(useTexLoc, saboteurTextureId != -1 ? 1 : 0);
                if (saboteurTextureId != -1) {
                    glBindTexture(GL_TEXTURE_2D, saboteurTextureId);
                    glUniform4f(colorLoc, brightness, (enemy.isEnraged ? 0.3f : 1.0f) * brightness,
                            (enemy.isEnraged ? 0.0f : 1.0f) * brightness, 1.0f);
                } else {
                    glUniform4f(colorLoc, brightness, (enemy.isEnraged ? 0.3f : 0.0f) * brightness,
                            (enemy.isEnraged ? 0.0f : 1.0f) * brightness, 1.0f); // Magenta Saboteur fallback
                }

                glDrawElements(GL_TRIANGLES, 36, GL_UNSIGNED_INT, 0);
                glUniform1i(useTexLoc, 0);
                glBindTexture(GL_TEXTURE_2D, 0);
            }
        }

        glBindVertexArray(0);
        glUseProgram(0);
    }

    public void renderUI(Window window, float remainingTime, GameStatus currentStatus, String uiMessage) {
        glDisable(GL_DEPTH_TEST);
        glUseProgram(shaderProgram);

        // Orthographic projection matching screen pixels coordinates (0 -> width, 0 ->
        // height)
        // Y goes from top (0) to bottom (height) or bottom (0) to top (height). Let's
        // do Standard 2D: bottom=0, top=height
        Matrix4f ortho = new Matrix4f().setOrtho2D(0, window.getWidth(), window.getHeight(), 0);

        float[] matrixBuffer = new float[16];
        int projLoc = glGetUniformLocation(shaderProgram, "projection");
        glUniformMatrix4fv(projLoc, false, ortho.get(matrixBuffer));

        // Identity view matrix for UI
        int viewLoc = glGetUniformLocation(shaderProgram, "view");
        Matrix4f viewMatrix = new Matrix4f().identity();
        glUniformMatrix4fv(viewLoc, false, viewMatrix.get(matrixBuffer));

        int modelLoc = glGetUniformLocation(shaderProgram, "model");
        int colorLoc = glGetUniformLocation(shaderProgram, "color");
        int useTexLoc = glGetUniformLocation(shaderProgram, "useTexture");
        glUniform1i(useTexLoc, 0);

        // Calculate Timer Bar width (shrinks from 100% to 0%)
        float maxTime = org.timeloop.game.LoopManager.LOOP_DURATION_SECONDS;
        float progress = Math.max(0, Math.min(1, remainingTime / maxTime));
        float barWidth = window.getWidth() * progress;
        float barHeight = 20.0f; // 20 pixels high

        // Model matrix to position and scale the UI quad
        // Place it at top of screen (Y = 0) spanning across the top edge.
        Matrix4f modelMatrix = new Matrix4f().identity()
                .translate(0, 0, 0)
                .scale(barWidth, barHeight, 1.0f);

        glUniformMatrix4fv(modelLoc, false, modelMatrix.get(matrixBuffer));

        glUniform4f(colorLoc, 0.0f, 1.0f, 1.0f, 1.0f); // Bright Cyan
        glBindVertexArray(uiVao);
        glDrawArrays(GL_TRIANGLES, 0, 6); // Draw 6 vertices of the UI timer-quad

        if (currentStatus == GameStatus.GAME_OVER) {
            // 1. Overlay
            Matrix4f overlayMatrix = new Matrix4f().identity()
                    .scale(window.getWidth(), window.getHeight(), 1.0f);
            glUniformMatrix4fv(modelLoc, false, overlayMatrix.get(matrixBuffer));
            glUniform4f(colorLoc, 1.0f, 0.0f, 0.0f, 0.4f); // Transparent Dark Red
            glDrawArrays(GL_TRIANGLES, 0, 6);

            // 2. Text "MISSION FAILED: Saboteur intercepted."
            if (gameOverTexture == -1) {
                gameOverTexture = TextRenderer.createTextTexture("MISSION FAILED: Saboteur intercepted.",
                        java.awt.Color.RED);
            }
            glUniform1i(useTexLoc, 1);
            glUniform4f(colorLoc, 1.0f, 1.0f, 1.0f, 1.0f); // White tint for texture
            glBindTexture(GL_TEXTURE_2D, gameOverTexture);

            Matrix4f textMatrix = new Matrix4f().identity()
                    .translate(window.getWidth() / 2f, window.getHeight() / 2f - 40, 0)
                    .scale(600, 80, 1.0f); // Adjust scale as needed
            glUniformMatrix4fv(modelLoc, false, textMatrix.get(matrixBuffer));

            glBindVertexArray(textVao);
            glDrawArrays(GL_TRIANGLES, 0, 6);

            // 3. Subtext "Press ENTER to return to Menu"
            if (returnPromptTexture == -1) {
                returnPromptTexture = TextRenderer.createTextTexture("Press ENTER to return to Menu",
                        java.awt.Color.WHITE);
            }
            glBindTexture(GL_TEXTURE_2D, returnPromptTexture);

            Matrix4f subTextMatrix = new Matrix4f().identity()
                    .translate(window.getWidth() / 2f, window.getHeight() / 2f + 40, 0)
                    .scale(400, 50, 1.0f);
            glUniformMatrix4fv(modelLoc, false, subTextMatrix.get(matrixBuffer));
            glDrawArrays(GL_TRIANGLES, 0, 6);

            glUniform1i(useTexLoc, 0);
            glBindTexture(GL_TEXTURE_2D, 0);

        } else if (currentStatus == GameStatus.VICTORY) {
            // 1. Overlay
            Matrix4f overlayMatrix = new Matrix4f().identity()
                    .scale(window.getWidth(), window.getHeight(), 1.0f);
            glUniformMatrix4fv(modelLoc, false, overlayMatrix.get(matrixBuffer));
            glUniform4f(colorLoc, 0.0f, 1.0f, 1.0f, 0.4f); // Transparent Cyan/Green
            glDrawArrays(GL_TRIANGLES, 0, 6);

            // 2. Text "ACCESS GRANTED: Station Secured."
            if (victoryTexture == -1) {
                victoryTexture = TextRenderer.createTextTexture("ACCESS GRANTED: Station Secured.",
                        java.awt.Color.CYAN);
            }
            glUniform1i(useTexLoc, 1);
            glUniform4f(colorLoc, 1.0f, 1.0f, 1.0f, 1.0f);
            glBindTexture(GL_TEXTURE_2D, victoryTexture);

            Matrix4f textMatrix = new Matrix4f().identity()
                    .translate(window.getWidth() / 2f, window.getHeight() / 2f - 40, 0)
                    .scale(600, 80, 1.0f);
            glUniformMatrix4fv(modelLoc, false, textMatrix.get(matrixBuffer));

            glBindVertexArray(textVao);
            glDrawArrays(GL_TRIANGLES, 0, 6);

            // 3. Subtext "Press ENTER to return to Menu"
            if (returnPromptTexture == -1) {
                returnPromptTexture = TextRenderer.createTextTexture("Press ENTER to return to Menu",
                        java.awt.Color.WHITE);
            }
            glBindTexture(GL_TEXTURE_2D, returnPromptTexture);

            Matrix4f subTextMatrix = new Matrix4f().identity()
                    .translate(window.getWidth() / 2f, window.getHeight() / 2f + 40, 0)
                    .scale(400, 50, 1.0f);
            glUniformMatrix4fv(modelLoc, false, subTextMatrix.get(matrixBuffer));
            glDrawArrays(GL_TRIANGLES, 0, 6);

            glUniform1i(useTexLoc, 0);
            glBindTexture(GL_TEXTURE_2D, 0);
        }

        if (uiMessage != null && !uiMessage.isEmpty()) {
            if (!uiMessage.equals(lastUiMessage)) {
                if (uiMessageTexture != -1) {
                    glDeleteTextures(uiMessageTexture);
                }
                uiMessageTexture = TextRenderer.createTextTexture(uiMessage, java.awt.Color.CYAN);
                lastUiMessage = uiMessage;
            }

            // Draw HUD Background Rectangle
            glUniform1i(useTexLoc, 0);
            glUniform4f(colorLoc, 0.0f, 0.0f, 0.0f, 0.6f); // Semi-transparent black

            Matrix4f bgMatrix = new Matrix4f().identity()
                    .translate(0, window.getHeight() - 60, 0)
                    .scale(window.getWidth(), 60, 1.0f);
            glUniformMatrix4fv(modelLoc, false, bgMatrix.get(matrixBuffer));

            glBindVertexArray(uiVao);
            glDrawArrays(GL_TRIANGLES, 0, 6);

            // Draw Text
            glUniform1i(useTexLoc, 1);
            glUniform4f(colorLoc, 1.0f, 1.0f, 1.0f, 1.0f);
            glBindTexture(GL_TEXTURE_2D, uiMessageTexture);

            Matrix4f textMatrix = new Matrix4f().identity()
                    .translate(window.getWidth() / 2f, window.getHeight() - 30, 0)
                    .scale(300, 30, 1.0f); // Scaled down by 50%
            glUniformMatrix4fv(modelLoc, false, textMatrix.get(matrixBuffer));

            glBindVertexArray(textVao);
            glDrawArrays(GL_TRIANGLES, 0, 6);
            glUniform1i(useTexLoc, 0);
            glBindTexture(GL_TEXTURE_2D, 0);
        } else {
            if (uiMessageTexture != -1) {
                glDeleteTextures(uiMessageTexture);
                uiMessageTexture = -1;
            }
            lastUiMessage = "";
        }

        glBindVertexArray(0);

        glUseProgram(0);
        glEnable(GL_DEPTH_TEST);
    }

    public void renderMenu(Window window) {
        glClearColor(0.05f, 0.05f, 0.1f, 1.0f); // Clear to dark blue/black
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        if (window.isResized()) {
            glViewport(0, 0, window.getWidth(), window.getHeight());
            window.setResized(false);
        }

        glDisable(GL_DEPTH_TEST);
        glUseProgram(shaderProgram);

        Matrix4f ortho = new Matrix4f().setOrtho2D(0, window.getWidth(), window.getHeight(), 0);
        float[] matrixBuffer = new float[16];
        int projLoc = glGetUniformLocation(shaderProgram, "projection");
        glUniformMatrix4fv(projLoc, false, ortho.get(matrixBuffer));

        int viewLoc = glGetUniformLocation(shaderProgram, "view");
        glUniformMatrix4fv(viewLoc, false, new Matrix4f().identity().get(matrixBuffer));

        int modelLoc = glGetUniformLocation(shaderProgram, "model");
        int colorLoc = glGetUniformLocation(shaderProgram, "color");
        int useTexLoc = glGetUniformLocation(shaderProgram, "useTexture");

        // 1. Draw Title "ASTRAL ANCHOR"
        if (titleTexture == -1) {
            titleTexture = TextRenderer.createTextTexture("ASTRAL ANCHOR", new java.awt.Color(200, 220, 255)); // sleek
                                                                                                               // light
                                                                                                               // blue/white
        }
        glUniform1i(useTexLoc, 1);
        glUniform4f(colorLoc, 1.0f, 1.0f, 1.0f, 1.0f);
        glBindTexture(GL_TEXTURE_2D, titleTexture);

        Matrix4f titleMatrix = new Matrix4f().identity()
                .translate(window.getWidth() / 2f, window.getHeight() / 2.0f - 50, 0)
                .scale(400, 80, 1.0f);
        glUniformMatrix4fv(modelLoc, false, titleMatrix.get(matrixBuffer));

        glBindVertexArray(textVao);
        glDrawArrays(GL_TRIANGLES, 0, 6);

        // 2. Draw Prompt "Press ENTER to Start"
        if (promptTexture == -1) {
            promptTexture = TextRenderer.createTextTexture("Press ENTER to Start", java.awt.Color.WHITE);
        }
        glBindTexture(GL_TEXTURE_2D, promptTexture);

        Matrix4f promptMatrix = new Matrix4f().identity()
                .translate(window.getWidth() / 2f, window.getHeight() / 2.0f + 50, 0)
                .scale(300, 50, 1.0f);
        glUniformMatrix4fv(modelLoc, false, promptMatrix.get(matrixBuffer));

        glDrawArrays(GL_TRIANGLES, 0, 6);

        glUniform1i(useTexLoc, 0);
        glBindTexture(GL_TEXTURE_2D, 0);
        glBindVertexArray(0);
        glUseProgram(0);
        glEnable(GL_DEPTH_TEST);
    }

    public void setWallTextureId(int wallTextureId) {
        this.wallTextureId = wallTextureId;
    }

    public void setPlayerTextureId(int playerTextureId) {
        this.playerTextureId = playerTextureId;
    }

    public void setSaboteurTextureId(int saboteurTextureId) {
        this.saboteurTextureId = saboteurTextureId;
    }

    public void setPanelTextureId(int panelTextureId) {
        this.panelTextureId = panelTextureId;
    }

    public void cleanup() {
        if (shaderProgram != 0) {
            glDeleteProgram(shaderProgram);
        }
        glDeleteBuffers(ebo);
        glDeleteBuffers(uiVbo);
        glDeleteBuffers(textVbo);
        glDeleteVertexArrays(vao);
        glDeleteVertexArrays(uiVao);
        glDeleteVertexArrays(textVao);

        if (gameOverTexture != -1)
            glDeleteTextures(gameOverTexture);
        if (victoryTexture != -1)
            glDeleteTextures(victoryTexture);
        if (wallTextureId != -1)
            glDeleteTextures(wallTextureId);
        if (playerTextureId != -1)
            glDeleteTextures(playerTextureId);
        if (saboteurTextureId != -1)
            glDeleteTextures(saboteurTextureId);
        if (panelTextureId != -1)
            glDeleteTextures(panelTextureId);
        if (uiMessageTexture != -1)
            glDeleteTextures(uiMessageTexture);
        if (titleTexture != -1)
            glDeleteTextures(titleTexture);
        if (promptTexture != -1)
            glDeleteTextures(promptTexture);
        if (returnPromptTexture != -1)
            glDeleteTextures(returnPromptTexture);
    }
}
