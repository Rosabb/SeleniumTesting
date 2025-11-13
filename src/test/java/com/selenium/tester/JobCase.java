package com.selenium.tester;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * WEB的自动化登录测试，组织功能模块的测试，授权功能模块的测试，登出功能模块的测试
 */
public class JobCase {
    public WebDriver driver;

    @BeforeClass //在测试方法执行前执行
    public void beforeClass() {
        Path path = Paths.get("src","drivers","chromedriver.exe");
        System.setProperty("webdriver.chrome.driver", path.toAbsolutePath().toString());
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-web-security");
        driver = new ChromeDriver(options);
    }

    //在测试方法执行后执行
    @AfterClass
    public void afterClass() throws InterruptedException {
        Thread.sleep(3000);
        //关闭浏览器
        driver.quit();
    }

    @Test
    public void testLogin() {

//         调用测试接口获取当前有效验证码
//         强制转换为 JavascriptExecutor 以使用 executeScript()
//        JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
//        Instant instant   = Instant.now();
//        long    timestamp = instant.toEpochMilli();
//        System.out.println("Instant 生成的毫秒级时间戳: " + timestamp);
//        使用 executeScript 获取验证码，行不通，拿回来的验证码不是数字而是一大串乱码，估计是二进制文件
//        String testVerifyCodeUrl = "http://localhost:8084/4A_BSS/PicCheck.chart?time="+timestamp;
//        String currentCode = jsExecutor.executeScript(
//                "return fetch('" + testVerifyCodeUrl + "').then(res => res.text());"
//        ).toString();
//        System.out.println("验证码："+currentCode);

        //打开一个网页
        driver.get("http://localhost:8084/4A_BSS/login.do"); //https://www.baidu.com
        //driver.switchTo().frame("staticPwdValid");
        driver.findElement(By.id("staticPwdValid")).click();
        driver.findElement(By.id("username")).sendKeys("liubbb");
        driver.findElement(By.id("password")).sendKeys("11111111111@2024");
        //使用OCR截图破解验证码，定位验证码元素并截图
//        String captchaText = TestCase.cropElementScreenshot(driver);
        driver.findElement(By.id("verifyCode")).sendKeys("9876");
        driver.findElement(By.id("btn_login_submit")).click();

    }

    // 裁剪元素截图
    public static String cropElementScreenshot(WebDriver driver) throws Exception {
        // 2. 定位验证码元素
        WebElement captchaElement = driver.findElement(By.id("staticValidImage"));

        // 3. 截图并裁剪验证码
        File          screenshot   = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        BufferedImage captchaImage = ImageIO.read(screenshot);

        // 获取元素位置和尺寸
        Point location = captchaElement.getLocation();
        Dimension size = captchaElement.getSize();

        // 裁剪验证码区域
        BufferedImage croppedImage = captchaImage.getSubimage(
                location.getX(),
                location.getY(),
                size.getWidth(),
                size.getHeight()
        );

        // 保存裁剪后的图片（可选，用于调试）
        File outputfile = new File("captcha.png");
        ImageIO.write(croppedImage, "png", outputfile);

        // 4. OCR识别验证码
        ITesseract tesseract = new Tesseract();
        // 在程序启动时设置
        System.setProperty("TESSDATA_PREFIX",
                "D:/IdeaProject/软件测试/Selenium/src/main/resources");
        // 设置Tesseract数据文件路径（包含训练好的语言包）Paths.get("src","main","resources").toAbsolutePath().toString()
        String tessDataPath = "D:/IdeaProject/软件测试/Selenium/src/main/resources";
        tesseract.setDatapath(tessDataPath);
        // 设置语言（如果是英文验证码用"eng"）
        tesseract.setLanguage("eng");

        // 图像预处理（提高识别率）
        BufferedImage processedImage = preprocessImage(croppedImage);

        String result = tesseract.doOCR(processedImage);
        System.out.println("原始识别结果: " + result);

        // 清理识别结果（去除空格和换行）
        String captcha = result.replaceAll("[^a-zA-Z0-9]", "");
        System.out.println("最终验证码: " + captcha);
        return captcha;
    }

    // 图像预处理（关键步骤！）
    public static BufferedImage preprocessImage(BufferedImage image) {
        // 1. 转换为灰度图
        BufferedImage grayImage = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY
        );
        grayImage.getGraphics().drawImage(image, 0, 0, null);

        // 2. 二值化（黑白处理）
        int threshold = 128;
        for (int y = 0; y < grayImage.getHeight(); y++) {
            for (int x = 0; x < grayImage.getWidth(); x++) {
                int rgb = grayImage.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                int avg = (r + g + b) / 3;
                int newPixel = (avg < threshold) ? 0 : 255; // 0=黑, 255=白
                grayImage.setRGB(x, y, (newPixel << 16) | (newPixel << 8) | newPixel);
            }
        }
        return grayImage;
    }
}
