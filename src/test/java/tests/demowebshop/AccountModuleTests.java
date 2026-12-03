package tests.demowebshop;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.demowebshop.AccountPage;
import pages.demowebshop.LoginPage;
import pages.demowebshop.RegisterPage;
import tests.BaseTest;

import java.time.Duration;

public class AccountModuleTests extends BaseTest {

    private static final String BASE_URL = "https://demowebshop.tricentis.com";
    private static final String EXISTING_EMAIL = "sogoodassaf0@gmail.com";
    private static final String EXISTING_PWD = "654321";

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

    // ---------------- Registration ----------------

    // TC25: successful registration (extra test, not in Jira)
    @Test(priority = 1)
    public void tc25_validRegistration() {
        String uniqueEmail = "sogood_" + System.currentTimeMillis() + "0@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", uniqueEmail, EXISTING_PWD, EXISTING_PWD);

        String message = textOf(By.cssSelector("div.result"));
        Assert.assertEquals(message, "Your registration completed");
    }

    // TC06: registration with an already registered email
    @Test(priority = 2)
    public void tc06_registerExistingEmail() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", EXISTING_EMAIL, EXISTING_PWD, EXISTING_PWD);

        String error = textOf(By.cssSelector("div.validation-summary-errors li"));
        Assert.assertEquals(error, "The specified email already exists");
    }

    // TC05: password and confirm password do not match
    @Test(priority = 3)
    public void tc05_registerPasswordMismatch() {
        String uniqueEmail = "mismatch_" + System.currentTimeMillis() + "0@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("F", "Sara", "Hassan", uniqueEmail, "654321", "Pass@9999");

        String error = textOf(By.cssSelector("span[for='ConfirmPassword']"));
        Assert.assertEquals(error, "The password and confirmation password do not match.");
    }

    // TC01: open the registration page
    @Test(priority = 20)
    public void tc01_openRegistrationPage() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();

        Assert.assertTrue(driver.getCurrentUrl().contains("/register"));
        Assert.assertEquals(textOf(By.cssSelector("div.page-title h1")), "Register");
    }

    // TC02: all mandatory fields empty
    @Test(priority = 21)
    public void tc02_registerAllFieldsEmpty() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "", "", "", "", "");

        String first = textOf(By.cssSelector("span[for='FirstName']"));
        String last = textOf(By.cssSelector("span[for='LastName']"));
        String email = textOf(By.cssSelector("span[for='Email']"));
        String pwd = textOf(By.cssSelector("span[for='Password']"));
        String confirm = textOf(By.cssSelector("span[for='ConfirmPassword']"));
        System.out.println("TC02 actual messages: " + first + " | " + last + " | " + email
                + " | " + pwd + " | " + confirm);

        Assert.assertEquals(first, "First name is required.");
        Assert.assertEquals(last, "Last name is required.");
        Assert.assertFalse(email.isEmpty(), "Email error is missing");
        Assert.assertFalse(pwd.isEmpty(), "Password error is missing");
        Assert.assertFalse(confirm.isEmpty(), "Confirm password error is missing");
    }

    // TC03: invalid email format
    @Test(priority = 22)
    public void tc03_registerInvalidEmail() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", "abc.com", EXISTING_PWD, EXISTING_PWD);

        String error = textOf(By.cssSelector("span[for='Email']"));
        System.out.println("TC03 actual message: " + error);
        Assert.assertEquals(error, "Wrong email");
    }

    // TC04: password shorter than 6 characters
    @Test(priority = 23)
    public void tc04_registerShortPassword() {
        String uniqueEmail = "short_" + System.currentTimeMillis() + "@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", uniqueEmail, "123", "123");

        String error = textOf(By.cssSelector("span[for='Password']"));
        System.out.println("TC04 actual message: " + error);
        Assert.assertTrue(error.contains("at least 6 characters"), "Unexpected message: " + error);
    }

    // TC07: first name empty
    @Test(priority = 24)
    public void tc07_registerFirstNameEmpty() {
        String uniqueEmail = "nofirst_" + System.currentTimeMillis() + "@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "", "Ali", uniqueEmail, EXISTING_PWD, EXISTING_PWD);

        String error = textOf(By.cssSelector("span[for='FirstName']"));
        System.out.println("TC07 actual message: " + error);
        Assert.assertEquals(error, "First name is required.");
    }

    // TC08: last name empty
    @Test(priority = 25)
    public void tc08_registerLastNameEmpty() {
        String uniqueEmail = "nolast_" + System.currentTimeMillis() + "@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "", uniqueEmail, EXISTING_PWD, EXISTING_PWD);

        String error = textOf(By.cssSelector("span[for='LastName']"));
        System.out.println("TC08 actual message: " + error);
        Assert.assertEquals(error, "Last name is required.");
    }

    // ---------------- Login / Logout ----------------

    // TC09: valid login
    @Test(priority = 4)
    public void tc09_validLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, EXISTING_PWD, false);

        String accountEmail = textOf(By.cssSelector("div.header-links a.account"));
        Assert.assertEquals(accountEmail, EXISTING_EMAIL);
    }

    // TC10: valid email with an incorrect password
    @Test(priority = 5)
    public void tc10_loginWrongPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, "WrongPassword123!", false);

        String error = textOf(By.cssSelector("div.validation-summary-errors span"));
        Assert.assertTrue(error.contains("Login was unsuccessful"));
    }

    // Extra test (no Jira number): login with an empty email
    @Test(priority = 6)
    public void tc10_loginWithEmptyEmail() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("", EXISTING_PWD, false);

        String error = textOf(By.cssSelector(
                "span[for='Email'], span[data-valmsg-for='Email'], "
                        + "span.field-validation-error, div.validation-summary-errors"));
        System.out.println("TC10 actual message: " + error);
        Assert.assertTrue(error.contains("Login was unsuccessful"),
                "Unexpected message: " + error);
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

    // TC12: both email and password empty (known bug: SRS expects "Please enter your email")
    @Test(priority = 26)
    public void tc12_loginBothFieldsEmpty() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("", "", false);

        String error = textOf(By.cssSelector(
                "span[for='Email'], span[data-valmsg-for='Email'], "
                        + "span.field-validation-error, div.validation-summary-errors"));
        System.out.println("TC12 actual message: " + error);
        Assert.assertTrue(error.contains("Please enter your email"),
                "SRS expects 'Please enter your email' but site shows: " + error);
    }

    // TC13: invalid email format
    @Test(priority = 27)
    public void tc13_loginInvalidEmailFormat() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("abc.com", EXISTING_PWD, false);

        String error = textOf(By.cssSelector(
                "span[for='Email'], span[data-valmsg-for='Email'], "
                        + "span.field-validation-error, div.validation-summary-errors"));
        System.out.println("TC13 actual message: " + error);
        Assert.assertTrue(error.contains("valid email"), "Unexpected message: " + error);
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

    // ---------------- Forgot password ----------------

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

    // TC18: forgot password with empty email
    @Test(priority = 28)
    public void tc18_forgotPasswordEmptyEmail() {
        driver.get(BASE_URL + "/passwordrecovery");
        driver.findElement(By.id("Email")).clear();
        driver.findElement(By.cssSelector("input.password-recovery-button")).click();

        String error = textOf(By.cssSelector("span[for='Email'], span.field-validation-error"));
        System.out.println("TC18 actual message: " + error);
        Assert.assertTrue(error.contains("Enter your email"), "Unexpected message: " + error);
    }

    // TC19: forgot password with invalid email format
    @Test(priority = 29)
    public void tc19_forgotPasswordInvalidEmail() {
        driver.get(BASE_URL + "/passwordrecovery");
        driver.findElement(By.id("Email")).sendKeys("abc.com");
        driver.findElement(By.cssSelector("input.password-recovery-button")).click();

        String error = textOf(By.cssSelector("span[for='Email'], span.field-validation-error"));
        System.out.println("TC19 actual message: " + error);
        Assert.assertTrue(error.contains("Wrong email"), "Unexpected message: " + error);
    }

    // ---------------- My Account ----------------

    // TC20: logged-in user can view and update customer profile details
    @Test(priority = 30)
    public void tc20_updateCustomerInfo() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, EXISTING_PWD, false);
        textOf(By.cssSelector("div.header-links a.account"));

        String newLastName = "Tester" + (System.currentTimeMillis() % 10000);
        AccountPage accountPage = new AccountPage(driver);
        accountPage.updateLastName(newLastName);

        // reload the customer info page: the new last name must have been saved
        driver.get(BASE_URL + "/customer/info");
        String saved = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("LastName")))
                .getAttribute("value");
        System.out.println("TC20 saved last name: " + saved);
        Assert.assertEquals(saved, newLastName);
    }
    // TC21: logged-in user changes password with valid current and new passwords
    @Test(priority = 31)
    public void tc21_changePasswordSuccess() {
        String newPwd = "NewPass@456";
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, EXISTING_PWD, false);
        textOf(By.cssSelector("div.header-links a.account"));

        AccountPage accountPage = new AccountPage(driver);
        try {
            accountPage.changePassword(EXISTING_PWD, newPwd, newPwd);
            String message = textOf(By.cssSelector(
                    "div.result, div.bar-notification.success p.content"));
            System.out.println("TC21 actual message: " + message);
            Assert.assertTrue(message.toLowerCase().contains("changed"), "Unexpected message: " + message);
        } finally {
            // always put the original password back so the other tests keep working
            try {
                accountPage.changePassword(newPwd, EXISTING_PWD, EXISTING_PWD);
            } catch (Exception ignored) {
                // if the first change failed, there is nothing to restore
            }
        }
    }

    // TC22: wrong old password
    @Test(priority = 12)
    public void tc22_changePasswordWrongOld() {
        submitChangePassword("WrongOld123", "NewPass@123", "NewPass@123");
        String msg = textOf(By.cssSelector("div.validation-summary-errors"));
        System.out.println("TC22 actual message: " + msg);
        Assert.assertTrue(msg.toLowerCase().contains("old password"), "Unexpected message: " + msg);
    }

    // TC23: confirmation does not match
    @Test(priority = 14)
    public void tc23_changePasswordMismatch() {
        submitChangePassword(EXISTING_PWD, "NewPass@123", "Different@123");
        String msg = textOf(By.cssSelector("span[for='ConfirmNewPassword'], div.validation-summary-errors"));
        System.out.println("TC23 actual message: " + msg);
        Assert.assertTrue(msg.contains("do not match"), "Unexpected message: " + msg);
    }

    // TC24: new password shorter than 6 characters
    @Test(priority = 13)
    public void tc24_changePasswordTooShort() {
        submitChangePassword(EXISTING_PWD, "123", "123");
        String msg = textOf(By.cssSelector("span[for='NewPassword'], div.validation-summary-errors"));
        System.out.println("TC24 actual message: " + msg);
        Assert.assertTrue(msg.contains("at least 6 characters"), "Unexpected message: " + msg);
    }
}