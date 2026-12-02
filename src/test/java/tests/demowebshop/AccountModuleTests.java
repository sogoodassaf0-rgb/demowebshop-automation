package tests.demowebshop;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.demowebshop.LoginPage;
import pages.demowebshop.RegisterPage;
import tests.BaseTest;

import java.time.Duration;

public class AccountModuleTests extends BaseTest {

    private static final String BASE_URL = "https://demowebshop.tricentis.com";
    private static final String EXISTING_EMAIL = "sogoodassaf0@gmail.com";
    private static final String EXISTING_PWD = "654321";   // write the REAL password of this account

    // Runs before every test: always start as a guest (logged out)
    @BeforeMethod
    public void startAsGuest() {
        driver.get(BASE_URL + "/logout");
    }

    // Waits for the element, then returns its text
    private String textOf(By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(locator))
                .getText().trim();
    }

    @Test(priority = 1)
    public void tc01_validRegistration() {
        String uniqueEmail = "sogood_" + System.currentTimeMillis() + "0@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", uniqueEmail, EXISTING_PWD, EXISTING_PWD);

        String message = textOf(By.cssSelector("div.result"));
        Assert.assertEquals(message, "Your registration completed");
    }

    @Test(priority = 2)
    public void tc02_registerWithExistingEmail() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", EXISTING_EMAIL, EXISTING_PWD, EXISTING_PWD);

        String error = textOf(By.cssSelector("div.validation-summary-errors li"));
        Assert.assertEquals(error, "The specified email already exists");
    }

    @Test(priority = 3)
    public void tc03_registerPasswordMismatch() {
        String uniqueEmail = "mismatch_" + System.currentTimeMillis() + "0@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("F", "Sara", "Hassan", uniqueEmail, "654321", "Pass@9999");

        String error = textOf(By.cssSelector("span[for='ConfirmPassword']"));
        Assert.assertEquals(error, "The password and confirmation password do not match.");
    }

    @Test(priority = 4)
    public void tc04_validLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, EXISTING_PWD, false);

        String accountEmail = textOf(By.cssSelector("div.header-links a.account"));
        Assert.assertEquals(accountEmail, EXISTING_EMAIL);
    }

    @Test(priority = 5)
    public void tc05_invalidLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, "WrongPassword123!", false);

        String error = textOf(By.cssSelector("div.validation-summary-errors span"));
        Assert.assertTrue(error.contains("Login was unsuccessful"));
    }

    // TC10: login with an empty email
    @Test(priority = 6)
    public void tc10_loginWithEmptyEmail() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("", EXISTING_PWD, false);

        String error = textOf(By.cssSelector(
                "span[for='Email'], span[data-valmsg-for='Email'], "
                        + "span.field-validation-error, div.validation-summary-errors"));
        System.out.println("TC10 actual message: " + error);
        Assert.assertTrue(error.contains("Login was unsuccessful"), "Unexpected message: " + error);
        Assert.assertTrue(error.contains("No customer account found"), "Unexpected message: " + error);
    }

    // TC11: login with an unregistered email
    @Test(priority = 7)
    public void tc11_loginWithUnregisteredEmail() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("not_registered_" + System.currentTimeMillis() + "@gmail.com", EXISTING_PWD, false);

        String error = textOf(By.cssSelector("div.validation-summary-errors"));
        Assert.assertTrue(error.contains("Login was unsuccessful"));
        Assert.assertTrue(error.contains("No customer account found"));
    }

    // TC14: login with "Remember me" ticked
    @Test(priority = 8)
    public void tc14_loginWithRememberMe() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, EXISTING_PWD, true);

        String accountEmail = textOf(By.cssSelector("div.header-links a.account"));
        Assert.assertEquals(accountEmail, EXISTING_EMAIL);
    }

    // TC15: logout
    @Test(priority = 9)
    public void tc15_logout() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, EXISTING_PWD, false);

        Assert.assertEquals(textOf(By.cssSelector("div.header-links a.account")), EXISTING_EMAIL);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.cssSelector("a.ico-logout")))
                .click();

        Assert.assertEquals(textOf(By.cssSelector("a.ico-login")), "Log in");
        Assert.assertTrue(driver.findElements(By.cssSelector("a.ico-logout")).isEmpty());
    }

    // TC16: forgot password with a registered email
    @Test(priority = 10)
    public void tc16_forgotPasswordValidEmail() {
        driver.get(BASE_URL + "/passwordrecovery");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("Email")))
                .sendKeys(EXISTING_EMAIL);
        driver.findElement(By.name("send-email")).click();

        String msg = textOf(By.cssSelector("div.result"));
        System.out.println("TC16 actual message: " + msg);
        Assert.assertTrue(msg.contains("Email with instructions has been sent"), "Unexpected message: " + msg);
    }

    // TC17: forgot password with an unregistered email
    @Test(priority = 11)
    public void tc17_forgotPasswordUnknownEmail() {
        driver.get(BASE_URL + "/passwordrecovery");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("Email")))
                .sendKeys("nobody_" + System.currentTimeMillis() + "@gmail.com");
        driver.findElement(By.name("send-email")).click();

        String msg = textOf(By.cssSelector("div.result"));
        System.out.println("TC17 actual message: " + msg);
        Assert.assertTrue(msg.contains("Email not found"), "Unexpected message: " + msg);
    }
    // Logs in, opens Change Password, fills the 3 fields and submits
    private void submitChangePassword(String oldPwd, String newPwd, String confirmPwd) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, EXISTING_PWD, false);

        driver.get(BASE_URL + "/customer/changepassword");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("OldPassword")))
                .sendKeys(oldPwd);
        driver.findElement(By.id("NewPassword")).sendKeys(newPwd);
        driver.findElement(By.id("ConfirmNewPassword")).sendKeys(confirmPwd);
        driver.findElement(By.cssSelector("input.change-password-button")).click();
    }

    // TC22: wrong old password
    @Test(priority = 12)
    public void tc22_changePasswordWrongOld() {
        submitChangePassword("WrongOld123", "NewPass@123", "NewPass@123");
        String msg = textOf(By.cssSelector("div.validation-summary-errors"));
        System.out.println("TC22 actual message: " + msg);
        Assert.assertTrue(msg.toLowerCase().contains("old password"), "Unexpected message: " + msg);
    }

    // TC23: new password shorter than 6 characters
    @Test(priority = 13)
    public void tc23_changePasswordTooShort() {
        submitChangePassword(EXISTING_PWD, "123", "123");
        String msg = textOf(By.cssSelector("span[for='NewPassword'], div.validation-summary-errors"));
        System.out.println("TC23 actual message: " + msg);
        Assert.assertTrue(msg.contains("at least 6 characters"), "Unexpected message: " + msg);
    }

    // TC24: confirmation does not match
    @Test(priority = 14)
    public void tc24_changePasswordMismatch() {
        submitChangePassword(EXISTING_PWD, "NewPass@123", "Different@123");
        String msg = textOf(By.cssSelector("span[for='ConfirmNewPassword'], div.validation-summary-errors"));
        System.out.println("TC24 actual message: " + msg);
        Assert.assertTrue(msg.contains("do not match"), "Unexpected message: " + msg);
    }

}
