package com.g3g4x5x6.nuclei;

import com.g3g4x5x6.nuclei.ultils.CheckUtil;
import com.g3g4x5x6.nuclei.ultils.DialogUtil;
import com.g3g4x5x6.nuclei.ultils.L;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;


@Slf4j
public class NucleiConfig {
    public static Path initWorkPathFlagFilePath = Path.of(System.getProperties().getProperty("user.home"), ".nuclei-plus", ".init_work_path_flag");
    public static Properties properties = loadProperties();
    public static String projectName = "";

    private NucleiConfig() {

    }

    private static Properties loadProperties() {
        // 检查程序工作目录
        CheckUtil.checkEnv();

        // 初始化应用配置
        if (!Files.exists(Path.of(NucleiConfig.getPropertiesPath()))) {
            try {
                InputStream nucleiIn = NucleiFrame.class.getClassLoader().getResourceAsStream("nuclei.properties");
                if (nucleiIn == null) {
                    log.error("classpath resource nuclei.properties is missing");
                } else {
                    Files.copy(nucleiIn, Path.of(NucleiConfig.getPropertiesPath()));
                }
            } catch (IOException e) {
                log.error("Failed to initialize nuclei.properties: {}", e.getMessage());
            }
        }

        // 加载配置
        Properties properties = new Properties();
        try {
            InputStreamReader inputStream = new InputStreamReader(new FileInputStream(NucleiConfig.getPropertiesPath()), StandardCharsets.UTF_8);
            properties.load(inputStream);
            inputStream.close();
        } catch (Exception e) {
            log.debug("load properties: {}", e.getMessage());
        }
        return properties;
    }

    public static void reloadProperties() {
        NucleiConfig.properties = loadProperties();
    }

    public static String getProperty(String key) {
        String[] vars = new String[]{"{home}#" + getHomePath(), "{workspace}#" + getWorkPath(),};
        String value = properties.getProperty(key);
        if (value == null) {
            return "";
        }
        for (String var : vars) {
            if (value.contains(var.split("#")[0])) {
                value = value.replace(var.split("#")[0], var.split("#")[1]);
            }
        }
        return value;
    }

    public static String getHomePath() {
        return Path.of(System.getProperties().getProperty("user.home")).toString();
    }

    public static String getWorkPath() {
        String workPath = Path.of(getHomePath() + "/.nuclei-plus/").toString();
        if (Files.exists(NucleiConfig.initWorkPathFlagFilePath)) {
            try {
                String tmpPath = Files.readString(NucleiConfig.initWorkPathFlagFilePath);
                if (!tmpPath.isEmpty() && Files.exists(Path.of(tmpPath))) {
                    workPath = tmpPath;
                }
            } catch (IOException e) {
                log.error(e.getMessage());
            }
        }
        return workPath;
    }

    public static String getConfigPath() {
        return getWorkPath() + "/config";
    }

    public static String getPropertiesPath() {
        return getWorkPath() + "/config/nuclei.properties";
    }

    public static void setProperty(String key, String value) {
        if (value == null) {
            value = "";
        }
        String home = getHomePath().replace("\\", "/");
        String normalized = value.replace("\\", "/");
        if (!normalized.isEmpty() && normalized.startsWith(home)) {
            NucleiConfig.properties.setProperty(key, "{home}" + normalized.replace(home, ""));
        } else {
            NucleiConfig.properties.setProperty(key, value);
        }
    }

    public static void saveSettingsProperties() {
        saveSettingsProperties(true);
    }

    /**
     * Persist in-memory properties back to nuclei.properties while preserving comments/order.
     *
     * @param showDialog whether to show a success/error dialog
     */
    public static void saveSettingsProperties(boolean showDialog) {
        try {
            StringBuilder settingsText = new StringBuilder();
            BufferedReader reader = new BufferedReader(new FileReader(getPropertiesPath()));
            String line;
            boolean localeSeen = false;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("#") && !line.isBlank()) {
                    String key = line.strip().split("=", 2)[0];
                    String current = NucleiConfig.properties.getProperty(key);
                    if (current != null) {
                        line = key + "=" + current;
                    }
                    if ("nuclei.locale".equals(key)) {
                        localeSeen = true;
                    }
                }
                settingsText.append(line).append("\n");
            }
            reader.close();
            // Ensure nuclei.locale exists when set at runtime on older config files
            if (!localeSeen && NucleiConfig.properties.getProperty("nuclei.locale") != null) {
                settingsText.append("nuclei.locale=").append(NucleiConfig.properties.getProperty("nuclei.locale")).append("\n");
            }
            Files.write(Path.of(getPropertiesPath()), settingsText.toString().getBytes(StandardCharsets.UTF_8));
            if (showDialog) {
                DialogUtil.info(L.M("config.save.ok", "保存配置成功!"));
            }
        } catch (Exception e) {
            if (showDialog) {
                DialogUtil.error(L.M("config.save.fail", "保存配置失败：") + e.getMessage());
            } else {
                log.error("保存配置失败：{}", e.getMessage());
            }
        }
    }
}
