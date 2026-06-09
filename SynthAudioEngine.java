import javax.sound.sampled.*;

public class SynthAudioEngine {
    private static final int SAMPLE_RATE = 22050; // lower sample rate for lighter calculations

    // Plays sound on a separate thread to prevent freezing Swing UI
    private static void playSynth(byte[] buffer) {
        new Thread(() -> {
            try {
                AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
                SourceDataLine line = AudioSystem.getSourceDataLine(format);
                line.open(format);
                line.start();
                line.write(buffer, 0, buffer.length);
                line.drain();
                line.close();
            } catch (LineUnavailableException e) {
                System.err.println("Synth audio line unavailable: " + e.getMessage());
            }
        }).start();
    }

    // A sci-fi electronic sweep downward
    public static void playLockSound() {
        int durationMs = 180;
        int numSamples = (int) (SAMPLE_RATE * (durationMs / 1000.0));
        byte[] buffer = new byte[numSamples];

        for (int i = 0; i < numSamples; i++) {
            double progress = (double) i / numSamples;
            // frequency sweeps from 900Hz down to 150Hz
            double freq = 900.0 - (progress * 750.0);
            double angle = 2.0 * Math.PI * i * freq / SAMPLE_RATE;
            // apply exponential volume decay
            double volume = Math.exp(-3.0 * progress);
            buffer[i] = (byte) (Math.sin(angle) * 127.0 * volume);
        }
        playSynth(buffer);
    }

    // A digital double beep when scan runs
    public static void playScanBeep() {
        int durationMs = 120;
        int gapMs = 40;
        int numSamples = (int) (SAMPLE_RATE * ((durationMs * 2 + gapMs) / 1000.0));
        byte[] buffer = new byte[numSamples];

        int beepLength = (int) (SAMPLE_RATE * (durationMs / 1000.0));
        int gapLength = (int) (SAMPLE_RATE * (gapMs / 1000.0));

        // First beep: 880Hz
        for (int i = 0; i < beepLength; i++) {
            double angle = 2.0 * Math.PI * i * 880.0 / SAMPLE_RATE;
            buffer[i] = (byte) (Math.sin(angle) * 80.0);
        }
        // Gap: silence
        for (int i = beepLength; i < beepLength + gapLength; i++) {
            buffer[i] = 0;
        }
        // Second beep: 1046.5Hz (C6)
        for (int i = beepLength + gapLength; i < numSamples; i++) {
            int relativeIndex = i - (beepLength + gapLength);
            double angle = 2.0 * Math.PI * relativeIndex * 1046.5 / SAMPLE_RATE;
            buffer[i] = (byte) (Math.sin(angle) * 80.0);
        }
        playSynth(buffer);
    }

    // A beautiful major chord arpeggio sweeping upward (C Major: C -> E -> G -> C -> E)
    public static void playUnlockSound() {
        double[] notes = {261.63, 329.63, 392.00, 523.25, 659.25}; // C4, E4, G4, C5, E5
        int noteDurationMs = 90;
        int numSamples = (int) (SAMPLE_RATE * ((noteDurationMs * notes.length + 200) / 1000.0));
        byte[] buffer = new byte[numSamples];

        int noteSamples = (int) (SAMPLE_RATE * (noteDurationMs / 1000.0));

        for (int step = 0; step < notes.length; step++) {
            double freq = notes[step];
            int offset = step * noteSamples;
            for (int i = 0; i < noteSamples; i++) {
                double angle = 2.0 * Math.PI * i * freq / SAMPLE_RATE;
                // Fade out each individual note slightly
                double fade = 1.0 - ((double) i / noteSamples) * 0.4;
                buffer[offset + i] = (byte) (Math.sin(angle) * 70.0 * fade);
            }
        }

        // Add a decaying ringing hum at the end
        int ringOffset = notes.length * noteSamples;
        int ringSamples = numSamples - ringOffset;
        double finalFreq = notes[notes.length - 1];
        for (int i = 0; i < ringSamples; i++) {
            double angle = 2.0 * Math.PI * i * finalFreq / SAMPLE_RATE;
            double decay = Math.exp(-4.0 * ((double) i / ringSamples));
            buffer[ringOffset + i] = (byte) (Math.sin(angle) * 70.0 * decay);
        }

        playSynth(buffer);
    }
}
