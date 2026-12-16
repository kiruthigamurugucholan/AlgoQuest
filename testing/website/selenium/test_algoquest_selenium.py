import os
import pytest
from selenium import webdriver
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.common.by import By

WEB_BASE_URL = os.environ.get("WEB_BASE_URL", "http://localhost:5173")


@pytest.fixture(scope="module")
def browser():
    opts = Options()
    opts.add_argument("--headless=new")
    opts.add_argument("--no-sandbox")
    opts.add_argument("--disable-dev-shm-usage")
    opts.set_capability("goog:loggingPrefs", {"browser": "ALL"})
    try:
        drv = webdriver.Chrome(options=opts)
    except Exception as e:
        pytest.skip(f"Chrome/ChromeDriver not available: {e}")
    yield drv
    drv.quit()


def test_selenium_desktop_puzzles_and_console(browser):
    browser.set_window_size(1440, 900)
    try:
        browser.get(f"{WEB_BASE_URL}/puzzles")
    except Exception as e:
        pytest.skip(f"Web server not reachable: {e}")
    assert browser.find_element(By.TAG_NAME, "body").is_displayed()
    severe = [l for l in browser.get_log("browser") if l.get("level") == "SEVERE"]
    assert severe == []


def test_selenium_mobile_responsive_viewport(browser):
    browser.set_window_size(390, 844)
    browser.get(f"{WEB_BASE_URL}/puzzles")
    assert browser.find_element(By.TAG_NAME, "body").is_displayed()
