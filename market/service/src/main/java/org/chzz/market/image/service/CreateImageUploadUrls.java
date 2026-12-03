package org.chzz.market.image.service;

import java.util.List;
import org.chzz.market.image.model.UploadUrl;

public interface CreateImageUploadUrls {
    UploadUrl forProfile(long userId, String fileName);

    List<UploadUrl> forAuction(long userId, List<String> fileNames);
}
