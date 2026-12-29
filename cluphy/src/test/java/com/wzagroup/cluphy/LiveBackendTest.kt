package com.wzagroup.cluphy

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.assertTrue

/**
 * Sends real events through the public API to a running Cluphy backend. Skipped unless
 * CLUPHY_E2E_SERVER_URL and CLUPHY_E2E_WRITE_KEY are set, e.g.:
 *
 *     CLUPHY_E2E_SERVER_URL=http://localhost:9001 CLUPHY_E2E_WRITE_KEY=clu_pk_test_mx_… \
 *         ./gradlew :cluphy:testDebugUnitTest --tests '*LiveBackendTest*'
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LiveBackendTest {

    @Test
    fun sendsEveryEventTypeToTheBackend() {
        val serverUrl = System.getenv("CLUPHY_E2E_SERVER_URL")
        val writeKey = System.getenv("CLUPHY_E2E_WRITE_KEY")
        assumeTrue("Live backend not configured", serverUrl != null && writeKey != null)

        val app = ApplicationProvider.getApplicationContext<Application>()
        Cluphy.track("Called before initialize", mapOf("buffered" to true))
        Cluphy.initialize(app, CluphyConfig.Builder(writeKey!!, serverUrl!!).debug(true).build())

        Cluphy.register(mapOf("app_theme" to "dark"))
        Cluphy.track("Order completed", mapOf("order_number" to 1234, "total" to 598.5, "tags" to listOf("gift")))
        Cluphy.screen("Dashboard")
        Cluphy.identify("android_e2e_user", mapOf("plan" to "premium"))
        Cluphy.group("company", "company_417", mapOf("name" to "Compañía Centro"))
        Cluphy.track("Invoice downloaded", mapOf("pages" to 3))

        val done = CountDownLatch(1)
        Cluphy.flush { done.countDown() }
        assertTrue(done.await(30, TimeUnit.SECONDS), "flush didn't complete")
        println("E2E distinct_id=${Cluphy.distinctId()}")
    }
}
