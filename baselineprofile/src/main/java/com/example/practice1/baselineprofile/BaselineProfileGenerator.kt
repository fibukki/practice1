package com.example.practice1.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generateBaselineProfile() {
        rule.collect(
            packageName = "com.example.practice1",
            maxIterations = 5,
            profileBlock = {
                pressHome()
                startActivityAndWait()
                
                device.wait(Until.hasObject(By.text("Go to Feeds")), 5000)
                
                device.findObject(By.text("Go to Feeds"))?.click()
                device.wait(Until.hasObject(By.scrollable(true)), 3000)
                
                device.findObject(By.scrollable(true))?.let { feedList ->
                    feedList.scroll(Direction.DOWN, 1.0f)
                    device.waitForIdle()
                    feedList.scroll(Direction.UP, 0.5f)
                    device.waitForIdle()
                }
                
                device.pressBack()
                device.wait(Until.hasObject(By.text("Profile")), 3000)
                
                device.findObject(By.text("Profile"))?.click()
                device.wait(Until.hasObject(By.text("Followers")), 3000)
                
                device.findObject(By.scrollable(true))?.let { followerList ->
                    followerList.scroll(Direction.DOWN, 0.5f)
                    device.waitForIdle()
                }
            }
        )
    }


    @Test
    fun generateStartupProfile() {
        rule.collect(
            packageName = "com.example.practice1",
            maxIterations = 10,
            profileBlock = {
                pressHome()
                startActivityAndWait()
                
                device.wait(Until.hasObject(By.textContains("Welcome")), 5000)
                device.waitForIdle()
            }
        )
    }
}

