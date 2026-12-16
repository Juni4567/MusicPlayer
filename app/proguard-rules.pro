
# smbj
-dontwarn com.hierynomus.**
-dontwarn org.bouncycastle.**
-dontwarn org.slf4j.**
-dontwarn net.engio.mbassy.**
-dontwarn javax.el.**
-keepclassmembers,allowshrinking,allowobfuscation class com.hierynomus.msdfsc.ReferralCache$ReferralCacheNode {
    static final java.util.concurrent.atomic.AtomicReferenceFieldUpdater ENTRY_UPDATER;
}

-keepclassmembers class * {
    @net.engio.mbassy.listener.Handler <methods>;
}

-keep class net.engio.mbassy.dispatch.HandlerInvocation { *; }
-keep class net.engio.mbassy.dispatch.ReflectiveHandlerInvocation { *; }
-keep class net.engio.mbassy.subscription.SubscriptionContext { *; }
-keepclassmembers class * extends net.engio.mbassy.dispatch.HandlerInvocation {
    <init>(net.engio.mbassy.subscription.SubscriptionContext);
}

-keep class org.bouncycastle.jce.provider.BouncyCastleProvider { *; }

# 修复Android5.0 VerifyError
-keepclassmembers class androidx.compose.ui.platform.** { *; }

# Retrofit service interfaces are only instantiated reflectively (java.lang.reflect.Proxy).
# Without this, R8 full mode assumes the interfaces have no instances and replaces the cast
# in Retrofit.create() with a ClassCastException, crashing the app at startup.
-keep interface app.amusic.player.request.network.GithubApi { *; }
-keep interface app.amusic.player.request.network.LastFMApi { *; }
