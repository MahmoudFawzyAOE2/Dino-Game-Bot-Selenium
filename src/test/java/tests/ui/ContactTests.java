package tests.ui;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.DriverUtils;
import utils.ElementActions;

import java.time.temporal.ValueRange;
import java.util.Map;


public class ContactTests extends BaseTest {
    String targetUrl = "https://trex-runner.com/";
    private DriverUtils driverUtils;
    private ElementActions elementActions;


    @BeforeClass
    // @BeforeClass is added here as it may differ from one test class to another
    public void setUp() {
        // Create Objects form Pages to connect WebDriver from Test with WebDriver from Page
        driverUtils = new DriverUtils(driver);
        elementActions =  new ElementActions(driver);
    }

    @Test(priority = 1)
    public void verifySuccessfulNavigationToLinkedinProfile() throws InterruptedException {

        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);


        // Navigate to Services page
        driver.navigate().to(targetUrl);
        System.out.println("Navigated to: " + targetUrl);


        // Type the name
        elementActions.clickElement(By.cssSelector("button[onclick='setUserName()']"));

        Alert prompt = driver.switchTo().alert();

        System.out.println(prompt.getText());   // "Enter name"

        prompt.sendKeys("MFT Auto Selenium");
        prompt.accept();


        actions.sendKeys(Keys.SPACE).perform();
        System.out.println("space clicked, game started");


        js.executeScript("""
        window.bot = {};

        window.bot.getState = function () {

            const runner = Runner.instance_;
            const obstacles = runner.horizon.obstacles;

            const state = {
                timestamp: Date.now(),

                speed: runner.currentSpeed,
                crashed: runner.crashed,
                playing: runner.playing,

                dino: {
                    x: runner.tRex.xPos,
                    y: runner.tRex.yPos,
                    jumping: runner.tRex.jumping,
                    ducking: runner.tRex.ducking,
                    configs: runner.tRex.configs,
                },
                obstacleCount: obstacles.length,
                nearestObstacle: null,
                farObstacle: null
            };

            if (obstacles.length > 0) {
            const o = obstacles[0];

            state.nearestObstacle = {
                x: o.xPos,
                y: o.yPos,
                width: o.width,
                height: o.height,
                type: o.typeConfig.type
                };
            }
            if (obstacles.length > 1) {
            const n = obstacles[1];

            state.farObstacle = {
                x: n.xPos,
                y: n.yPos,
                width: n.width,
                height: n.height,
                type: n.typeConfig.type
            };
       
        }

        return state;
        };
        """);

        // initializing frame values
        int dinoX= -1 ;
        int dinoY = -1 ;

        int obstacleCount = -1;
        int obsX = -1;
        int obsY = -1;
        int obsWidth = -1;
        int obsHeight = -1;
        String obsType = "none";

        int obs2X = -1;
        int obs2Y = -1;
        int obs2Width = -1;
        int obs2Height = -1;
        String obs2Type = "none";

        int dinoXprev = -1 ;
        int dinoYprev = -1 ;
        int obsXprev = -1 ;
        int obsYprev = -1 ;
        int obs2Xprev = -1 ;
        int obs2Yprev = -1 ;

        int dinoXdelta = -1;
        int dinoYdelta = -1;

        int obsXdelta = -1;
        int obsYdelta = -1;

        int obs2Xdelta = -1;
        int obs2Ydelta = -1;

        int distanceXdinoObs = -1;
        int distanceYdinoObs = -1;

        int distanceXObsObs2 = -1;
        int distanceYObsObs2 = -1;

        boolean isDinoDucking = false ;

        long dinoObsMargin = 50;

