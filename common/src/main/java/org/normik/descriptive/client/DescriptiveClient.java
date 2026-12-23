package org.normik.descriptive.client;

import org.normik.descriptive.config.DescriptiveClientConfig;

public final class DescriptiveClient {
    private static volatile DescriptiveClient instance;
    private final DescriptiveClientConfig config;

    private DescriptiveClient(DescriptiveClientConfig config) {
        this.config = config;
    }

    public static void initialize(DescriptiveClientConfig config) {
        instance = new DescriptiveClient(config);
    }

    public static DescriptiveClient getInstance() {
        DescriptiveClient current = instance;
        if (current == null) throw new IllegalStateException("Descriptive client has not been initialized");
        return current;
    }

    public DescriptiveClientConfig getConfig() {
        return config;
    }
}
