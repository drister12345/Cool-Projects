package org.timeloop.engine;

import org.timeloop.game.GameState;
import org.timeloop.game.PlayerKnowledge;
import org.timeloop.game.LoopManager;
import org.timeloop.game.PlayerEntity;
import org.timeloop.game.TerminalEntity;
import org.timeloop.game.SecurityPanelEntity;
import org.timeloop.game.EnemyEntity;
import org.timeloop.game.WallEntity;
import java.util.List;
import org.joml.Vector3f;
import static org.lwjgl.glfw.GLFW.*;

public class GameEngine implements Runnable {
    public static final int TARGET_FPS = 60;
    public static final int TARGET_UPS = 30;

    private final Window window;
    private final Thread gameLoopThread;
    private final Timer timer;
    private final Renderer renderer;
    private final GameState gameState;
    private final PlayerKnowledge playerKnowledge;
    private final LoopManager loopManager;
    private final Camera camera;
    private final PlayerEntity playerEntity;
    private boolean isEPressed = false;
    private boolean isRPressed = false;
    private AppState currentAppState = AppState.MAIN_MENU;
    private boolean wasEnterDownLastFrame = false;

    public GameEngine() {
        gameLoopThread = new Thread(this, "GAME_LOOP_THREAD");
        window = new Window("Isometric Time-Loop Engine", 800, 600, true);
        timer = new Timer();
        renderer = new Renderer();
        gameState = new GameState();
        playerKnowledge = new PlayerKnowledge();
        loopManager = new LoopManager(gameState, playerKnowledge);
        camera = new Camera();
        playerEntity = new PlayerEntity();
        Vector3f startPos = gameState.getPlayerStartPosition();
        playerEntity.setPosition(startPos.x, startPos.y, startPos.z);
    }

    public void start() {
        String osName = System.getProperty("os.name");
        if (osName.contains("Mac")) {
            gameLoopThread.run();
        } else {
            gameLoopThread.start();
        }
    }

    @Override
    public void run() {
        try {
            init();
            gameLoop();
        } catch (Exception excp) {
            excp.printStackTrace();
        } finally {
            cleanup();
        }
    }

    protected void init() throws Exception {
        window.init();
        timer.init();
        renderer.init(window);
        
        // Load textures
        int wallTextureId = TextureLoader.loadTexture("wall.png");
        renderer.setWallTextureId(wallTextureId);
        
        int playerTextureId = TextureLoader.loadTexture("player.png");
        renderer.setPlayerTextureId(playerTextureId);
        
        int saboteurTextureId = TextureLoader.loadTexture("saboteur.png");
        renderer.setSaboteurTextureId(saboteurTextureId);
        
        int panelTextureId = TextureLoader.loadTexture("panel.png");
        renderer.setPanelTextureId(panelTextureId);
    }

    protected void gameLoop() {
        float elapsedTime;
        float accumulator = 0f;
        float interval = 1f / TARGET_UPS;

        boolean running = true;
        while (running && !window.windowShouldClose()) {
            elapsedTime = timer.getElapsedTime();
            accumulator += elapsedTime;

            input(window);

            while (accumulator >= interval) {
                update(interval);
                accumulator -= interval;
            }

            render(window);

            if (!window.isvSync()) {
                sync();
            }
        }
    }

    private void sync() {
        float loopSlot = 1f / TARGET_FPS;
        double endTime = timer.getLastLoopTime() + loopSlot;
        while (timer.getTime() < endTime) {
            try {
                Thread.sleep(1);
            } catch (InterruptedException ie) {
            }
        }
    }

    protected void input(Window window) {
        // Handle input here or pass to game logic
    }

