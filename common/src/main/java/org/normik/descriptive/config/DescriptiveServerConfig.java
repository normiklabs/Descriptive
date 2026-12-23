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

package org.normik.descriptive.config;

import org.normik.descriptive.Descriptive;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DescriptiveServerConfig {

    private static final String DEFAULT_CONFIG = """
            # Master switch. If false, the server will reject all Descriptive packets
            # and notify clients that custom name display is disabled on this server.
            enabled = true
            """;

    private final Path configPath;
    private boolean enabled = true;

    public DescriptiveServerConfig(Path configPath) {
        this.configPath = configPath;
    }

    public void load() {
        if (!Files.exists(configPath)) {
            save();
            return;
        }
        try {
            for (String raw : Files.readAllLines(configPath)) {
                String line = raw.contains("#") ? raw.substring(0, raw.indexOf('#')) : raw;
                line = line.trim();
                int eq = line.indexOf('=');
                if (eq >= 0 && line.substring(0, eq).trim().equals("enabled")) {
                    String value = line.substring(eq + 1).trim();
                    enabled = Boolean.parseBoolean(value);
                }
            }
        } catch (Exception e) {
            Descriptive.LOGGER.warn("[Config] Failed to load server config, using defaults: {}", e.getMessage());
            enabled = true;
        }
    }

    public void save() {
        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, DEFAULT_CONFIG);
        } catch (IOException e) {
            Descriptive.LOGGER.warn("[Config] Failed to save server config: {}", e.getMessage());
        }
    }

    public boolean isEnabled() { return enabled; }
}