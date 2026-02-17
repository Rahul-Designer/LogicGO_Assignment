package com.company.logicgo_assignment.utils

import android.app.AppOpsManager
import android.content.Context

object PermissionUtils {

    fun hasUsageStatsPermission(context: Context): Boolean {

        val appOpsManager =
            context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager

        val mode = appOpsManager.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )

        return mode == AppOpsManager.MODE_ALLOWED
    }
}