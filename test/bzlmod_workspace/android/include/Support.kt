package android.include

import com.helpshift.HelpshiftUser
import com.helpshift.InstallConfig

fun installConfig(): InstallConfig = InstallConfig.Builder().build()

/** HelpshiftUser is in a jar under the .aar's libs/, not in its classes.jar. */
fun user(): HelpshiftUser = HelpshiftUser.Builder("id", "user@example.com").build()
