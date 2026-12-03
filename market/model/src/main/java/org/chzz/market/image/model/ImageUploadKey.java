package org.chzz.market.image.model;

import java.util.UUID;
import java.util.regex.Pattern;

public enum ImageUploadKey {
    AUCTION("auction"),
    PROFILE("profile");

    private static final Pattern UPLOAD_ID =
            Pattern.compile("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}");

    private final String directory;

    ImageUploadKey(String directory) {
        this.directory = directory;
    }

    public String create(long userId, String fileName) {
        String fileSegment = fileName.replace('/', '_').replace('\\', '_');
        return directory + "/" + UUID.randomUUID() + "/" + userId + "_" + fileSegment;
    }

    public boolean belongsTo(long userId, String key) {
        if (key == null) {
            return false;
        }
        String[] path = key.split("/", -1);
        String ownerPrefix = userId + "_";
        return path.length == 3
                && directory.equals(path[0])
                && UPLOAD_ID.matcher(path[1]).matches()
                && path[2].startsWith(ownerPrefix)
                && path[2].length() > ownerPrefix.length();
    }
}
