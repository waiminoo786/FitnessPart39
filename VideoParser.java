package com.brightcove.player.edge;

import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import com.brightcove.player.captioning.BrightcoveCaptionFormat;
import com.brightcove.player.captioning.PreviewThumbnailFormat;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.model.CuePoint;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Playlist;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.SourceAwareMetadataObject;
import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.ErrorUtil;
import com.brightcove.player.util.EventEmitterUtil;
import com.brightcove.player.util.Objects;
import com.brightcove.player.util.StringUtil;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class VideoParser {
    private static final String ACCOUNT_ID = "account_id";
    private static final String AVG_BITRATE = "avg_bitrate";
    private static final String BANDWIDTH = "bandwidth";
    private static final String CAPTIONS = "captions";
    private static final String CODECS = "codecs";
    private static final String CONTAINER = "container";
    private static final String CUE_POINTS = "cue_points";
    private static final String CUSTOM_FIELDS = "custom_fields";
    private static final String DASH = "application/dash+xml";
    private static final String DEFAULT = "default";
    private static final String DESCRIPTION = "description";
    private static final String DURATION = "duration";
    private static final String DURATION_LONG = "durationLong";

    /* renamed from: EN */
    private static final String f231EN = "en";
    private static final String ENCRYPTION = "encryption";
    private static final String FLV = "flv";
    private static final String HAS_JOC = "has_joc";
    private static final String HEIGHT = "height";
    private static final String HLS_APPLE = "application/vnd.apple.mpegurl";
    private static final String HLS_X = "application/x-mpegURL";

    /* renamed from: ID */
    private static final String f232ID = "id";
    private static final String IN_BAND_METADATA_TRACK_DISPATCH_TYPE = "in_band_metadata_track_dispatch_type";
    private static final String KEY_SYSTEMS = "key_systems";
    private static final String KIND = "kind";
    private static final String LABEL = "label";
    private static final String LICENSE_URL = "license_url";
    private static final String M2TS = "m2ts";
    private static final String M4F = "m4f";
    private static final String MANIFEST_URL_TTL = "manifest_url_ttl";
    private static final String METADATA = "metadata";
    private static final String MIME_TYPE = "mime_type";
    private static final String MP4 = "mp4";
    private static final String NAME = "name";
    private static final String OFFLINE_ENABLED = "offline_enabled";
    private static final String POSTER = "poster";
    private static final String POSTER_SOURCES = "poster_sources";
    private static final String PROFILES = "profiles";
    private static final String PROJECTION_FORMAT = "projection";
    private static final String PROTOCOL_HTTPS = "https:";
    private static final String PROTOCOL_NEUTRAL = "//";
    private static final String REFERENCE_ID = "reference_id";
    private static final String SOURCES = "sources";
    private static final String SRC = "src";
    private static final String SRCLANG = "srclang";
    private static final String SUBTITLES = "subtitles";
    private static final String TAG = "VideoParser";
    private static final String TEXT_TRACKS = "text_tracks";
    private static final String TEXT_UNKNOWN = "text/unknown";
    private static final String THUMBNAIL = "thumbnail";
    private static final String THUMBNAILS = "thumbnails";
    private static final String THUMBNAIL_SOURCES = "thumbnail_sources";
    private static final String TIME = "time";
    private static final String TYPE = "type";
    private static final String VIDEOS = "videos";
    private static final String WIDTH = "width";
    private static final String WVM = "wvm";

    public static Playlist buildPlaylistFromJSON(JSONObject jSONObject, EventEmitter eventEmitter) throws JSONException, VideoParseException {
        Map<String, Object> mapBuildPlaylistProperties = buildPlaylistProperties(jSONObject);
        ArrayList arrayList = new ArrayList();
        if (!jSONObject.isNull(VIDEOS)) {
            JSONArray jSONArray = jSONObject.getJSONArray(VIDEOS);
            for (int i = 0; i < jSONArray.length(); i++) {
                JSONObject jSONObject2 = jSONArray.getJSONObject(i);
                if (jSONObject2 != null) {
                    jSONObject2.put(Video.Fields.PLAYLIST_INDEX, i);
                    arrayList.add(buildVideoFromJSON(jSONObject2, eventEmitter));
                }
            }
        }
        return new Playlist(mapBuildPlaylistProperties, arrayList);
    }

    public static Video buildVideoFromJSON(JSONObject jSONObject, EventEmitter eventEmitter) throws JSONException, VideoParseException {
        Video video;
        Map<String, Object> mapBuildVideoProperties = buildVideoProperties(jSONObject, eventEmitter);
        Set<SourceCollection> setBuildVideoSourceCollections = buildVideoSourceCollections(jSONObject);
        List<CuePoint> listBuildVideoCuePoints = buildVideoCuePoints(jSONObject, eventEmitter);
        if (listBuildVideoCuePoints != null) {
            video = new Video(mapBuildVideoProperties, setBuildVideoSourceCollections, listBuildVideoCuePoints);
        } else {
            video = new Video(mapBuildVideoProperties, setBuildVideoSourceCollections);
        }
        verifyVideoRequiredProperties(video, jSONObject);
        return video;
    }

    private static void verifyVideoRequiredProperties(Video video, JSONObject jSONObject) throws VideoParseException {
        Object obj;
        Object obj2;
        Objects.requireNonNull(video, "Video cannot be null");
        Objects.requireNonNull(jSONObject, "JSONObject cannot be null");
        if (video.getStatus() == Video.Status.ERROR) {
            return;
        }
        if (video.getSourceCollections().isEmpty()) {
            throw new VideoParseException("Failed to create any video source collections from the json object " + jSONObject.toString());
        }
        if (video.getProperties().isEmpty()) {
            throw new VideoParseException("Failed to create any video properties from the json object " + jSONObject.toString());
        }
        for (DeliveryType deliveryType : video.getSourceCollections().keySet()) {
            SourceCollection sourceCollection = video.getSourceCollections().get(deliveryType);
            if (sourceCollection == null || sourceCollection.getSources().isEmpty()) {
                throw new VideoParseException("Failed creating a SourceCollection with delivery type " + deliveryType);
            }
            Iterator<Source> it = sourceCollection.getSources().iterator();
            while (it.hasNext()) {
                Object obj3 = it.next().getProperties().get("key_systems");
                if (obj3 instanceof Map) {
                    Map map = (Map) obj3;
                    if (map.isEmpty()) {
                        throw new VideoParseException("A key_systems property was found but it is empty");
                    }
                    for (Object obj4 : map.keySet()) {
                        Object obj5 = map.get(obj4);
                        if ((obj5 instanceof Map) && ((obj2 = ((Map) obj5).get("license_url")) == null || TextUtils.isEmpty(obj2.toString()))) {
                            throw new VideoParseException(String.format("A license url for key system %s was not found", obj4));
                        }
                    }
                }
            }
        }
        if (TextUtils.isEmpty(video.getId())) {
            throw new VideoParseException("A valid video id was not found");
        }
        Object obj6 = video.getProperties().get(Video.Fields.PUBLISHER_ID);
        if (obj6 == null || TextUtils.isEmpty(obj6.toString())) {
            throw new VideoParseException("A valid account id was not found");
        }
        if (video.getProperties().containsKey("durationLong")) {
            obj = video.getProperties().get("durationLong");
        } else {
            obj = video.getProperties().get("duration");
        }
        if (obj == null || TextUtils.isEmpty(obj.toString())) {
            video.getProperties().put("duration", 0);
            video.getProperties().put("durationLong", 0L);
        }
    }

    private static Map<String, Object> buildPlaylistProperties(JSONObject jSONObject) throws JSONException {
        HashMap map = new HashMap();
        if (!jSONObject.isNull("id")) {
            map.put("id", Long.valueOf(jSONObject.getLong("id")));
        }
        if (!jSONObject.isNull("reference_id")) {
            map.put("reference_id", jSONObject.getString("reference_id"));
        }
        if (!jSONObject.isNull("name")) {
            map.put("name", jSONObject.getString("name"));
        }
        if (!jSONObject.isNull("description")) {
            map.put("description", jSONObject.getString("description"));
        }
        HashSet hashSet = new HashSet();
        hashSet.add("id");
        hashSet.add("reference_id");
        hashSet.add("name");
        hashSet.add("description");
        parseJSONProperties(jSONObject, map, hashSet);
        return map;
    }

    private static Map<String, Object> buildVideoProperties(JSONObject jSONObject, EventEmitter eventEmitter) throws JSONException {
        Object obj;
        HashMap map = new HashMap();
        if (!jSONObject.isNull(ACCOUNT_ID)) {
            map.put(Video.Fields.PUBLISHER_ID, jSONObject.getString(ACCOUNT_ID));
        }
        if (!jSONObject.isNull("id")) {
            map.put("id", jSONObject.getString("id"));
        }
        if (!jSONObject.isNull("duration")) {
            map.put("duration", Integer.valueOf(jSONObject.getInt("duration")));
            map.put("durationLong", Long.valueOf(jSONObject.getLong("duration")));
        }
        if (!jSONObject.isNull(PROJECTION_FORMAT)) {
            readProjectionFormat(map, jSONObject, eventEmitter);
        }
        if (!jSONObject.isNull(OFFLINE_ENABLED)) {
            map.put(Video.Fields.ODRM_PLAYBACK_ALLOWED, jSONObject.getString(OFFLINE_ENABLED));
        }
        URI uriFindURISource = findURISource(jSONObject, POSTER, eventEmitter);
        if (uriFindURISource != null) {
            map.put(Video.Fields.STILL_IMAGE_URI, uriFindURISource);
        }
        URI uriFindURISource2 = findURISource(jSONObject, "thumbnail", eventEmitter);
        if (uriFindURISource2 != null) {
            map.put("thumbnail", uriFindURISource2);
        }
        if (!jSONObject.isNull(TEXT_TRACKS)) {
            buildAndAddTextTracks(jSONObject.getJSONArray(TEXT_TRACKS), map);
        }
        if (!jSONObject.isNull(CUSTOM_FIELDS)) {
            JSONObject jSONObject2 = jSONObject.getJSONObject(CUSTOM_FIELDS);
            HashMap map2 = new HashMap();
            if (jSONObject2 != null && jSONObject2.length() > 0) {
                Iterator<String> itKeys = jSONObject2.keys();
                while (itKeys.hasNext()) {
                    String next = itKeys.next();
                    Iterator<String> it = itKeys;
                    if (next != null) {
                        map2.put(next, jSONObject2.getString(next));
                    }
                    itKeys = it;
                }
                if (map2.size() > 0) {
                    map.put("customFields", map2);
                }
            }
        }
        if (!jSONObject.isNull(MANIFEST_URL_TTL)) {
            map.put(Video.Fields.MANIFEST_URL_TTL, Long.valueOf(jSONObject.getLong(MANIFEST_URL_TTL) * 1000));
        }
        map.put(Video.Fields.MANIFEST_TIMESTAMP, Long.valueOf(System.currentTimeMillis()));
        if (jSONObject.isNull("errors")) {
            obj = MANIFEST_URL_TTL;
        } else {
            JSONArray jSONArray = jSONObject.getJSONArray("errors");
            Gson gson = EdgeTask.GSON_ERROR_PARSER;
            String string = jSONArray.toString();
            TypeToken<List<CatalogError>> typeToken = new TypeToken<List<CatalogError>>() { // from class: com.brightcove.player.edge.VideoParser.1
            };
            obj = MANIFEST_URL_TTL;
            map.put("errors", gson.fromJson(string, typeToken.getType()));
        }
        Set<URI> setFindSourceListFromJson = findSourceListFromJson(jSONObject, POSTER_SOURCES);
        Set<URI> setFindSourceListFromJson2 = findSourceListFromJson(jSONObject, Video.Fields.POSTER_SOURCES);
        if (setFindSourceListFromJson.isEmpty()) {
            setFindSourceListFromJson = setFindSourceListFromJson2;
        }
        Set<URI> setFindSourceListFromJson3 = findSourceListFromJson(jSONObject, THUMBNAIL_SOURCES);
        Set<URI> setFindSourceListFromJson4 = setFindSourceListFromJson3.isEmpty() ? findSourceListFromJson(jSONObject, Video.Fields.THUMBNAIL_SOURCES) : setFindSourceListFromJson3;
        map.put(Video.Fields.POSTER_SOURCES, setFindSourceListFromJson);
        map.put(Video.Fields.THUMBNAIL_SOURCES, setFindSourceListFromJson4);
        HashSet hashSet = new HashSet();
        hashSet.add(ACCOUNT_ID);
        hashSet.add("cue_points");
        hashSet.add(CUSTOM_FIELDS);
        hashSet.add("duration");
        hashSet.add("durationLong");
        hashSet.add("id");
        hashSet.add(POSTER);
        hashSet.add("thumbnail");
        hashSet.add(SOURCES);
        hashSet.add(POSTER_SOURCES);
        hashSet.add(Video.Fields.POSTER_SOURCES);
        hashSet.add(THUMBNAIL_SOURCES);
        hashSet.add(Video.Fields.THUMBNAIL_SOURCES);
        hashSet.add(TEXT_TRACKS);
        hashSet.add(PROJECTION_FORMAT);
        hashSet.add(OFFLINE_ENABLED);
        hashSet.add(obj);
        hashSet.add("errors");
        parseJSONProperties(jSONObject, map, hashSet);
        return map;
    }

    /* JADX WARN: Removed duplicated region for block: B:24:0x0064  */
    /* JADX WARN: Removed duplicated region for block: B:26:0x0067 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:30:0x0070 A[Catch: JSONException -> 0x0074, TRY_LEAVE, TryCatch #0 {JSONException -> 0x0074, blocks: (B:5:0x0017, B:8:0x0029, B:29:0x006c, B:30:0x0070, B:15:0x0045, B:18:0x0050, B:21:0x005a), top: B:37:0x0017 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static void buildAndAddTextTracks(org.json.JSONArray r12, java.util.Map<java.lang.String, java.lang.Object> r13) throws org.json.JSONException {
        /*
            java.util.ArrayList r0 = new java.util.ArrayList
            r0.<init>()
            java.util.HashMap r1 = new java.util.HashMap
            r1.<init>()
            java.util.ArrayList r2 = new java.util.ArrayList
            r2.<init>()
            r3 = 0
            r4 = r3
        L11:
            int r5 = r12.length()
            if (r4 >= r5) goto L7f
            org.json.JSONObject r5 = r12.getJSONObject(r4)     // Catch: org.json.JSONException -> L74
            java.lang.String r6 = "src"
            java.lang.String r6 = r5.getString(r6)     // Catch: org.json.JSONException -> L74
            boolean r7 = android.text.TextUtils.isEmpty(r6)     // Catch: org.json.JSONException -> L74
            if (r7 == 0) goto L29
            goto L7c
        L29:
            java.lang.String r7 = "kind"
            java.lang.String r7 = r5.getString(r7)     // Catch: org.json.JSONException -> L74
            int r8 = r7.hashCode()     // Catch: org.json.JSONException -> L74
            r9 = -450004177(0xffffffffe52d7b2f, float:-5.120261E22)
            r10 = 2
            r11 = 1
            if (r8 == r9) goto L5a
            r9 = -50093235(0xfffffffffd03a34d, float:-1.0936048E37)
            if (r8 == r9) goto L50
            r9 = 549074779(0x20ba375b, float:3.1546257E-19)
            if (r8 == r9) goto L45
            goto L64
        L45:
            java.lang.String r8 = "subtitles"
            boolean r7 = r7.equals(r8)     // Catch: org.json.JSONException -> L74
            if (r7 == 0) goto L64
            r7 = r11
            goto L65
        L50:
            java.lang.String r8 = "captions"
            boolean r7 = r7.equals(r8)     // Catch: org.json.JSONException -> L74
            if (r7 == 0) goto L64
            r7 = r3
            goto L65
        L5a:
            java.lang.String r8 = "metadata"
            boolean r7 = r7.equals(r8)     // Catch: org.json.JSONException -> L74
            if (r7 == 0) goto L64
            r7 = r10
            goto L65
        L64:
            r7 = -1
        L65:
            if (r7 == 0) goto L70
            if (r7 == r11) goto L70
            if (r7 == r10) goto L6c
            goto L7c
        L6c:
            processAndAddPreviewThumbnailFormat(r5, r6, r2)     // Catch: org.json.JSONException -> L74
            goto L7c
        L70:
            processAndAddBrightcoveCaptionFormat(r5, r6, r0, r1)     // Catch: org.json.JSONException -> L74
            goto L7c
        L74:
            r5 = move-exception
            java.lang.String r6 = com.brightcove.player.edge.VideoParser.TAG
            java.lang.String r7 = "There was a problem parsing a text track"
            android.util.Log.w(r6, r7, r5)
        L7c:
            int r4 = r4 + 1
            goto L11
        L7f:
            java.lang.String r12 = "captionSources"
            r13.put(r12, r0)
            java.lang.String r12 = "textLanguages"
            r13.put(r12, r1)
            java.lang.String r12 = "previewThumbnailSources"
            r13.put(r12, r2)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.edge.VideoParser.buildAndAddTextTracks(org.json.JSONArray, java.util.Map):void");
    }

    private static void processAndAddBrightcoveCaptionFormat(JSONObject jSONObject, String str, List<Pair<Uri, BrightcoveCaptionFormat>> list, Map<String, String> map) throws JSONException {
        try {
            String string = TEXT_UNKNOWN;
            if (!jSONObject.isNull(MIME_TYPE)) {
                string = jSONObject.getString(MIME_TYPE);
            }
            String string2 = f231EN;
            if (!jSONObject.isNull(SRCLANG)) {
                string2 = jSONObject.getString(SRCLANG);
            }
            BrightcoveCaptionFormat brightcoveCaptionFormatBuild = BrightcoveCaptionFormat.builder().type(string).language(string2).label(jSONObject.isNull("label") ? "" : jSONObject.getString("label")).hasInBandMetadataTrackDispatchType(!jSONObject.isNull(IN_BAND_METADATA_TRACK_DISPATCH_TYPE)).isDefault(!jSONObject.isNull("default") ? jSONObject.getBoolean("default") : false).build();
            list.add(Pair.create(Uri.parse(str), brightcoveCaptionFormatBuild));
            map.put(brightcoveCaptionFormatBuild.language().toLowerCase(), brightcoveCaptionFormatBuild.label());
        } catch (JSONException e) {
            Log.w(TAG, "There was a problem parsing a text track", e);
        }
    }

    private static void processAndAddPreviewThumbnailFormat(JSONObject jSONObject, String str, List<PreviewThumbnailFormat> list) throws JSONException {
        int i;
        try {
            if (THUMBNAILS.equals(jSONObject.getString("label"))) {
                int i2 = jSONObject.getInt("width");
                int i3 = jSONObject.getInt("height");
                if (!jSONObject.isNull(BANDWIDTH)) {
                    i = jSONObject.getInt(BANDWIDTH);
                } else {
                    Log.w(TAG, "Preview thumbnail object has a missing bandwidth value. The bandwidth value will be set to UNDEFINED.");
                    i = -1;
                }
                list.add(new PreviewThumbnailFormat(Uri.parse(str), i2, i3, i));
            }
        } catch (JSONException e) {
            Log.w(TAG, "There was a problem parsing a text track", e);
        }
    }

    private static URI findURISource(JSONObject jSONObject, String str, EventEmitter eventEmitter) throws JSONException {
        if (!jSONObject.isNull(str)) {
            String string = jSONObject.getString(str);
            try {
                return new URI(string);
            } catch (URISyntaxException e) {
                EventEmitterUtil.emitError(eventEmitter, String.format(Locale.getDefault(), ErrorUtil.getMessage(ErrorUtil.INVALID_URI), string), e);
            }
        }
        return null;
    }

    private static Set<URI> findSourceListFromJson(JSONObject jSONObject, String str) throws JSONException {
        HashSet hashSet = new HashSet();
        if (!jSONObject.isNull(str)) {
            try {
                JSONArray jSONArray = jSONObject.getJSONArray(str);
                for (int i = 0; i < jSONArray.length(); i++) {
                    hashSet.add(new URI(jSONArray.getJSONObject(i).getString("src")));
                }
            } catch (URISyntaxException e) {
                Log.w(TAG, "There was a problem trying to read the source list named " + str, e);
            }
        }
        return hashSet;
    }

    private static void readProjectionFormat(Map<String, Object> map, JSONObject jSONObject, EventEmitter eventEmitter) throws JSONException {
        String string = jSONObject.getString(PROJECTION_FORMAT);
        Video.ProjectionFormat projectionFormat = Video.ProjectionFormat.parse(string);
        if (projectionFormat == null) {
            projectionFormat = Video.ProjectionFormat.NORMAL;
            String str = String.format(Locale.getDefault(), ErrorUtil.getMessage(ErrorUtil.PROJECTION_FORMAT_NOT_SUPPORTED), string);
            HashMap map2 = new HashMap();
            map2.put("message", str);
            eventEmitter.emit("error", map2);
        }
        map.put("projectionFormat", projectionFormat);
    }

    private static Set<SourceCollection> buildVideoSourceCollections(JSONObject jSONObject) throws JSONException {
        HashSet hashSet = new HashSet();
        Set<Source> setBuildSourcesFromJSON = buildSourcesFromJSON(jSONObject);
        if (!setBuildSourcesFromJSON.isEmpty()) {
            HashMap map = new HashMap();
            for (Source source : setBuildSourcesFromJSON) {
                DeliveryType deliveryType = source.getDeliveryType();
                Set hashSet2 = (Set) map.get(deliveryType);
                if (hashSet2 == null) {
                    hashSet2 = new HashSet();
                    map.put(deliveryType, hashSet2);
                }
                hashSet2.add(source);
            }
            for (DeliveryType deliveryType2 : map.keySet()) {
                hashSet.add(new SourceCollection((Set<Source>) map.get(deliveryType2), deliveryType2));
            }
        }
        return hashSet;
    }

    private static Set<Source> buildSourcesFromJSON(JSONObject jSONObject) throws JSONException {
        HashSet hashSet = new HashSet();
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray(SOURCES);
        if (jSONArrayOptJSONArray != null) {
            for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                Source sourceBuildSourceFromJSON = buildSourceFromJSON(jSONArrayOptJSONArray.getJSONObject(i));
                if (sourceBuildSourceFromJSON != null) {
                    hashSet.add(sourceBuildSourceFromJSON);
                }
            }
        }
        return hashSet;
    }

    private static Source buildSourceFromJSON(JSONObject jSONObject) throws JSONException {
        HashMap map = new HashMap();
        if (!jSONObject.isNull("src")) {
            map.put("url", maybeProcessProtocolNeutralUrl(jSONObject.getString("src")));
            if (!jSONObject.isNull(PROFILES) && (jSONObject.getString(PROFILES).startsWith("urn:hbbtv") || jSONObject.getString(PROFILES).startsWith("urn:dvb"))) {
                Log.w(TAG, "Ignoring profiles: " + jSONObject.getString(PROFILES));
                return null;
            }
            if (!jSONObject.isNull("key_systems")) {
                JSONObject jSONObject2 = jSONObject.getJSONObject("key_systems");
                HashMap map2 = new HashMap();
                parseJSONProperties(jSONObject2, map2, Collections.emptySet());
                if (!map2.containsKey(Source.Fields.WIDEVINE_KEY_SYSTEM)) {
                    StringBuilder sb = new StringBuilder();
                    for (Map.Entry entry : map2.entrySet()) {
                        sb.append(StringUtils.SPACE);
                        sb.append((String) entry.getKey());
                    }
                    Log.w(TAG, "Ignoring a source that contains an unsupported DRM scheme. DRM Scheme(s) in this Source:" + sb.toString());
                    return null;
                }
            }
            if (!jSONObject.isNull("container")) {
                String string = jSONObject.getString("container");
                if (string.equalsIgnoreCase(MP4)) {
                    map.put(SourceAwareMetadataObject.Fields.DELIVERY_TYPE, DeliveryType.MP4);
                } else if (string.equalsIgnoreCase(M2TS)) {
                    map.put(SourceAwareMetadataObject.Fields.DELIVERY_TYPE, DeliveryType.HLS);
                } else if (string.equalsIgnoreCase(FLV)) {
                    map.put(SourceAwareMetadataObject.Fields.DELIVERY_TYPE, DeliveryType.FLV);
                } else if (string.equalsIgnoreCase(WVM)) {
                    map.put(SourceAwareMetadataObject.Fields.DELIVERY_TYPE, DeliveryType.WVM);
                } else if (string.equalsIgnoreCase(M4F)) {
                    map.put(SourceAwareMetadataObject.Fields.DELIVERY_TYPE, DeliveryType.DASH);
                } else {
                    map.put(SourceAwareMetadataObject.Fields.DELIVERY_TYPE, DeliveryType.UNKNOWN);
                }
            }
            if (!jSONObject.isNull("type")) {
                String string2 = jSONObject.getString("type");
                if (string2.equalsIgnoreCase("application/dash+xml")) {
                    map.put(SourceAwareMetadataObject.Fields.DELIVERY_TYPE, DeliveryType.DASH);
                } else if (string2.equalsIgnoreCase("application/x-mpegURL") || string2.equalsIgnoreCase(HLS_APPLE)) {
                    map.put(SourceAwareMetadataObject.Fields.DELIVERY_TYPE, DeliveryType.HLS);
                }
            }
            if (!jSONObject.isNull(AVG_BITRATE)) {
                map.put(Source.Fields.BIT_RATE, Integer.valueOf(jSONObject.getInt(AVG_BITRATE)));
            }
            if (!jSONObject.isNull("codecs")) {
                map.put("codecs", jSONObject.getString("codecs"));
            }
            if (!jSONObject.isNull("has_joc")) {
                map.put("has_joc", Boolean.valueOf(jSONObject.getBoolean("has_joc")));
            }
            if (!jSONObject.isNull("encryption")) {
                JSONObject jSONObject3 = jSONObject.getJSONObject("encryption");
                HashMap map3 = new HashMap();
                if (jSONObject3.has("method")) {
                    String string3 = jSONObject3.getString("method");
                    if (Source.Fields.ENCRYPTION_METHOD_AES128.equals(string3)) {
                        map3.put("method", string3);
                        if (jSONObject3.has(Source.Fields.ENCRYPTION_KEY_ROTATION)) {
                            try {
                                map3.put(Source.Fields.ENCRYPTION_KEY_ROTATION, Boolean.valueOf(jSONObject3.getBoolean(Source.Fields.ENCRYPTION_KEY_ROTATION)));
                            } catch (JSONException unused) {
                                Log.e(TAG, "Invalid value found for key_rotation, not adding this value to the Source properties");
                            }
                        }
                        map.put("encryption", map3);
                    } else {
                        Log.e(TAG, "Invalid value found for Source encryption method, not adding this value to the Source properties");
                    }
                } else {
                    Log.e(TAG, "Source encryption method not found, not adding this value to the Source properties");
                }
            }
            HashSet hashSet = new HashSet(4);
            hashSet.add("src");
            hashSet.add("container");
            hashSet.add("type");
            hashSet.add(AVG_BITRATE);
            hashSet.add("encryption");
            parseJSONProperties(jSONObject, map, hashSet);
            return new Source(map);
        }
        Log.w(TAG, "Ignoring source without a src: " + jSONObject);
        return null;
    }

    private static List<CuePoint> buildVideoCuePoints(JSONObject jSONObject, EventEmitter eventEmitter) throws JSONException {
        if (jSONObject.isNull("cue_points")) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        JSONArray jSONArray = jSONObject.getJSONArray("cue_points");
        for (int i = 0; i < jSONArray.length(); i++) {
            arrayList.add(buildCuePointFromJSON(jSONArray.getJSONObject(i), eventEmitter));
        }
        return arrayList;
    }

    private static CuePoint buildCuePointFromJSON(JSONObject jSONObject, EventEmitter eventEmitter) throws JSONException {
        String string = null;
        int i = 0;
        if (jSONObject.isNull("time")) {
            EventEmitterUtil.emitError(eventEmitter, String.format(Locale.getDefault(), ErrorUtil.getMessage(ErrorUtil.MISSING_CUE_POINT_PROPERTY), "time"));
            return null;
        }
        if (jSONObject.isNull("type")) {
            EventEmitterUtil.emitError(eventEmitter, String.format(Locale.getDefault(), ErrorUtil.getMessage(ErrorUtil.MISSING_CUE_POINT_PROPERTY), "type"));
            return null;
        }
        Iterator<String> itKeys = jSONObject.keys();
        HashMap map = new HashMap();
        while (itKeys.hasNext()) {
            String next = itKeys.next();
            next.hashCode();
            if (next.equals("time")) {
                i = (int) (jSONObject.getDouble("time") * 1000.0d);
            } else if (next.equals("type")) {
                string = jSONObject.getString("type");
            } else {
                map.put(next, jSONObject.get(next).toString());
            }
        }
        HashSet hashSet = new HashSet(2);
        hashSet.add("time");
        hashSet.add("type");
        parseJSONProperties(jSONObject, map, hashSet);
        return new CuePoint(i, CuePoint.CuePointType.valueOf(string), (Map<String, Object>) map);
    }

    static void parseJSONProperties(JSONObject jSONObject, Map<String, Object> map, Set<String> set) throws JSONException {
        Iterator<String> itKeys = jSONObject.keys();
        while (itKeys.hasNext()) {
            String next = itKeys.next();
            if (!StringUtil.isEmpty(next) && !jSONObject.isNull(next) && !set.contains(next)) {
                map.put(next, parseObject(jSONObject.get(next)));
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v2, types: [java.util.ArrayList, java.util.List] */
    /* JADX WARN: Type inference failed for: r0v3 */
    /* JADX WARN: Type inference failed for: r0v4, types: [java.util.HashMap, java.util.Map] */
    private static Object parseObject(Object obj) throws JSONException {
        Object arrayList;
        if (obj instanceof JSONObject) {
            arrayList = new HashMap();
            parseJSONProperties((JSONObject) obj, arrayList, Collections.emptySet());
        } else {
            if (!(obj instanceof JSONArray)) {
                return obj;
            }
            JSONArray jSONArray = (JSONArray) obj;
            arrayList = new ArrayList();
            for (int i = 0; i < jSONArray.length(); i++) {
                arrayList.add(parseObject(jSONArray.get(i)));
            }
        }
        return arrayList;
    }

    private static String maybeProcessProtocolNeutralUrl(String str) {
        return str.startsWith(PROTOCOL_NEUTRAL) ? PROTOCOL_HTTPS + str : str;
    }
}
