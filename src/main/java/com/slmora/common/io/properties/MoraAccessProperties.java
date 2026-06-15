/*
 * Created by IntelliJ IDEA.
 * Language: Java
 * Property of Umesh Gunasekara
 * @Author: SLMORA
 * @DateTime: 7/30/2025 9:55 PM
 */
package com.slmora.common.io.properties;

import com.slmora.common.logging.MoraLogger;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The {@code MoraHexUtilities} Class created for Utility class to handle reading and writing of Java property and XML property files.
 * =Supports loading from classpath and absolute file system paths..
 * <h4>Key Features</h4>
 * <ul>
 *      <li>Remove or add hyphens to UUID strings</li>
 *      <li>Generate unique UUIDs using SecureRandom</li>
 *      <li>Transform UUIDs to ordered forms and back</li>
 *      <li>Support for byte array conversions using Apache Commons Hex utilities</li>
 *      <li>Logging support using {@link MoraLogger}</li>
 * </ul>
 * <h4>Codes</h4>
 * 1 - {@link }<br>
 * <h4>Methods</h4>
 * <ul>
 *     <li>{@link MoraAccessProperties#getPropertyFromResource(String, String)}</li>
 *     <li>{@link MoraAccessProperties#getAllPropertiesFromResource(String)}</li>
 *     <li>{@link MoraAccessProperties#getPropertyFromPath(String, String)}</li>
 *     <li>{@link MoraAccessProperties#setPropertyFromPath(String, String, String, String)}</li>
 *     <li>{@link MoraAccessProperties#getXmlPropertyFromPath(String, String)}</li>
 *     <li>{@link MoraAccessProperties#getAllPropertiesFromXmlPropertyWithPath(String)}</li>
 * </ul>
 * <p>
 * <h4>Notes</h4>
 * <ul>
 *     <li>....</li>
 * </ul>
 *
 * @author: SLMORA
 * @since 1.0
 *
 * <h4>Revision History</h4>
 * <blockquote><pre>
 * <br>Version      Date            Editor              Note
 * <br>-------------------------------------------------------
 * <br>1.0          8/01/2025      SLMORA                Initial Code
 * </pre></blockquote>
 *
 */
public class MoraAccessProperties
{
    private final MoraLogger LOGGER = MoraLogger.getLogger(MoraAccessProperties.class);

    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([A-Za-z0-9_.-]+)}");

     /**
     * Read Given property form given property file in project resource
     *
     * @param propertyFileName as String Object with file name of property file
     * @param propertyRef as String Object with reference of property
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file and fetch requested property value in to one String Object
     * @Note Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this
     */
    /**
     * Read Given property form given property file in project resource
     *
     * @param propertyFileName as String Object with file name of property file
     * @param propertyRef as String Object with reference of property
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file and fetch requested property value in to one String Object
     * @implNote Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this
     */
    public String getPropertyFromResource(String propertyFileName, String propertyRef){
        LOGGER.debug(Thread.currentThread().getStackTrace(), "Property from file {} for reference {}", propertyFileName, propertyRef);
        String property = null;
        try(InputStream iStream = getClass().getClassLoader().getResourceAsStream(propertyFileName)){
            Properties properties = new Properties();
            properties.load(iStream);
            property = properties.getProperty(propertyRef);
            LOGGER.debug(Thread.currentThread().getStackTrace(), "Property from file {} for reference {} out {}", propertyFileName, propertyRef, property);
        } catch (IOException e) {
            LOGGER.error(Thread.currentThread().getStackTrace(), e);
        }finally {
            return property;
        }
    }

    /**
     * Read Given property form given property file in project resource
     *
     * @param propertyFileName as String Object with file name of property file
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file and fetch requested property value in to one String Object
     * @Note Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this
     */
    public Properties getAllPropertiesFromResource(String propertyFileName){
        LOGGER.debug(Thread.currentThread().getStackTrace(), "Properties from file {}", propertyFileName);
        Properties properties = new Properties();
        try(InputStream iStream = getClass().getClassLoader().getResourceAsStream(propertyFileName)){
            properties.load(iStream);
        } catch (IOException e) {
            LOGGER.error(Thread.currentThread().getStackTrace(), e);
        }finally {
            return properties;
        }
    }

    public Properties getAllPropertiesFromResource(String propertyFileName, Path dotenvPath) throws IOException
    {
        preloadDotEnv(dotenvPath);


        LOGGER.debug(Thread.currentThread().getStackTrace(), "Properties from file {}", propertyFileName);
        Properties properties = new Properties();
        try(InputStream iStream = getClass().getClassLoader().getResourceAsStream(propertyFileName)){
            if (iStream == null) {
                throw new IOException("Resource not found: " + propertyFileName);
            }
            properties.load(iStream);
        }

        Properties resolved = new Properties();
        for (String key : properties.stringPropertyNames()) {
            String value = properties.getProperty(key);
            resolved.setProperty(key, resolvePlaceholders(value));
        }
        return resolved;
    }

    private static void preloadDotEnv(Path dotenvPath) throws IOException {
        if (dotenvPath == null || !Files.exists(dotenvPath)) return;

        try (BufferedReader br = Files.newBufferedReader(dotenvPath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int idx = line.indexOf('=');
                if (idx <= 0) continue;

                String key = line.substring(0, idx).trim();
                String val = line.substring(idx + 1).trim();

                // strip optional surrounding quotes
                if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
                    val = val.substring(1, val.length() - 1);
                }

                // CLI/System property wins over .env
                if (System.getProperty(key) == null) {
                    System.setProperty(key, val);
                }
            }
        }
    }

    private static String resolvePlaceholders(String input) {
        if (input == null) return null;
        Matcher m = PLACEHOLDER.matcher(input);
        StringBuffer sb = new StringBuffer();

        while (m.find()) {
            String var = m.group(1);
            String val = System.getProperty(var);
            if (val == null) val = System.getenv(var);
            if (val == null) {
                throw new IllegalArgumentException("Missing env/property for placeholder: ${" + var + "}");
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(val));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /**
     * Read Given property form given property file in project resource
     *
     * @param propertyFileName as String Object with file name of property file
     * @param propertyRef as String Object with reference of property
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file and fetch requested property value in to one String Object
     * @Note Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this
     */
//    public String getPropertyFromResourceWithPath(String propertyFileName, String propertyRef){
//        String property = null;
//        String filePath = getClass().getClassLoader().getResource(propertyFileName).getPath();
////        String filePath = Thread.currentThread().getContextClassLoader().getResource("").getPath();
//        LOGGER.info("Root path is :"+filePath);
//        try(InputStream iStream = new FileInputStream(filePath)){
//            Properties properties = new Properties();
//            properties.load(iStream);
//            property = properties.getProperty(propertyRef);
//        } catch (IOException e) {
//            LOGGER.error(ExceptionUtils.getStackTrace(e));
//            e.printStackTrace();
//        }finally {
//            return property;
//        }
//    }

    /**
     * Read Given property form given property file in given file path
     *
     * @param propertyFilePath as String Object with path of property file
     * @param propertyRef as String Object with reference of property
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file from given path and fetch requested property value in to one String Object
     * @Note Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this for resource path we can use getClass().getClassLoader().getResource(propertyFileName).getPath()
     */
    public String getPropertyFromPath(String propertyFilePath, String propertyRef){
        LOGGER.debug(Thread.currentThread().getStackTrace(), "Property from file {} for reference {}", propertyFilePath, propertyRef);
        String property = null;
        try(InputStream iStream = new FileInputStream(propertyFilePath)){
            Properties properties = new Properties();
            properties.load(iStream);
            property = properties.getProperty(propertyRef);
            LOGGER.debug(Thread.currentThread().getStackTrace(), "Property from file {} for reference {} out {}", propertyFilePath, propertyRef, property);
        } catch (IOException e) {
            LOGGER.error(Thread.currentThread().getStackTrace(), e);
        }finally {
            return property;
        }
    }

    /**
     * Read Given property form given property file in given file path
     *
     * @param propertyFilePath as String Object with path of property file
     * @param propertyRef as String Object with reference of property
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file from given path and fetch requested property value in to one String Object
     * @Note Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this for resource path we can use getClass().getClassLoader().getResource(propertyFileName).getPath()
     */
    public Integer setPropertyFromPath(String propertyFilePath, String propertyRef, String propertyValue, String comment){
        LOGGER.debug(Thread.currentThread().getStackTrace(), "Set Property for file {} for reference {} with property value {} and comment {}", propertyFilePath, propertyRef, propertyValue, comment);
        Integer out = -1;
        try(InputStream iStream = new FileInputStream(propertyFilePath)){
            Properties properties = new Properties();
            properties.load(iStream);
            properties.setProperty(propertyRef, propertyValue);
            properties.store(
                    new FileWriter(propertyFilePath),
                    (null == comment) ? "Store in property file" : comment);
            out = 1;
        } catch (IOException e) {
            LOGGER.error(Thread.currentThread().getStackTrace(), e);
        }finally {
            return out;
        }
    }

    /**
     * Read Given property form given Xml property file in given file path
     *
     * @param propertyFilePath as String Object with path of property file
     * @param propertyRef as String Object with reference of property
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file from given path and fetch requested property value in to one String Object
     * @Note Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this for resource path we can use getClass().getClassLoader().getResource(propertyFileName).getPath()
     */
    public String getXmlPropertyFromPath(String propertyFilePath, String propertyRef){
        LOGGER.debug(Thread.currentThread().getStackTrace(), "Property from file {} for reference {}", propertyFilePath, propertyRef);
        String property = null;
        try(InputStream iStream = new FileInputStream(propertyFilePath)){
            Properties properties = new Properties();
            properties.loadFromXML(iStream);
            property = properties.getProperty(propertyRef);
        } catch (IOException e) {
            LOGGER.error(Thread.currentThread().getStackTrace(), e);
        }finally {
            return property;
        }
    }

    /**
     * Read all properties form given Xml property file in given file path
     *
     * @param propertyFilePath as Properties Object with path of xml property file
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file from given path and fetch requested property value in to one String Object
     * @Note Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this for resource path we can use getClass().getClassLoader().getResource(propertyFileName).getPath()
     */
    public Properties getAllPropertiesFromXmlPropertyWithPath(String propertyFilePath){
        LOGGER.debug(Thread.currentThread().getStackTrace(), "Properties from file {}", propertyFilePath);
        Properties properties = new Properties();
        try(InputStream iStream = new FileInputStream(propertyFilePath)){
            properties.loadFromXML(iStream);
        } catch (IOException e) {
            LOGGER.error(Thread.currentThread().getStackTrace(), e);
        }finally {
            return properties;
        }
    }

    /**
     * Read Given property form given Xml property file in given file path
     *
     * @param propertyFilePath as String Object with path of property file
     * @param propertyRef as String Object with reference of property
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file from given path and fetch requested property value in to one String Object
     * @Note Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this for resource path we can use getClass().getClassLoader().getResource(propertyFileName).getPath()
     */
    public Integer setXmlPropertyFromPath(String propertyFilePath, String propertyRef, String propertyValue, String comment){
        LOGGER.debug(Thread.currentThread().getStackTrace(), "Set Property for file {} for reference {} with property value {} and comment {}", propertyFilePath, propertyRef, propertyValue, comment);
        Integer out = -1;
        Properties properties = getAllPropertiesFromXmlPropertyWithPath(propertyFilePath);
        try(OutputStream oStream = new FileOutputStream(propertyFilePath)){
            properties.setProperty(propertyRef, propertyValue);
            properties.storeToXML(
                    oStream,
                    (null == comment) ? "Store in property file" : comment,
                    "UTF-8"
            );
            out = 1;
        } catch (IOException e) {
            LOGGER.error(Thread.currentThread().getStackTrace(), e);
        }finally {
            return out;
        }
    }

    /**
     * Read Given property form given Xml property file in given file path
     *
     * @param propertyFilePath as String Object with path of property file
     * @param propertyRef as String Object with reference of property
     * @return String Object will return with requested property or null
     * @throws IOException with file notfound or compatibility issue
     * @apiNote Read property file from given path and fetch requested property value in to one String Object
     * @Note Files.lines() method doesn't include line-termination character. If we want to read all text from a file
     * in to a String we can use this for resource path we can use getClass().getClassLoader().getResource(propertyFileName).getPath()
     */
    public Integer createXmlPropertyFromPath(String propertyFilePath, String propertyRef, String propertyValue, String comment){
        LOGGER.debug(Thread.currentThread().getStackTrace(), "Set Property for file {} for reference {} with property value {} and comment {}", propertyFilePath, propertyRef, propertyValue, comment);
        Integer out = -1;
        try(OutputStream oStream = new FileOutputStream(propertyFilePath)){
            Properties properties = new Properties();
            properties.setProperty(propertyRef, propertyValue);
            properties.storeToXML(
                    oStream,
                    null,
                    "UTF-8");
            out = 1;
        } catch (IOException e) {
            LOGGER.error(Thread.currentThread().getStackTrace(), e);
        }finally {
            return out;
        }
    }
}
