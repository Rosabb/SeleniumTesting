package com.selenium.tester;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.Set;


public class StudyCase {
    private static final Logger log = LoggerFactory.getLogger(StudyCase.class);
    public WebDriver driver;

    /**
     * 自动化测试环境配置
     * @throws Exception
     */
    @Test
    public void test() throws Exception {
        //读取驱动文件
        Path path = Paths.get("src","drivers","chromedriver.exe");
        //设置驱动
        System.setProperty("webdriver.chrome.driver", path.toAbsolutePath().toString());
        ChromeOptions options = new ChromeOptions();

        /*允许所有来源(origins)通过远程连接访问 Chrome 浏览器，这是解决 Selenium 4 及以上版本常见连接问题的关键参数
        背景：Selenium4 开始使用 WebSocket 协议与浏览器通信，Chrome 默认会限制非本地源的 WebSocket 连接*/
        options.addArguments("--remote-allow-origins=*");

        //窗口最大化
        options.addArguments("--start-maximized");
        //设置浏览器语言
        options.addArguments("--lang=zh-CN");

        /* 无头模式(不显示浏览器窗口)
        为什么要设置无头模式？
        1、服务器环境	在Linux服务器（无显示器）上运行测试/爬虫
        2、提高速度	节省渲染UI的资源，测试执行更快（约快20-30%）
        3、减少干扰	避免浏览器窗口弹出影响其他工作
        4、CI/CD流水线	在Jenkins、GitHub Actions等自动化部署流程中运行测试
        说明：--headless=new是Chrome浏览器的无界面运行模式，浏览器会正常执行所有操作，但不会显示图形界面，所有操作在内存中完成，不会弹出可见窗口
        */
        //options.addArguments("--headless=new");

        /*隐身模式，自动化测试中为什么要用隐身模式？
        1、干净的测试环境，避免已有Cookie/缓存影响测试结果
        2、多账号测试，方便测试不同用户账号的场景
        3、防止污染，测试数据不会残留影响后续测试
        4、避免登录状态冲突，每次都是全新的会话
        */
        options.addArguments("--incognito");

       /* 禁用通知，为什么要禁用通知？
        1、自动化测试场景：避免弹窗干扰测试流程，2、防止弹窗遮挡页面元素导致测试失败
        2、爬虫/数据采集：减少不必要的交互干扰
        3、无头测试(Headless)：在无界面环境下避免无效的权限请求*/
        options.addArguments("--disable-notifications");

        /*
        设置UA，User-Agent是浏览器发送给网站的一个特殊字符串，用于标识：
        浏览器类型和版本（Chrome、Firefox等）
        操作系统（Windows、macOS、Linux等）
        设备类型（桌面、手机、平板等）
        渲染引擎（WebKit、Gecko等）*/
        //options.addArguments("user-agent=自定义UserAgent");

        //为什么要自定义 User-Agent？
        //1、测试移动端页面：模拟手机访问，以下的ua是模拟iPhone手机
        //options.addArguments("user-agent=Mozilla/5.0 (iPhone; CPU iPhone OS 13_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/13.0 Mobile/15E148 Safari/604.1");
        //2、绕过网站检测：有些网站会屏蔽自动化工具，以下的ua是移除自动化工具特征
        options.addArguments("user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
        //3、兼容性测试：测试网站在不同浏览器下的表现
        //4、数据采集：避免被识别为爬虫

        options.addArguments("--disable-web-security"); // 禁用同源策略（仅适用于测试环境）,解决获取验证码接口的跨域问题

        //创建驱动实例
        driver = new ChromeDriver(options);
    }

    public WebDriver driver2;

    @BeforeClass //在测试方法执行前执行
    public void beforeClass() {
        Path path = Paths.get("src","drivers","chromedriver.exe");
        System.setProperty("webdriver.chrome.driver", path.toAbsolutePath().toString());
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        driver2 = new ChromeDriver(options);
    }

    //在测试方法执行后执行
    @AfterClass
    public void afterClass() {
        //关闭浏览器
        driver2.quit();
    }

    /**
     * 元素定位
     * @throws InterruptedException
     */
    @Test
    public void testOpenBaidu() throws InterruptedException {
        driver2.get("https://www.baidu.com");
        //根据id获取搜索框，并填入关键字
//        driver2.findElement(By.id("kw")).sendKeys("广州图书馆地址是什么？");
//        //点击搜索按钮
//        driver2.findElement(By.id("su")).click();
        //使用name和class定位元素
        driver2.findElement(By.name("wd")).sendKeys("番禺图书馆地址是什么？");
        //driver2.findElement(By.className("s_btn")).click(); //class为bg s_btn的只能用后半段控制s_btn

        //driver2.findElement(By.className("bg s_btn")).click(); //这种带路径的样式，这样写会报错org.openqa.selenium.InvalidSelectorException: Compound class names not permitted
        //所以接下来改用xpath去定位class元素
        //driver2.findElement(By.xpath("//*[@class='bg s_btn']")).click();
        driver2.findElement(By.xpath("//input[contains(@class, 'bg') and contains(@class, 's_btn')]")).click();
        Thread.sleep(3000);

        driver2.get("https://www.ctrip.com/");
        //driver2.findElement(By.xpath("//*[@id='nav_hotel']")).click();
        driver2.findElement(By.cssSelector("a[class='fl_wrap_close']")).click(); //注意页面有弹窗的先，关闭弹窗
        //xpath文本查询
        driver2.findElement(By.xpath("//button[@class='pas_btn_XmTzE' and text()='北京']")).click();

        //css定位方式，不可以用text()来定位元素，但是可以使用相对定位，例如哪个li下面a标签，也能确定唯一一个元素
        driver2.findElement(By.cssSelector("ul[class='pas_ul_EH8fT']>button[class='pas_btn_XmTzE']")).click();

        Thread.sleep(3000);
    }

    /**
     * 鼠标滑动事件，滑动选中元素
     * @throws Exception
     */
    @Test
    public void testMouseMove() throws Exception {
        //操作鼠标滑动事件
        driver2.get("https://www.baidu.com/");
        Actions actions = new Actions(driver2);
        WebElement moreLink = driver2.findElement(By.linkText("更多")); //根据超链接文本获取元素
        actions.moveToElement(moreLink);
        WebElement mp3Link = driver2.findElement(By.name("tj_mp3")); //获取更多下面的音乐链接
        actions.moveToElement(mp3Link);
        actions.perform(); //执行这个事件过程
        //点击
        mp3Link.click();
        Thread.sleep(5000);
    }

    /**
     * Action拖拽地图生成路线
     * @throws Exception
     */
    @Test
    public void testMap() throws Exception {
        driver2.get("https://map.baidu.com/"); //打开百度地图
        Thread.sleep(5000);
        WebElement map = driver2.findElement(By.id("mask")); //找到地图元素，地图是一层遮罩
        Actions actions = new Actions(driver2);
        actions.moveToElement(map).contextClick(); //鼠标移动到地图的位置，并点击右键
        actions.pause(3000);
        WebElement startButton = driver2.findElement(By.id("cmitem_start")); //找到“以此为起点”的按钮
        actions.moveToElement(startButton).click(); //移动到起止按钮并点击
        //startButton.click(); //这样写有什么不同？
        actions.clickAndHold();//鼠标抓住不放开
        actions.moveByOffset(200,100); //移动到目的地并右键
        actions.release(); //释放鼠标
        actions.contextClick(); //点击右键
        //actions.moveToElement(map).contextClick();  //这样写有什么不同？
        actions.pause(3000);
        WebElement endButton = driver2.findElement(By.id("cmitem_end")); //找到“以此为终点”的按钮
        actions.moveToElement(endButton).click();
        actions.pause(3000);
        actions.perform(); //action的所有操作必须要在perform前面，包括暂停

        /*
            1. startButton.click() vs actions.moveToElement(startButton).click()区别：
            startButton.click()
            直接调用 WebElement 的 click() 方法，是同步操作，会立即执行点击。
            如果元素未准备好（如未加载完成或被遮挡），可能直接抛出异常。
            actions.moveToElement(startButton).click()
            通过 Actions 类模拟鼠标移动并点击，是链式操作，属于异步行为（需调用 perform() 后才会执行）。
            更贴近真实用户操作（先移动鼠标到元素，再点击），适合处理动态元素或需要悬停的场景。
            推荐：
            如果页面稳定且元素可见，直接 startButton.click() 更简单。
            如果元素可能动态加载或有交互依赖（如需要悬停），用 Actions 更可靠。

            2. actions.moveToElement(map).contextClick() 的位置差异
            区别：
            当前代码：actions.moveByOffset(200, 100).release().contextClick();
            先通过偏移量 (moveByOffset) 移动鼠标到目标位置，再右键点击。
            优势：精确控制移动距离（适合地图拖拽场景）。
            注释掉的代码：actions.moveToElement(map).contextClick();
            直接移动鼠标到 map 元素的中心点，再右键点击。
            问题：如果地图元素较大（如全屏遮罩），右键点击位置可能不符合预期（非拖拽后的目标点）。
        */
    }

    /**
     * 浏览器窗口切换
     * @throws Exception
     */
    @Test
    public void changeWebWindows() throws Exception {
        driver2.get("https://www.baidu.com/");
        WebDriverWait wait = new WebDriverWait(driver2, Duration.ofSeconds(3));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(By.linkText("新闻")));
        element.click();
        String      currentWindow = driver2.getWindowHandle(); //获取当前浏览器窗口
        Set<String> windows       = driver2.getWindowHandles(); //获取所有窗口

        log.info("windows: {}", windows);
        for (String window : windows) {
            if (!window.equals(currentWindow)) {
                driver2.switchTo().window(window); //切换到其他窗口
            }
        }
        //在新闻窗口进行自动化测试
        driver2.findElement(By.id("ww")).sendKeys("央视新闻");
        driver2.findElement(By.id("s_btn_wr")).click();
        Thread.sleep(5000);
        driver2.switchTo().window(currentWindow); //切换回原来的窗口
        driver2.findElement(By.id("kw")).sendKeys("自动化测试工作好找吗？");
        driver2.findElement(By.id("su")).click();
        Thread.sleep(5000);
    }

