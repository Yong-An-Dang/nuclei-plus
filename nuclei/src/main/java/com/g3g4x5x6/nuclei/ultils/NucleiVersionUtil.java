package com.g3g4x5x6.nuclei.ultils;

import com.g3g4x5x6.nuclei.NucleiConfig;
import com.g3g4x5x6.nuclei.ultils.os.OsInfoUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Detects the installed nuclei CLI and compares it with the version this
 * project is validated against (ProjectDiscovery nuclei v3.11.x).
 */
@Slf4j
public final class NucleiVersionUtil {
    public static final String TARGET_VERSION = "3.11.1";
    public static final int MIN_MAJOR = 3;

    private static final Pattern VERSION_PATTERN = Pattern.compile(
            "v?(\\d+)\\.(\\d+)\\.(\\d+)", Pattern.CASE_INSENSITIVE);

    private NucleiVersionUtil() {
    }

    public static final class NucleiInfo {
        public final String executable;
        public final String rawVersion;
        public final int major;
        public final int minor;
        public final int patch;
        public final boolean found;

        public NucleiInfo(String executable, String rawVersion, int major, int minor, int patch, boolean found) {
            this.executable = executable;
            this.rawVersion = rawVersion;
            this.major = major;
            this.minor = minor;
            this.patch = patch;
            this.found = found;
        }

        public String versionString() {
            if (!found) {
                return "";
            }
            return major + "." + minor + "." + patch;
        }

        public boolean isCompatibleMajor() {
            return found && major >= MIN_MAJOR;
        }
    }

    public static String resolveExecutable() {
        List<String> candidates = new ArrayList<>();
        try {
            String binDir = NucleiConfig.getProperty("nuclei.bin.path");
            if (binDir != null && !binDir.isBlank()) {
                candidates.add(Path.of(binDir, "nuclei").toString());
                candidates.add(Path.of(binDir, "nuclei.exe").toString());
            }
        } catch (Exception ignored) {
        }
        for (String candidate : candidates) {
            Path p = Path.of(candidate);
            if (Files.isRegularFile(p) && Files.isExecutable(p)) {
                return p.toAbsolutePath().toString();
            }
        }
        return OsInfoUtil.isWindows() ? "nuclei.exe" : "nuclei";
    }

    public static NucleiInfo detect() {
        String exe = resolveExecutable();
        try {
            ProcessBuilder pb = new ProcessBuilder(exe, "-version");
            pb.redirectErrorStream(true);
            try {
                String binDir = NucleiConfig.getProperty("nuclei.bin.path");
                if (binDir != null && !binDir.isBlank()) {
                    String pathEnv = System.getenv("PATH");
                    pb.environment().put("PATH", binDir + File.pathSeparator + (pathEnv == null ? "" : pathEnv));
                }
            } catch (Exception ignored) {
            }
            Process process = pb.start();
            boolean finished = process.waitFor(15, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new NucleiInfo(exe, "", 0, 0, 0, false);
            }
            StringBuilder out = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    out.append(line).append('\n');
                }
            }
            Matcher engine = Pattern.compile(
                    "Engine Version:\\s*v?(\\d+)\\.(\\d+)\\.(\\d+)",
                    Pattern.CASE_INSENSITIVE).matcher(out.toString());
            if (engine.find()) {
                return new NucleiInfo(exe, engine.group(0),
                        Integer.parseInt(engine.group(1)),
                        Integer.parseInt(engine.group(2)),
                        Integer.parseInt(engine.group(3)),
                        true);
            }
            Matcher matcher = VERSION_PATTERN.matcher(out.toString());
            if (matcher.find()) {
                return new NucleiInfo(exe, matcher.group(0),
                        Integer.parseInt(matcher.group(1)),
                        Integer.parseInt(matcher.group(2)),
                        Integer.parseInt(matcher.group(3)),
                        true);
            }
            log.warn("Could not parse nuclei version from output: {}", out);
            return new NucleiInfo(exe, out.toString().trim(), 0, 0, 0, false);
        } catch (Exception e) {
            log.debug("nuclei not found or failed to run: {}", e.getMessage());
            return new NucleiInfo(exe, "", 0, 0, 0, false);
        }
    }

    public static String statusMessage() {
        NucleiInfo info = detect();
        if (!info.found) {
            return L.M("nuclei.version.missing",
                    "未检测到 nuclei 命令行，请安装 ProjectDiscovery nuclei（推荐 v"
                            + TARGET_VERSION + "）并放入 PATH 或 nuclei.bin.path");
        }
        if (!info.isCompatibleMajor()) {
            return L.M("nuclei.version.incompatible",
                    "检测到 nuclei {0}，与本项目适配的 v{1} 可能不兼容（需要 v3.x）",
                    new Object[]{info.versionString(), TARGET_VERSION});
        }
        return L.M("nuclei.version.ok",
                "已检测到 nuclei {0}（本项目适配 v{1}）",
                new Object[]{info.versionString(), TARGET_VERSION});
    }

    public static boolean isAtLeast(String version, String minimum) {
        int[] a = parse(version);
        int[] b = parse(minimum);
        for (int i = 0; i < 3; i++) {
            if (a[i] != b[i]) {
                return a[i] > b[i];
            }
        }
        return true;
    }

    static int[] parse(String version) {
        if (version == null) {
            return new int[]{0, 0, 0};
        }
        String v = version.toLowerCase(Locale.ROOT).replace("v", "").trim();
        Matcher m = VERSION_PATTERN.matcher(v);
        if (!m.find()) {
            return new int[]{0, 0, 0};
        }
        return new int[]{
                Integer.parseInt(m.group(1)),
                Integer.parseInt(m.group(2)),
                Integer.parseInt(m.group(3))
        };
    }
}
