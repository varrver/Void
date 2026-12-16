package com.swordfish.lemuroid.ext.feature.review

import android.app.Activity
import android.content.Context

// In-app review is disabled in FOSS builds.
class ReviewManager {
    suspend fun initialize(context: Context) {}

    suspend fun launchReviewFlow(
        activity: Activity,
        sessionTimeMillis: Long,
    ) {}
}
