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

package org.normik.descriptive;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Descriptive {
    public static final String MOD_ID = "descriptive";
    public static final String MOD_NAME = "Descriptive";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    public static final String ECHOSYNC_NAMESPACE = "org.normik.descriptive";
    public static final String ECHOSYNC_API_KEY = "epk_live_4ea0f15476c5205a61e8291b8c176f24";

    private Descriptive() {}

    public static void initialize() {
        LOGGER.info("Initializing {} (Common)", MOD_NAME);
    }
}
