package com.insnb.digitalization_service.digitalization.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    private Incoming incoming = new Incoming();

    private String sourceDirectory;

    private String processedDirectory;

    private String temporaryDirectory;

    @Getter
    @Setter
    public static class Incoming {

        private String type = "LOCAL";

        private String location;

        private String username;

        private String password;

        private long scanInterval = 10000L;

        private long stabilityCheckInterval = 2000L;
    }

}