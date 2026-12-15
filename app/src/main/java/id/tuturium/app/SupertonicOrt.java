package id.tuturium.app;

import ai.onnxruntime.*;
import ai.onnxruntime.providers.NNAPIFlags;
import java.io.*;
import java.nio.*;
import java.nio.file.Files;
import java.util.*;
import java.util.regex.Pattern;

// Supertonic 3 INT8 tensor contract for the pinned 2026-05-11 model.
final class SupertonicOrt implements AutoCloseable {
    private static final int RATE = 44100;
    private static final int CHANNELS = 24 * 6;
    private static final int STRIDE = 512 * 6;
    private final OrtEnvironment env = OrtEnvironment.getEnvironment();
    private final List<OrtSession> sessions = new ArrayList<>();
    private final IntBuffer alphabet;
    private final FloatBuffer styles;
    private final Random random = new Random();
    private final File profiles;
    private boolean profiling;
    private static final Pattern DELEGATED = Pattern.compile("\"provider\"\\s*:\\s*\"NnapiExecutionProvider\"");

    SupertonicOrt(File dir, File vector, File profiles, int threads, boolean nnapi) throws Exception {
        this.profiles = profiles;
        alphabet = binary(dir, "unicode_indexer.bin").asIntBuffer();
        ByteBuffer data = binary(dir, "voice.bin");
        for (long dim : new long[]{10, 50, 256, 10, 8, 16}) {
            if (data.getLong() != dim) throw new IOException("Format suara tidak cocok");
        }
        styles = data.asFloatBuffer();
        profiling = nnapi;
        boolean ready = false;
        try {
            for (File model : new File[]{new File(dir,"duration_predictor.int8.onnx"),
                    new File(dir,"text_encoder.int8.onnx"), vector, new File(dir,"vocoder.int8.onnx")}) {
                try (OrtSession.SessionOptions options = new OrtSession.SessionOptions()) {
                    options.setIntraOpNumThreads(threads);
                    if (nnapi && model == vector) {
                        profiles.mkdirs();
                        options.enableProfiling(new File(profiles,"stage" + sessions.size()).getPath());
                        options.addNnapi(EnumSet.of(NNAPIFlags.CPU_DISABLED));
                    }
                    sessions.add(env.createSession(model.getPath(), options));
                }
            }
            ready = true;
        } finally {
            if (!ready) close();
        }
    }

    private static ByteBuffer binary(File dir, String name) throws IOException {
        return ByteBuffer.wrap(Files.readAllBytes(new File(dir,name).toPath())).order(ByteOrder.LITTLE_ENDIAN);
    }

    private OnnxTensor tensor(float[] values, long... shape) throws OrtException {
        return OnnxTensor.createTensor(env, FloatBuffer.wrap(values), shape);
    }

    private float[] style(int offset, int count) {
        float[] values = new float[count];
        styles.position(offset);
        styles.get(values);
        return values;
    }

    private OrtSession.Result run(int stage, OnnxTensor... inputs) throws OrtException {
        OrtSession session = sessions.get(stage);
        Map<String, OnnxTensor> feed = new LinkedHashMap<>();
        int i = 0;
        for (String name : session.getInputNames()) feed.put(name, inputs[i++]);
        return session.run(feed);
    }

    private static float[] output(OrtSession.Result result) {
        FloatBuffer buffer = ((OnnxTensor)result.get(0)).getFloatBuffer();
        float[] values = new float[buffer.remaining()];
        buffer.get(values);
        return values;
    }

    float[] generate(String raw, int speaker, int steps) throws Exception {
        String text = raw.trim().replaceAll("[–‑—]", "-").replaceAll("[“”]", "\"")
                .replaceAll("[‘’]", "'").replaceAll("[_\\[\\]|/]+", " ").replaceAll("\\s+", " ");
        if (!text.matches(".*[.!?;:,'\")>…]$")) text += ".";
        long[] ids = ("<id>" + text + "</id>").codePoints()
                .mapToLong(c -> c < alphabet.limit() ? alphabet.get(c) : -1).toArray();
        float[] mask = new float[ids.length];
        Arrays.fill(mask, 1f);
        try (OnnxTensor tokens = OnnxTensor.createTensor(env, LongBuffer.wrap(ids), new long[]{1,ids.length});
             OnnxTensor textMask = tensor(mask,1,1,ids.length);
             OnnxTensor dp = tensor(style(128000 + speaker * 128,128),1,8,16);
             OnnxTensor ttl = tensor(style(speaker * 12800,12800),1,50,256);
             OrtSession.Result prediction = run(0,tokens,dp,textMask);
             OrtSession.Result embedding = run(1,tokens,ttl,textMask)) {
            int samples = (int)(output(prediction)[0] * RATE);
            if (samples <= 0 || samples > 90 * RATE) throw new IOException("Durasi tidak valid");
            int length = (samples + STRIDE - 1) / STRIDE;
            float[] latent = new float[CHANNELS * length];
            for (int i=0; i<latent.length; i++) latent[i] = (float)random.nextGaussian();
            float[] weights = new float[length];
            Arrays.fill(weights, 1f);
            try (OnnxTensor latentMask = tensor(weights,1,1,length);
                 OnnxTensor total = tensor(new float[]{steps},1)) {
                for (int i=0; i<steps; i++) {
                    try (OnnxTensor input = tensor(latent,1,CHANNELS,length);
                         OnnxTensor step = tensor(new float[]{i},1);
                         OrtSession.Result result = run(2,input,(OnnxTensor)embedding.get(0),ttl,latentMask,textMask,step,total)) {
                        latent = output(result);
                    }
                }
            }
            try (OnnxTensor input = tensor(latent,1,CHANNELS,length);
                 OrtSession.Result result = run(3,input)) {
                float[] pcm = output(result);
                if (profiling) verifyDelegation();
                double energy = 0;
                for (float sample : pcm) energy += sample * sample;
                if (!(energy > 0) || !Double.isFinite(energy)) throw new IOException("Audio tidak valid");
                return Arrays.copyOf(pcm, Math.min(samples, pcm.length));
            }
        }
    }

    private void verifyDelegation() throws Exception {
        boolean delegated = false;
        {
            OrtSession session = sessions.get(2);
            File file = new File(session.endProfiling());
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (DELEGATED.matcher(line).find()) {
                        delegated = true;
                        break;
                    }
                }
            } finally {
                file.delete();
            }
        }
        profiling = false;
        if (!delegated) throw new IOException("Semua operasi dijalankan CPU");
    }

    @Override public void close() {
        for (OrtSession session : sessions) {
            try { session.close(); } catch (OrtException ignored) { }
        }
        sessions.clear();
        if (profiling && profiles.isDirectory()) {
            File[] files = profiles.listFiles();
            if (files != null) for (File file : files) file.delete();
        }
    }
}