        while (true) {

            Map<String, Object> state = (Map<String, Object>) js.executeScript("return window.bot.getState();");

// === 1. EXTRACT CORE STATE VARIABLES ===
            long timestamp   = ((Number) state.get("timestamp")).longValue();
            double speed     = ((Number) state.get("speed")).doubleValue();
            // boolean playing  = (Boolean) state.get("playing");
            boolean crashed  = (Boolean) state.get("crashed");

// === 2. EXTRACT DINO VARIABLES ===

            // updating old frame values
            dinoXprev = dinoX ;
            dinoYprev = dinoY ;

            // update current frame values
            Map<String, Object> dino = (Map<String, Object>) state.get("dino");
            dinoX       = ((Number) dino.get("x")).intValue();
            dinoY       = ((Number) dino.get("y")).intValue();
            boolean jumping = (Boolean) dino.get("jumping");
            boolean ducking = (Boolean) dino.get("ducking");

            // update frame variance values
            if (dinoXprev != -1) {
                dinoXdelta = dinoXprev - dinoX;
                dinoYdelta = dinoYprev - dinoY;
            }

// === 3. EXTRACT OBSTACLE VARIABLES (WITH NULL SAFETY) ===

            if (state.get("nearestObstacle") != null) {

                // updating old frame values
                obsXprev = obsX ;
                obsYprev = obsY ;

                // update current frame values
                obstacleCount = ((Number) state.get("obstacleCount")).intValue();
                Map<String, Object> nearestObstacle = (Map<String, Object>) state.get("nearestObstacle");
                obsX      = ((Number) nearestObstacle.get("x")).intValue();
                obsY      = ((Number) nearestObstacle.get("y")).intValue();
                obsWidth  = ((Number) nearestObstacle.get("width")).intValue();
                if (nearestObstacle.get("height") != null) {
                    obsHeight = ((Number) nearestObstacle.get("height")).intValue();
                }
                obsType   = (String) nearestObstacle.get("type");

                distanceXdinoObs = obsX - dinoX;
                distanceYdinoObs = obsY - dinoY;

                // update frame variance values
                if (obsXprev != -1 ) {
                    obsXdelta = obsXprev - obsX;
                    obsYdelta = obsYprev - obsY;
                }
            }

            if (state.get("farObstacle") != null) {

                // updating old frame values
                obs2Xprev = obs2X ;
                obs2Yprev = obs2Y ;

                // update current frame values
                obstacleCount = ((Number) state.get("obstacleCount")).intValue();
                Map<String, Object> farObstacle = (Map<String, Object>) state.get("farObstacle");
                obs2X      = ((Number) farObstacle.get("x")).intValue();
                obs2Y      = ((Number) farObstacle.get("y")).intValue();
                obs2Width  = ((Number) farObstacle.get("width")).intValue();
                if (farObstacle.get("height") != null) {
                    obs2Height = ((Number) farObstacle.get("height")).intValue();
                }
                obs2Type   = (String) farObstacle.get("type");

                if (obs2X == obs2Xprev && obs2Y == obs2Yprev) { // handling the issue where the new far obstacle is not yet visible
                    obs2X = 0;
                    obs2Y = 0;
                    obs2Width = 0;
                    obs2Height = 0;
                    distanceXObsObs2 = 0;
                    distanceYObsObs2 = 0;
                    obs2Xdelta = 0;
                    obs2Ydelta = 0;

                } else {
                    distanceXObsObs2 = obs2X - obsX;
                    distanceYObsObs2 = obs2Y - obsY;

                    // update frame variance values
                    if (obs2Xprev != -1) {
                        obs2Xdelta = obs2Xprev - obs2X;
                        obs2Ydelta = obs2Yprev - obs2Y;
                    }
                }

            }

// === 4. PRINT VARIABLES FOR LOGGING ===
            System.out.println("--- GAME ENGINE TICK ---");

            // Display the dino's state
            System.out.println("Time: " + timestamp + " | Speed: " + speed + " | Crashed: " + crashed);
            System.out.println("Dino -> X: " + dinoX + ", Y: " + dinoY + " | Jumping: " + jumping + " | Ducking: " + ducking);
            if (dinoXdelta != -1 && dinoYdelta != -1) {
                System.out.println("Dino movement -> ΔX: " + dinoXdelta + ", ΔY: " + dinoYdelta);
            }

            // display the nearest obstacle's state if it exists
            if (!obsType.equals("none")) {
                System.out.println("Obstacles Count: " + obstacleCount);
                System.out.println("Nearest Obstacle -> Type: " + obsType + " | Position: (" + obsX + ", " + obsY + ") | Size: " + obsWidth + "x" + obsHeight);
                if (obsXdelta != -1 && obsYdelta != -1) {
                    System.out.println("Nearest Obstacle movement -> ΔX: " + obsXdelta + ", ΔY: " + obsYdelta);
                }
                System.out.println("Nearest Obstacle -> Distance between dino & Obs: -> X: " + distanceXdinoObs + ", Y: " + distanceYdinoObs);
            }
            // display the far obstacle's state if it exists
            //else if (!obs2Type.equals("none")) {
            //}
            else{
                System.out.println("No obstacles detected -> Clear path ahead");
            }
            System.out.println("Far Obstacle -> Type: " + obs2Type + " | Position: (" + obs2X + ", " + obs2Y + ") | Size: " + obs2Width + "x" + obs2Height);

            System.out.println("------------------------\n");

            if ((Boolean) state.get("crashed")) {
                break;
            }

// === 5. PLAYING LOGIC ===

            /*
            if (speed < 11) {
                dinoObsMargin = (long) (Math.pow((speed-6), 2) + 120);
            } else {
                dinoObsMargin = (long) (40 + 10 * speed);
            }
            */
            dinoObsMargin = (long) (Math.pow((1.1*speed-6), 2) + 130);

            System.out.println("Distance to nearest obstacle: " + distanceXdinoObs + " | Margin for action: " + dinoObsMargin);
            System.out.println("------------------------\n");

            if (ValueRange.of(0, dinoObsMargin).isValidIntValue(distanceXdinoObs)) {
                // handling bird levels
                if (obsType.equals("PTERODACTYL")) {
                    switch (obsY) {
                        case 50 : // High (Overhead)
                            System.out.println("High Bird Detected, I'll remain standing");
                            break;
                        case 75 : // Mid (Head level)
                            if (!isDinoDucking) {
                                System.out.println("Mid Bird Detected, I'll duck");
                                actions.keyDown(Keys.ARROW_DOWN).perform();
                                isDinoDucking = true;
                                break;
                            } else {
                                System.out.println("Mid Bird Detected, I'm already ducking");
                            }
                        case 100 : // Low (Ground level)
                            if (!jumping) {
                                System.out.println("Low Bird Detected, I'll jump");
                                actions.sendKeys(Keys.SPACE).perform();
                                break;
                            }
                    }
                } else if (!jumping) {

                    System.out.println("Cactus approaching, I'll jump");
                    actions.sendKeys(Keys.SPACE).perform();
                }
            }
            if (obsXdelta < -1 && ducking && jumping) {
                System.out.println("Mid Bird crossed, standing");
                actions.keyUp(Keys.ARROW_DOWN).perform();
                isDinoDucking = false ;
            } else if (obsXdelta < -1 && ducking) {
            System.out.println("Mid Bird crossed, standing");
            actions.keyUp(Keys.ARROW_DOWN).perform();
            isDinoDucking = false ;
            } else if (obsXdelta < -1 && jumping) {
                //System.out.println("High Obstacle crossed, landing");
                //actions.sendKeys(Keys.ARROW_DOWN).perform();
            }

            Thread.sleep(10);
        }

        }


       }


