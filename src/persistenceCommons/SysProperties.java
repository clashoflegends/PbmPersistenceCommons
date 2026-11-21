/*
 * SysProperties.java
 *
 * Created on 28 de Marco de 2007, 13:02
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */
package persistenceCommons;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.Vector;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 *
 * @author GM Team
 */
final class SysProperties implements Serializable {

    private static final Log log = LogFactory.getLog(SysProperties.class);
    private MyProperties props;
    private final String propArqName = "properties.config";
    private final String comentario = "Counselor config file\n"
            + "filtro.default=0|1 -> All|Own\n"
            + "SortAllCombos=0|1 -> Off|On\n"
            + "fogOfWarType=0|1 -> Off|On\n"
            + "showCityCap=0|1 -> Off|On\n"
            + "maximizeWindowOnStart = 0|1 -> normal|maximize\n"
            + "minimizeMapOnStart = 0|1 -> view|hide\n"
            + "saveDir =/folder/folder/, default folder to save orders (use / as opposed to \\).\n"
            + "loadDir =/folder/folder/, default folder to load results and orders (use / as opposed to \\).\n"
            + "autoLoad =/folders/file file name that you want for the Results to be loaded every time (use / as opposed to \\).\n"
            + "autoLoadActions =/folders/file file name for the Action that you want to be loaded every time (use / as opposed to \\).\n"
            + "AutoSaveActions = 0|1 -> Do not auto save | Always save.\n"
            + "ActionsMissingPopup = 0|1 -> Missing action messages in the status bar only | Always show a popup indicating there are missing actions.\n"
            //            + "doneDir = server side use, no effect on the Counselor\n"
            //            + "local = server side use, no effect on the Counselor\n"
            //            + "database = server side use, no effect on the Counselor\n"
            + "language = en/pt/it, to define the GUI language.\n"
            + "splitSize = 300, define the size of the left side screen split.\n"
            + "TableColumnAdjust = 0|1 -> Yes|No, adjust columns during \"Load Action\" of changing filters.\n"
            + "TableActionColumnAdjust = 0|1 -> Yes|No, adjust Action columns during \"Load Action\" or changing filters.\n"
            + "CopyActionsPopUp = 0|1 -> Yes|No, displays a popup when copying Actions to clipboard.\n"
            + "CopyActionsOrder = 0|1 -> Displays the list of actions per character.\n"
            + "HexTagStyle = 0-3, changes the Hex Tag Style.\n"
            + "HexTagFrame = 0|1, changes the Hex Tag Border Style (0 or 1).\n"
            + "KeepPopupOpen = 0|1 -> Yes|No, open multiple hex's info popups.\n"
            + "OverrideElimination=0|1 -> allows you to send actions past elimination.\n"
            + "SendOrderConfirmationPopUp=0|1 - Show pop-up message with confirmation or not.\n"
            + "SendOrderReceiptRequest=0|1 - Request site to send a confirmation receipt or not.\n"
            + "ShowArmyMovPath=0|1|2 -> allows you to see all possible movement paths for an army(1) or navy(2). (0) disable it.\n"
            + "drawArmyMovPath=0|1 -> allows you to see movement paths for armies(1). (0) disable it.\n"
            + "drawScoutOnMap=0|1 -> allows you to see the center of all scout and recon orders on map. (0) disable it.\n"
            + "drawPcPath=0|1|2|3 -> allows you to see movement paths for a PC. (0) disable it. (2) shows last turn path. (3) shows orders, future, path. (1) shows both past and orders path.\n"
            + "MapTiles = 2b | 2d | 2a | 3d, changes the basic hex terrain tiles.\n"
            + "AutoMoveNextAction = 0|1, changes the behavior entering actions. If =1, then move to next available slot.\n"
            + "LoadActionsBehavior=clean | append -> clear all orders before loading new orders file or just append to existing.\n"
            + "LoadActionsOtherNations=deny | allow -> allows or forbids loading actions from other nations files.\n"
            + "LookAndFeelTheme=0 | Metal | Nimbus -> forces Counselor to a specific theme, these two look better on high resolution screens.\n"
            + "LookAndFeelFontSize= 0-72 -> select the system default font size.\n"
            + "TableRowAdjust = 0|1 -> Yes|No, adjust row heights to the content size, important if using larger fonts.\n"
            + "ActionListHeight = 107-999 -> defines the size for the action list window under the character's tab, to look better on high resolution screens.\n"
            + "MoveTagTransparency = 0-10 | defines how transparent the distance disks are when plotted on map. 0 means no transparency, 10 means fully transparent.\n"
            + "ShowCharacterPortraits = 0|1 -> Hide|Show, displays the characters portraits or not.\n"
            + "PortraitsFolder = path of the folder with portraits, select using the Config screen.\n"
            + "\n";

    /**
     * Creates a new instance of SysProperties
     */
    protected SysProperties() {
        props = getPropertiesNew();
        doConfigRestore();
    }

    private String getPropArq() {
        String dataDir = SysApoio.getInstallerDataDir();
        if (dataDir != null) {
            new File(dataDir).mkdirs();
            return dataDir + File.separator + propArqName;
        }
        return propArqName;
    }

    private Properties getProps() {
        return props;
    }

    protected String getProps(String key) {
        return getProps().getProperty(key);
    }

    protected String getProps(String key, String defaultValue) {
        return getProps().getProperty(key, defaultValue);
    }

    protected void setProp(String key, String value) {
        getProps().setProperty(key, value);
    }