    protected void update(float interval) {
        boolean isEnterDown = window.isKeyPressed(GLFW_KEY_ENTER);

        if (currentAppState == AppState.IN_GAME) {
            loopManager.update(interval, false);

            if (loopManager.getCurrentStatus() == org.timeloop.game.GameStatus.GAME_OVER || loopManager.getCurrentStatus() == org.timeloop.game.GameStatus.VICTORY) {
                if (isEnterDown && !wasEnterDownLastFrame) {
                    loopManager.resetRoom();
                    Vector3f startPos = gameState.getPlayerStartPosition();
                    playerEntity.setPosition(startPos.x, startPos.y, startPos.z);
                    currentAppState = AppState.MAIN_MENU;
                }
            }

            if (loopManager.getCurrentStatus() == org.timeloop.game.GameStatus.PLAYING) {
                float dx = 0;
                float dy = 0;
                float dz = 0;
                
                // Isometric movement approximation map
                // W/S move along the depth (Z or Y), A/D move along horizontal
                if (window.isKeyPressed(GLFW_KEY_W)) {
                    dz -= 1;
                }
                if (window.isKeyPressed(GLFW_KEY_S)) {
                    dz += 1;
                }
                
                if (window.isKeyPressed(GLFW_KEY_A)) {
                    dx -= 1;
                }
                if (window.isKeyPressed(GLFW_KEY_D)) {
                    dx += 1;
                }

                // Interaction logic (E key logic removed as interacting with monitors is now handled by physical collision mechanics)
                if (window.isKeyPressed(GLFW_KEY_E)) {
                    if (!isEPressed) {
                        isEPressed = true;
                    }
                } else {
                    isEPressed = false;
                }

                playerEntity.updatePosition(dx, 0, dz, interval, gameState);

                // Consolidate solid interactable and wall boundaries
                List<org.timeloop.game.Collider> solidObstacles = new java.util.ArrayList<>();
                if (gameState.getWalls() != null) {
                    for (WallEntity w : gameState.getWalls()) {
                        solidObstacles.add(w.getCollider());
                    }
                }
                if (gameState.getTerminals() != null) {
                    for (TerminalEntity t : gameState.getTerminals()) {
                        solidObstacles.add(t.getCollider());
                    }
                }
                if (gameState.getSecurityPanels() != null) {
                    for (SecurityPanelEntity sp : gameState.getSecurityPanels()) {
                        solidObstacles.add(sp.getCollider());
                    }
                }

                // Update enemies and check collisions
                List<EnemyEntity> enemies = gameState.getEnemies();
                if (enemies != null) {
                    for (EnemyEntity enemy : enemies) {
                        boolean spotted = enemy.update(interval, solidObstacles, playerEntity.getPosition());
                        
                        if (spotted || enemy.getCollider().intersects(playerEntity.getCollider())) {
                            System.out.println("Spotted by Saboteur! Loop Reset.");
                            loopManager.triggerTimeLoop();
                            break;
                        }
                    }
                }
                
                // Create a slightly larger bounds box for collision triggers against solid obstacles
                org.timeloop.game.Collider playerTouchBox = new org.timeloop.game.Collider(playerEntity.getPosition(), playerEntity.getCollider().getWidth() + 0.2f, playerEntity.getCollider().getDepth() + 0.2f);

                // Security Panel Collision (Hack Effect)
                if (gameState.getSecurityPanels() != null && loopManager.getCurrentStatus() == org.timeloop.game.GameStatus.PLAYING) {
                    for (SecurityPanelEntity panel : gameState.getSecurityPanels()) {
                        if (panel.isActive() && playerTouchBox.intersects(panel.getCollider())) {
                            org.timeloop.game.SoundEngine.playSound("success.wav");
                            System.out.println("SECURITY OVERRIDE: Saboteur protocols corrupted.");
                            loopManager.isSecurityDisabled = true;
                            if (enemies != null) {
                                for (EnemyEntity enemy : enemies) {
                                    enemy.investigate(panel.getPosition());
                                }
                            }
                            loopManager.uiMessage = "SECURITY OVERRIDE: Saboteur protocols corrupted.";
                            loopManager.uiMessageTimer = 3.0f;
                            panel.setActive(false);
                            panel.getPosition().y = -1000f; // Move it out of bounds
                            panel.getCollider().setPosition(panel.getPosition().x, panel.getPosition().y, panel.getPosition().z);
                        }
                    }
                }

                // Right Terminal Collision (Main Objective)
                if (gameState.getTerminals() != null && loopManager.getCurrentStatus() == org.timeloop.game.GameStatus.PLAYING) {
                    for (TerminalEntity terminal : gameState.getTerminals()) {
                        if (playerTouchBox.intersects(terminal.getCollider())) {
                            if (loopManager.isSecurityDisabled) {
                                System.out.println("ACCESS GRANTED: Mainframe Secured. You Win!");
                                loopManager.triggerVictory();
                            } else {
                                if (loopManager.uiMessageTimer <= 0) {
                                    org.timeloop.game.SoundEngine.playSound("alarm.wav");
                                    System.out.println("ACCESS DENIED: Mainframe locked.");
                                    loopManager.uiMessage = "ACCESS DENIED: Mainframe locked.";
                                    loopManager.uiMessageTimer = 2.0f; // Debounce timer
                                }
                            }
                        }
                    }
                }
                
                // Follow player with camera
                camera.setPosition(playerEntity.getPosition().x, 0, playerEntity.getPosition().z);
            }

            // Follow player with camera
            camera.setPosition(playerEntity.getPosition().x, 0, playerEntity.getPosition().z);

            // ESC key checks to return to menu
            if (window.isKeyPressed(GLFW_KEY_ESCAPE)) {
                currentAppState = AppState.MAIN_MENU;
            }

        } else if (currentAppState == AppState.MAIN_MENU) {
            if (isEnterDown && !wasEnterDownLastFrame) {
                loopManager.resetRoom();
                Vector3f startPos = gameState.getPlayerStartPosition();
                playerEntity.setPosition(startPos.x, startPos.y, startPos.z);
                currentAppState = AppState.IN_GAME;
            }
        }

        wasEnterDownLastFrame = isEnterDown;
    }

    protected void render(Window window) {
        if (currentAppState == AppState.IN_GAME) {
            renderer.render(window, camera, playerEntity, gameState);
            renderer.renderUI(window, loopManager.getRemainingTime(), loopManager.getCurrentStatus(), loopManager.uiMessage);
        } else if (currentAppState == AppState.MAIN_MENU) {
            renderer.renderMenu(window);
        }
        window.update();
    }

    protected void cleanup() {
        renderer.cleanup();
        window.cleanup();
    }
}
