package org.timeloop.game;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.ArrayList;
import org.joml.Vector3f;

public class LevelLoader {
    public static void loadLevel(String filepath, GameState gameState) {
        // Clear existing lists in gameState
        gameState.getWalls().clear();
        gameState.getTerminals().clear();
        gameState.getSecurityPanels().clear();
        gameState.getEnemies().clear();

        List<String> lines = null;
        try {
            lines = Files.readAllLines(Paths.get(filepath));
        } catch (IOException e) {
            System.err.println("Failed to read level file: " + filepath + ". Trying fallback classpath resource...");
            try (java.io.InputStream in = LevelLoader.class.getClassLoader().getResourceAsStream(filepath)) {
                if (in != null) {
                    try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(in))) {
                        lines = new ArrayList<>();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            lines.add(line);
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        if (lines == null || lines.isEmpty()) {
            System.err.println("Could not load level file: " + filepath);
            return;
        }

        float tileSize = 2.0f;
        int rows = lines.size();
        int cols = 0;
        for (String line : lines) {
            if (line.length() > cols) {
                cols = line.length();
            }
        }

        float offsetX = -(cols * tileSize) / 2.0f;
        float offsetZ = -(rows * tileSize) / 2.0f;

        for (int z = 0; z < rows; z++) {
            String line = lines.get(z);
            for (int x = 0; x < line.length(); x++) {
                char ch = line.charAt(x);
                float posX = offsetX + (x * tileSize) + (tileSize / 2.0f);
                float posZ = offsetZ + (z * tileSize) + (tileSize / 2.0f);

                switch (ch) {
                    case '#':
                        gameState.getWalls().add(new WallEntity(posX, 0, posZ, tileSize, tileSize));
                        break;
                    case 'P':
                        gameState.getPlayerStartPosition().set(posX, 0, posZ);
                        break;
                    case 'E':
                        List<Vector3f> patrolRoute = new ArrayList<>();
                        patrolRoute.add(new Vector3f(posX, 0, posZ));
                        patrolRoute.add(new Vector3f(posX + (6.0f * tileSize), 0, posZ));
                        patrolRoute.add(new Vector3f(posX, 0, posZ));
                        patrolRoute.add(new Vector3f(posX, 0, posZ + (3.0f * tileSize)));
                        gameState.getEnemies().add(new EnemyEntity(posX, 0, posZ, patrolRoute));
                        break;
                    case '1':
                        gameState.getSecurityPanels().add(new SecurityPanelEntity(posX, 0, posZ));
                        break;
                    case '2':
                        gameState.getTerminals().add(new TerminalEntity(posX, 0, posZ));
                        break;
                    case '.':
                    default:
                        // Floor or empty space
                        break;
                }
            }
        }
    }
}
