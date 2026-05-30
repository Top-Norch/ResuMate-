package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.UserAccount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlinx.coroutines.runBlocking

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ResuMate", appName)
  }

  @Test
  fun `launch MainActivity`() {
    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()
    assertNotNull(activity)
  }

  @Test
  fun `database user account operations`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = AppDatabase.getDatabase(context)
    val dao = database.resumeDao()

    val account = UserAccount(
      name = "Albert Effah Marfo",
      email = "alberteffahmarfo@gmail.com",
      professionalTitle = "Android Engineer",
      avatarInitials = "AM"
    )

    val id = dao.insertUserAccount(account)
    val fetched = dao.getUserAccountById(id)

    assertNotNull(fetched)
    assertEquals("Albert Effah Marfo", fetched?.name)
    assertEquals("alberteffahmarfo@gmail.com", fetched?.email)
  }
}
