package com.brightcove.player.logging;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Locale;

/* loaded from: classes2.dex */
public class Log {
    public static final int DEBUG = 3;
    public static final int ERROR = 6;
    public static final int INFO = 4;
    public static final int VERBOSE = 2;
    public static final int WARN = 5;

    @Retention(RetentionPolicy.SOURCE)
    public @interface Level {
    }

    private Log() {
    }

    public static boolean isLoggable(String str, int i) {
        return android.util.Log.isLoggable(str, i);
    }

    private static int println(int i, String str, String str2, Throwable th, Object... objArr) {
        if (!isLoggable(str, i)) {
            return 0;
        }
        StringBuilder sb = new StringBuilder("[Thread #");
        sb.append(Thread.currentThread().getId()).append("] ");
        sb.append(String.format(Locale.getDefault(), str2, objArr));
        if (th != null) {
            StringWriter stringWriter = new StringWriter();
            th.printStackTrace(new PrintWriter(stringWriter));
            sb.append(": ").append(stringWriter.toString());
        }
        android.util.Log.println(i, str, sb.toString());
        return 0;
    }

    /* renamed from: v */
    public static int m207v(String str, String str2, Object... objArr) {
        return println(2, str, str2, null, objArr);
    }

    /* renamed from: v */
    public static int m206v(String str, String str2, Throwable th, Object... objArr) {
        return println(2, str, str2, th, objArr);
    }

    /* renamed from: d */
    public static int m201d(String str, String str2, Object... objArr) {
        return println(3, str, str2, null, objArr);
    }

    /* renamed from: d */
    public static int m200d(String str, String str2, Throwable th, Object... objArr) {
        return println(3, str, str2, th, objArr);
    }

    /* renamed from: i */
    public static int m205i(String str, String str2, Object... objArr) {
        return println(4, str, str2, null, objArr);
    }

    /* renamed from: i */
    public static int m204i(String str, String str2, Throwable th, Object... objArr) {
        return println(4, str, str2, th, objArr);
    }

    /* renamed from: w */
    public static int m209w(String str, String str2, Object... objArr) {
        return println(5, str, str2, null, objArr);
    }

    /* renamed from: w */
    public static int m208w(String str, String str2, Throwable th, Object... objArr) {
        return println(5, str, str2, th, objArr);
    }

    /* renamed from: e */
    public static int m203e(String str, String str2, Object... objArr) {
        return println(6, str, str2, null, objArr);
    }

    /* renamed from: e */
    public static int m202e(String str, String str2, Throwable th, Object... objArr) {
        return println(6, str, str2, th, objArr);
    }
}
