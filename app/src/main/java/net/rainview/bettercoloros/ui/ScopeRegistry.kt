package net.rainview.bettercoloros.ui

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import net.rainview.bettercoloros.R
import net.rainview.bettercoloros.config.PrefKeys
import java.text.Collator
import java.util.Locale

enum class Route {
    Home,
    SogouSettings,
    SecurityPermissionSettings,
    SettingsScope,
    CodeBookSettings,
    LauncherSettings,
    SystemFrameworkSettings,
    ModuleSettings,
    OpenSourceCredits,
}

data class ScopeAppSpec(
    val packageName: String,
    @param:StringRes val fallbackNameRes: Int,
    val route: Route,
)

data class ResolvedScopeApp(
    val spec: ScopeAppSpec,
    val displayName: String,
    val versionName: String?,
    val icon: ImageBitmap?,
    val installed: Boolean,
)

object ScopeRegistry {
    val scopes: List<ScopeAppSpec> = listOf(
        ScopeAppSpec(
            packageName = PrefKeys.SOGOU_PKG,
            fallbackNameRes = R.string.scope_sogou_name,
            route = Route.SogouSettings,
        ),
        ScopeAppSpec(
            packageName = PrefKeys.SECURITY_PERM_PKG,
            fallbackNameRes = R.string.scope_sec_perm_name,
            route = Route.SecurityPermissionSettings,
        ),
        ScopeAppSpec(
            packageName = PrefKeys.SETTINGS_PKG,
            fallbackNameRes = R.string.scope_settings_name,
            route = Route.SettingsScope,
        ),
        ScopeAppSpec(
            packageName = PrefKeys.CODEBOOK_PKG,
            fallbackNameRes = R.string.scope_codebook_name,
            route = Route.CodeBookSettings,
        ),
        ScopeAppSpec(
            packageName = PrefKeys.LAUNCHER_PKG,
            fallbackNameRes = R.string.scope_launcher_name,
            route = Route.LauncherSettings,
        ),
        ScopeAppSpec(
            packageName = PrefKeys.SYSTEM_FRAMEWORK_PKG,
            fallbackNameRes = R.string.scope_sys_name,
            route = Route.SystemFrameworkSettings,
        ),
    )

    fun resolveAllSorted(context: Context): List<ResolvedScopeApp> {
        val collator = Collator.getInstance(Locale.getDefault())
        return scopes
            .map { resolve(context, it) }
            .sortedWith { a, b ->
                val aIsSystem = a.spec.packageName == PrefKeys.SYSTEM_FRAMEWORK_PKG
                val bIsSystem = b.spec.packageName == PrefKeys.SYSTEM_FRAMEWORK_PKG
                when {
                    aIsSystem != bIsSystem -> if (aIsSystem) -1 else 1
                    else -> collator.compare(a.displayName, b.displayName)
                }
            }
    }

    fun resolveLabel(
        context: Context,
        packageName: String,
        @StringRes fallbackRes: Int,
    ): String {
        val pm = context.packageManager
        return runCatching {
            val info = pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            info.applicationInfo?.loadLabel(pm)?.toString()
        }.getOrNull() ?: context.getString(fallbackRes)
    }

    fun resolve(context: Context, spec: ScopeAppSpec): ResolvedScopeApp {
        val pm = context.packageManager
        return try {
            val info = pm.getPackageInfo(spec.packageName, PackageManager.PackageInfoFlags.of(0))
            val appInfo = info.applicationInfo
            val label = appInfo?.loadLabel(pm)?.toString() ?: context.getString(spec.fallbackNameRes)
            val iconBitmap = appInfo?.loadIcon(pm)?.toImageBitmap()
            ResolvedScopeApp(
                spec = spec,
                displayName = label,
                versionName = info.versionName,
                icon = iconBitmap,
                installed = true,
            )
        } catch (_: Throwable) {
            ResolvedScopeApp(
                spec = spec,
                displayName = context.getString(spec.fallbackNameRes),
                versionName = null,
                icon = null,
                installed = false,
            )
        }
    }

    private fun Drawable.toImageBitmap(): ImageBitmap {
        if (this is BitmapDrawable && bitmap != null) {
            return bitmap.asImageBitmap()
        }
        val width = intrinsicWidth.takeIf { it > 0 } ?: 96
        val height = intrinsicHeight.takeIf { it > 0 } ?: 96
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bmp.asImageBitmap()
    }
}
