package cat.bcn.commonmodule.flutter.osam_common_module_flutter

import android.app.Activity
import androidx.annotation.NonNull
import cat.bcn.commonmodule.flutter.osam_common_module_flutter.analytics.AnalyticsBridge
import cat.bcn.commonmodule.flutter.osam_common_module_flutter.crashlytics.CrashlyticsBridge
import cat.bcn.commonmodule.flutter.osam_common_module_flutter.performance.PerformanceBridge
import cat.bcn.commonmodule.flutter.osam_common_module_flutter.platform_util.PlatformUtilBridge
import cat.bcn.commonmodule.flutter.osam_common_module_flutter.extension.getLanguageFromString
import cat.bcn.commonmodule.flutter.osam_common_module_flutter.extension.toStringResponse
import cat.bcn.commonmodule.flutter.osam_common_module_flutter.messaging.MessagingBridge
import cat.bcn.commonmodule.ui.versioncontrol.OSAMCommons
import cat.bcn.commonmodule.ui.versioncontrol.TokenResponse
import com.google.gson.Gson
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result

/** CommonModuleFlutterPlugin */
class CommonModuleFlutterPlugin : FlutterPlugin, MethodCallHandler, ActivityAware {
    /// The MethodChannel that will the communication between Flutter and native Android
    ///
    /// This local reference serves to register the plugin with the Flutter Engine and unregister it
    /// when the Flutter Engine is detached from the Activity
    private lateinit var methodChannel: MethodChannel

    private var activity: Activity? = null
    private var osamCommons: OSAMCommons? = null
    private val analyticsBridge = AnalyticsBridge()
    private val crashlyticsBridge = CrashlyticsBridge()
    private val performanceBridge = PerformanceBridge({
        activity
    })
    private val platformUtilBridge = PlatformUtilBridge({
        activity
    })
    private val messagingBridge = MessagingBridge { activity }

    override fun onAttachedToEngine(@NonNull flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        methodChannel = MethodChannel(
            flutterPluginBinding.binaryMessenger,
            "common_module_flutter_method_channel"
        )
        methodChannel.setMethodCallHandler(this)
        val analyticsEventChannel = EventChannel(
            flutterPluginBinding.binaryMessenger,
            "common_module_flutter_analytics_event_channel"
        )
        analyticsEventChannel.setStreamHandler(analyticsBridge)
        val crashlyticsEventChannel = EventChannel(
            flutterPluginBinding.binaryMessenger,
            "common_module_flutter_crashlytics_event_channel"
        )
        crashlyticsEventChannel.setStreamHandler(crashlyticsBridge)
        val performanceEventChannel = EventChannel(
            flutterPluginBinding.binaryMessenger,
            "common_module_flutter_performance_event_channel"
        )
        performanceEventChannel.setStreamHandler(performanceBridge)
        // Setup the event channel for Messaging
        val messagingEventChannel = EventChannel(
            flutterPluginBinding.binaryMessenger,
            "common_module_flutter_messaging_event_channel"
        )
        messagingEventChannel.setStreamHandler(messagingBridge)
    }

