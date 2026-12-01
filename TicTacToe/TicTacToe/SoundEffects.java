package TicTacToe;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;

/**
 * Phát các hiệu ứng âm thanh ngắn từ Assets/sound.
 * Chuyển WAV về PCM 16-bit; mỗi lần gọi phát trên worker riêng để không phải chờ hiệu ứng trước.
 */
final class SoundEffects {

    private static final String SOUND_DIRECTORY = "/Assets/sound/";
    private static final float GAIN_BOOST_DB = 12.0f;

    /** Mỗi hiệu ứng có worker riêng, cho phép phát ngay cả khi âm thanh trước chưa kết thúc. */
    private static final ExecutorService SOUND_EXECUTOR =
            Executors.newCachedThreadPool(task -> {
                Thread thread = new Thread(task, "TicTacToe-SFX-Worker");
                thread.setDaemon(true);
                return thread;
            });

    private SoundEffects() {
    }

    /** Phát toàn bộ tệp âm thanh từ đầu đến cuối. */
    static void play(String fileName) {
        play(fileName, 0, 0);
    }

    /** Phát từ đầu tệp với thời lượng tối đa được chỉ định. */
    static void play(String fileName, int maxDurationMs) {
        play(fileName, 0, maxDurationMs);
    }

    /**
     * Phát một đoạn âm thanh trong tệp.
     *
     * @param fileName tên tệp WAV trong Assets/sound
     * @param startMs vị trí bắt đầu trong tệp, tính bằng mili giây
     * @param durationMs thời lượng phát, tính bằng mili giây;
     *                   0 nghĩa là phát từ vị trí bắt đầu đến hết tệp
     */
    static void play(String fileName, int startMs, int durationMs) {
        if (startMs < 0 || durationMs < 0) {
            throw new IllegalArgumentException("Mốc bắt đầu và thời lượng không được âm.");
        }

        SOUND_EXECUTOR.execute(() -> playOnWorker(fileName, startMs, durationMs));
    }

    private static void playOnWorker(String fileName, int startMs, int durationMs) {
        String resource = SOUND_DIRECTORY + fileName;
        try (InputStream raw = SoundEffects.class.getResourceAsStream(resource)) {
            if (raw == null) {
                System.err.println("Không tìm thấy hiệu ứng âm thanh: " + resource);
                return;
            }

            try (AudioInputStream original = AudioSystem.getAudioInputStream(
                    new BufferedInputStream(raw))) {
                AudioFormat sourceFormat = original.getFormat();
                AudioFormat playbackFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        sourceFormat.getSampleRate(),
                        16,
                        sourceFormat.getChannels(),
                        sourceFormat.getChannels() * 2,
                        sourceFormat.getSampleRate(),
                        false);

                if (!AudioSystem.isConversionSupported(playbackFormat, sourceFormat)) {
                    System.err.println("Không hỗ trợ chuyển định dạng âm thanh: "
                            + sourceFormat + " -> " + playbackFormat);
                    return;
                }

                try (AudioInputStream playable = AudioSystem.getAudioInputStream(
                        playbackFormat, original)) {
                    Clip clip = AudioSystem.getClip();
                    try {
                        CountDownLatch playbackStopped = new CountDownLatch(1);
                        clip.addLineListener(event -> {
                            if (event.getType() == LineEvent.Type.STOP) {
                                if (clip.isOpen()) {
                                    clip.close();
                                }
                                playbackStopped.countDown();
                            }
                        });

                        clip.open(playable);
                        long startMicroseconds = startMs * 1000L;
                        long clipLengthMicroseconds = clip.getMicrosecondLength();

                        if (startMicroseconds >= clipLengthMicroseconds) {
                            System.err.println("Mốc bắt đầu nằm ngoài thời lượng tệp: "
                                    + resource);
                            return;
                        }

                        clip.setMicrosecondPosition(startMicroseconds);
                        increaseVolume(clip);
                        clip.start();

                        if (durationMs > 0) {
                            long remainingMs = Math.max(1L,
                                    (clipLengthMicroseconds - startMicroseconds) / 1000L);
                            long waitMs = Math.min(durationMs, remainingMs);
                            boolean completedNaturally = playbackStopped.await(
                                    waitMs, TimeUnit.MILLISECONDS);
                            if (!completedNaturally && clip.isOpen()) {
                                clip.stop();
                            }
                        } else {
                            playbackStopped.await();
                        }
                    } finally {
                        if (clip.isOpen()) {
                            clip.close();
                        }
                    }
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            System.err.println("Không thể phát hiệu ứng âm thanh (" + resource + "): "
                    + ex.getMessage());
        }
    }

    /** Tăng âm lượng hiệu ứng thêm 12 dB nếu thiết bị âm thanh hỗ trợ. */
    private static void increaseVolume(Clip clip) {
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float boostedValue = Math.min(gain.getMaximum(),
                    gain.getValue() + GAIN_BOOST_DB);
            gain.setValue(boostedValue);
        }
    }
}
