/*
 * Created by IntelliJ IDEA.
 * Language: Java
 * Property of Umesh Gunasekara
 * @Author: SLMORA
 * @DateTime: 7/31/2025 12:32 AM
 */
package com.slmora.common.io.properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestReporter;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The {@code MoraUuidUtilitiesTest} Class created for
 * Codes<br>
 * 1 - {@link }<br>
 * Methods<br>
 * <ul>
 *     <li>{@link }</li>
 * </ul>
 * <p>
 * Notes
 * <ul>
 *     <li>....</li>
 * </ul>
 *
 * @author: SLMORA
 * @since 1.0
 *
 * <blockquote><pre>
 * <br>Version      Date            Editor              Note
 * <br>-------------------------------------------------------
 * <br>1.0          7/31/2025      SLMORA                Initial Code
 * </pre></blockquote>
 */
@DisplayName("Testing com.slmora.common.io.properties.MoraAccessProperties")
public class MoraAccessPropertiesTest
{
    TestInfo testInfo;
    TestReporter testReporter;
    final static Logger LOGGER = LogManager.getLogger(MoraAccessPropertiesTest.class);

    MoraAccessProperties accessProperties;
    String resourcePath = "D:\\SLMORAWorkSpace\\IntelliJProjects\\slmora-io\\mora-common-access-properties\\src\\main\\resources";

    /**
     * Runs this method before initialize this test class
     * */
    @BeforeAll
    public static void beforeAllInit()
    {
        System.out.println("Before all initialized .......");
    }

    /**
     * Runs this method before each test execution
     * @param testInfo, testReporter to inject reporting information
     * */
    @BeforeEach
    public void beforeEachInit(TestInfo testInfo, TestReporter testReporter)
    {
        this.testInfo =  testInfo;
        this.testReporter = testReporter;
        testReporter.publishEntry("Running " + testInfo.getDisplayName() + "with tags " + testInfo.getTags() + "\n");

        accessProperties = new MoraAccessProperties();

//        this.TEST_FILE_PATH = Paths.get("D:\\SLMORAWorkSpace\\IntelliJProjects\\MoraJavaFileAccess\\MOD_1.txt");
//        this.TEST_FILE_LOCATION = "D:\\SLMORAWorkSpace\\IntelliJProjects\\MoraJavaFileAccess\\MOD_1.txt";
//        this.TEST_OUT_PUT_STRING = "hi Hello, world1!\nHello, world2!\nhi Hello, world10!";
//        this.TEST_OUT_PUT_STRING_FILTER = "HI HELLO, WORLD1!\nHI HELLO, WORLD0005!";
//        this.TEST_OUT_PUT_LIST = new ArrayList();
//        this.TEST_OUT_PUT_LIST.add("hi Hello, world1!");
//        this.TEST_OUT_PUT_LIST.add("Hello, world2!");
//        this.TEST_OUT_PUT_LIST.add("hi Hello, world10!");
//        this.TEST_OUT_PUT_LIST_FILTER = new ArrayList();
//        this.TEST_OUT_PUT_LIST_FILTER.add("HI HELLO, WORLD1!");
//        this.TEST_OUT_PUT_LIST_FILTER.add("HI HELLO, WORLD0005!");
//        this.FILE_ACCESS = new MoraFileAccess();
    }

    /**
     * Runs this method after each test execution
     * */
    @AfterEach
    public void afterEachEnd()
    {
        System.out.println("Test Completed "+testInfo.getDisplayName());
        System.out.println("After Each Clean Test........");
    }

    /**
     * This method runs After all Test Cases execution
     * This must be static because of this will execute after instance destroyed
     * */
    @AfterAll
    public static void AfterAllInit()
    {
        System.out.println("After All Initiated........");
    }

    /**
     * This method runs getPropertyFromResource(String propertyFileName, String propertyRef) methods in MoraAccessProperties class
     * This compare for expected TEST_OUT_PUT_STRING
     * */
    @Test
    @Tag("READ")
    @Tag("RESOURCE")
    @DisplayName("Test Property File Read getPropertyFromResource(String propertyFileName, String propertyRef)")
    public void givenPropertyFileFromResource(){
        assertEquals(
                "mora@slmora.com",
                accessProperties.getPropertyFromResource("constant.properties","MORA.CONSTANT.TEST_EMAIL"));
    }

    /**
     * This method runs getPropertyFromResourceWithPath(String propertyFileName, String propertyRef) methods in MoraAccessProperties class
     * This compare for expected TEST_OUT_PUT_STRING
     * */
//    @Test
//    @Tag("READ")
//    @Tag("RESOURCE")
//    @DisplayName("Test Property File Read getPropertyFromResourceWithPath(String propertyFileName, String propertyRef)")
//    public void givenPropertyFileFromResourceWithPath(){
//        assertEquals(
//                "mora@slmora.com",
//                accessProperties.getPropertyFromResourceWithPath("constant.properties","MORA.CONSTANT.TEST_EMAIL"));
//    }

