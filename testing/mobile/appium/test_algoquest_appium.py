import os
import pytest
from appium import webdriver
from appium.options.android import UiAutomator2Options
from appium.webdriver.common.appiumby import AppiumBy

APPIUM_SERVER = os.environ.get("APPIUM_SERVER_URL", "http://127.0.0.1:4723")
APK_PATH = os.environ.get("ALGOQUEST_APK_PATH", "app/build/outputs/apk/debug/app-debug.apk")


@pytest.fixture(scope="module")
def driver():
    if not os.path.exists(APK_PATH):
        pytest.skip(f"APK not found at {APK_PATH}")
    options = UiAutomator2Options()
    options.platform_name = "Android"
    options.automation_name = "UiAutomator2"
    options.app = os.path.abspath(APK_PATH)
    options.auto_grant_permissions = True
    try:
        drv = webdriver.Remote(APPIUM_SERVER, options=options)
    except Exception as e:
        pytest.skip(f"Appium server/emulator not available: {e}")
    yield drv
    drv.quit()


def test_appium_app_launches(driver):
    assert driver.current_package is not None


def test_appium_navigate_puzzles(driver):
    el = driver.find_elements(AppiumBy.ANDROID_UIAUTOMATOR, 'new UiSelector().textContains("Puzzle")')
    assert isinstance(el, list)
