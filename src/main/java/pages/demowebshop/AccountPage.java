package pages.demowebshop;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AccountPage {
    private WebDriver driver;

    private By lastNameInput = By.id("LastName");
    private By saveInfoButton = By.name("save-info-button");
    private By changePasswordLink = By.linkText("Change password");
    private By oldPasswordInput = By.id("OldPassword");
    private By newPasswordInput = By.id("NewPassword");
    private By confirmNewPasswordInput = By.id("ConfirmNewPassword");
    private By changePasswordButton = By.cssSelector("input.change-password-button");

    public AccountPage(WebDriver driver) {
        this.driver = driver;
    }

    public void updateLastName(String newLastName) {
        driver.get("https://demowebshop.tricentis.com/customer/info");
        driver.findElement(lastNameInput).clear();
        driver.findElement(lastNameInput).sendKeys(newLastName);
        driver.findElement(saveInfoButton).click();
    }

    public void changePassword(String oldPwd, String newPwd, String confirmPwd) {
        driver.get("https://demowebshop.tricentis.com/customer/changepassword");
        driver.findElement(oldPasswordInput).sendKeys(oldPwd);
        driver.findElement(newPasswordInput).sendKeys(newPwd);
        driver.findElement(confirmNewPasswordInput).sendKeys(confirmPwd);
        driver.findElement(changePasswordButton).click();
    }
}