    /**
     * This method runs getPropertyFromResourceWithPath(String propertyFileName, String propertyRef) methods in MoraAccessProperties class
     * This compare for expected TEST_OUT_PUT_STRING
     * */
    @Test
    @Tag("READ")
    @Tag("RESOURCE")
    @DisplayName("Test Property File Read getPropertyFromResourceWithPath(String propertyFileName, String propertyRef)")
    public void givenPropertyFileFromResourceWithPath(){
        assertEquals(
                "mora@slmora.com",
                accessProperties.getPropertyFromPath(
                        getClass()
                                .getClassLoader()
                                .getResource("constant.properties")
                                .getPath(),
                        "MORA.CONSTANT.TEST_EMAIL"));
    }

    /**
     * This method runs getPropertyFromPath(String propertyFilePath, String propertyRef) methods in MoraAccessProperties class
     * This compare for expected TEST_OUT_PUT_STRING
     * */
    @Test
    @Tag("READ")
    @Tag("PATH")
    @DisplayName("Test Property File Read getPropertyFromPath(String propertyFilePath, String propertyRef)")
    public void givenPropertyFileFromPath(){
        assertEquals(
                "mora@slmora.com",
                accessProperties.getPropertyFromPath(resourcePath+"\\constant.properties",
                        "MORA.CONSTANT.TEST_EMAIL"));
    }

    /**
     * This method runs setPropertyFromPath(String propertyFilePath, String propertyRef, String propertyValue, String comment)
     * methods in MoraAccessProperties class
     * This compare for expected TEST_OUT_PUT_STRING
     * */
    @Test
    @Tag("WRIGHT")
    @Tag("RESOURCE")
    @DisplayName("Test Property File Read setPropertyFromPath(String propertyFilePath, String propertyRef, String propertyValue, String comment)")
    public void setPropertyFromPath(){
        assertAll(
                () -> assertNotEquals(
                        resourcePath+"\\constant.properties",
                        getClass()
                                .getClassLoader()
                                .getResource("constant.properties")
                                .getPath()
                ),
                () -> assertEquals(
                        1,
                        accessProperties.setPropertyFromPath(
                                resourcePath+"\\constant.properties",
                                "MORA.CONSTANT.TEST",
                                "mora@#12346",
                                "Test Comment").intValue()
                ),
                () -> assertEquals(
                        1,
                        accessProperties.setPropertyFromPath(
                                getClass()
                                        .getClassLoader()
                                        .getResource("constant.properties")
                                        .getPath(),
                                "MORA.CONSTANT.TEST",
                                "mora@#12345",
                                "Test Comment").intValue()
                )
        );
    }

    /**
     * This method runs getPropertyFromResourceWithPath(String propertyFileName, String propertyRef) methods in MoraAccessProperties class
     * This compare for expected TEST_OUT_PUT_STRING
     * */
    @Test
    @Tag("READ")
    @Tag("RESOURCE")
    @DisplayName("Test Property File Read getPropertyFromResourceWithPath(String propertyFileName, String propertyRef)")
    public void givenXmlPropertyFileFromResourceWithPath(){
        assertEquals(
                "mora@slmora.com",
                accessProperties.getXmlPropertyFromPath(
                        getClass()
                                .getClassLoader()
                                .getResource("constantxml.xml")
                                .getPath(),
                        "MORA.CONSTANT.TEST_EMAIL"));
    }

    /**
     * This method runs setPropertyFromPath(String propertyFilePath, String propertyRef, String propertyValue, String comment)
     * methods in MoraAccessProperties class
     * This compare for expected TEST_OUT_PUT_STRING
     * */
    @Test
    @Tag("WRIGHT")
    @Tag("RESOURCE")
    @DisplayName("Test Property File Read setPropertyFromPath(String propertyFilePath, String propertyRef, String propertyValue, String comment)")
    public void setXmlPropertyFromPath(){
        assertAll(
                () -> assertNotEquals(
                        resourcePath+"\\constantxml.xml",
                        getClass()
                                .getClassLoader()
                                .getResource("constantxml.xml")
                                .getPath()
                ),
                () -> assertEquals(
                        1,
                        accessProperties.setXmlPropertyFromPath(
                                resourcePath+"\\constantxml.xml",
                                "MORA.CONSTANT.TEST",
                                "mora@#12346",
                                "Test Comment").intValue()
                )
//                () -> assertEquals(
//                        1,
//                        accessProperties.setXmlPropertyFromPath(
//                                getClass()
//                                        .getClassLoader()
//                                        .getResource("constantxml.xml")
//                                        .getPath(),
//                                "MORA.CONSTANT.TEST",
//                                "mora@#12345",
//                                "Test Comment").intValue()
//                )
        );
    }

    /**
     * This method runs setPropertyFromPath(String propertyFilePath, String propertyRef, String propertyValue, String comment)
     * methods in MoraAccessProperties class
     * This compare for expected TEST_OUT_PUT_STRING
     * */
    @Test
    @Tag("WRIGHT")
    @Tag("RESOURCE")
    @DisplayName("Test Property File Read setPropertyFromPath(String propertyFilePath, String propertyRef, String propertyValue, String comment)")
    public void createXmlPropertyFromPath(){
        assertEquals(
                1,
                accessProperties.createXmlPropertyFromPath(
                        resourcePath+"\\constantxml.xml",
//                        getClass()
//                                .getClassLoader()
//                                .getResource("constantxml.xml")
//                                .getPath(),
                        "MORA.CONSTANT.TEST",
                        "mora@#1234",
                        "Test Comment").intValue()
        );
    }

}
