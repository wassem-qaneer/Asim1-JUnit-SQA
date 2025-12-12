// Login page object (simple version)
// I keep locators here and small functions to use in tests

import { Page, Locator } from "@playwright/test";

export class LoginPage {
  // inputs and button
  username: Locator;
  password: Locator;
  loginBtn: Locator;
  errorMsg: Locator;

  constructor(private page: Page) {
    // find the elements on the page
    this.username = page.locator("#user-name");
    this.password = page.locator("#password");
    this.loginBtn = page.locator("#login-button");
    this.errorMsg = page.locator('[data-test="error"]');
  }

  // open website
  async goto() {
    await this.page.goto("https://www.saucedemo.com/");
  }

  // login action
  async login(user: string, pass: string) {
    await this.username.fill(user);
    await this.password.fill(pass);
    await this.loginBtn.click();
  }
}
