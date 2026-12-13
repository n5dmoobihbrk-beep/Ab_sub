package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Ab_sub", appName)
  }

  @Test
  fun `catalog contains Canva Pro and Gemini Pro`() {
    val names = com.example.data.model.ProductCatalog.products.map { it.id }
    org.junit.Assert.assertTrue(names.contains("canva_pro"))
    org.junit.Assert.assertTrue(names.contains("gemini_pro"))
    org.junit.Assert.assertTrue(names.contains("creative_duo"))
  }
}
