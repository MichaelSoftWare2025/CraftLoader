package io.github.michaelsoftware2025.craftloader;

import java.lang.instrument.Instrumentation;

public class Agent {
    public static void premain(String agentArgs, Instrumentation inst) {
        CraftLogger.info("CraftLoader initializing...");
        CraftLogger.info("Java version: " + System.getProperty("java.version"));
        CraftLogger.info("OS: " + System.getProperty("os.name"));

        CraftLogger.debug("Debug mode is enabled");

        inst.addTransformer(new TitleTransformer());
        CraftLogger.info("TitleTransformer registered");
        inst.addTransformer(new CrashReportTransformer());
        CraftLogger.info("CrashReportTransformer registered");

        CraftLogger.info("CraftLoader initialization complete!");
    }
}