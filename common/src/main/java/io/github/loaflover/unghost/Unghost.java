package io.github.loaflover.unghost;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/** Things both sides need. Nothing here may refer to a client-only class. */
public final class Unghost {
    public static final String ID = "unghost";
    /** The version is part of the channel name, so a future format change cannot be misread. */
    public static final String CHANNEL_PATH = "request_v1";
    public static final Logger LOG = LoggerFactory.getLogger("Unghost");

    public static Config config = new Config();

    private Unghost() {
    }

    public static void init(Path configDir) {
        config = Config.load(configDir.resolve("unghost.properties"));
    }
}
