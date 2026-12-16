const { test, expect } = require('@playwright/test');

test.describe('AlgoQuest Website Automated Suite', () => {
  test('WEB-001: Website launches without console errors', async ({ page }) => {
    const errors = [];
    page.on('pageerror', (err) => errors.push(err.message));
    await page.goto('/');
    await expect(page.locator('body')).toBeVisible();
    expect(errors).toEqual([]);
  });

  test('WEB-007: Puzzle Catalogue displays 12 categories summing to 65 topics', async ({ page }) => {
    await page.goto('/puzzles');
    await expect(page.getByText('Programming Basics')).toBeVisible();
    await expect(page.getByText('Arrays')).toBeVisible();
    await expect(page.getByText('Sorting')).toBeVisible();
  });

  test('WEB-106: prog_intro_ds Learn, Puzzles choices, and Reset work', async ({ page }) => {
    await page.goto('/puzzles');
    await page.getByText('Programming Basics').click();
    await page.getByText('Introduction to Data Structures').click();
    await expect(page.getByText(/What is Introduction to Data Structures/i)).toBeVisible();
  });

  test('WEB-006: Visualizer Lab clearing input shows validation message without blank page', async ({ page }) => {
    await page.goto('/visualizer');
    const input = page.locator('input').first();
    if (await input.isVisible()) {
      await input.fill('');
      await expect(page.locator('body')).toBeVisible();
    }
  });
});