    /**
     * 切换iframe
     * @throws Exception
     */
    @Test
    public void switchIframe() throws Exception {
        driver2.get("https://www.juhe.cn/");
        List<WebElement> iframes = driver2.findElements(By.tagName("iframe"));
        System.out.println("找到 " + iframes.size() + " 个 iframe");

        // 通过索引切换（从0开始）
        driver2.switchTo().frame(0);
        // 通过name或ID切换
        driver2.switchTo().frame("iframe-name-or-id");

        // 通过WebElement切换
        WebElement iframe = driver2.findElement(By.tagName("iframe"));
        driver2.switchTo().frame(iframe);

        // 切换回主文档
        driver2.switchTo().defaultContent();
    }

    /**
     * 设置等待时间
     */
    @Test
    public void testRegister() throws Exception {
        driver2.get("https://www.juhe.cn/");
        //1、隐式等待，所有的元素都等待10秒，以免定位元素报错
        driver2.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        //直接注册点击注册，会被其他弹出元素遮挡
//        WebElement register = driver2.findElement(By.xpath("//a[@class='reg-gift-btn register-activity-click-log']"));
//        register.click();

        //改用JavaScript的方式点击，可以绕过遮挡
        WebElement register = driver2.findElement(
                By.xpath("//a[@class='reg-gift-btn register-activity-click-log']"));
        ((JavascriptExecutor)driver2).executeScript("arguments[0].click();", register);

        //2、显式等待,只等待registerBtn这一个元素
        //关闭遮罩元素
        driver2.findElement(By.xpath("//a[@class='reg-float-close']")).click();
        WebDriverWait wait = new WebDriverWait(driver2, Duration.ofSeconds(10));
        // ExpectedConditions.elementToBeClickable等待目标元素可点击，ExpectedConditions.presenceOfElementLocated等待元素出现
        WebElement registerBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[@class='reg-gift-btn register-activity-click-log']")));
        registerBtn.click();

        driver2.findElement(By.id("mobilephone")).sendKeys("111111111111111");
    }
}
