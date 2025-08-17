package com.brightcove.player.drm;

import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import java.util.Map;

/* loaded from: classes2.dex */
public interface LicenseManagerFactory {
    LicenseManager createLicenseManager(Video video, Source source);

    LicenseManager createLicenseManager(Video video, Source source, Map<String, String> map);
}
