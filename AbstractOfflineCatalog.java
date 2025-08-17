package com.brightcove.player.edge;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import android.util.Pair;
import com.brightcove.player.analytics.Analytics;
import com.brightcove.player.data.Optional;
import com.brightcove.player.drm.CustomerRightsToken;
import com.brightcove.player.drm.CustomerRightsTokenConfig;
import com.brightcove.player.drm.LicenseManager;
import com.brightcove.player.edge.Catalog;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventEmitterImpl;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.exception.EntityNotFoundException;
import com.brightcove.player.exception.InvalidDownloadPathException;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import com.brightcove.player.network.DownloadStatus;
import com.brightcove.player.network.HttpRequestConfig;
import com.brightcove.player.offline.DownloadFileCreator;
import com.brightcove.player.offline.ExternalFileCreator;
import com.brightcove.player.offline.MediaDownloadable;
import com.brightcove.player.offline.RequestConfig;
import com.brightcove.player.store.OfflineVideo;
import com.brightcove.player.util.FileUtil;
import com.brightcove.player.util.Objects;
import io.reactivex.Observable;
import io.reactivex.Scheduler;
import io.reactivex.Single;
import io.reactivex.SingleObserver;
import io.reactivex.SingleSource;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import java.io.File;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import kotlinx.serialization.json.internal.AbstractJsonLexerKt;

/* loaded from: classes2.dex */
public abstract class AbstractOfflineCatalog extends Catalog {
    private static final String TAG = "AbstractOfflineCatalog";
    private static final int TIMEOUT = 30;
    private final BrightcoveTokenAuthorizer brightcoveTokenAuthorizer;
    private final Context context;
    private final MediaDownloadable.DownloadEventListener downloadEventListener;
    private final Set<MediaDownloadable.DownloadEventListener> downloadEventListenerSet;
    private DownloadFileCreator downloadFileCreator;
    private final HandlerThread fallbackHandlerThread;
    private final Handler fallbackOfflineHandler;
    private final Map<String, MediaDownloadable> mediaDownloadableCache;
    private final HandlerThread offlineHandlerThread;
    private final RequestConfig requestConfig;
    private final OfflineStoreManager storeManager;

    static /* synthetic */ File lambda$setDownloadPath$0(File file, Context context) {
        return file;
    }

    @Deprecated
    public AbstractOfflineCatalog(Context context, EventEmitter eventEmitter, String str, String str2, String str3) {
        this(context, eventEmitter, str, str2, str3, new ExternalFileCreator());
    }

    @Deprecated
    public AbstractOfflineCatalog(Context context, EventEmitter eventEmitter, String str, String str2, String str3, DownloadFileCreator downloadFileCreator) {
        super(eventEmitter, str, str2, str3);
        this.mediaDownloadableCache = new ConcurrentHashMap();
        HandlerThread handlerThread = new HandlerThread("OfflinePlaybackBackground");
        this.offlineHandlerThread = handlerThread;
        HandlerThread handlerThread2 = new HandlerThread("fallback");
        this.fallbackHandlerThread = handlerThread2;
        this.brightcoveTokenAuthorizer = new BrightcoveTokenAuthorizer();
        this.requestConfig = new RequestConfig();
        this.downloadEventListenerSet = new HashSet();
        this.downloadEventListener = new C12821();
        this.context = context.getApplicationContext();
        this.downloadFileCreator = downloadFileCreator;
        this.storeManager = OfflineStoreManager.getInstance(context);
        handlerThread.start();
        handlerThread2.start();
        this.fallbackOfflineHandler = new Handler(handlerThread2.getLooper());
        try {
            internalUpdateDownloadPath();
        } catch (InvalidDownloadPathException e) {
            Log.e(TAG, "Path set is invalid", e);
        }
    }

    protected AbstractOfflineCatalog(Builder<?> builder) {
        super(builder);
        this.mediaDownloadableCache = new ConcurrentHashMap();
        HandlerThread handlerThread = new HandlerThread("OfflinePlaybackBackground");
        this.offlineHandlerThread = handlerThread;
        HandlerThread handlerThread2 = new HandlerThread("fallback");
        this.fallbackHandlerThread = handlerThread2;
        this.brightcoveTokenAuthorizer = new BrightcoveTokenAuthorizer();
        this.requestConfig = new RequestConfig();
        this.downloadEventListenerSet = new HashSet();
        this.downloadEventListener = new C12821();
        Context context = ((Builder) builder).context;
        this.context = context;
        this.downloadFileCreator = ((Builder) builder).downloadFileCreator;
        this.storeManager = OfflineStoreManager.getInstance(context);
        handlerThread.start();
        handlerThread2.start();
        this.fallbackOfflineHandler = new Handler(handlerThread2.getLooper());
        try {
            internalUpdateDownloadPath();
        } catch (InvalidDownloadPathException e) {
            Log.e(TAG, "Path set is invalid", e);
        }
    }

    protected static abstract class Builder<T extends Builder<T>> extends Catalog.AbstractBuilder<T> {
        private Context context;
        private DownloadFileCreator downloadFileCreator;
        private Map<String, String> properties;

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.brightcove.player.edge.Catalog.AbstractBuilder
        public abstract T self();

        public Builder(Context context, EventEmitter eventEmitter, String str) {
            super(eventEmitter, str);
            this.context = context;
            this.downloadFileCreator = new ExternalFileCreator();
        }

        public T setDownloadFileCreator(DownloadFileCreator downloadFileCreator) {
            this.downloadFileCreator = (DownloadFileCreator) Objects.requireNonNull(downloadFileCreator, "DownloadFileCreator cannot be null");
            return (T) self();
        }
    }

    public File getDownloadPath() {
        return this.downloadFileCreator.getDownloadsFolder(this.context);
    }

