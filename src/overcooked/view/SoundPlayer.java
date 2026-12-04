package overcooked.view;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

import overcooked.model.order.Order;
import overcooked.model.order.OrderListener;

/** Retro chiptune synthesizer via javax.sound with multi-channel Windows WinMM MIDI fallback. */
public final class SoundPlayer implements OrderListener {
    private static final float SAMPLE_RATE = 44100f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 2, true, false);

    private static final class Tone {
        final double freq;
        final int ms;
        final double volume;
        final int percussionNote; // >0 for MIDI percussion (e.g. 76 = Hi Wood Block)

        Tone(double freq, int ms, double volume, int percussionNote) {
            this.freq = freq;
            this.ms = ms;
            this.volume = volume;
            this.percussionNote = percussionNote;
        }
    }

    // Upbeat 32-step kitchen melody (note freq, duration ms, bass note MIDI)
    private static final double[][] BGM_SCORE = {
        {523.25, 150, 48}, {659.25, 150, 0},  {783.99, 150, 55}, {659.25, 150, 0},
        {880.00, 150, 53}, {783.99, 150, 0},  {659.25, 300, 48},
        {587.33, 150, 50}, {698.46, 150, 0},  {880.00, 150, 57}, {783.99, 150, 0},
        {698.46, 150, 55}, {587.33, 150, 0},  {493.88, 300, 43},
        {523.25, 150, 48}, {659.25, 150, 0},  {783.99, 150, 55}, {1046.50, 150, 0},
        {987.77, 150, 53}, {880.00, 150, 0},  {783.99, 300, 48},
        {698.46, 150, 50}, {659.25, 150, 0},  {587.33, 150, 55}, {493.88, 150, 0},
        {523.25, 300, 48}, {0, 150, 0},       {783.99, 150, 55}
    };

    private final BlockingQueue<Tone> sfxQueue = new LinkedBlockingQueue<>();
    private final Thread audioThread;

    private volatile boolean running = true;
    private volatile boolean muted = false;
    private volatile boolean musicPlaying = false;
    private volatile boolean musicPaused = false;

    public SoundPlayer() {
        audioThread = new Thread(this::runAudioEngine, "overcooked-audio");
        audioThread.setDaemon(true);
        audioThread.start();
    }

    public boolean isMuted() { return muted; }
    public void toggleMute() { muted = !muted; }
    public void startMusic() { musicPlaying = true; musicPaused = false; }
    public void stopMusic() { musicPlaying = false; }
    public void setMusicPaused(boolean paused) { musicPaused = paused; }

    public void playButtonClick() {
        enqueue(880.0, 55, 0.35, 77); // Low Wood Block click
    }

    public void playPickUp() {
        enqueue(440.0, 50, 0.38, 0);
        enqueue(659.25, 70, 0.40, 0);
    }

    public void playChop() {
        enqueue(210.0, 55, 0.45, 76); // Hi Wood Block chop sound!
    }

    public void playGameOver() {
        enqueue(523.25, 150, 0.42, 0);
        enqueue(466.16, 150, 0.42, 0);
        enqueue(392.00, 150, 0.42, 0);
        enqueue(329.63, 320, 0.45, 0);
    }

    @Override
    public void onOrderCompleted(Order order, int points) {
        enqueue(523.25, 75, 0.45, 0);
        enqueue(659.25, 75, 0.45, 0);
        enqueue(783.99, 75, 0.45, 0);
        enqueue(1046.50, 180, 0.50, 0);
    }

    @Override
    public void onOrderExpired(Order order, int penalty) {
        enqueue(293.66, 140, 0.45, 0);
        enqueue(220.00, 240, 0.45, 0);
    }

    @Override
    public void onWrongDish(int penalty) {
        enqueue(185.00, 110, 0.48, 0);
        enqueue(155.56, 200, 0.48, 0);
    }

    public void shutdown() {
        running = false;
        musicPlaying = false;
        audioThread.interrupt();
    }

    private void enqueue(double freq, int ms, double volume, int percussionNote) {
        if (!muted && running) {
            sfxQueue.offer(new Tone(freq, ms, volume, percussionNote));
        }
    }

    private void runAudioEngine() {
        try {
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, FORMAT);
            SourceDataLine sfxLine = (SourceDataLine) AudioSystem.getLine(info);
            sfxLine.open(FORMAT, 8192);
            sfxLine.start();
            runPcmMode(sfxLine);
        } catch (Exception ignored) {
            runWinMmMidiMode();
        }
    }

    // Standard JDK 17/21 PCM 8-bit chiptune mode
    private void runPcmMode(SourceDataLine sfxLine) {
        Thread bgm = new Thread(() -> {
            try {
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, FORMAT);
                SourceDataLine bgmLine = (SourceDataLine) AudioSystem.getLine(info);
                bgmLine.open(FORMAT, 16384);
                bgmLine.start();
                int idx = 0;
                while (running) {
                    if (!musicPlaying || musicPaused || muted) { Thread.sleep(50); continue; }
                    double[] step = BGM_SCORE[idx++ % BGM_SCORE.length];
                    writeSquareWave(bgmLine, step[0], (int) step[1], 0.16);
                }
                bgmLine.close();
            } catch (Exception ignored) {}
        }, "overcooked-bgm-pcm");
        bgm.setDaemon(true);
        bgm.start();

        try {
            while (running) {
                Tone t = sfxQueue.take();
                if (!muted) writeSquareWave(sfxLine, t.freq, t.ms, t.volume);
            }
        } catch (InterruptedException ignored) {
        } finally {
            sfxLine.close();
        }
    }

    private static void writeSquareWave(SourceDataLine line, double freq, int ms, double volume) {
        int samples = (int) ((ms / 1000.0) * SAMPLE_RATE);
        byte[] buf = new byte[samples * 4];
        if (freq > 0) {
            double period = SAMPLE_RATE / freq;
            double amp = 32767.0 * volume;
            for (int i = 0; i < samples; i++) {
                double env = i > samples - 160 ? (samples - i) / 160.0 : 1.0;
                short sample = (short) Math.round(((i % period) < (period / 2.0) ? amp : -amp) * env);
                byte lo = (byte) (sample & 0xFF);
                byte hi = (byte) ((sample >> 8) & 0xFF);
                int idx = i * 4;
                buf[idx] = lo; buf[idx + 1] = hi; buf[idx + 2] = lo; buf[idx + 3] = hi;
            }
        }
        line.write(buf, 0, buf.length);
    }

    // Single-handle multi-channel Windows WinMM MIDI mode (Ch 0: Marimba BGM, Ch 1: Bass, Ch 2: Synth SFX, Ch 9: Percussion)
    private void runWinMmMidiMode() {
        try (Arena arena = Arena.ofConfined()) {
            Linker linker = Linker.nativeLinker();
            SymbolLookup winmm = SymbolLookup.libraryLookup("winmm", arena);
            MethodHandle openFn = linker.downcallHandle(
                winmm.find("midiOutOpen").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT,
                    ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT));
            MethodHandle shortMsg = linker.downcallHandle(
                winmm.find("midiOutShortMsg").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT));
            MethodHandle closeFn = linker.downcallHandle(
                winmm.find("midiOutClose").orElseThrow(),
                FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG));

            MemorySegment hPtr = arena.allocate(ValueLayout.JAVA_LONG);
            if ((int) openFn.invokeExact(hPtr, -1, 0L, 0L, 0) != 0) return;
            long handle = hPtr.get(ValueLayout.JAVA_LONG, 0);

            // Set distinct instruments on separate MIDI channels
            int u1 = (int) shortMsg.invokeExact(handle, 0xC0 | (12 << 8)); // Ch 0: Marimba (melody)
            int u2 = (int) shortMsg.invokeExact(handle, 0xC1 | (33 << 8)); // Ch 1: Acoustic Bass
            int u3 = (int) shortMsg.invokeExact(handle, 0xC2 | (80 << 8)); // Ch 2: Square Synth (SFX)

            int bgmIdx = 0;
            long nextBgmTime = System.currentTimeMillis();
            int prevMelodyNote = -1;
            int prevBassNote = -1;

            while (running) {
                long now = System.currentTimeMillis();

                // 1. Process all pending SFX immediately
                Tone sfx;
                while ((sfx = sfxQueue.poll()) != null) {
                    if (muted) continue;
                    if (sfx.percussionNote > 0) {
                        // Channel 9 = GM Percussion (76 = Hi Wood Block chop, 77 = Low Wood Block click)
                        int pOn = (int) shortMsg.invokeExact(handle, 0x99 | (sfx.percussionNote << 8) | (115 << 16));
                    } else if (sfx.freq > 0) {
                        int n = freqToMidi(sfx.freq);
                        int vel = Math.min(127, (int) (sfx.volume * 240));
                        int sOn = (int) shortMsg.invokeExact(handle, 0x92 | (n << 8) | (vel << 16));
                        Thread.sleep(Math.min(sfx.ms, 90));
                        int sOff = (int) shortMsg.invokeExact(handle, 0x82 | (n << 8));
                    }
                }

                // 2. Step BGM melody + bass on schedule
                if (musicPlaying && !musicPaused && !muted) {
                    if (now >= nextBgmTime) {
                        if (prevMelodyNote > 0) {
                            int mOff = (int) shortMsg.invokeExact(handle, 0x80 | (prevMelodyNote << 8));
                            prevMelodyNote = -1;
                        }
                        if (prevBassNote > 0) {
                            int bOff = (int) shortMsg.invokeExact(handle, 0x81 | (prevBassNote << 8));
                            prevBassNote = -1;
                        }
                        double[] step = BGM_SCORE[bgmIdx++ % BGM_SCORE.length];
                        if (step[0] > 0) {
                            prevMelodyNote = freqToMidi(step[0]);
                            int mOn = (int) shortMsg.invokeExact(handle, 0x90 | (prevMelodyNote << 8) | (72 << 16));
                        }
                        if (step[2] > 0) {
                            prevBassNote = (int) step[2];
                            int bOn = (int) shortMsg.invokeExact(handle, 0x91 | (prevBassNote << 8) | (62 << 16));
                        }
                        nextBgmTime = now + (long) step[1];
                    }
                } else if (prevMelodyNote > 0 || prevBassNote > 0) {
                    if (prevMelodyNote > 0) {
                        int mOff = (int) shortMsg.invokeExact(handle, 0x80 | (prevMelodyNote << 8));
                        prevMelodyNote = -1;
                    }
                    if (prevBassNote > 0) {
                        int bOff = (int) shortMsg.invokeExact(handle, 0x81 | (prevBassNote << 8));
                        prevBassNote = -1;
                    }
                }

                Thread.sleep(12);
            }

            int uClose = (int) closeFn.invokeExact(handle);
        } catch (Throwable ignored) {}
    }

    private static int freqToMidi(double freq) {
        return Math.max(24, Math.min(108, (int) Math.round(69 + 12 * (Math.log(freq / 440.0) / Math.log(2.0)))));
    }
}