    protected void removeProp(String key) { getProps().remove(key); }

    protected boolean isSet(String key) {
        return !getProps().getProperty(key, "SBRIFTS").equals("SBRIFTS");
    }

    /**
     * para ler um arquivo de propriedades
     *
     */
    private boolean doLoadFromFile() {
        try {
            props = doLoadPropertiesFile(getPropArq());
            return true;
        } catch (IOException e) {
            //file not found, must create new with default values
            return false;
        }
    }

    protected MyProperties doLoadPropertiesFile(String fileName) throws IOException {
        MyProperties properties = new MyProperties();
        InputStream propIn = new FileInputStream(new File(fileName));
        properties.load(propIn);
        return properties;
    }

    /**
     * if file not found, then create a new one
     *
     * @return
     */
    protected boolean doConfigRestore() {
        if (!this.doLoadFromFile()) {
            this.doCreateFile();
        }
        return true;
    }

    protected Enumeration<?> listKeys() {
        return getProps().keys();
    }

    protected boolean doCreateFile() {
        log.info("Creating new config file");
        // create new file with default values
        this.setPropDefault();
        return doSavePropertiesToFile();
    }

    /** Wipe every stored property and rewrite properties.config with just the default batch. */
    protected boolean resetToDefault() {
        log.info("Resetting all configs to defaults");
        getProps().clear();
        this.setPropDefault();
        return doSavePropertiesToFile();
    }

    protected boolean doSavePropertiesToFile() {
        log.debug("Saving properties configs to file");
        try {
            OutputStream propFile = new FileOutputStream(new File(getPropArq()));
            getProps().store(propFile, comentario);
            return true;
        } catch (IOException e) {
            log.error("Error while creating new config file.");
            return false;
        }
    }

    private MyProperties getPropertiesNew() {
        return new MyProperties() {

            private static final long serialVersionUID = 1L;

            @Override
            public Set<Object> keySet() {
                return Collections.unmodifiableSet(new TreeSet<>(super.keySet()));
            }

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {

                Set<Map.Entry<Object, Object>> set1 = super.entrySet();
                Set<Map.Entry<Object, Object>> set2 = new LinkedHashSet<>(set1.size());

                Iterator<Map.Entry<Object, Object>> iterator = set1.stream().sorted(new Comparator<Map.Entry<Object, Object>>() {

                    @Override
                    public int compare(java.util.Map.Entry<Object, Object> o1, java.util.Map.Entry<Object, Object> o2) {
                        return o1.getKey().toString().compareTo(o2.getKey().toString());
                    }
                }).iterator();

                while (iterator.hasNext()) {
                    set2.add(iterator.next());
                }

                return set2;
            }

            @Override
            public synchronized Enumeration<Object> keys() {
                return Collections.enumeration(new TreeSet<>(super.keySet()));
            }
        };
    }

    public static class MyProperties extends Properties {

        private static final long serialVersionUID = 1L;

        @Override
        public Enumeration<Object> keys() {
            Enumeration<Object> keysEnum = super.keys();
            Vector<Object> keyList = new Vector<>();

            while (keysEnum.hasMoreElements()) {
                keyList.add(keysEnum.nextElement());
            }

            Collections.sort(keyList, new Comparator<Object>() {
                @Override
                public int compare(Object o1, Object o2) {
                    return o1.toString().compareTo(o2.toString());
                }
            });

            return keyList.elements();
        }
    }

    private void setPropDefault() {
        getProps().setProperty("filtro.default", "0");
        getProps().setProperty("TableColumnAdjust", "1");
        getProps().setProperty("maximizeWindowOnStart", "0");
        getProps().setProperty("minimizeMapOnStart", "0");
        getProps().setProperty("saveDir", "/clash/");
        getProps().setProperty("loadDir", "/clash/");
        getProps().setProperty("language", "en");
        getProps().setProperty("splitSize", "660");
        getProps().setProperty("CopyActionsPopUp", "1");
        getProps().setProperty("CopyActionsOrder", "1");
        getProps().setProperty("SaveOrdersNoPrompt", "1");
        getProps().setProperty("AutoSaveOnMapPick", "0");
        getProps().setProperty("SortAllCombos", "1");
        getProps().setProperty("HexTagStyle", "0");
        getProps().setProperty("HexTagFrame", "0");
        getProps().setProperty("ShowArmyMovPath", "1");
        getProps().setProperty("drawScoutOnMap", "1");
        getProps().setProperty("MapTiles", "2b");
        getProps().setProperty("KeepPopupOpen", "0");
        getProps().setProperty("AutoMoveNextAction", "1");
        getProps().setProperty("AutoSaveActions", "1");
        getProps().setProperty("LifeLimitRed", "25");
        getProps().setProperty("LifeLimitAmber", "60");
        getProps().setProperty("ActionsMissingPopup", "1");
        getProps().setProperty("SendOrderConfirmationPopUp", "1");
        getProps().setProperty("SendOrderReceiptRequest", "1");
        getProps().setProperty("LookAndFeelTheme", "0");
        getProps().setProperty("MoveTagTransparency", "2");
        getProps().setProperty("ActionListHeight", "107");
        getProps().setProperty("TableRowAdjust", "1");
        getProps().setProperty("TableActionColumnAdjust", "0");
        getProps().setProperty("LoadActionsOtherNations", "allow");
        getProps().setProperty("LoadActionsBehavior", "append");
    }
}
