// Simple login tests for sauce demo website
// using POM page (LoginPage)

import { test, expect } from "@playwright/test";
import { LoginPage } from "../pages/loginPage";

test.describe("Login tests", () => {
  test("Valid Login should work", async ({ page }) => {
    const login = new LoginPage(page);

    await login.goto();
    await login.login("standard_user", "secret_sauce");

    // check that we went to the products page
    await expect(page).toHaveURL("https://www.saucedemo.com/inventory.html");
  });

  test("Wrong password should show error", async ({ page }) => {
    const login = new LoginPage(page);

    await login.goto();
    await login.login("standard_user", "wrongpassword");

    await expect(login.errorMsg).toBeVisible();
  });

  test("Username empty should give message", async ({ page }) => {
    const login = new LoginPage(page);

    await login.goto();
    await login.login("", "secret_sauce");

    await expect(login.errorMsg).toBeVisible();
  });

  test("Password empty should give message", async ({ page }) => {
    const login = new LoginPage(page);

    await login.goto();
    await login.login("standard_user", "");

    await expect(login.errorMsg).toBeVisible();
  });

  test("Locked out user cannot login", async ({ page }) => {
    const login = new LoginPage(page);

    await login.goto();
    await login.login("locked_out_user", "secret_sauce");

    await expect(login.errorMsg).toBeVisible();
  });
});