    public void setDownloadPath(final File file) throws InvalidDownloadPathException {
        setDownloadPath(new DownloadFileCreator() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda17
            @Override // com.brightcove.player.offline.DownloadFileCreator
            public final File getDownloadsFolder(Context context) {
                return AbstractOfflineCatalog.lambda$setDownloadPath$0(file, context);
            }
        });
    }

    public void setDownloadPath(DownloadFileCreator downloadFileCreator) throws InvalidDownloadPathException {
        this.downloadFileCreator = downloadFileCreator;
        internalUpdateDownloadPath();
    }

    private void internalUpdateDownloadPath() throws InvalidDownloadPathException {
        File downloadsFolder = this.downloadFileCreator.getDownloadsFolder(this.context);
        if (downloadsFolder == null) {
            throw new InvalidDownloadPathException(AbstractJsonLexerKt.NULL);
        }
        if (!isDownloadPathValid()) {
            throw new InvalidDownloadPathException(downloadsFolder.getAbsolutePath());
        }
        this.requestConfig.setDownloadPath(downloadsFolder);
    }

    public boolean isVideoDownloadable(Video video) {
        return video != null && video.isOfflinePlaybackAllowed() && isDownloadPathValid();
    }

    public boolean isDownloadPathValid() {
        return FileUtil.isFileValid(this.downloadFileCreator.getDownloadsFolder(this.context));
    }

    public boolean isMobileDownloadAllowed() {
        return this.requestConfig.isMobileDownloadAllowed();
    }

    public void setMobileDownloadAllowed(boolean z) {
        this.requestConfig.setMobileDownloadAllowed(z);
    }

    public boolean isRoamingDownloadAllowed() {
        return this.requestConfig.isRoamingDownloadAllowed();
    }

    public void setRoamingDownloadAllowed(boolean z) {
        this.requestConfig.setRoamingDownloadAllowed(z);
    }

    public boolean isMeteredDownloadAllowed() {
        return this.requestConfig.isMeteredDownloadAllowed();
    }

    public void setMeteredDownloadAllowed(boolean z) {
        this.requestConfig.setMeteredDownloadAllowed(z);
    }

    public void setVideoBitrate(int i) {
        this.requestConfig.setVideoBitrate(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Observable<MediaDownloadable.DownloadEventListener> getDownloadEventListeners() {
        MediaDownloadable.DownloadEventListener[] downloadEventListenerArr;
        synchronized (this.downloadEventListenerSet) {
            downloadEventListenerArr = (MediaDownloadable.DownloadEventListener[]) this.downloadEventListenerSet.toArray(new MediaDownloadable.DownloadEventListener[0]);
        }
        return Observable.fromArray(downloadEventListenerArr).observeOn(AndroidSchedulers.mainThread());
    }

    /* renamed from: com.brightcove.player.edge.AbstractOfflineCatalog$1 */
    class C12821 implements MediaDownloadable.DownloadEventListener {
        C12821() {
        }

        @Override // com.brightcove.player.offline.MediaDownloadable.DownloadEventListener
        public void onDownloadRequested(final Video video) {
            AbstractOfflineCatalog.this.getDownloadEventListeners().subscribe(new Consumer() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda6
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    ((MediaDownloadable.DownloadEventListener) obj).onDownloadRequested(video);
                }
            });
        }

        @Override // com.brightcove.player.offline.MediaDownloadable.DownloadEventListener
        public void onDownloadStarted(final Video video, final long j, final Map<String, Serializable> map) {
            AbstractOfflineCatalog.this.reportDownloadStarted(video, map);
            AbstractOfflineCatalog.this.getDownloadEventListeners().subscribe(new Consumer() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda5
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    ((MediaDownloadable.DownloadEventListener) obj).onDownloadStarted(video, j, map);
                }
            });
        }

        @Override // com.brightcove.player.offline.MediaDownloadable.DownloadEventListener
        public void onDownloadPaused(final Video video, final DownloadStatus downloadStatus) {
            AbstractOfflineCatalog.this.getDownloadEventListeners().subscribe(new Consumer() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda3
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    ((MediaDownloadable.DownloadEventListener) obj).onDownloadPaused(video, downloadStatus);
                }
            });
        }

        @Override // com.brightcove.player.offline.MediaDownloadable.DownloadEventListener
        public void onDownloadProgress(final Video video, final DownloadStatus downloadStatus) {
            AbstractOfflineCatalog.this.getDownloadEventListeners().subscribe(new Consumer() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda7
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    ((MediaDownloadable.DownloadEventListener) obj).onDownloadProgress(video, downloadStatus);
                }
            });
        }

        @Override // com.brightcove.player.offline.MediaDownloadable.DownloadEventListener
        public void onDownloadCompleted(final Video video, final DownloadStatus downloadStatus) {
            AbstractOfflineCatalog.this.mediaDownloadableCache.remove(video.getId());
            final Scheduler.Worker workerCreateWorker = Schedulers.m5709io().createWorker();
            workerCreateWorker.schedule(new Runnable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m190xc3293f09(video, downloadStatus, workerCreateWorker);
                }
            });
        }

        /* renamed from: lambda$onDownloadCompleted$5$com-brightcove-player-edge-AbstractOfflineCatalog$1 */
        /* synthetic */ void m190xc3293f09(final Video video, final DownloadStatus downloadStatus, Scheduler.Worker worker) {
            AbstractOfflineCatalog.this.reportDownloadCompleted(video, downloadStatus);
            AbstractOfflineCatalog.this.getDownloadEventListeners().subscribe(new Consumer() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda2
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    ((MediaDownloadable.DownloadEventListener) obj).onDownloadCompleted(video, downloadStatus);
                }
            });
            worker.dispose();
        }

        @Override // com.brightcove.player.offline.MediaDownloadable.DownloadEventListener
        public void onDownloadCanceled(final Video video) {
            AbstractOfflineCatalog.this.mediaDownloadableCache.remove(video.getId());
            final Scheduler.Worker workerCreateWorker = Schedulers.m5709io().createWorker();
            workerCreateWorker.schedule(new Runnable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m189x456240a1(video, workerCreateWorker);
                }
            });
        }

        /* renamed from: lambda$onDownloadCanceled$7$com-brightcove-player-edge-AbstractOfflineCatalog$1 */
        /* synthetic */ void m189x456240a1(final Video video, Scheduler.Worker worker) {
            AbstractOfflineCatalog.this.storeManager.updateDownloadRequestIdList(video.getId(), null, 0L);
            AbstractOfflineCatalog.this.reportDownloadCancelled(video);
            AbstractOfflineCatalog.this.getDownloadEventListeners().subscribe(new Consumer() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda4
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    ((MediaDownloadable.DownloadEventListener) obj).onDownloadCanceled(video);
                }
            });
            worker.dispose();
        }

        @Override // com.brightcove.player.offline.MediaDownloadable.DownloadEventListener
        public void onDownloadDeleted(final Video video) {
            AbstractOfflineCatalog.this.mediaDownloadableCache.remove(video.getId());
            AbstractOfflineCatalog.this.getDownloadEventListeners().subscribe(new Consumer() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda9
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    ((MediaDownloadable.DownloadEventListener) obj).onDownloadDeleted(video);
                }
            });
        }

        @Override // com.brightcove.player.offline.MediaDownloadable.DownloadEventListener
        public void onDownloadFailed(final Video video, final DownloadStatus downloadStatus) {
            AbstractOfflineCatalog.this.mediaDownloadableCache.remove(video.getId());
            AbstractOfflineCatalog.this.reportDownloadFailed(video, downloadStatus);
            AbstractOfflineCatalog.this.getDownloadEventListeners().subscribe(new Consumer() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$1$$ExternalSyntheticLambda1
                @Override // io.reactivex.functions.Consumer
                public final void accept(Object obj) {
                    ((MediaDownloadable.DownloadEventListener) obj).onDownloadFailed(video, downloadStatus);
                }
            });
        }
    }

    public void addDownloadEventListener(MediaDownloadable.DownloadEventListener downloadEventListener) {
        synchronized (this.downloadEventListenerSet) {
            this.downloadEventListenerSet.add(downloadEventListener);
        }
    }

    public void removeDownloadEventListener(MediaDownloadable.DownloadEventListener downloadEventListener) {
        synchronized (this.downloadEventListenerSet) {
            this.downloadEventListenerSet.remove(downloadEventListener);
        }
    }

    public long estimateSize(Video video) {
        MediaDownloadable mediaDownloadableCreateMediaDownloadable = createMediaDownloadable(video, false);
        if (mediaDownloadableCreateMediaDownloadable == null) {
            return 0L;
        }
        return mediaDownloadableCreateMediaDownloadable.getEstimatedSize();
    }

    public void estimateSize(final Video video, final MediaDownloadable.OnVideoSizeCallback onVideoSizeCallback) throws InvalidDownloadPathException {
        internalUpdateDownloadPath();
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda18
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m182x506a5d7(video);
            }
        }).flatMap(new Function() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda1
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) {
                return AbstractOfflineCatalog.lambda$estimateSize$2((Optional) obj);
            }
        }).map(new C12893()).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<Long>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.2
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(Long l) {
                onVideoSizeCallback.onVideoSizeEstimated(l.longValue());
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                onVideoSizeCallback.onVideoSizeEstimated(0L);
            }
        });
    }

    /* renamed from: lambda$estimateSize$1$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Optional m182x506a5d7(Video video) throws Exception {
        return Optional.from(createMediaDownloadable(video, false));
    }

    static /* synthetic */ SingleSource lambda$estimateSize$2(Optional optional) throws Exception {
        if (optional.isPresent()) {
            return Single.just((MediaDownloadable) optional.get());
        }
        return Single.error(new EntityNotFoundException("Error creating media downloadable"));
    }

    /* renamed from: com.brightcove.player.edge.AbstractOfflineCatalog$3 */
    class C12893 implements Function<MediaDownloadable, Long> {
        private CountDownLatch countDownLatch = new CountDownLatch(1);
        private volatile Long mSize = 0L;

        C12893() {
        }

        @Override // io.reactivex.functions.Function
        public Long apply(final MediaDownloadable mediaDownloadable) throws Exception {
            AbstractOfflineCatalog.this.fallbackOfflineHandler.post(new Runnable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$3$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m192xb5f20fb1(mediaDownloadable);
                }
            });
            this.countDownLatch.await(30L, TimeUnit.SECONDS);
            return this.mSize;
        }

        /* renamed from: lambda$apply$1$com-brightcove-player-edge-AbstractOfflineCatalog$3 */
        /* synthetic */ void m192xb5f20fb1(MediaDownloadable mediaDownloadable) {
            mediaDownloadable.estimatedSize(new MediaDownloadable.OnVideoSizeCallback() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$3$$ExternalSyntheticLambda1
                @Override // com.brightcove.player.offline.MediaDownloadable.OnVideoSizeCallback
                public final void onVideoSizeEstimated(long j) {
                    this.f$0.m191x28b75e30(j);
                }
            });
        }

        /* renamed from: lambda$apply$0$com-brightcove-player-edge-AbstractOfflineCatalog$3 */
        /* synthetic */ void m191x28b75e30(long j) {
            this.mSize = Long.valueOf(j);
            this.countDownLatch.countDown();
        }
    }

    public void getMediaFormatTracksAvailable(final Video video, final MediaDownloadable.MediaFormatListener mediaFormatListener) throws InvalidDownloadPathException {
        internalUpdateDownloadPath();
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda11
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m185xf2205052(video);
            }
        }).flatMap(new Function() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda12
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) {
                return AbstractOfflineCatalog.lambda$getMediaFormatTracksAvailable$4((Optional) obj);
            }
        }).flatMap(new C12915()).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<Pair<MediaDownloadable, Bundle>>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.4
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(Pair<MediaDownloadable, Bundle> pair) {
                mediaFormatListener.onResult((MediaDownloadable) pair.first, (Bundle) pair.second);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                Log.e(AbstractOfflineCatalog.TAG, "Error getMediaFormatTracksAvailable: " + th);
            }
        });
    }

    /* renamed from: lambda$getMediaFormatTracksAvailable$3$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Optional m185xf2205052(Video video) throws Exception {
        return Optional.from(createMediaDownloadable(video, true));
    }

    static /* synthetic */ SingleSource lambda$getMediaFormatTracksAvailable$4(Optional optional) throws Exception {
        if (optional.isPresent()) {
            return Single.just((MediaDownloadable) optional.get());
        }
        return Single.error(new EntityNotFoundException("Error creating media downloadable"));
    }

    /* renamed from: com.brightcove.player.edge.AbstractOfflineCatalog$5 */
    class C12915 implements Function<MediaDownloadable, SingleSource<Pair<MediaDownloadable, Bundle>>> {
        private CountDownLatch countDownLatch = new CountDownLatch(1);
        private volatile Pair<MediaDownloadable, Bundle> result;

        C12915() {
        }

        @Override // io.reactivex.functions.Function
        public SingleSource<Pair<MediaDownloadable, Bundle>> apply(final MediaDownloadable mediaDownloadable) throws Exception {
            AbstractOfflineCatalog.this.fallbackOfflineHandler.post(new Runnable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$5$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m194xb5f20fb3(mediaDownloadable);
                }
            });
            this.countDownLatch.await(30L, TimeUnit.SECONDS);
            if (this.result != null) {
                return Single.just(this.result);
            }
            return Single.error(new Exception());
        }

        /* renamed from: lambda$apply$1$com-brightcove-player-edge-AbstractOfflineCatalog$5 */
        /* synthetic */ void m194xb5f20fb3(MediaDownloadable mediaDownloadable) {
            mediaDownloadable.getMediaFormatTracksAvailable(new MediaDownloadable.MediaFormatListener() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$5$$ExternalSyntheticLambda0
                @Override // com.brightcove.player.offline.MediaDownloadable.MediaFormatListener
                public final void onResult(MediaDownloadable mediaDownloadable2, Bundle bundle) {
                    this.f$0.m193x28b75e32(mediaDownloadable2, bundle);
                }
            });
        }

        /* renamed from: lambda$apply$0$com-brightcove-player-edge-AbstractOfflineCatalog$5 */
        /* synthetic */ void m193x28b75e32(MediaDownloadable mediaDownloadable, Bundle bundle) {
            this.result = new Pair<>(mediaDownloadable, bundle);
            this.countDownLatch.countDown();
        }
    }

    /* renamed from: downloadVideo, reason: merged with bridge method [inline-methods] */
    public DownloadStatus m181x8587448b(Video video) {
        File downloadsFolder = this.downloadFileCreator.getDownloadsFolder(this.context);
        if (downloadsFolder != null && isVideoDownloadable(video)) {
            this.requestConfig.setDownloadPath(downloadsFolder);
            MediaDownloadable mediaDownloadableCreateMediaDownloadable = createMediaDownloadable(video, false);
            if (mediaDownloadableCreateMediaDownloadable != null) {
                DownloadStatus videoDownloadStatus = getVideoDownloadStatus(mediaDownloadableCreateMediaDownloadable);
                if (videoDownloadStatus.getCode() != 0 || !mediaDownloadableCreateMediaDownloadable.requestDownload()) {
                    return videoDownloadStatus;
                }
                this.mediaDownloadableCache.put(video.getId(), mediaDownloadableCreateMediaDownloadable);
                return getVideoDownloadStatus(mediaDownloadableCreateMediaDownloadable);
            }
            return new DownloadStatus();
        }
        DownloadStatus downloadStatusCreateForInvalidDownloadsFile = DownloadStatus.createForInvalidDownloadsFile();
        this.downloadEventListener.onDownloadFailed(video, downloadStatusCreateForInvalidDownloadsFile);
        return downloadStatusCreateForInvalidDownloadsFile;
    }

    public void downloadVideo(final Video video, final OfflineCallback<DownloadStatus> offlineCallback) {
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m181x8587448b(video);
            }
        }).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<DownloadStatus>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.6
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(DownloadStatus downloadStatus) {
                offlineCallback.onSuccess(downloadStatus);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                offlineCallback.onFailure(th);
            }
        });
    }

    public boolean cancelVideoDownload(Video video) {
        return cancelVideoDownload(video.getId());
    }

    public void cancelVideoDownload(Video video, OfflineCallback<Boolean> offlineCallback) {
        cancelVideoDownload(video.getId(), offlineCallback);
    }

    public boolean cancelVideoDownload(String str) {
        final MediaDownloadable mediaDownloadableCreateMediaDownloadable = createMediaDownloadable(str);
        if (mediaDownloadableCreateMediaDownloadable != null) {
            java.util.Objects.requireNonNull(mediaDownloadableCreateMediaDownloadable);
            if (((Boolean) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda15
                @Override // java.util.concurrent.Callable
                public final Object call() {
                    return Boolean.valueOf(mediaDownloadableCreateMediaDownloadable.cancelDownload());
                }
            }).subscribeOn(Schedulers.m5709io()).blockingSingle()).booleanValue()) {
                return true;
            }
        }
        return false;
    }

    public void cancelVideoDownload(final String str, final OfflineCallback<Boolean> offlineCallback) {
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda16
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m177xa8865a02(str);
            }
        }).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<Boolean>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.7
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(Boolean bool) {
                offlineCallback.onSuccess(bool);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                offlineCallback.onFailure(th);
            }
        });
    }

    /* renamed from: lambda$cancelVideoDownload$6$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Boolean m177xa8865a02(String str) throws Exception {
        return Boolean.valueOf(cancelVideoDownload(str));
    }

    public int pauseVideoDownload(Video video) {
        return pauseVideoDownload(video.getId());
    }

    public void pauseVideoDownload(Video video, OfflineCallback<Integer> offlineCallback) {
        pauseVideoDownload(video.getId(), offlineCallback);
    }

    public int pauseVideoDownload(String str) {
        MediaDownloadable mediaDownloadableCreateMediaDownloadable = createMediaDownloadable(str);
        if (mediaDownloadableCreateMediaDownloadable != null) {
            return mediaDownloadableCreateMediaDownloadable.pauseDownload();
        }
        return 0;
    }

    /* renamed from: lambda$pauseVideoDownload$7$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Integer m187xfd1b1721(String str) throws Exception {
        return Integer.valueOf(pauseVideoDownload(str));
    }

    public void pauseVideoDownload(final String str, final OfflineCallback<Integer> offlineCallback) {
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda9
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m187xfd1b1721(str);
            }
        }).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<Integer>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.8
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(Integer num) {
                offlineCallback.onSuccess(num);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                offlineCallback.onFailure(th);
            }
        });
    }

    public int resumeVideoDownload(Video video) {
        return resumeVideoDownload(video.getId());
    }

    public void resumeVideoDownload(Video video, OfflineCallback<Integer> offlineCallback) {
        resumeVideoDownload(video.getId(), offlineCallback);
    }

    public int resumeVideoDownload(String str) {
        MediaDownloadable mediaDownloadableCreateMediaDownloadable = createMediaDownloadable(str);
        if (mediaDownloadableCreateMediaDownloadable != null) {
            return mediaDownloadableCreateMediaDownloadable.resumeDownload();
        }
        return 0;
    }

    /* renamed from: lambda$resumeVideoDownload$8$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Integer m188xfc04a31(String str) throws Exception {
        return Integer.valueOf(resumeVideoDownload(str));
    }

    public void resumeVideoDownload(final String str, final OfflineCallback<Integer> offlineCallback) {
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda14
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m188xfc04a31(str);
            }
        }).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<Integer>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.9
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(Integer num) {
                offlineCallback.onSuccess(num);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                offlineCallback.onFailure(th);
            }
        });
    }

    public boolean deleteVideo(Video video) {
        return deleteVideo(video.getId());
    }

    public void deleteVideo(Video video, OfflineCallback<Boolean> offlineCallback) {
        deleteVideo(video.getId(), offlineCallback);
    }

    public boolean deleteVideo(final String str) {
        return ((Boolean) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda10
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m180x9ab2048c(str);
            }
        }).subscribeOn(Schedulers.m5709io()).blockingSingle()).booleanValue();
    }

    /* renamed from: lambda$deleteVideo$9$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Boolean m180x9ab2048c(String str) throws Exception {
        MediaDownloadable mediaDownloadableCreateMediaDownloadable = createMediaDownloadable(str);
        return Boolean.valueOf(mediaDownloadableCreateMediaDownloadable != null && mediaDownloadableCreateMediaDownloadable.deleteDownload());
    }

    public void deleteVideo(final String str, final OfflineCallback<Boolean> offlineCallback) {
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda2
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m179xad24fab4(str);
            }
        }).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<Boolean>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.10
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(Boolean bool) {
                offlineCallback.onSuccess(bool);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                offlineCallback.onFailure(th);
            }
        });
    }

    /* renamed from: lambda$deleteVideo$10$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Boolean m179xad24fab4(String str) throws Exception {
        return Boolean.valueOf(deleteVideo(str));
    }

    public DownloadStatus getVideoDownloadStatus(Video video) {
        return getVideoDownloadStatus(video.getId());
    }

    public void getVideoDownloadStatus(Video video, OfflineCallback<DownloadStatus> offlineCallback) {
        getVideoDownloadStatus(video.getId(), offlineCallback);
    }

    public DownloadStatus getVideoDownloadStatus(String str) {
        MediaDownloadable mediaDownloadableCreateMediaDownloadable = createMediaDownloadable(str);
        if (mediaDownloadableCreateMediaDownloadable != null) {
            if (!this.mediaDownloadableCache.containsKey(str)) {
                this.mediaDownloadableCache.put(str, mediaDownloadableCreateMediaDownloadable);
            }
            return getVideoDownloadStatus(mediaDownloadableCreateMediaDownloadable);
        }
        return new DownloadStatus();
    }

    public void getVideoDownloadStatus(final String str, final OfflineCallback<DownloadStatus> offlineCallback) {
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda4
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m186xb86f2e0c(str);
            }
        }).flatMap(new Function() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda5
            @Override // io.reactivex.functions.Function
            public final Object apply(Object obj) {
                return AbstractOfflineCatalog.lambda$getVideoDownloadStatus$12(str, (Optional) obj);
            }
        }).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<DownloadStatus>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.11
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(DownloadStatus downloadStatus) {
                offlineCallback.onSuccess(downloadStatus);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                offlineCallback.onFailure(th);
            }
        });
    }

    /* renamed from: lambda$getVideoDownloadStatus$11$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Optional m186xb86f2e0c(String str) throws Exception {
        return Optional.from(getVideoDownloadStatus(str));
    }

    static /* synthetic */ SingleSource lambda$getVideoDownloadStatus$12(String str, Optional optional) throws Exception {
        if (optional.isPresent()) {
            return Single.just((DownloadStatus) optional.get());
        }
        return Single.error(new EntityNotFoundException("DownloadStatus from videoId[ " + str + "] was not found"));
    }

    private DownloadStatus getVideoDownloadStatus(final MediaDownloadable mediaDownloadable) {
        java.util.Objects.requireNonNull(mediaDownloadable);
        return (DownloadStatus) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda13
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return mediaDownloadable.getDownloadStatus();
            }
        }).subscribeOn(Schedulers.m5709io()).blockingSingle();
    }

    public List<Video> findAllQueuedVideoDownload() {
        return OfflineStoreManager.toVideoList(this.storeManager.findAllOfflineVideo());
    }

    public void findAllQueuedVideoDownload(final OfflineCallback<List<Video>> offlineCallback) {
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda7
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.findAllQueuedVideoDownload();
            }
        }).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<List<Video>>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.12
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(List<Video> list) {
                offlineCallback.onSuccess(list);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                offlineCallback.onFailure(th);
            }
        });
    }

    /* renamed from: findAllVideoDownload, reason: merged with bridge method [inline-methods] */
    public List<Video> m183xaacf96b2(int i) {
        return OfflineStoreManager.toVideoList(this.storeManager.findAllOfflineVideo(i));
    }

    public void findAllVideoDownload(final int i, final OfflineCallback<List<Video>> offlineCallback) {
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda6
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m183xaacf96b2(i);
            }
        }).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<List<Video>>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.13
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(List<Video> list) {
                offlineCallback.onSuccess(list);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                offlineCallback.onFailure(th);
            }
        });
    }

    public Video findOfflineVideoById(String str) {
        return findOfflineVideoById(str, HttpRequestConfig.empty());
    }

    public Video findOfflineVideoById(String str, HttpRequestConfig httpRequestConfig) {
        Objects.requireNonNull(httpRequestConfig, "HttpRequestConfig cannot be null");
        OfflineVideo offlineVideoFindOfflineVideo = this.storeManager.findOfflineVideo(str);
        Video video = offlineVideoFindOfflineVideo == null ? null : offlineVideoFindOfflineVideo.getVideo();
        if (video != null) {
            this.brightcoveTokenAuthorizer.configure(video, httpRequestConfig.getBrightcoveAuthorizationToken());
        }
        return video;
    }

    public void findOfflineVideoById(String str, OfflineCallback<Video> offlineCallback) {
        findOfflineVideoById(str, HttpRequestConfig.empty(), offlineCallback);
    }

    public void findOfflineVideoById(final String str, final HttpRequestConfig httpRequestConfig, final OfflineCallback<Video> offlineCallback) {
        Objects.requireNonNull(httpRequestConfig, "HttpRequestConfig cannot be null");
        Single.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda8
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m184xf8639b2b(str, httpRequestConfig);
            }
        }).subscribeOn(AndroidSchedulers.from(this.offlineHandlerThread.getLooper())).observeOn(AndroidSchedulers.mainThread()).subscribe(new SingleObserver<Optional<Video>>() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog.14
            @Override // io.reactivex.SingleObserver
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.SingleObserver
            public void onSuccess(Optional<Video> optional) {
                offlineCallback.onSuccess(optional.isPresent() ? optional.get() : null);
            }

            @Override // io.reactivex.SingleObserver
            public void onError(Throwable th) {
                offlineCallback.onFailure(th);
            }
        });
    }

    /* renamed from: lambda$findOfflineVideoById$14$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Optional m184xf8639b2b(String str, HttpRequestConfig httpRequestConfig) throws Exception {
        return Optional.from(findOfflineVideoById(str, httpRequestConfig));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportDownloadStarted(Video video, Map<String, Serializable> map) {
        HashMap map2 = new HashMap();
        map.put("video", video);
        map2.put(Analytics.Fields.DOWNLOAD_ID, video.getDownloadId());
        map2.put(Analytics.Fields.DOWNLOAD_REQUEST_TIME, Long.valueOf(System.currentTimeMillis()));
        for (Map.Entry<String, Serializable> entry : map.entrySet()) {
            map2.put(entry.getKey(), entry.getValue());
        }
        this.eventEmitter.emit(EventType.VIDEO_DOWNLOAD_STARTED, map2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportDownloadCancelled(Video video) {
        HashMap map = new HashMap();
        map.put("video", video);
        map.put(Analytics.Fields.DOWNLOAD_ID, video.getDownloadId());
        map.put(Analytics.Fields.DOWNLOAD_CANCEL_TIME, Long.valueOf(System.currentTimeMillis()));
        this.eventEmitter.emit(EventType.VIDEO_DOWNLOAD_CANCELLED, map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportDownloadCompleted(Video video, DownloadStatus downloadStatus) {
        HashMap map = new HashMap();
        map.put("video", video);
        map.put(Analytics.Fields.DOWNLOAD_ID, video.getDownloadId());
        map.put(Analytics.Fields.DOWNLOAD_COMPLETION_TIME, Long.valueOf(downloadStatus.getTime()));
        map.put(Analytics.Fields.DOWNLOAD_SIZE, Long.valueOf(downloadStatus.getActualSize()));
        this.eventEmitter.emit(EventType.VIDEO_DOWNLOAD_COMPLETED, map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportDownloadFailed(Video video, DownloadStatus downloadStatus) {
        HashMap map = new HashMap();
        map.put("video", video);
        map.put(Analytics.Fields.DOWNLOAD_ID, video.getDownloadId());
        map.put(Analytics.Fields.DOWNLOAD_FAILURE_TIME, Long.valueOf(downloadStatus.getTime()));
        map.put("errorCode", Integer.valueOf(downloadStatus.getReason()));
        this.eventEmitter.emit(EventType.VIDEO_DOWNLOAD_FAILED, map);
    }

    private MediaDownloadable createMediaDownloadable(final String str) {
        MediaDownloadable mediaDownloadable = this.mediaDownloadableCache.get(str);
        if (mediaDownloadable != null) {
            return mediaDownloadable;
        }
        Optional optional = (Optional) Observable.fromCallable(new Callable() { // from class: com.brightcove.player.edge.AbstractOfflineCatalog$$ExternalSyntheticLambda3
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return this.f$0.m178xd6a16f7f(str);
            }
        }).subscribeOn(Schedulers.m5709io()).blockingSingle();
        return optional.isPresent() ? (MediaDownloadable) optional.get() : null;
    }

    /* renamed from: lambda$createMediaDownloadable$15$com-brightcove-player-edge-AbstractOfflineCatalog */
    /* synthetic */ Optional m178xd6a16f7f(String str) throws Exception {
        OfflineVideo offlineVideoFindOfflineVideo = this.storeManager.findOfflineVideo(str);
        Video video = offlineVideoFindOfflineVideo == null ? null : offlineVideoFindOfflineVideo.getVideo();
        if (video == null) {
            return Optional.empty();
        }
        return new Optional(MediaDownloadable.create(this.context, video, this.downloadEventListener, this.requestConfig.copy()));
    }

    private MediaDownloadable createMediaDownloadable(Video video, boolean z) {
        String id = video.getId();
        MediaDownloadable mediaDownloadableCreateMediaDownloadable = createMediaDownloadable(id);
        if (mediaDownloadableCreateMediaDownloadable == null && (mediaDownloadableCreateMediaDownloadable = MediaDownloadable.create(this.context, video, this.downloadEventListener, this.requestConfig.copy())) != null && z) {
            this.mediaDownloadableCache.put(id, mediaDownloadableCreateMediaDownloadable);
        }
        return mediaDownloadableCreateMediaDownloadable;
    }

    public void requestRentalLicense(Video video, Date date, long j, EventListener eventListener) {
        requestRentalLicense(video, date, j, eventListener, HttpRequestConfig.empty());
    }

    public void requestRentalLicense(Video video, Date date, long j, EventListener eventListener, CustomerRightsTokenConfig customerRightsTokenConfig) {
        requestRentalLicense(video, date, j, eventListener, new HttpRequestConfig.Builder().setCustomerRightsTokenConfig(customerRightsTokenConfig).build());
    }

    public void requestRentalLicense(Video video, Date date, long j, EventListener eventListener, HttpRequestConfig httpRequestConfig) {
        Objects.requireNonNull(httpRequestConfig, "HttpRequestConfig cannot be null");
        this.brightcoveTokenAuthorizer.configure(video, httpRequestConfig.getBrightcoveAuthorizationToken());
        new Thread(new NewLicenseOperation(video, CustomerRightsToken.createRentalRightsToken(date, Long.valueOf(j), httpRequestConfig.getCustomerRightsTokenConfig()), eventListener)).start();
    }

    public void requestPurchaseLicense(Video video, EventListener eventListener) {
        new Thread(new NewLicenseOperation(video, CustomerRightsToken.createPurchaseRightsToken(), eventListener)).start();
    }

    public void requestPurchaseLicense(Video video, EventListener eventListener, CustomerRightsTokenConfig customerRightsTokenConfig) {
        requestPurchaseLicense(video, eventListener, new HttpRequestConfig.Builder().setCustomerRightsTokenConfig(customerRightsTokenConfig).build());
    }

    public void requestPurchaseLicense(Video video, EventListener eventListener, HttpRequestConfig httpRequestConfig) {
        Objects.requireNonNull(httpRequestConfig, "HttpRequestConfig cannot be null");
        this.brightcoveTokenAuthorizer.configure(video, httpRequestConfig.getBrightcoveAuthorizationToken());
        new Thread(new NewLicenseOperation(video, CustomerRightsToken.createPurchaseRightsToken(httpRequestConfig.getCustomerRightsTokenConfig()), eventListener)).start();
    }

    public void releaseLicense(Video video, EventListener eventListener) {
        new Thread(new ReleaseLicenseOperation(video, eventListener)).start();
    }

    private abstract class LicenseOperation implements Runnable {
        private final EventEmitter emitter;
        private final Map<String, Object> properties;
        Source source;
        private final String successEvent;
        final Video video;

        protected abstract byte[] submitRequest(LicenseManager licenseManager) throws Exception;

        public LicenseOperation(String str, Video video, EventListener eventListener) {
            HashMap map = new HashMap();
            this.properties = map;
            this.successEvent = str;
            this.video = video;
            EventEmitterImpl eventEmitterImpl = new EventEmitterImpl();
            this.emitter = eventEmitterImpl;
            eventEmitterImpl.mo198on("*", eventListener);
            map.put("video", video);
        }

        private void emitEvent(String str) {
            this.emitter.emit(str, this.properties);
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Removed duplicated region for block: B:13:0x0047  */
        /* JADX WARN: Removed duplicated region for block: B:16:0x004d A[Catch: Exception -> 0x0092, all -> 0x00aa, TryCatch #1 {all -> 0x00aa, blocks: (B:9:0x0034, B:16:0x004d, B:18:0x0054, B:20:0x007b, B:19:0x005a, B:22:0x0088, B:24:0x008c, B:33:0x009a), top: B:43:0x0022 }] */
        /* JADX WARN: Removed duplicated region for block: B:22:0x0088 A[Catch: Exception -> 0x0092, all -> 0x00aa, TryCatch #1 {all -> 0x00aa, blocks: (B:9:0x0034, B:16:0x004d, B:18:0x0054, B:20:0x007b, B:19:0x005a, B:22:0x0088, B:24:0x008c, B:33:0x009a), top: B:43:0x0022 }] */
        /* JADX WARN: Removed duplicated region for block: B:23:0x008b  */
        /* JADX WARN: Removed duplicated region for block: B:39:0x00ae  */
        /* JADX WARN: Removed duplicated region for block: B:48:? A[RETURN, SYNTHETIC] */
        /* JADX WARN: Type inference failed for: r1v4 */
        /* JADX WARN: Type inference failed for: r1v6, types: [com.brightcove.player.drm.LicenseManager] */
        /* JADX WARN: Type inference failed for: r1v7 */
        @Override // java.lang.Runnable
        @com.brightcove.player.model.Video.CanSetLicenseKeySetId
        @com.brightcove.player.model.Video.CanSetLicenseExpiryDate
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public final void run() throws java.lang.Throwable {
            /*
                r11 = this;
                java.lang.String r0 = "odrmLicenseError"
                com.brightcove.player.model.Video r1 = r11.video
                boolean r1 = r1.isOfflinePlaybackAllowed()
                if (r1 == 0) goto Lb2
                com.brightcove.player.model.Video r1 = r11.video
                com.brightcove.player.model.DeliveryType r2 = com.brightcove.player.model.DeliveryType.DASH
                com.brightcove.player.model.Source r1 = r1.findHighQualitySource(r2)
                r11.source = r1
                if (r1 != 0) goto L21
                com.brightcove.player.event.EventEmitter r0 = r11.emitter
                java.lang.String r1 = "odrmSourceNotFound"
                java.util.Map<java.lang.String, java.lang.Object> r11 = r11.properties
                r0.emit(r1, r11)
                goto Lb7
            L21:
                r1 = 0
                com.brightcove.player.OfflinePlaybackPlugin r2 = com.brightcove.player.OfflinePlaybackPlugin.getInstance()     // Catch: java.lang.Throwable -> L94 java.lang.Exception -> L96
                com.brightcove.player.model.Video r3 = r11.video     // Catch: java.lang.Throwable -> L94 java.lang.Exception -> L96
                com.brightcove.player.model.Source r4 = r11.source     // Catch: java.lang.Throwable -> L94 java.lang.Exception -> L96
                com.brightcove.player.edge.AbstractOfflineCatalog r5 = com.brightcove.player.edge.AbstractOfflineCatalog.this     // Catch: java.lang.Throwable -> L94 java.lang.Exception -> L96
                java.util.Map r5 = r5.getProperties()     // Catch: java.lang.Throwable -> L94 java.lang.Exception -> L96
                com.brightcove.player.drm.LicenseManager r2 = r2.createLicenseManager(r3, r4, r5)     // Catch: java.lang.Throwable -> L94 java.lang.Exception -> L96
                byte[] r3 = r11.submitRequest(r2)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                java.lang.String r4 = "odrmLicenseReleased"
                java.lang.String r5 = r11.successEvent     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                boolean r4 = r4.equals(r5)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                r5 = 1
                r6 = 0
                if (r4 == 0) goto L49
                if (r3 != 0) goto L47
                goto L4b
            L47:
                r5 = r6
                goto L4b
            L49:
                if (r3 == 0) goto L47
            L4b:
                if (r5 == 0) goto L86
                com.brightcove.player.model.Video r4 = r11.video     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                r4.setOfflinePlaybackLicenseKey(r3)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                if (r3 != 0) goto L5a
                com.brightcove.player.model.Video r3 = r11.video     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                r3.setLicenseExpiryDate(r1)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                goto L7b
            L5a:
                android.util.Pair r1 = r2.getRemainingLicenseDuration(r3)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                java.util.Date r3 = new java.util.Date     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                long r6 = java.lang.System.currentTimeMillis()     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                java.util.concurrent.TimeUnit r4 = java.util.concurrent.TimeUnit.SECONDS     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                java.lang.Object r1 = r1.first     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                java.lang.Long r1 = (java.lang.Long) r1     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                long r8 = r1.longValue()     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                long r8 = r4.toMillis(r8)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                long r6 = r6 + r8
                r3.<init>(r6)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                com.brightcove.player.model.Video r1 = r11.video     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                r1.setLicenseExpiryDate(r3)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
            L7b:
                com.brightcove.player.edge.AbstractOfflineCatalog r1 = com.brightcove.player.edge.AbstractOfflineCatalog.this     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                com.brightcove.player.edge.OfflineStoreManager r1 = com.brightcove.player.edge.AbstractOfflineCatalog.m6230$$Nest$fgetstoreManager(r1)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                com.brightcove.player.model.Video r3 = r11.video     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                r1.saveOfflineLicense(r3)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
            L86:
                if (r5 == 0) goto L8b
                java.lang.String r1 = r11.successEvent     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                goto L8c
            L8b:
                r1 = r0
            L8c:
                r11.emitEvent(r1)     // Catch: java.lang.Exception -> L92 java.lang.Throwable -> Laa
                if (r2 == 0) goto Lb7
                goto La6
            L92:
                r1 = move-exception
                goto L9a
            L94:
                r11 = move-exception
                goto Lac
            L96:
                r2 = move-exception
                r10 = r2
                r2 = r1
                r1 = r10
            L9a:
                java.util.Map<java.lang.String, java.lang.Object> r3 = r11.properties     // Catch: java.lang.Throwable -> Laa
                java.lang.String r4 = "error"
                r3.put(r4, r1)     // Catch: java.lang.Throwable -> Laa
                r11.emitEvent(r0)     // Catch: java.lang.Throwable -> Laa
                if (r2 == 0) goto Lb7
            La6:
                r2.releaseResources()
                goto Lb7
            Laa:
                r11 = move-exception
                r1 = r2
            Lac:
                if (r1 == 0) goto Lb1
                r1.releaseResources()
            Lb1:
                throw r11
            Lb2:
                java.lang.String r0 = "odrmPlaybackNotAllowed"
                r11.emitEvent(r0)
            Lb7:
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.edge.AbstractOfflineCatalog.LicenseOperation.run():void");
        }
    }

    private class NewLicenseOperation extends LicenseOperation {
        private final CustomerRightsToken customerRightsToken;

        public NewLicenseOperation(Video video, CustomerRightsToken customerRightsToken, EventListener eventListener) {
            super(EventType.ODRM_LICENSE_ACQUIRED, video, eventListener);
            this.customerRightsToken = customerRightsToken;
        }

        @Override // com.brightcove.player.edge.AbstractOfflineCatalog.LicenseOperation
        protected byte[] submitRequest(LicenseManager licenseManager) throws Exception {
            return licenseManager.downloadLicense(this.source.getUrl(), this.customerRightsToken);
        }
    }

    private class RenewLicenseOperation extends LicenseOperation {
        public RenewLicenseOperation(Video video, EventListener eventListener) {
            super(EventType.ODRM_LICENSE_RENEWED, video, eventListener);
        }

        @Override // com.brightcove.player.edge.AbstractOfflineCatalog.LicenseOperation
        protected byte[] submitRequest(LicenseManager licenseManager) throws Exception {
            return licenseManager.renewLicense(this.video.getOfflinePlaybackLicenseKey());
        }
    }

    private class ReleaseLicenseOperation extends LicenseOperation {
        public ReleaseLicenseOperation(Video video, EventListener eventListener) {
            super(EventType.ODRM_LICENSE_RELEASED, video, eventListener);
        }

        @Override // com.brightcove.player.edge.AbstractOfflineCatalog.LicenseOperation
        protected byte[] submitRequest(LicenseManager licenseManager) throws Exception {
            licenseManager.releaseLicense(this.video.getOfflinePlaybackLicenseKey());
            return null;
        }
    }

    public void terminate() {
        this.fallbackHandlerThread.quitSafely();
        this.offlineHandlerThread.quitSafely();
    }
}
