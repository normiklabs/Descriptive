/*
 * Copyright 2026 The normik Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.normik.descriptive.paper.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ServerConfig {

    private static final Pattern JSON_ENABLED = Pattern.compile("\"enabled\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
    private static final Pattern LEGACY_ENABLED = Pattern.compile("(?m)^\\s*enabled\\s*=\\s*(true|false)\\s*(?:#.*)?$", Pattern.CASE_INSENSITIVE);

    private final Path   configPath;
    private final Logger logger;
    private boolean enabled = true;

    public ServerConfig(Path configPath, Logger logger) {
        this.configPath = configPath;
        this.logger     = logger;
    }

    public void load() {
        if (!Files.exists(configPath)) {
            save();
            logger.info("Config created at " + configPath);
            return;
        }
        try {
            String contents = Files.readString(configPath);
            Matcher setting = JSON_ENABLED.matcher(contents);
            boolean jsonFormat = setting.find();
            if (!jsonFormat) {
                setting = LEGACY_ENABLED.matcher(contents);
                if (!setting.find()) throw new IllegalArgumentException("Missing boolean 'enabled' setting");
            }
            enabled = Boolean.parseBoolean(setting.group(1));
            if (!jsonFormat) save();
            logger.info("Config loaded - enabled=" + enabled);
        } catch (Exception e) {
            logger.warning("Failed to load config, using defaults: " + e.getMessage());
            enabled = true;
        }
    }

    public void save() {
        String json = """
                {
                  "enabled": %s
                }
                """.formatted(enabled);
        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, json);
        } catch (IOException e) {
            logger.warning("Failed to save config: " + e.getMessage());
        }
    }

    public boolean isEnabled() { return enabled; }
}
