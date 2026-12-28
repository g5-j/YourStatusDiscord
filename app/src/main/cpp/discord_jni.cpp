#include <jni.h>

#include <cstdint>
#include <memory>
#include <mutex>
#include <string>
#include <utility>

#include <android/log.h>

#define DISCORDPP_IMPLEMENTATION
#include <discordpp.h>

namespace {

constexpr char kLogTag[] = "YourStatusDiscord";
constexpr uint64_t kExpectedApplicationId = 1586862487997911185ULL;

std::mutex g_clientMutex;
std::unique_ptr<discordpp::Client> g_client;

void LogError(const char* message) {
    __android_log_write(ANDROID_LOG_ERROR, kLogTag, message);
}

std::string ReadJString(JNIEnv* env, jstring value) {
    if (value == nullptr) return {};

    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) return {};

    std::string result(chars);
    env->ReleaseStringUTFChars(value, chars);
    return result;
}

bool EnsureClientLocked(uint64_t applicationId) {
    if (g_client) return true;

    try {
        g_client = std::make_unique<discordpp::Client>();
        g_client->SetApplicationId(applicationId);
        return true;
    } catch (...) {
        g_client.reset();
        LogError("Failed to create Discord Social SDK client");
        return false;
    }
}

}  // namespace

extern "C" JNIEXPORT jboolean JNICALL
Java_com_g5j_yourstatusdiscord_discord_DiscordPresenceClient_nativeStart(
    JNIEnv*,
    jobject,
    jlong applicationId
) {
    std::lock_guard<std::mutex> lock(g_clientMutex);

    const auto requestedId = static_cast<uint64_t>(applicationId);
    if (requestedId != kExpectedApplicationId) {
        LogError("Unexpected Discord Application ID");
        return JNI_FALSE;
    }

    return EnsureClientLocked(requestedId) ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_g5j_yourstatusdiscord_discord_DiscordPresenceClient_nativeUpdatePresence(
    JNIEnv* env,
    jobject,
    jstring applicationName,
    jstring detailsValue,
    jstring stateValue,
    jlong startedAtSeconds,
    jint activityType,
    jstring largeImageKeyValue
) {
    std::lock_guard<std::mutex> lock(g_clientMutex);

    if (!EnsureClientLocked(kExpectedApplicationId)) {
        return JNI_FALSE;
    }

    try {
        discordpp::Activity activity;
        const std::string name = ReadJString(env, applicationName);
        const std::string details = ReadJString(env, detailsValue);
        const std::string state = ReadJString(env, stateValue);
        const std::string largeImageKey = ReadJString(env, largeImageKeyValue);

        if (!name.empty()) {
            activity.SetName(name);
            activity.SetStatusDisplayType(discordpp::StatusDisplayTypes::Details);
            activity.SetType(activityType == 3
                ? discordpp::ActivityTypes::Watching
                : discordpp::ActivityTypes::Playing);
            if (!details.empty()) {
                activity.SetDetails(details);
            }
            if (!state.empty()) {
                activity.SetState(state);
            }
            if (!largeImageKey.empty()) {
                discordpp::ActivityAssets assets;
                assets.SetLargeImage(largeImageKey);
                activity.SetAssets(assets);
            }
            if (startedAtSeconds > 0) {
                discordpp::ActivityTimestamps timestamps;
                timestamps.SetStart(static_cast<uint64_t>(startedAtSeconds));
                activity.SetTimestamps(timestamps);
            }
        }

        // Android unauthenticated RPC Rich Presence does not call Client::Connect().
        // An empty Activity clears the previously published presence.
        g_client->UpdateRichPresence(
            std::move(activity),
            [](discordpp::ClientResult) {}
        );

        return JNI_TRUE;
    } catch (...) {
        LogError("Discord SDK rejected the Rich Presence update");
        return JNI_FALSE;
    }
}