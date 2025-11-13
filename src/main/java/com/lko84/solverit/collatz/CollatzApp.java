package com.lko84.solverit.collatz;

import com.lko84.solverit.collatz.cli.CollatzCLI;
import com.lko84.solverit.collatz.ui.CollatzGUI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;

public class CollatzApp {
    //private static final Logger log = LogManager.getLogger(CollatzApp.class);

    public static void main(String[] args) {
        if (args.length > 0 ) {
            System.setProperty("log4j.configurationFile", "log4j2-cli.xml");
            CollatzCLI.main(args);
        } else {
            System.setProperty("log4j.configurationFile", "log4j2-gui.xml");
            CollatzGUI.main(args);
        }
    }
}