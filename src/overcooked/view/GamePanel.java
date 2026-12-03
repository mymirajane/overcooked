package overcooked.view;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

import overcooked.input.KeyScheme;
import overcooked.input.KeyboardInput;
import overcooked.model.GameWorld;
import overcooked.model.Level;
import overcooked.model.LevelProgress;
import overcooked.model.Player;
import overcooked.model.PlayerInput;
import overcooked.model.item.Ingredient;
import overcooked.model.item.Stage;
import overcooked.model.station.ChoppingStation;
import overcooked.model.station.Station;
import overcooked.model.station.StoveStation;

/** Swing panel hosting the 60 FPS game loop, screen transitions, audio, and pixel scaling. */
public final class GamePanel extends JPanel {
    private static final int SCALE = 3;
    private static final int FPS = 60;

    private final BufferedImage canvas = new BufferedImage(Theme.WIDTH, Theme.HEIGHT, BufferedImage.TYPE_INT_ARGB);
    private final KeyboardInput keyboard = new KeyboardInput();
    private final GameRenderer renderer = new GameRenderer();
    private final SoundPlayer sound = new SoundPlayer();
    private final LevelProgress progress = new LevelProgress();

    private Screen screen = Screen.TITLE;
    private int selectedLevelIndex = 0;
    private Level currentLevel = Level.LEVEL_1;
    private GameWorld world;
    private Effects effects = new Effects();
    private PopupFeed popups = new PopupFeed();

    private long lastTickNanos = System.nanoTime();
    private double elapsedTime = 0;
    private double chopSoundCooldown = 0;
    private double steamCooldown = 0;
    private boolean completionRecorded = false;

    public GamePanel() {
        setPreferredSize(new Dimension(Theme.WIDTH * SCALE, Theme.HEIGHT * SCALE));
        setFocusable(true);
        setBackground(Theme.INK);

        addKeyListener(keyboard);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleMetaKey(e.getKeyCode());
            }
        });

        startLevel(Level.LEVEL_1);
        screen = Screen.TITLE;

        Timer timer = new Timer(1000 / FPS, e -> tick());
        timer.start();
    }

    private void startLevel(Level level) {
        currentLevel = level;
        world = new GameWorld(level, new Random());
        effects = new Effects();
        popups = new PopupFeed();
        world.getOrders().addListener(sound);
        world.getOrders().addListener(popups);
        keyboard.clear();
        completionRecorded = false;
        screen = Screen.PLAYING;
        sound.startMusic();
        sound.setMusicPaused(false);
    }

    private void handleMetaKey(int code) {
        if (code == KeyEvent.VK_M) {
            sound.toggleMute();
            if (!sound.isMuted() && screen == Screen.PLAYING) {
                sound.startMusic();
            }
            return;
        }

        switch (screen) {
            case TITLE -> {
                if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                    sound.playButtonClick();
                    screen = Screen.LEVEL_SELECT;
                }
            }
            case LEVEL_SELECT -> {
                if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
                    selectedLevelIndex = (selectedLevelIndex - 1 + Level.ALL.size()) % Level.ALL.size();
                    sound.playButtonClick();
                } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                    selectedLevelIndex = (selectedLevelIndex + 1) % Level.ALL.size();
                    sound.playButtonClick();
                } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                    if (progress.isUnlocked(selectedLevelIndex)) {
                        sound.playButtonClick();
                        startLevel(Level.ALL.get(selectedLevelIndex));
                    }
                } else if (code == KeyEvent.VK_S) {
                    sound.playButtonClick();
                    startLevel(Level.DEFAULT_SANDBOX);
                } else if (code == KeyEvent.VK_ESCAPE) {
                    sound.playButtonClick();
                    screen = Screen.TITLE;
                }
            }
            case PLAYING -> {
                if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
                    screen = Screen.PAUSED;
                    sound.setMusicPaused(true);
                }
            }
            case PAUSED -> {
                if (code == KeyEvent.VK_P || code == KeyEvent.VK_ENTER) {
                    screen = Screen.PLAYING;
                    sound.setMusicPaused(false);
                } else if (code == KeyEvent.VK_R) {
                    startLevel(currentLevel);
                } else if (code == KeyEvent.VK_ESCAPE) {
                    sound.stopMusic();
                    screen = Screen.LEVEL_SELECT;
                }
            }
            case OVER -> {
                if (code == KeyEvent.VK_R) {
                    sound.playButtonClick();
                    startLevel(currentLevel);
                } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ESCAPE) {
                    sound.playButtonClick();
                    screen = Screen.LEVEL_SELECT;
                }
            }
        }
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - lastTickNanos) / 1_000_000_000.0);
        lastTickNanos = now;
        elapsedTime += dt;

        if (screen == Screen.PLAYING && world != null) {
            PlayerInput p1 = keyboard.poll(KeyScheme.PLAYER_ONE);
            PlayerInput p2 = keyboard.poll(KeyScheme.PLAYER_TWO);

            if (p1.interact() || p2.interact()) {
                sound.playPickUp();
            }

            world.update(dt, p1, p2);
            updateVisualFeedback(dt);

            if (world.isOver()) {
                screen = Screen.OVER;
                sound.stopMusic();
                sound.playGameOver();
                if (!completionRecorded) {
                    completionRecorded = true;
                    int idx = Level.ALL.indexOf(currentLevel);
                    if (idx >= 0) {
                        progress.recordCompletion(idx, world.getStars());
                    }
                }
            }
        }

        effects.update(dt);
        popups.update(dt);
        repaint();
    }

    private void updateVisualFeedback(double dt) {
        chopSoundCooldown = Math.max(0, chopSoundCooldown - dt);
        steamCooldown = Math.max(0, steamCooldown - dt);

        for (Player player : world.getPlayers()) {
            if (player.isWorking()) {
                Station target = player.targetStation(world.getMap());
                if (target instanceof ChoppingStation && target.getItem() instanceof Ingredient ing) {
                    double sx = Theme.KITCHEN_X + (target.getCol() + 0.5) * Theme.TILE;
                    double sy = Theme.KITCHEN_Y + (target.getRow() + 0.4) * Theme.TILE;
                    if (chopSoundCooldown <= 0) {
                        sound.playChop();
                        effects.spawnChopCrumbs(sx, sy, ing.getType());
                        chopSoundCooldown = 0.22;
                    }
                }
            }
        }

        if (steamCooldown <= 0) {
            for (Station station : world.getMap().getStations()) {
                if (station instanceof StoveStation && station.getItem() instanceof Ingredient ing) {
                    double sx = Theme.KITCHEN_X + (station.getCol() + 0.5) * Theme.TILE;
                    double sy = Theme.KITCHEN_Y + (station.getRow() + 0.3) * Theme.TILE;
                    effects.spawnSteam(sx, sy, ing.getStage() == Stage.BURNT);
                }
            }
            steamCooldown = 0.35;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D cg = canvas.createGraphics();
        renderer.render(cg, screen, world, progress, selectedLevelIndex, effects, popups, sound.isMuted(), elapsedTime);
        cg.dispose();

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        int scale = Math.max(1, Math.min(getWidth() / Theme.WIDTH, getHeight() / Theme.HEIGHT));
        int drawW = Theme.WIDTH * scale;
        int drawH = Theme.HEIGHT * scale;
        int offsetX = (getWidth() - drawW) / 2;
        int offsetY = (getHeight() - drawH) / 2;
        g2.drawImage(canvas, offsetX, offsetY, drawW, drawH, null);
    }

    public void shutdown() {
        sound.shutdown();
    }
}