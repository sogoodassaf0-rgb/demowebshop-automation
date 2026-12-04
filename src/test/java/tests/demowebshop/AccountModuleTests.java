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

    // ================= REQ-FUN-01: Registration (SCRUM-11) =================

    // TC01 = SCRUM-221
    @Test(priority = 20, groups = {"REQ-FUN-01", "SCRUM-221"},
            description = "TC01 (SCRUM-221) Verify opening the Registration page")
    public void tc01_openRegistrationPage() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();

        Assert.assertTrue(driver.getCurrentUrl().contains("/register"));
        Assert.assertEquals(textOf(By.cssSelector("div.page-title h1")), "Register");
    }

    // TC02 = SCRUM-222
    @Test(priority = 21, groups = {"REQ-FUN-01", "SCRUM-222"},
            description = "TC02 (SCRUM-222) Verify registration fails when all mandatory fields are empty")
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

    // TC03 = SCRUM-223
    @Test(priority = 22, groups = {"REQ-FUN-01", "SCRUM-223"},
            description = "TC03 (SCRUM-223) Verify registration fails with an invalid email format")
    public void tc03_registerInvalidEmail() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", "abc.com", EXISTING_PWD, EXISTING_PWD);

        String error = textOf(By.cssSelector("span[for='Email']"));
        System.out.println("TC03 actual message: " + error);
        Assert.assertEquals(error, "Wrong email");
    }

    // TC04 = SCRUM-224
    @Test(priority = 23, groups = {"REQ-FUN-01", "SCRUM-224"},
            description = "TC04 (SCRUM-224) Verify registration fails when password is less than 6 characters")
    public void tc04_registerShortPassword() {
        String uniqueEmail = "short_" + System.currentTimeMillis() + "@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", uniqueEmail, "123", "123");

        String error = textOf(By.cssSelector("span[for='Password']"));
        System.out.println("TC04 actual message: " + error);
        Assert.assertTrue(error.contains("at least 6 characters"), "Unexpected message: " + error);
    }

    // TC05 = SCRUM-225
    @Test(priority = 3, groups = {"REQ-FUN-01", "SCRUM-225"},
            description = "TC05 (SCRUM-225) Verify registration fails when Password and Confirm password do not match")
    public void tc05_registerPasswordMismatch() {
        String uniqueEmail = "mismatch_" + System.currentTimeMillis() + "0@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("F", "Sara", "Hassan", uniqueEmail, "654321", "Pass@9999");

        String error = textOf(By.cssSelector("span[for='ConfirmPassword']"));
        Assert.assertEquals(error, "The password and confirmation password do not match.");
    }

    // TC06 = SCRUM-226
    @Test(priority = 2, groups = {"REQ-FUN-01", "SCRUM-226"},
            description = "TC06 (SCRUM-226) Verify registration fails when using an already registered email address")
    public void tc06_registerExistingEmail() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", EXISTING_EMAIL, EXISTING_PWD, EXISTING_PWD);

        String error = textOf(By.cssSelector("div.validation-summary-errors li"));
        Assert.assertEquals(error, "The specified email already exists");
    }

    // TC07 = SCRUM-227
    @Test(priority = 24, groups = {"REQ-FUN-01", "SCRUM-227"},
            description = "TC07 (SCRUM-227) Verify registration fails when First name is left empty")
    public void tc07_registerFirstNameEmpty() {
        String uniqueEmail = "nofirst_" + System.currentTimeMillis() + "@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "", "Ali", uniqueEmail, EXISTING_PWD, EXISTING_PWD);

        String error = textOf(By.cssSelector("span[for='FirstName']"));
        System.out.println("TC07 actual message: " + error);
        Assert.assertEquals(error, "First name is required.");
    }

    // TC08 = SCRUM-228
    @Test(priority = 25, groups = {"REQ-FUN-01", "SCRUM-228"},
            description = "TC08 (SCRUM-228) Verify registration fails when Last name is left empty")
    public void tc08_registerLastNameEmpty() {
        String uniqueEmail = "nolast_" + System.currentTimeMillis() + "@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "", uniqueEmail, EXISTING_PWD, EXISTING_PWD);

        String error = textOf(By.cssSelector("span[for='LastName']"));
        System.out.println("TC08 actual message: " + error);
        Assert.assertEquals(error, "Last name is required.");
    }

    // Extra test, no Jira test case: successful registration
    @Test(priority = 1, groups = {"REQ-FUN-01"},
            description = "EXTRA (no Jira ID) Successful registration with valid data (REQ-FUN-01)")
    public void tc25_validRegistration() {
        String uniqueEmail = "sogood_" + System.currentTimeMillis() + "0@gmail.com";
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open();
        registerPage.register("M", "Ahmed", "Ali", uniqueEmail, EXISTING_PWD, EXISTING_PWD);

        String message = textOf(By.cssSelector("div.result"));
        Assert.assertEquals(message, "Your registration completed");
    }

    // ================= REQ-FUN-02: Login, Logout, Forgot password (SCRUM-12) =================

    // TC09 = SCRUM-229
    @Test(priority = 4, groups = {"REQ-FUN-02", "SCRUM-229"},
            description = "TC09 (SCRUM-229) Verify successful login with valid registered credentials")
    public void tc09_validLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, EXISTING_PWD, false);

        String accountEmail = textOf(By.cssSelector("div.header-links a.account"));
        Assert.assertEquals(accountEmail, EXISTING_EMAIL);
    }

    // TC10 = SCRUM-230
    @Test(priority = 5, groups = {"REQ-FUN-02", "SCRUM-230"},
            description = "TC10 (SCRUM-230) Verify login fails when using a valid email with an incorrect password")
    public void tc10_loginWrongPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, "WrongPassword123!", false);

        String error = textOf(By.cssSelector("div.validation-summary-errors span"));
        Assert.assertTrue(error.contains("Login was unsuccessful"));
    }

    // Extra test, no Jira test case: login with an empty email
    @Test(priority = 6, groups = {"REQ-FUN-02"},
            description = "EXTRA (no Jira ID) Login with an empty email (REQ-FUN-02)")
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

    // TC11 = SCRUM-231
    @Test(priority = 7, groups = {"REQ-FUN-02", "SCRUM-231"},
            description = "TC11 (SCRUM-231) Verify login fails when using an unregistered email address")
    public void tc11_loginWithUnregisteredEmail() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login("not_registered_" + System.currentTimeMillis() + "@gmail.com", EXISTING_PWD, false);

        String error = textOf(By.cssSelector("div.validation-summary-errors"));
        Assert.assertTrue(error.contains("Login was unsuccessful"));
        Assert.assertTrue(error.contains("No customer account found"));
    }

    // TC12 = SCRUM-232 (known bug: SRS expects "Please enter your email")
    @Test(priority = 26, groups = {"REQ-FUN-02", "SCRUM-232"},
            description = "TC12 (SCRUM-232) Verify login fails when Email and Password fields are left empty (KNOWN BUG)")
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

    // TC13 = SCRUM-233
    @Test(priority = 27, groups = {"REQ-FUN-02", "SCRUM-233"},
            description = "TC13 (SCRUM-233) Verify login fails when an invalid email format is entered")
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

    // TC14 = SCRUM-234
    @Test(priority = 8, groups = {"REQ-FUN-02", "SCRUM-234"},
            description = "TC14 (SCRUM-234) Verify Remember me checkbox (automated: login with the box ticked)")
    public void tc14_loginWithRememberMe() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.login(EXISTING_EMAIL, EXISTING_PWD, true);

        String accountEmail = textOf(By.cssSelector("div.header-links a.account"));
        Assert.assertEquals(accountEmail, EXISTING_EMAIL);
    }

    // TC15 = SCRUM-236
    @Test(priority = 9, groups = {"REQ-FUN-02", "SCRUM-236"},
            description = "TC15 (SCRUM-236) Verify successful user logout terminates active session")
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

    // TC16 = SCRUM-237
    @Test(priority = 10, groups = {"REQ-FUN-02", "SCRUM-237"},
            description = "TC16 (SCRUM-237) Verify password recovery request succeeds with a registered email address")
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

    // TC17 = SCRUM-238
    @Test(priority = 11, groups = {"REQ-FUN-02", "SCRUM-238"},
            description = "TC17 (SCRUM-238) Verify password recovery fails when using an unregistered email address")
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

    // TC18 = SCRUM-239
    @Test(priority = 28, groups = {"REQ-FUN-02", "SCRUM-239"},
            description = "TC18 (SCRUM-239) Verify password recovery fails when email field is left empty")
    public void tc18_forgotPasswordEmptyEmail() {
        driver.get(BASE_URL + "/passwordrecovery");
        driver.findElement(By.id("Email")).clear();
        driver.findElement(By.cssSelector("input.password-recovery-button")).click();

        String error = textOf(By.cssSelector("span[for='Email'], span.field-validation-error"));
        System.out.println("TC18 actual message: " + error);
        Assert.assertTrue(error.contains("Enter your email"), "Unexpected message: " + error);
    }

    // TC19 = SCRUM-240
    @Test(priority = 29, groups = {"REQ-FUN-02", "SCRUM-240"},
            description = "TC19 (SCRUM-240) Verify password recovery fails when an invalid email format is entered")
    public void tc19_forgotPasswordInvalidEmail() {
        driver.get(BASE_URL + "/passwordrecovery");
        driver.findElement(By.id("Email")).sendKeys("abc.com");
        driver.findElement(By.cssSelector("input.password-recovery-button")).click();

        String error = textOf(By.cssSelector("span[for='Email'], span.field-validation-error"));
        System.out.println("TC19 actual message: " + error);
        Assert.assertTrue(error.contains("Wrong email"), "Unexpected message: " + error);
    }

    // ================= REQ-FUN-03: My Account (SCRUM-13) =================

    // TC20 = SCRUM-245
    @Test(priority = 30, groups = {"REQ-FUN-03", "SCRUM-245"},
            description = "TC20 (SCRUM-245) Verify logged-in user can view and update customer profile details")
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

    // TC21 = SCRUM-246 (runs last: it changes the password and then puts the old one back)
    @Test(priority = 31, groups = {"REQ-FUN-03", "SCRUM-246"},
            description = "TC21 (SCRUM-246) Verify logged-in user can successfully change password with valid current and new passwords")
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
            // always try to put the original password back, and wait until the site confirms it
            try {
                accountPage.changePassword(newPwd, EXISTING_PWD, EXISTING_PWD);
                textOf(By.cssSelector("div.result, div.bar-notification.success p.content"));
            } catch (Exception ignored) {
                // if the first change did not happen, there is nothing to restore
            }
        }
    }

    // TC22 = SCRUM-247
    @Test(priority = 12, groups = {"REQ-FUN-03", "SCRUM-247"},
            description = "TC22 (SCRUM-247) Verify password change fails when Old password is incorrect")
    public void tc22_changePasswordWrongOld() {
        submitChangePassword("WrongOld123", "NewPass@123", "NewPass@123");
        String msg = textOf(By.cssSelector("div.validation-summary-errors"));
        System.out.println("TC22 actual message: " + msg);
        Assert.assertTrue(msg.toLowerCase().contains("old password"), "Unexpected message: " + msg);
    }

    // TC23 = SCRUM-248
    @Test(priority = 14, groups = {"REQ-FUN-03", "SCRUM-248"},
            description = "TC23 (SCRUM-248) Verify password change fails when New password and Confirm password do not match")
    public void tc23_changePasswordMismatch() {
        submitChangePassword(EXISTING_PWD, "NewPass@123", "Different@123");
        String msg = textOf(By.cssSelector("span[for='ConfirmNewPassword'], div.validation-summary-errors"));
        System.out.println("TC23 actual message: " + msg);
        Assert.assertTrue(msg.contains("do not match"), "Unexpected message: " + msg);
    }

    // TC24 = SCRUM-249
    @Test(priority = 13, groups = {"REQ-FUN-03", "SCRUM-249"},
            description = "TC24 (SCRUM-249) Verify password change fails when New password is shorter than 6 characters")
    public void tc24_changePasswordTooShort() {
        submitChangePassword(EXISTING_PWD, "123", "123");
        String msg = textOf(By.cssSelector("span[for='NewPassword'], div.validation-summary-errors"));
        System.out.println("TC24 actual message: " + msg);
        Assert.assertTrue(msg.contains("at least 6 characters"), "Unexpected message: " + msg);
    }
}