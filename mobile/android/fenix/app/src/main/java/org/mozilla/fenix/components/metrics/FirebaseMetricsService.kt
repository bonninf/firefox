/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.components.metrics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import mozilla.components.support.base.log.logger.Logger

/**
 * Minimal MetricsService implementation that forwards events to Firebase Analytics.
 * This does not attempt to mirror every Glean metric; it captures Event-based tracking
 * sent through the MetricController and logs them to Firebase.
 */
class FirebaseMetricsService(
    context: Context,
) : MetricsService {
    override val type: MetricServiceType = MetricServiceType.Data

    private val logger = Logger("FirebaseMetricsService")
    private val firebaseAnalytics: FirebaseAnalytics = FirebaseAnalytics.getInstance(context)

    override fun start() {
        logger.debug("Firebase metrics service started")
    }

    override fun stop() {
        logger.debug("Firebase metrics service stopped")
    }

    override fun track(event: Event) {
        when (event) {
            is Event.GrowthData -> {
                // Map growth tokens as event names, include the token as a param for filtering.
                logEvent(
                    name = "growth_data",
                    params = Bundle().apply {
                        putString("token_name", event.tokenName)
                    },
                )
            }
            else -> {
                // Fallback: log the class simple name to keep signal with minimal mapping effort.
                logEvent(
                    name = event.javaClass.simpleName.ifEmpty { "fenix_event" },
                    params = null,
                )
            }
        }
    }

    override fun shouldTrack(event: Event): Boolean = true

    private fun logEvent(name: String, params: Bundle?) {
        // Firebase enforces lowercase and max length; best-effort sanitize.
        val sanitizedName = name.lowercase().take(40).replace("[^a-z0-9_]+".toRegex(), "_")
        firebaseAnalytics.logEvent(sanitizedName, params)
    }
}


