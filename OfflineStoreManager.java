package com.brightcove.player.edge;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import com.brightcove.player.logging.Log;
import com.brightcove.player.model.Video;
import com.brightcove.player.network.DownloadStatus;
import com.brightcove.player.network.IDownloadManager;
import com.brightcove.player.offline.RequestConfig;
import com.brightcove.player.store.BaseStore;
import com.brightcove.player.store.DownloadRequest;
import com.brightcove.player.store.DownloadRequestSet;
import com.brightcove.player.store.IdentifiableEntity;
import com.brightcove.player.store.Models;
import com.brightcove.player.store.OfflineVideo;
import com.brightcove.player.util.Convert;
import com.brightcove.player.util.ReflectionUtil;
import io.requery.BlockingEntityStore;
import io.requery.Persistable;
import io.requery.PersistenceException;
import io.requery.TransactionIsolation;
import io.requery.meta.QueryAttribute;
import io.requery.meta.QueryExpression;
import io.requery.query.Condition;
import io.requery.query.DistinctSelection;
import io.requery.query.Result;
import io.requery.query.Scalar;
import io.requery.query.Tuple;
import io.requery.query.WhereAndOr;
import io.requery.reactivex.ReactiveResult;
import io.requery.reactivex.ReactiveScalar;
import java.io.File;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.Callable;

/* loaded from: classes2.dex */
public class OfflineStoreManager extends BaseStore {
    private static volatile OfflineStoreManager INSTANCE = null;
    private static final int STORE_VERSION = 1;
    private static final String TAG = "OfflineStoreManager";
    private static final String TOTAL_BYTES_DOWNLOADED = "totalBytesDownloaded";
    private static final String TOTAL_SIZE = "totalSize";