    override fun onMethodCall(@NonNull call: MethodCall, @NonNull result: Result) {
        when (call.method) {
            "init" -> {
                createOSAMCommons(call.argument("backendEndpoint") ?: "")
                result.success(null)
            }
            "versionControl" -> {
                val osamCommons = this.osamCommons
                if (osamCommons != null) {
                    val language = getLanguageFromString(call.argument("language") ?: "")
                    val isDarkMode = call.argument<Boolean>("isDarkMode") ?: false
                    val applyComModStyles = call.argument<Boolean>("applyComModStyles") ?: false
                    osamCommons.versionControl(language, isDarkMode, applyComModStyles) {
                        result.success(it.toStringResponse())
                    }
                } else {
                    result.error("NO_VIEW", "No Activity Available", null)
                }
            }
            "rating" -> {
                val osamCommons = this.osamCommons
                if (osamCommons != null) {
                    val language = getLanguageFromString(call.argument("language") ?: "")
                    val isDarkMode = call.argument<Boolean>("isDarkMode") ?: false
                    val applyComModStyles = call.argument<Boolean>("applyComModStyles") ?: false
                    osamCommons.rating(language, isDarkMode, applyComModStyles) {
                        result.success(it.toStringResponse())
                    }
                } else {
                    result.error("NO_VIEW", "No Activity Available", null)
                }
            }
            "deviceInformation" -> {
                val osamCommons = this.osamCommons
                if (osamCommons != null) {
                    osamCommons.deviceInformation() { deviceInformationResponse, deviceInformation ->
                        val model = deviceInformation
                        val json: String
                        if (model != null) {
                            json = "{\"platformName\":\"${model.platformName}\",\"platformVersion\":\"${model.platformVersion}\",\"platformModel\":\"${model.platformModel}\"}"
                        } else {
                            json = "{\"platformName\":\"\",\"platformVersion\":\"\",\"platformModel\":\"\"}"
                        }
                        result.success(json)
                    }
                } else {
                    result.error("NO_VIEW", "No Activity Available", null)
                }
            }
            "appInformation" -> {
                val osamCommons = this.osamCommons
                if (osamCommons != null) {
                    osamCommons.appInformation() { appInformationResponse, appInformation ->
                        val model = appInformation
                        val json: String
                        if (model != null) {
                            json = "{\"appName\":\"${model.appName}\",\"appVersionName\":\"${model.appVersionName}\",\"appVersionCode\":\"${model.appVersionCode}\"}"
                        } else {
                            json = "{\"appName\":\"\",\"appVersionName\":\"\",\"appVersionCode\":\"\"}"
                        }
                        result.success(json)
                    }
                } else {
                    result.error("NO_VIEW", "No Activity Available", null)
                }
            }
            "changeLanguageEvent" -> {
                val osamCommons = this.osamCommons
                if (osamCommons != null) {
                    val language = getLanguageFromString(call.argument("language") ?: "")
                    osamCommons.changeLanguageEvent(language) {
                        result.success(it.toStringResponse())
                    }
                } else {
                    result.error("NO_VIEW", "No Activity Available", null)
                }
            }
            "firstTimeOrUpdateAppEvent" -> {
                val osamCommons = this.osamCommons
                if (osamCommons != null) {
                    val language = getLanguageFromString(call.argument("language") ?: "")
                    osamCommons.firstTimeOrUpdateEvent(language) {
                        result.success(it.toStringResponse())
                    }
                } else {
                    result.error("NO_VIEW", "No Activity Available", null)
                }
            }
            "subscribeToCustomTopic" -> {
                val osamCommons = this.osamCommons
                if (osamCommons != null) {
                    val topic = call.argument("topic") ?: ""
                    osamCommons.subscribeToCustomTopic(topic) {
                        result.success(it.toStringResponse())
                    }
                } else {
                    result.error("NO_VIEW", "No Activity Available", null)
                }
            }
            "unsubscribeToCustomTopic" -> {
                val osamCommons = this.osamCommons
                if (osamCommons != null) {
                    val topic = call.argument("topic") ?: ""
                    osamCommons.unsubscribeToCustomTopic(topic) {
                        result.success(it.toStringResponse())
                    }
                }
            }
            "getFCMToken" -> {
                val osamCommons = this.osamCommons
                if (osamCommons != null) {
                    osamCommons.getFCMToken { tokenResponse ->
                        when (tokenResponse) {
                            is TokenResponse.Success -> {
                                result.success(tokenResponse.token)
                            }
                            is TokenResponse.Error -> {
                                val errorMessage = tokenResponse.error.message ?: "Failed to retrieve FCM token."
                                result.error("GET_TOKEN_ERROR", errorMessage, null)
                            }
                        }
                    }
                } else {
                    result.error("NOT_INITIALIZED", "OSAMCommons is not initialized. Call init() first.", null)
                }
            }

            else -> {
                result.notImplemented()
            }
        }
    }

    override fun onDetachedFromEngine(@NonNull binding: FlutterPlugin.FlutterPluginBinding) {
        methodChannel.setMethodCallHandler(null)
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activity = binding.activity
    }

    override fun onDetachedFromActivityForConfigChanges() {
        clearReferences()
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        activity = binding.activity
    }

    override fun onDetachedFromActivity() {
        clearReferences()
    }

    private fun createOSAMCommons(backendEndpoint: String) {
        activity?.let {
            osamCommons = OSAMCommons(
                activity = it,
                context = it,
                backendEndpoint,
                crashlyticsBridge,
                performanceBridge,
                analyticsBridge,
                platformUtilBridge,
                messagingBridge
            )
        }
    }

    private fun clearReferences() {
        activity = null
        osamCommons = null
    }
}
