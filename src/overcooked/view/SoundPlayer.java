package overcooked.view;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

import overcooked.model.order.Order;
import overcooked.model.order.OrderListener;

/** Synthesized 8-bit sound effects and background music for the game. */
public final class SoundPlayer implements OrderListener {

    private static final float SAMPLE_RATE = 22050f;
    private static final AudioFormat AUDIO_FORMAT = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);

    private final ExecutorService audioExecutor;
    private volatile boolean muted = false;
    private volatile boolean musicPlaying = false;
    private volatile boolean musicPaused = false;
    private Thread musicThread;

    public SoundPlayer() {
        this.audioExecutor = Executors.newSingleThreadExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "Overcooked-Audio-SFX");
                t.setDaemon(true);
                return t;
            }
        });
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (muted) {
            stopMusic();
        }
    }

    public void toggleMute() {
        setMuted(!muted);
    }

    // ---------- OrderListener Callbacks ----------

    @Override
    public void onOrderCompleted(Order order, int points) {
        playToneSequence(new double[]{523.25, 659.25, 783.99, 1046.50}, new int[]{70, 70, 70, 160}, 0.35);
    }

    @Override
    public void onOrderExpired(Order order, int penalty) {
        playToneSequence(new double[]{311.13, 277.18, 220.00}, new int[]{110, 110, 220}, 0.35);
    }

    @Override
    public void onWrongDish(int penalty) {
        playToneSequence(new double[]{246.94, 185.00}, new int[]{120, 180}, 0.35);
    }

    // ---------- Gameplay Sound Effects ----------

    public void playOrderSpawned() {
        playToneSequence(new double[]{523.25, 659.25}, new int[]{60, 90}, 0.25);
    }

    public void playPickUp() {
        playToneSequence(new double[]{440.0, 587.33}, new int[]{45, 55}, 0.25);
    }

    public void playDrop() {
        playToneSequence(new double[]{392.0, 293.66}, new int[]{45, 55}, 0.25);
    }

    public void playChop() {
        playToneSequence(new double[]{220.0, 146.83}, new int[]{35, 45}, 0.30);
    }

    public void playCookTick() {
        playToneSequence(new double[]{880.0}, new int[]{35}, 0.15);
    }

    public void playCookReady() {
        playToneSequence(new double[]{659.25, 880.0}, new int[]{75, 120}, 0.30);
    }

    public void playBurnWarning() {
        playToneSequence(new double[]{440.0, 349.23, 440.0}, new int[]{80, 80, 100}, 0.35);
    }

    public void playTrash() {
        playToneSequence(new double[]{261.63, 196.0}, new int[]{70, 100}, 0.25);
    }

    public void playButtonClick() {
        playToneSequence(new double[]{659.25}, new int[]{40}, 0.20);
    }

    public void playGameOver() {
        playToneSequence(new double[]{523.25, 493.88, 440.0, 392.0, 349.23}, new int[]{120, 120, 120, 120, 300}, 0.35);
    }

    // ---------- Background Music Loop ----------

    public synchronized void startMusic() {
        if (muted || musicPlaying) {
            return;
        }
        musicPlaying = true;
        musicPaused = false;
        musicThread = new Thread(new Runnable() {
            @Override
            public void run() {
                runMusicLoop();
            }
        }, "Overcooked-Audio-BGM");
        musicThread.setDaemon(true);
        musicThread.start();
    }

    public synchronized void setMusicPaused(boolean paused) {
        this.musicPaused = paused;
    }

    public synchronized void stopMusic() {
        musicPlaying = false;
        if (musicThread != null) {
            musicThread.interrupt();
            musicThread = null;
        }
    }

    public void shutdown() {
        stopMusic();
        audioExecutor.shutdownNow();
    }

    private void runMusicLoop() {
        double[] melody = {
                523.25, 659.25, 783.99, 659.25,
                587.33, 698.46, 880.00, 698.46,
                523.25, 659.25, 783.99, 1046.50,
                987.77, 783.99, 659.25, 587.33
        };
        int noteDurationMs = 190;
        int index = 0;

        while (musicPlaying && !Thread.currentThread().isInterrupted()) {
            if (muted || musicPaused) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                continue;
            }

            double freq = melody[index % melody.length];
            byte[] pcm = synthesizeSquareWave(freq, noteDurationMs - 25, 0.10);
            writePcmBlocking(pcm);
            index++;

            try {
                Thread.sleep(25);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    // ---------- PCM Synthesis Helpers ----------

    private void playToneSequence(final double[] frequencies, final int[] durationsMs, final double volume) {
        if (muted) {
            return;
        }
        audioExecutor.submit(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < frequencies.length; i++) {
                    if (muted) {
                        break;
                    }
                    byte[] pcm = synthesizeSquareWave(frequencies[i], durationsMs[i], volume);
                    writePcmBlocking(pcm);
                }
            }
        });
    }

    private static byte[] synthesizeSquareWave(double freqHz, int durationMs, double volume) {
        int numSamples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        byte[] buffer = new byte[numSamples];
        double periodSamples = SAMPLE_RATE / freqHz;
        int amplitude = (int) (127 * Math.max(0.0, Math.min(1.0, volume)));

        for (int i = 0; i < numSamples; i++) {
            double posInPeriod = i % periodSamples;
            double envelope = 1.0;
            int fadeSamples = Math.min(numSamples / 5, 200);
            if (i < fadeSamples) {
                envelope = (double) i / fadeSamples;
            } else if (i > numSamples - fadeSamples) {
                envelope = (double) (numSamples - i) / fadeSamples;
            }
            int sampleVal = (posInPeriod < periodSamples / 2.0) ? amplitude : -amplitude;
            buffer[i] = (byte) (sampleVal * envelope);
        }
        return buffer;
    }

    private static void writePcmBlocking(byte[] pcmData) {
        try {
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, AUDIO_FORMAT);
            if (!AudioSystem.isLineSupported(info)) {
                return;
            }
            SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(AUDIO_FORMAT);
            line.start();
            line.write(pcmData, 0, pcmData.length);
            line.drain();
            line.stop();
            line.close();
        } catch (Exception ignored) {
            // Audio device unavailable on headless systems; fail silently.
        }
    }
}