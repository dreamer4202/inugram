package desu.inugram.helpers

import desu.inugram.InuConfig
import org.telegram.messenger.AppGlobalConfig
import org.telegram.messenger.FileLog
import org.telegram.messenger.UserConfig

/**
 * Stock picks tgnet's backend per account when its network starts: its own sockets, or Telegram's MTProto engine in
 * Rust (`jni/tgnet/ENGINE_MODE.md`), as the server's `android_mtproto_engine` says. The setting here overrides that.
 */
object MtprotoEngineHelper {
    private const val TAG = "InuMtprotoEngine"

    // the backend is fixed until the process dies, so the settings page shows what was started, not what is chosen
    private val startedOnEngine = arrayOfNulls<Boolean>(UserConfig.MAX_ACCOUNT_COUNT)

    /** Stock `ConnectionsManager.isMtprotoEngineEnabled`, ahead of its own answer; null leaves it to stock. */
    @JvmStatic
    fun onNetworkStart(account: Int): Boolean? {
        try {
            val stock = AppGlobalConfig.mtprotoEngineAtStart(account)
            val forced = when (InuConfig.MTPROTO_ENGINE_MODE.value) {
                InuConfig.MtprotoEngineModeItem.ON -> true
                InuConfig.MtprotoEngineModeItem.OFF -> false
                else -> null
            }
            if (account in startedOnEngine.indices) startedOnEngine[account] = forced ?: stock
            FileLog.d("$TAG: account$account starts on ${if (forced ?: stock) "the Rust engine" else "tgnet"}, stock says $stock, override ${forced ?: "none"}")
            return forced
        } catch (e: Exception) {
            // the account's network must start whatever happens here
            FileLog.e("$TAG: account$account", e)
            return null
        }
    }

    /** Null until the account's network has started. */
    fun startedOnEngine(account: Int): Boolean? = startedOnEngine.getOrNull(account)
}
