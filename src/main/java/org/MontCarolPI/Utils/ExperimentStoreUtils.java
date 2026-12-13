package org.MontCarolPI.Utils;

import org.MontCarolPI.Config.BenchmarkConfig;
import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.Experiment.RunType;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ExperimentStoreUtils {

    public static final double DEFAULT_UPDATE_INTERVAL = 16.0;
    private static final Path DEFAULT_STORE_PATH = Path.of("experiments", "experiments.json");

    private ExperimentStoreUtils() {}

    public static synchronized int store(ExperimentConfig config) {
        return store(config, DEFAULT_STORE_PATH);
    }

    static synchronized int store(ExperimentConfig config, Path storePath) {
        if (config == null) {
            throw new IllegalArgumentException("ExperimentConfig cannot be null");
        }
        ExperimentConfigValidator.validateFullConfig(config);

        StoreData data = readStore(storePath);
        int assignedId = data.counter;
        data.counter = assignedId + 1;
        data.experiments.add(new StoredExperiment(
                assignedId,
                config.totalPoints(),
                config.runType(),
                config.threads(),
                config.numTasks(),
                config.benchmarkConfig()
        ));

        writeStore(storePath, data);
        return assignedId;
    }

    public static synchronized ExperimentConfig load(int id) {
        return load(id, DEFAULT_UPDATE_INTERVAL, DEFAULT_STORE_PATH);
    }

    public static synchronized ExperimentConfig load(int id, double updateInterval) {
        return load(id, updateInterval, DEFAULT_STORE_PATH);
    }

    public static synchronized List<StoredExperiment> listAll() {
        return listAll(DEFAULT_STORE_PATH);
    }

    static synchronized List<StoredExperiment> listAll(Path storePath) {
        if (!Files.exists(storePath)) {
            return List.of();
        }
        return List.copyOf(readStore(storePath).experiments);
    }

    static synchronized ExperimentConfig load(int id, double updateInterval, Path storePath) {
        ExperimentConfigValidator.validateUpdateInterval(updateInterval);
        if (!Files.exists(storePath)) {
            throw new IllegalArgumentException("Experiment store file does not exist: " + storePath);
        }

        StoreData data = readStore(storePath);
        for (StoredExperiment exp : data.experiments) {
            if (exp.id == id) {
                return new ExperimentConfig(
                        exp.totalPoints,
                        exp.runType,
                        exp.threads,
                        exp.numTasks,
                        updateInterval,
                        false,
                        exp.benchmarkConfig
                );
            }
        }
        throw new IllegalArgumentException("No stored experiment found with id: " + id);
    }

    private static StoreData readStore(Path storePath) {
        if (!Files.exists(storePath)) {
            return new StoreData(1, new ArrayList<>());
        }
        try {
            String content = Files.readString(storePath, StandardCharsets.UTF_8).trim();
            if (content.isEmpty()) {
                return new StoreData(1, new ArrayList<>());
            }
            Object parsed = new JsonParser(content).parseValue();
            if (!(parsed instanceof Map<?, ?> root)) {
                throw new IllegalStateException("Invalid experiment store JSON: root must be an object");
            }

            Object counterObj = root.get("counter");
            int counter = counterObj instanceof Number n ? n.intValue() : 1;

            List<StoredExperiment> experiments = new ArrayList<>();
            Object listObj = root.get("experiments");
            if (listObj instanceof List<?> list) {
                for (Object item : list) {
                    if (!(item instanceof Map<?, ?> map)) {
                        continue;
                    }
                    int id = requireNumber(map, "id").intValue();
                    long totalPoints = requireNumber(map, "totalPoints").longValue();
                    RunType runType = RunType.valueOf(requireString(map, "runType"));
                    int threads = requireNumber(map, "threads").intValue();
                    int numTasks = requireNumber(map, "numTasks").intValue();
                    BenchmarkConfig benchmarkConfig = parseBenchmarkConfig(map.get("benchmark"));
                    experiments.add(new StoredExperiment(id, totalPoints, runType, threads, numTasks, benchmarkConfig));
                }
            }
            return new StoreData(counter, experiments);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read experiment store: " + storePath, e);
        }
    }

    private static void writeStore(Path storePath, StoreData data) {
        try {
            Path parent = storePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String json = toJson(data);
            Files.writeString(storePath, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write experiment store: " + storePath, e);
        }
    }

    private static String toJson(StoreData data) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"counter\": ").append(data.counter).append(",\n");
        sb.append("  \"experiments\": [");
        if (!data.experiments.isEmpty()) {
            sb.append("\n");
            for (int i = 0; i < data.experiments.size(); i++) {
                StoredExperiment exp = data.experiments.get(i);
                sb.append("    {\n");
                sb.append("      \"id\": ").append(exp.id).append(",\n");
                sb.append("      \"totalPoints\": ").append(exp.totalPoints).append(",\n");
                sb.append("      \"runType\": \"").append(exp.runType.name()).append("\",\n");
                sb.append("      \"threads\": ").append(exp.threads).append(",\n");
                sb.append("      \"numTasks\": ").append(exp.numTasks);
                if (exp.benchmarkConfig != null) {
                    sb.append(",\n");
                    sb.append("      \"benchmark\": {\n");
                    sb.append("        \"sampleSizes\": ").append(formatNumberList(exp.benchmarkConfig.sampleSizes())).append(",\n");
                    sb.append("        \"threadCounts\": ").append(formatNumberList(exp.benchmarkConfig.threadCounts())).append(",\n");
                    sb.append("        \"numTasks\": ").append(exp.benchmarkConfig.numTasks()).append(",\n");
                    sb.append("        \"warmupIterations\": ").append(exp.benchmarkConfig.warmupIterations()).append(",\n");
                    sb.append("        \"timedTrials\": ").append(exp.benchmarkConfig.timedTrials()).append("\n");
                    sb.append("      }\n");
                } else {
                    sb.append("\n");
                }
                sb.append("    }");
                if (i < data.experiments.size() - 1) {
                    sb.append(",");
                }
                sb.append("\n");
            }
            sb.append("  ");
        }
        sb.append("]\n");
        sb.append("}\n");
        return sb.toString();
    }

    private static Number requireNumber(Map<?, ?> map, String key) {
        Object val = map.get(key);
        if (val instanceof Number n) {
            return n;
        }
        throw new IllegalStateException("Missing or invalid numeric field: " + key);
    }

    private static String requireString(Map<?, ?> map, String key) {
        Object val = map.get(key);
        if (val instanceof String s) {
            return s;
        }
        throw new IllegalStateException("Missing or invalid string field: " + key);
    }

    private static final class StoreData {
        int counter;
        final List<StoredExperiment> experiments;

        StoreData(int counter, List<StoredExperiment> experiments) {
            this.counter = counter;
            this.experiments = experiments;
        }
    }

    private static BenchmarkConfig parseBenchmarkConfig(Object obj) {
        if (!(obj instanceof Map<?, ?> map)) {
            return null;
        }
        List<Long> sampleSizes = new ArrayList<>();
        if (map.get("sampleSizes") instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Number n) {
                    sampleSizes.add(n.longValue());
                }
            }
        }
        List<Integer> threadCounts = new ArrayList<>();
        if (map.get("threadCounts") instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Number n) {
                    threadCounts.add(n.intValue());
                }
            }
        }
        int numTasks = requireNumber(map, "numTasks").intValue();
        int warmupIterations = requireNumber(map, "warmupIterations").intValue();
        int timedTrials = requireNumber(map, "timedTrials").intValue();
        return new BenchmarkConfig(sampleSizes, threadCounts, numTasks, warmupIterations, timedTrials);
    }

    private static String formatNumberList(List<? extends Number> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(values.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    public record StoredExperiment(
            int id,
            long totalPoints,
            RunType runType,
            int threads,
            int numTasks,
            BenchmarkConfig benchmarkConfig
    ) {
        public StoredExperiment(int id, long totalPoints, RunType runType, int threads, int numTasks) {
            this(id, totalPoints, runType, threads, numTasks, null);
        }
    }

    private static final class JsonParser {
        private final String input;
        private int pos;

        JsonParser(String input) {
            this.input = input;
        }

        Object parseValue() {
            skipWhitespace();
            if (pos >= input.length()) {
                throw new IllegalStateException("Unexpected end of JSON");
            }
            char c = input.charAt(pos);
            return switch (c) {
                case '{' -> parseObject();
                case '[' -> parseArray();
                case '"' -> parseString();
                default -> {
                    if (c == '-' || Character.isDigit(c)) {
                        yield parseNumber();
                    }
                    throw new IllegalStateException("Unexpected character in JSON at " + pos + ": " + c);
                }
            };
        }

        private Map<String, Object> parseObject() {
            expect('{');
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object value = parseValue();
                map.put(key, value);
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                } else if (peek('}')) {
                    pos++;
                    break;
                } else {
                    throw new IllegalStateException("Expected ',' or '}' in JSON object at " + pos);
                }
            }
            return map;
        }

        private List<Object> parseArray() {
            expect('[');
            List<Object> list = new ArrayList<>();
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                } else if (peek(']')) {
                    pos++;
                    break;
                } else {
                    throw new IllegalStateException("Expected ',' or ']' in JSON array at " + pos);
                }
            }
            return list;
        }

        private String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < input.length()) {
                char c = input.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (pos >= input.length()) {
                        throw new IllegalStateException("Unterminated escape in JSON string");
                    }
                    char esc = input.charAt(pos++);
                    switch (esc) {
                        case '"', '\\', '/' -> sb.append(esc);
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        default -> sb.append(esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalStateException("Unterminated JSON string");
        }

        private Number parseNumber() {
            int start = pos;
            if (input.charAt(pos) == '-') {
                pos++;
            }
            while (pos < input.length() && Character.isDigit(input.charAt(pos))) {
                pos++;
            }
            return Long.parseLong(input.substring(start, pos));
        }

        private void skipWhitespace() {
            while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
                pos++;
            }
        }

        private boolean peek(char expected) {
            return pos < input.length() && input.charAt(pos) == expected;
        }

        private void expect(char expected) {
            if (pos >= input.length() || input.charAt(pos) != expected) {
                throw new IllegalStateException("Expected '" + expected + "' at position " + pos);
            }
            pos++;
        }
    }
}
