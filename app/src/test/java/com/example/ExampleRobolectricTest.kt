package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.localization.AppStrings
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("DayBell", appName)
    }

    @Test
    fun `bangla localization formats digits and countdown`() {
        val bn = AppStrings.forLanguage(AppLanguage.BANGLA)
        assertEquals("৩ দিন বাকি", bn.formatCountdown(3))
        assertEquals("আজ", bn.formatCountdown(0))
        val en = AppStrings.forLanguage(AppLanguage.ENGLISH)
        assertEquals("3 days left", en.formatCountdown(3))
        assertEquals("Today", en.formatCountdown(0))
    }
}
