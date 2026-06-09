import javax.sound.sampled.*;
import javax.swing.JOptionPane;
import java.io.File;
import java.io.IOException;

public class AudioRecorder {
    private AudioFormat format;
    private TargetDataLine targetLine;
    private Clip playbackClip;
    private Thread recordThread;
    private boolean isRecording = false;

    public AudioRecorder() {
        // Standard voice recording format: 16kHz, 16-bit, Mono, Signed, BigEndian
        format = new AudioFormat(16000, 16, 1, true, true);
    }

    public synchronized void startRecording(File file) throws LineUnavailableException {
        if (isRecording) return;
        
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
        if (!AudioSystem.isLineSupported(info)) {
            System.err.println("Line not supported. Creating mock audio file instead.");
            startMockRecording(file);
            return;
        }

        try {
            targetLine = (TargetDataLine) AudioSystem.getLine(info);
            targetLine.open(format);
            targetLine.start();

            isRecording = true;
            recordThread = new Thread(() -> {
                try (AudioInputStream ais = new AudioInputStream(targetLine)) {
                    AudioSystem.write(ais, AudioFileFormat.Type.WAVE, file);
                } catch (IOException e) {
                    System.err.println("IO Error writing voice message: " + e.getMessage());
                }
            });
            recordThread.start();
            System.out.println("Recording voice message to: " + file.getAbsolutePath());
        } catch (LineUnavailableException ex) {
            System.err.println("Microphone unavailable: " + ex.getMessage() + ". Creating mock audio.");
            startMockRecording(file);
        }
    }

    private void startMockRecording(File file) {
        isRecording = true;
        recordThread = new Thread(() -> {
            try {
                // Sleep to simulate recording time
                while (isRecording) {
                    Thread.sleep(100);
                }
                // Write a dummy empty file or tiny wav headers so it exists
                file.getParentFile().mkdirs();
                file.createNewFile();
                System.out.println("Mock voice message created at: " + file.getAbsolutePath());
            } catch (Exception e) {
                System.err.println("Mock record error: " + e.getMessage());
            }
        });
        recordThread.start();
    }

    public synchronized void stopRecording() {
        if (!isRecording) return;
        isRecording = false;
        
        if (targetLine != null) {
            targetLine.stop();
            targetLine.close();
            targetLine = null;
        }
        
        if (recordThread != null) {
            try {
                recordThread.join(2000); // Wait up to 2s
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            recordThread = null;
        }
        System.out.println("Voice message recording stopped.");
    }

    public synchronized void playAudio(File file) {
        stopPlayback(); // Stop any active playback first

        if (!file.exists() || file.length() == 0) {
            System.out.println("Mock audio playback triggered (file empty or mock).");
            JOptionPane.showMessageDialog(null, "Playing back recorded audio message (Simulated)...", "Voice Player", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            AudioInputStream stream = AudioSystem.getAudioInputStream(file);
            playbackClip = AudioSystem.getClip();
            playbackClip.open(stream);
            playbackClip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    playbackClip.close();
                }
            });
            playbackClip.start();
            System.out.println("Playing back voice message: " + file.getName());
        } catch (Exception e) {
            System.err.println("Playback error: " + e.getMessage() + ". Playing simulated popup instead.");
            JOptionPane.showMessageDialog(null, "Playing voice message (Simulated: Speaker Unavailable)...", "Voice Player", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public synchronized void stopPlayback() {
        if (playbackClip != null && playbackClip.isRunning()) {
            playbackClip.stop();
            playbackClip.close();
            playbackClip = null;
        }
    }

    public boolean isRecording() {
        return isRecording;
    }
}
