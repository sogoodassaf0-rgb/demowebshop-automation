package pages.demowebshop;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {
    private WebDriver driver;

    private By emailInput = By.id("Email");
    private By passwordInput = By.id("Password");
    private By rememberMeCheckbox = By.id("RememberMe");
    private By loginButton = By.cssSelector("input.login-button");
    private By forgotPasswordLink = By.linkText("Forgot password?");
    private By recoverButton = By.name("send-email");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.get("https://demowebshop.tricentis.com/login");
    }

    public void login(String email, String password, boolean rememberMe) {
        driver.findElement(emailInput).clear();
        driver.findElement(emailInput).sendKeys(email);
        driver.findElement(passwordInput).clear();
        driver.findElement(passwordInput).sendKeys(password);
        if (rememberMe && !driver.findElement(rememberMeCheckbox).isSelected()) {
            driver.findElement(rememberMeCheckbox).click();
        }
        driver.findElement(loginButton).click();
    }

    public void recoverPassword(String email) {
        open();
        driver.findElement(forgotPasswordLink).click();
        driver.findElement(emailInput).sendKeys(email);
        driver.findElement(recoverButton).click();
    }
}