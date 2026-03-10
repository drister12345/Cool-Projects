package org.timeloop.engine;

import org.timeloop.game.GameState;
import org.timeloop.game.PlayerKnowledge;
import org.timeloop.game.LoopManager;
import org.timeloop.game.PlayerEntity;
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
        boolean forceReset = false;
        if (window.isKeyPressed(GLFW_KEY_R)) {
            if (!isRPressed) {
                isRPressed = true;
                forceReset = true;
            }
        } else {
            isRPressed = false;
        }

        boolean didReset = loopManager.update(interval, forceReset);
        if (didReset) {
            playerEntity.setPosition(0, 0, 0);
        }

        float dx = 0;
        float dy = 0;
        float dz = 0;
        
        // Isometric movement approximation map
        // W/S move along the depth (Z or Y), A/D move along horizontal
        // A simple approach is mapping W/S to Z and A/D to X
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

        // Interaction logic
        if (window.isKeyPressed(GLFW_KEY_E)) {
            if (!isEPressed) {
                isEPressed = true;
                org.timeloop.game.TerminalEntity terminal = gameState.getTerminal();
                if (terminal != null) {
                    float dist = playerEntity.getPosition().distance(terminal.getPosition());
                    if (dist <= 2.0f) {
                        playerKnowledge.setKnowsSaboteurIdentity(true);
                        System.out.println("Terminal accessed! Player now knows the Saboteur's identity.");
                    }
                }

                org.timeloop.game.SecurityPanelEntity securityPanel = gameState.getSecurityPanel();
                if (securityPanel != null) {
                    float dist = playerEntity.getPosition().distance(securityPanel.getPosition());
                    if (dist <= 2.0f) {
                        if (!playerKnowledge.knowsSaboteurIdentity()) {
                            System.out.println("Access Denied: Saboteur identity required.");
                        } else {
                            if (!securityPanel.isOverridden()) {
                                System.out.println("Access Granted: Lockdown overridden!");
                                securityPanel.setOverridden(true);
                            }
                        }
                    }
                }
            }
        } else {
            isEPressed = false;
        }

        playerEntity.updatePosition(dx, 0, dz, interval, gameState);
        // Follow player with camera
        camera.setPosition(playerEntity.getPosition().x, 0, playerEntity.getPosition().z);
    }

    protected void render(Window window) {
        renderer.render(window, camera, playerEntity, gameState);
        window.update();
    }

    protected void cleanup() {
        renderer.cleanup();
        window.cleanup();
    }
}