    @Target({ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface CanChangeDownloadIdentifier {
    }

    public static OfflineStoreManager getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (OfflineStoreManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new OfflineStoreManager(context);
                }
            }
        }
        return INSTANCE;
    }

    private OfflineStoreManager(Context context) {
        super(context, Models.DEFAULT, getDefaultDatabaseName(context, Models.DEFAULT), 1);
    }

    @Override // com.brightcove.player.store.BaseStore
    public <E extends IdentifiableEntity> E refreshEntity(E e) {
        if (e == null) {
            return null;
        }
        return (E) ((Result) this.dataStore.toBlocking().select(e.getClass(), new QueryAttribute[0]).where(e.getIdentityCondition()).get()).firstOrNull();
    }

    @Override // com.brightcove.player.store.BaseStore
    public <T extends IdentifiableEntity> T saveEntity(T t) {
        if (t.getKey() == null) {
            return (T) this.dataStore.toBlocking().insert((BlockingEntityStore<Persistable>) t);
        }
        return (T) this.dataStore.toBlocking().update((BlockingEntityStore<Persistable>) t);
    }

    public OfflineVideo updateDownloadRequestIdList(String str, final List<Long> list, final long j) {
        final OfflineVideo offlineVideoFindOfflineVideo = findOfflineVideo(str);
        if (offlineVideoFindOfflineVideo == null) {
            return offlineVideoFindOfflineVideo;
        }
        final BlockingEntityStore<Persistable> blocking = this.dataStore.toBlocking();
        return (OfflineVideo) blocking.runInTransaction(new Callable() { // from class: com.brightcove.player.edge.OfflineStoreManager$$ExternalSyntheticLambda1
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m196x643cb93d(list, j, blocking, offlineVideoFindOfflineVideo);
            }
        }, TransactionIsolation.SERIALIZABLE);
    }

    /* renamed from: lambda$updateDownloadRequestIdList$0$com-brightcove-player-edge-OfflineStoreManager */
    /* synthetic */ OfflineVideo m196x643cb93d(List list, long j, BlockingEntityStore blockingEntityStore, OfflineVideo offlineVideo) throws Exception {
        try {
            Collection<DownloadRequestSet> collectionFindDownloadRequestSets = findDownloadRequestSets(Convert.toLongArray(list));
            DownloadRequestSet next = collectionFindDownloadRequestSets.isEmpty() ? null : collectionFindDownloadRequestSets.iterator().next();
            if (next != null) {
                next.setEstimatedSize(j);
                next = (DownloadRequestSet) blockingEntityStore.update((BlockingEntityStore) next);
            }
            offlineVideo.setDownloadRequestSet(next);
            return (OfflineVideo) blockingEntityStore.update((BlockingEntityStore) offlineVideo);
        } catch (PersistenceException e) {
            Log.m206v(TAG, "Failed to update download request list, Perhaps the request has been cancelled or deleted already!", e, new Object[0]);
            return null;
        }
    }

    @Video.CanSetDownloadIdentifier
    public OfflineVideo saveOfflineVideo(Video video, File file, DownloadRequestSet downloadRequestSet) {
        String id = video.getId();
        if (TextUtils.isEmpty(id)) {
            throw new IllegalArgumentException("Video id[" + id + "] is invalid");
        }
        OfflineVideo offlineVideoFindOfflineVideo = findOfflineVideo(id);
        if (offlineVideoFindOfflineVideo == null) {
            offlineVideoFindOfflineVideo = new OfflineVideo();
            offlineVideoFindOfflineVideo.setVideoId(id);
            offlineVideoFindOfflineVideo.setVideo(video);
        } else {
            if (TextUtils.isEmpty(offlineVideoFindOfflineVideo.getVideoId())) {
                offlineVideoFindOfflineVideo.setVideoId(id);
            }
            if (offlineVideoFindOfflineVideo.getVideo() == null) {
                offlineVideoFindOfflineVideo.setVideo(video);
            }
        }
        offlineVideoFindOfflineVideo.setVideo(video);
        offlineVideoFindOfflineVideo.setDownloadDirectory(file);
        offlineVideoFindOfflineVideo.setDownloadRequestSet(downloadRequestSet);
        return (OfflineVideo) saveEntity(offlineVideoFindOfflineVideo);
    }

    @Video.CanSetLicenseKeySetId
    @Video.CanSetLicenseExpiryDate
    public OfflineVideo saveOfflineVideo(Video video) throws SecurityException {
        String id = video.getId();
        OfflineVideo offlineVideoFindOfflineVideo = findOfflineVideo(id);
        if (offlineVideoFindOfflineVideo == null) {
            offlineVideoFindOfflineVideo = new OfflineVideo();
            offlineVideoFindOfflineVideo.setDownloadRequestSet(null);
            offlineVideoFindOfflineVideo.setVideoId(id);
        } else {
            Video video2 = offlineVideoFindOfflineVideo.getVideo();
            if (video2 != null) {
                video.setOfflinePlaybackLicenseKey(video2.getOfflinePlaybackLicenseKey());
                video.setLicenseExpiryDate(video2.getLicenseExpiryDate());
            }
        }
        offlineVideoFindOfflineVideo.setVideo(video);
        return (OfflineVideo) saveEntity(offlineVideoFindOfflineVideo);
    }

    @Video.CanSetLicenseKeySetId
    @Video.CanSetLicenseExpiryDate
    public OfflineVideo saveOfflineLicense(Video video) throws SecurityException {
        String id = video.getId();
        OfflineVideo offlineVideoFindOfflineVideo = findOfflineVideo(id);
        if (offlineVideoFindOfflineVideo == null) {
            offlineVideoFindOfflineVideo = new OfflineVideo();
            offlineVideoFindOfflineVideo.setDownloadRequestSet(null);
            offlineVideoFindOfflineVideo.setVideoId(id);
            offlineVideoFindOfflineVideo.setVideo(video);
        } else {
            Video video2 = offlineVideoFindOfflineVideo.getVideo();
            if (video2 == null) {
                offlineVideoFindOfflineVideo.setVideo(video);
            } else {
                video2.setOfflinePlaybackLicenseKey(video.getOfflinePlaybackLicenseKey());
                video2.setLicenseExpiryDate(video.getLicenseExpiryDate());
                offlineVideoFindOfflineVideo.setVideo(video2);
            }
        }
        return (OfflineVideo) saveEntity(offlineVideoFindOfflineVideo);
    }

    public OfflineVideo findOfflineVideo(String str) {
        return (OfflineVideo) ((Result) this.dataStore.toBlocking().select(OfflineVideo.class, new QueryAttribute[0]).where(OfflineVideo.VIDEO_ID.mo5713eq((QueryAttribute<OfflineVideo, String>) str)).limit(1).get()).firstOrNull();
    }

    public List<OfflineVideo> findAllOfflineVideo() {
        return ((ReactiveResult) this.dataStore.select(OfflineVideo.class, new QueryAttribute[0]).get()).toList();
    }

    public List<OfflineVideo> findAllOfflineVideo(int i) {
        return ((ReactiveResult) this.dataStore.select(OfflineVideo.class, new QueryAttribute[0]).join(DownloadRequestSet.class).mo5723on(OfflineVideo.DOWNLOAD_REQUEST_SET_ID.mo5712eq(DownloadRequestSet.KEY)).where(DownloadRequestSet.STATUS_CODE.mo5713eq((QueryAttribute<DownloadRequestSet, Integer>) Integer.valueOf(i))).get()).toList();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public boolean deleteOfflineVideo(String str) {
        return ((Integer) ((ReactiveScalar) this.dataStore.delete(OfflineVideo.class).where((Condition) OfflineVideo.VIDEO_ID.mo5713eq((QueryAttribute<OfflineVideo, String>) str)).get()).value()).intValue() > 0;
    }

    public DownloadRequestSet createDownloadRequestSet(RequestConfig requestConfig, long j) {
        DownloadRequestSet downloadRequestSet = new DownloadRequestSet();
        downloadRequestSet.setStatusCode(-1);
        if (requestConfig != null) {
            downloadRequestSet.setTitle(requestConfig.getTitle());
        }
        downloadRequestSet.setEstimatedSize(j);
        return (DownloadRequestSet) saveEntity(downloadRequestSet);
    }

    public DownloadRequestSet addDownloadRequests(final DownloadRequestSet downloadRequestSet, final IDownloadManager.IRequest... iRequestArr) {
        final BlockingEntityStore<Persistable> blocking = this.dataStore.toBlocking();
        return (DownloadRequestSet) blocking.runInTransaction(new Callable() { // from class: com.brightcove.player.edge.OfflineStoreManager$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return OfflineStoreManager.lambda$addDownloadRequests$1(iRequestArr, downloadRequestSet, blocking);
            }
        }, TransactionIsolation.SERIALIZABLE);
    }

    static /* synthetic */ DownloadRequestSet lambda$addDownloadRequests$1(IDownloadManager.IRequest[] iRequestArr, DownloadRequestSet downloadRequestSet, BlockingEntityStore blockingEntityStore) throws Exception {
        for (IDownloadManager.IRequest iRequest : iRequestArr) {
            DownloadRequest downloadRequestCreateDownloadRequest = createDownloadRequest(iRequest);
            downloadRequestCreateDownloadRequest.setStatusCode(-1);
            downloadRequestCreateDownloadRequest.setRequestSet(downloadRequestSet);
            blockingEntityStore.insert((BlockingEntityStore) downloadRequestCreateDownloadRequest);
        }
        downloadRequestSet.setStatusCode(1);
        return (DownloadRequestSet) blockingEntityStore.update((BlockingEntityStore) downloadRequestSet);
    }

    public DownloadRequestSet findDownloadRequestSetByKey(Long l) {
        return (DownloadRequestSet) this.dataStore.toBlocking().findByKey(DownloadRequestSet.class, l);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public Uri findOfflineAssetUri(Uri uri) {
        String strReplace;
        String str = uri.toString().split("\\?")[0];
        DownloadRequest downloadRequest = (DownloadRequest) ((ReactiveResult) this.dataStore.select(DownloadRequest.class, new QueryAttribute[0]).where(DownloadRequest.REMOTE_URI.substr(1, str.length()).mo5713eq((Object) Uri.parse(str))).and(DownloadRequest.STATUS_CODE.mo5713eq((QueryAttribute<DownloadRequest, Integer>) 8)).limit(1).get()).firstOrNull();
        if (downloadRequest == null) {
            if (str.startsWith("https")) {
                strReplace = str.replace("https", "http");
            } else {
                strReplace = str.replace("http", "https");
            }
            downloadRequest = (DownloadRequest) ((ReactiveResult) this.dataStore.select(DownloadRequest.class, new QueryAttribute[0]).where(DownloadRequest.REMOTE_URI.substr(1, strReplace.length()).mo5713eq((Object) Uri.parse(strReplace))).and(DownloadRequest.STATUS_CODE.mo5713eq((QueryAttribute<DownloadRequest, Integer>) 8)).limit(1).get()).firstOrNull();
        }
        if (downloadRequest == null) {
            return null;
        }
        return downloadRequest.getLocalUri();
    }

    public Collection<DownloadRequestSet> findDownloadRequestSets(Long... lArr) {
        HashMap map = new HashMap();
        int length = lArr.length;
        int i = 0;
        while (i < length) {
            int i2 = i + 500;
            if (i2 > length) {
                i2 = length;
            }
            for (E e : ((ReactiveResult) ((DistinctSelection) this.dataStore.select(DownloadRequestSet.class, new QueryAttribute[0]).distinct()).join(DownloadRequest.class).mo5723on(DownloadRequestSet.KEY.mo5712eq(DownloadRequest.REQUEST_SET_ID)).where(DownloadRequest.KEY.mo5718in(Convert.toSet((Long[]) Arrays.copyOfRange(lArr, i, i2)))).get()).toList()) {
                map.put(e.getKey(), e);
            }
            i = i2;
        }
        return map.values();
    }

    public boolean deleteDownloadRequestSet(final Long l) {
        final BlockingEntityStore<Persistable> blocking = this.dataStore.toBlocking();
        return ((Boolean) blocking.runInTransaction(new Callable() { // from class: com.brightcove.player.edge.OfflineStoreManager$$ExternalSyntheticLambda2
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return OfflineStoreManager.lambda$deleteDownloadRequestSet$2(blocking, l);
            }
        }, TransactionIsolation.SERIALIZABLE)).booleanValue();
    }

    static /* synthetic */ Boolean lambda$deleteDownloadRequestSet$2(BlockingEntityStore blockingEntityStore, Long l) throws Exception {
        if (blockingEntityStore.update(OfflineVideo.class).set(OfflineVideo.DOWNLOAD_REQUEST_SET_ID, null).where((Condition) OfflineVideo.DOWNLOAD_REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) l)).get().value().intValue() > 0) {
            Log.m207v(TAG, "Removed all references to download request set #%d", l);
        }
        boolean z = blockingEntityStore.delete(DownloadRequestSet.class).where((Condition) DownloadRequestSet.KEY.mo5713eq((QueryAttribute<DownloadRequestSet, Long>) l)).get().value().intValue() > 0;
        if (z) {
            Log.m207v(TAG, "Deleted download request set #%d", l);
        }
        return Boolean.valueOf(z);
    }

    public DownloadRequest updateDownloadRequestStatusByDownloadId(final Long l, final int i, final int i2, final long j, final long j2, final boolean z) {
        final BlockingEntityStore<Persistable> blocking = this.dataStore.toBlocking();
        return (DownloadRequest) blocking.runInTransaction(new Callable() { // from class: com.brightcove.player.edge.OfflineStoreManager$$ExternalSyntheticLambda5
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m197x1d309c87(blocking, l, i, i2, j, j2, z);
            }
        }, TransactionIsolation.SERIALIZABLE);
    }

    /* renamed from: lambda$updateDownloadRequestStatusByDownloadId$3$com-brightcove-player-edge-OfflineStoreManager */
    /* synthetic */ DownloadRequest m197x1d309c87(BlockingEntityStore blockingEntityStore, Long l, int i, int i2, long j, long j2, boolean z) throws Exception {
        boolean zUpdateDownloadRequestSetStatus;
        DownloadRequest downloadRequest = (DownloadRequest) ((Result) blockingEntityStore.select(DownloadRequest.class, new QueryAttribute[0]).where(DownloadRequest.DOWNLOAD_ID.mo5713eq((QueryAttribute<DownloadRequest, Long>) l)).limit(1).get()).firstOrNull();
        if (downloadRequest == null || (downloadRequest.getStatusCode() == i && downloadRequest.getReasonCode() == i2 && downloadRequest.getBytesDownloaded() == j && downloadRequest.getActualSize() == j2)) {
            zUpdateDownloadRequestSetStatus = false;
        } else {
            Long key = downloadRequest.getKey();
            DownloadRequestSet requestSet = downloadRequest.getRequestSet();
            zUpdateDownloadRequestSetStatus = blockingEntityStore.update(DownloadRequest.class).set(DownloadRequest.STATUS_CODE, Integer.valueOf(i)).set(DownloadRequest.REASON_CODE, Integer.valueOf(i2)).set(DownloadRequest.BYTES_DOWNLOADED, Long.valueOf(Math.max(0L, j))).set(DownloadRequest.ACTUAL_SIZE, Long.valueOf(Math.max(0L, j2))).set(DownloadRequest.UPDATE_TIME, Long.valueOf(System.currentTimeMillis())).set(DownloadRequest.DOWNLOAD_ID, (i == -1 || i == 16 || i == 8) ? null : downloadRequest.getDownloadId()).where((Condition) DownloadRequest.KEY.mo5713eq((QueryAttribute<DownloadRequest, Long>) key)).get().value().intValue() > 0;
            if (zUpdateDownloadRequestSetStatus) {
                downloadRequest = (DownloadRequest) refreshEntity(downloadRequest);
            }
            DownloadRequest downloadRequest2 = downloadRequest;
            if (zUpdateDownloadRequestSetStatus && requestSet != null && z) {
                zUpdateDownloadRequestSetStatus = updateDownloadRequestSetStatus(blockingEntityStore, requestSet, i, i2, downloadRequest2, true);
            }
            downloadRequest = downloadRequest2;
        }
        if (zUpdateDownloadRequestSetStatus) {
            return downloadRequest;
        }
        return null;
    }

    public boolean updateDownloadRequestSetStatus(final DownloadRequestSet downloadRequestSet, final int i, final int i2, final DownloadRequest downloadRequest, final boolean z) {
        final BlockingEntityStore<Persistable> blocking = this.dataStore.toBlocking();
        return ((Boolean) blocking.runInTransaction(new Callable() { // from class: com.brightcove.player.edge.OfflineStoreManager$$ExternalSyntheticLambda6
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return Boolean.valueOf(OfflineStoreManager.updateDownloadRequestSetStatus(blocking, downloadRequestSet, i, i2, downloadRequest, z));
            }
        }, TransactionIsolation.SERIALIZABLE)).booleanValue();
    }

    private static boolean updateDownloadRequestSetStatus(BlockingEntityStore<Persistable> blockingEntityStore, DownloadRequestSet downloadRequestSet, int i, int i2, DownloadRequest downloadRequest, boolean z) throws NoSuchElementException {
        int statusCode;
        long jLongValue;
        long jLongValue2;
        int i3 = i;
        Long key = downloadRequest.getKey();
        DownloadRequestSet downloadRequestSet2 = (DownloadRequestSet) blockingEntityStore.findByKey(DownloadRequestSet.class, downloadRequestSet.getKey());
        if (downloadRequestSet2 == null || (statusCode = downloadRequestSet2.getStatusCode()) == -2 || statusCode == -3 || statusCode == -4 || statusCode == 8 || statusCode == 16) {
            return false;
        }
        Long key2 = downloadRequestSet2.getKey();
        int reasonCode = downloadRequestSet2.getReasonCode();
        boolean z2 = i3 == 8;
        if (!z && z2 && (statusCode == 2 || statusCode == 1)) {
            long bytesDownloaded = downloadRequestSet2.getBytesDownloaded() + downloadRequest.getBytesDownloaded();
            reasonCode = 0;
            jLongValue2 = downloadRequestSet2.getActualSize() + downloadRequest.getActualSize();
            jLongValue = bytesDownloaded;
            i3 = 2;
        } else {
            if (i3 == 16 || i3 == 2 || isAllOtherDownloadRequestsInState(blockingEntityStore, key2, key, i3)) {
                reasonCode = i2;
            } else if ((i3 == 8 || i3 == -1) && countOfDownloadRequestsInState(blockingEntityStore, key2, 2) == 0) {
                reasonCode = 0;
                i3 = 1;
            } else {
                i3 = statusCode;
            }
            Tuple tupleFirst = blockingEntityStore.select(DownloadRequest.BYTES_DOWNLOADED.sum().mo5710as(TOTAL_BYTES_DOWNLOADED), DownloadRequest.ACTUAL_SIZE.sum().mo5710as(TOTAL_SIZE)).where((Condition) DownloadRequest.REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) key2)).get().first();
            jLongValue = ((Long) tupleFirst.get(TOTAL_BYTES_DOWNLOADED)).longValue();
            jLongValue2 = ((Long) tupleFirst.get(TOTAL_SIZE)).longValue();
        }
        boolean z3 = ((Integer) ((Scalar) blockingEntityStore.update(DownloadRequestSet.class).set(DownloadRequestSet.STATUS_CODE, Integer.valueOf(i3)).set(DownloadRequestSet.REASON_CODE, Integer.valueOf(reasonCode)).set(DownloadRequestSet.BYTES_DOWNLOADED, Long.valueOf(jLongValue)).set(DownloadRequestSet.ACTUAL_SIZE, Long.valueOf(jLongValue2)).set(DownloadRequestSet.UPDATE_TIME, Long.valueOf(System.currentTimeMillis())).where((Condition) DownloadRequestSet.KEY.mo5713eq((QueryAttribute<DownloadRequestSet, Long>) key2)).and((Condition) DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-2)).mo5711or(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-3)))).get()).value()).intValue() > 0;
        DownloadRequestSet downloadRequestSet3 = (DownloadRequestSet) blockingEntityStore.refresh(downloadRequestSet2);
        if (z3) {
            Log.m207v(TAG, "Updated download request set #%d: status = %d => %d reason = %d bytesDownloaded = %d actualSize = %d estimatedSize = %d", key2, Integer.valueOf(statusCode), Integer.valueOf(i3), Integer.valueOf(reasonCode), Long.valueOf(jLongValue), Long.valueOf(jLongValue2), Long.valueOf(downloadRequestSet3.getEstimatedSize()));
        }
        return z3;
    }

    private static boolean isAllOtherDownloadRequestsInState(BlockingEntityStore<Persistable> blockingEntityStore, Long l, Long l2, int i) {
        return ((Integer) ((Scalar) blockingEntityStore.count(DownloadRequest.class).where((Condition) DownloadRequest.REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) l)).and((Condition) DownloadRequest.KEY.mo5722ne((QueryAttribute<DownloadRequest, Long>) l2)).and(DownloadRequest.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequest, Integer>) Integer.valueOf(i))).get()).value()).intValue() == 0;
    }

    private static int countOfDownloadRequestsInState(BlockingEntityStore<Persistable> blockingEntityStore, Long l, int i) {
        return ((Integer) ((Scalar) blockingEntityStore.count(DownloadRequest.class).where((Condition) DownloadRequest.REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) l)).and((Condition) DownloadRequest.STATUS_CODE.mo5713eq((QueryAttribute<DownloadRequest, Integer>) Integer.valueOf(i))).get()).value()).intValue();
    }

    private static boolean setDownloadRequestSetStatus(BlockingEntityStore<Persistable> blockingEntityStore, Long l, int i) {
        boolean z = blockingEntityStore.update(DownloadRequestSet.class).set(DownloadRequestSet.STATUS_CODE, Integer.valueOf(i)).set(DownloadRequestSet.UPDATE_TIME, Long.valueOf(System.currentTimeMillis())).where((Condition) DownloadRequestSet.KEY.mo5713eq((QueryAttribute<DownloadRequestSet, Long>) l)).get().value().intValue() > 0;
        if (z) {
            Log.m207v(TAG, "Updated download request set status to [#%d - %s]: %s", l, Integer.valueOf(i), Integer.valueOf(DownloadStatus.toStatusMessage(i)));
        }
        return z;
    }

    public List<DownloadRequest> pauseDownloadRequestSet(final Long l) {
        final BlockingEntityStore<Persistable> blocking = this.dataStore.toBlocking();
        return (List) blocking.runInTransaction(new Callable() { // from class: com.brightcove.player.edge.OfflineStoreManager$$ExternalSyntheticLambda4
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return OfflineStoreManager.lambda$pauseDownloadRequestSet$5(blocking, l);
            }
        }, TransactionIsolation.SERIALIZABLE);
    }

    static /* synthetic */ List lambda$pauseDownloadRequestSet$5(BlockingEntityStore blockingEntityStore, Long l) throws Exception {
        DownloadRequestSet downloadRequestSet = (DownloadRequestSet) blockingEntityStore.findByKey(DownloadRequestSet.class, l);
        int statusCode = downloadRequestSet == null ? 0 : downloadRequestSet.getStatusCode();
        if (statusCode != 8 && statusCode != 0 && statusCode != -3 && statusCode != -2 && statusCode != -1 && setDownloadRequestSetStatus(blockingEntityStore, l, -4)) {
            return ((Result) blockingEntityStore.select(DownloadRequest.class, new QueryAttribute[0]).where(DownloadRequest.REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) l)).and(DownloadRequest.DOWNLOAD_ID.notNull()).and(DownloadRequest.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequest, Integer>) 8)).and(DownloadRequest.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequest, Integer>) 16)).get()).toList();
        }
        return new ArrayList();
    }

    public DownloadRequestSet resumeDownloadRequestSet(final Long l) {
        final BlockingEntityStore<Persistable> blocking = this.dataStore.toBlocking();
        return (DownloadRequestSet) blocking.runInTransaction(new Callable() { // from class: com.brightcove.player.edge.OfflineStoreManager$$ExternalSyntheticLambda3
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m195xe394040c(blocking, l);
            }
        }, TransactionIsolation.SERIALIZABLE);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* renamed from: lambda$resumeDownloadRequestSet$6$com-brightcove-player-edge-OfflineStoreManager */
    /* synthetic */ DownloadRequestSet m195xe394040c(BlockingEntityStore blockingEntityStore, Long l) throws Exception {
        DownloadRequestSet downloadRequestSet = (DownloadRequestSet) blockingEntityStore.findByKey(DownloadRequestSet.class, l);
        int statusCode = downloadRequestSet == null ? 0 : downloadRequestSet.getStatusCode();
        if (statusCode == -4 || statusCode == 16) {
            int iIntValue = ((Integer) ((ReactiveScalar) this.dataStore.update(DownloadRequest.class).set(DownloadRequest.STATUS_CODE, -1).set(DownloadRequest.REASON_CODE, 0).set(DownloadRequest.DOWNLOAD_ID, null).where((Condition) DownloadRequest.REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) l)).and((Condition) DownloadRequest.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequest, Integer>) 8)).get()).value()).intValue();
            if (!setDownloadRequestSetStatus(blockingEntityStore, l, 1)) {
                return downloadRequestSet;
            }
            DownloadRequestSet downloadRequestSet2 = (DownloadRequestSet) blockingEntityStore.findByKey(DownloadRequestSet.class, l);
            Log.m207v(TAG, "Marked %d download requests in request set # %d as pending", Integer.valueOf(iIntValue), l);
            return downloadRequestSet2;
        }
        Log.m209w(TAG, "Cannot resume a download that is neither in paused state nor in failed state!", new Object[0]);
        return downloadRequestSet;
    }

    public boolean updateDownloadId(Long l, Long l2) {
        return this.dataStore.toBlocking().update(DownloadRequest.class).set(DownloadRequest.STATUS_CODE, Integer.valueOf(l2 == null ? -1 : 1)).set(DownloadRequest.DOWNLOAD_ID, l2).where((Condition) DownloadRequest.KEY.mo5713eq((QueryAttribute<DownloadRequest, Long>) l)).get().value().intValue() > 0;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Video.CanSetDownloadIdentifier
    public OfflineVideo changeDownloadIdentifier(Video video) throws SecurityException {
        ReflectionUtil.assertCallerAnnotation(CanChangeDownloadIdentifier.class, "Not permitted to change download identifier");
        String id = video.getId();
        OfflineVideo offlineVideoFindOfflineVideo = findOfflineVideo(id);
        if (offlineVideoFindOfflineVideo == null) {
            return offlineVideoFindOfflineVideo;
        }
        UUID key = offlineVideoFindOfflineVideo.getKey();
        UUID uuidRandomUUID = UUID.randomUUID();
        Video video2 = offlineVideoFindOfflineVideo.getVideo();
        if (video2 != null) {
            video2.setDownloadId(uuidRandomUUID);
        }
        if (((Integer) ((ReactiveScalar) this.dataStore.update(OfflineVideo.class).set(OfflineVideo.KEY, uuidRandomUUID).set(OfflineVideo.DOWNLOAD_DIRECTORY, null).set(OfflineVideo.VIDEO, video2).where((Condition) OfflineVideo.KEY.mo5713eq((QueryAttribute<OfflineVideo, UUID>) key)).get()).value()).intValue() > 0) {
            video.setDownloadId(uuidRandomUUID);
            return findOfflineVideo(id);
        }
        Log.m209w(TAG, "Failed to the change offline download identifier: oldKey = %s", key);
        return offlineVideoFindOfflineVideo;
    }

    public List<DownloadRequest> markRequestSetForRemoval(final Long l) {
        final BlockingEntityStore<Persistable> blocking = this.dataStore.toBlocking();
        final DownloadRequestSet downloadRequestSet = (DownloadRequestSet) blocking.findByKey(DownloadRequestSet.class, l);
        if (downloadRequestSet == null) {
            return new ArrayList();
        }
        return (List) blocking.runInTransaction(new Callable() { // from class: com.brightcove.player.edge.OfflineStoreManager$$ExternalSyntheticLambda7
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return OfflineStoreManager.lambda$markRequestSetForRemoval$7(blocking, downloadRequestSet, l);
            }
        }, TransactionIsolation.SERIALIZABLE);
    }

    static /* synthetic */ List lambda$markRequestSetForRemoval$7(BlockingEntityStore blockingEntityStore, DownloadRequestSet downloadRequestSet, Long l) throws Exception {
        if (blockingEntityStore.update(DownloadRequestSet.class).set(DownloadRequestSet.STATUS_CODE, Integer.valueOf(downloadRequestSet.getStatusCode() == 8 ? -3 : -2)).where((Condition) DownloadRequestSet.KEY.mo5713eq((QueryAttribute<DownloadRequestSet, Long>) l)).get().value().intValue() > 0) {
            Log.m207v(TAG, "Download request set#%d marked for removal", l);
        }
        Log.m207v(TAG, "Deleted %d download requests from set#%d", Integer.valueOf(blockingEntityStore.delete(DownloadRequest.class).where((Condition) DownloadRequest.REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) l).and(DownloadRequest.DOWNLOAD_ID.isNull())).get().value().intValue()), l);
        return ((Result) blockingEntityStore.select(DownloadRequest.class, new QueryAttribute[0]).where(DownloadRequest.REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) l).and(DownloadRequest.DOWNLOAD_ID.notNull())).get()).toList();
    }

    public List<DownloadRequest> findDownloadsToBeQueued(int i, boolean z) {
        WhereAndOr whereAndOrAnd = ((WhereAndOr) this.dataStore.toBlocking().select(DownloadRequest.class, new QueryAttribute[0]).join(DownloadRequestSet.class).mo5723on(DownloadRequestSet.KEY.mo5712eq(DownloadRequest.REQUEST_SET_ID)).where(DownloadRequest.DOWNLOAD_ID.isNull()).and(DownloadRequest.STATUS_CODE.mo5713eq((QueryAttribute<DownloadRequest, Integer>) (-1)))).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-1))).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-4))).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-3))).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-2))).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) 8)).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) 16));
        if (z) {
            whereAndOrAnd = (WhereAndOr) whereAndOrAnd.and(DownloadRequest.ALLOWED_OVER_MOBILE.mo5713eq((QueryAttribute<DownloadRequest, Boolean>) Boolean.TRUE));
        }
        return ((Result) whereAndOrAnd.orderBy(DownloadRequest.CREATE_TIME).limit(i).get()).toList();
    }

    public boolean isCurrentDownloadBatchInProgress() {
        return ((Integer) ((Scalar) this.dataStore.toBlocking().count(DownloadRequest.class).join(DownloadRequestSet.class).mo5723on((Condition) DownloadRequestSet.KEY.mo5712eq(DownloadRequest.REQUEST_SET_ID)).where((Condition) DownloadRequest.DOWNLOAD_ID.notNull()).and((Condition) DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-3))).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-2))).and(DownloadRequest.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequest, Integer>) 8)).and(DownloadRequest.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequest, Integer>) 16)).get()).value()).intValue() > 1;
    }

    public int countDownloadRequestsInState(Long l, int i) {
        return ((Integer) ((Scalar) this.dataStore.toBlocking().count(DownloadRequest.class).where((Condition) DownloadRequest.REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) l)).and((Condition) DownloadRequest.STATUS_CODE.mo5713eq((QueryAttribute<DownloadRequest, Integer>) Integer.valueOf(i))).get()).value()).intValue();
    }

    public boolean isDownloadCompleted(Long l) {
        return ((Integer) ((Scalar) this.dataStore.toBlocking().count(DownloadRequest.class).where((Condition) DownloadRequest.REQUEST_SET_ID.mo5713eq((QueryExpression<Long>) l)).and((Condition) DownloadRequest.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequest, Integer>) 8)).get()).value()).intValue() == 0;
    }

    public List<DownloadRequest> findCurrentDownloadBatchInProgress(int i) {
        return ((Result) ((WhereAndOr) this.dataStore.toBlocking().select(DownloadRequest.class, new QueryAttribute[0]).join(DownloadRequestSet.class).mo5723on(DownloadRequestSet.KEY.mo5712eq(DownloadRequest.REQUEST_SET_ID)).where(DownloadRequest.DOWNLOAD_ID.notNull()).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-3)))).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-2))).and(DownloadRequest.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequest, Integer>) 8)).and(DownloadRequest.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequest, Integer>) 16)).limit(i).get()).toList();
    }

    public List<DownloadRequestSet> findCurrentDownloadRequestSetInProgress() {
        return ((Result) this.dataStore.toBlocking().select(DownloadRequestSet.class, new QueryAttribute[0]).where(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-3))).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) (-2))).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) 8)).and(DownloadRequestSet.STATUS_CODE.mo5722ne((QueryAttribute<DownloadRequestSet, Integer>) 16)).get()).toList();
    }

    public static List<Video> toVideoList(List<OfflineVideo> list) {
        ArrayList arrayList = new ArrayList(list.size());
        Iterator<OfflineVideo> it = list.iterator();
        while (it.hasNext()) {
            arrayList.add(it.next().getVideo());
        }
        return arrayList;
    }

    private static DownloadRequest createDownloadRequest(IDownloadManager.IRequest iRequest) {
        DownloadRequest downloadRequest = new DownloadRequest();
        downloadRequest.setRemoteUri(iRequest.getRemoteUri());
        downloadRequest.setLocalUri(iRequest.getLocalUri());
        downloadRequest.setMimeType(iRequest.getMimeType());
        downloadRequest.setTitle(iRequest.getTitle());
        downloadRequest.setDescription(iRequest.getDescription());
        downloadRequest.setAllowedOverMobile(iRequest.isAllowedOverMobile());
        downloadRequest.setAllowedOverWifi(iRequest.isAllowedOverWifi());
        downloadRequest.setAllowedOverBluetooth(iRequest.isAllowedOverBluetooth());
        downloadRequest.setAllowedOverRoaming(iRequest.isAllowedOverRoaming());
        downloadRequest.setAllowedOverMetered(iRequest.isAllowedOverMetered());
        downloadRequest.setNotificationVisibility(iRequest.getNotificationVisibility());
        downloadRequest.setVisibleInDownloadsUi(iRequest.isVisibleInDownloadsUi());
        downloadRequest.setHeaders(iRequest.getHeaders());
        return downloadRequest;
    }
}
