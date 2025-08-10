package com.konterstrajk;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/**
 * Desktop launcher for Konter Strajk game
 * Pika kryesore për fillimin e lojës në desktop
 */
public class DesktopLauncher {
    public static void main(String[] args) {
        createApplication();
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(new KonterStrajkGame(), getDefaultConfiguration());
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        
        // Konfigurimi i dritares së lojës
        configuration.setTitle("Konter Strajk - Albanian Counter Strike");
        configuration.setWindowedMode(1280, 720);
        configuration.setResizable(true);
        configuration.setMaximized(false);
        
        // Aktivizo VSync për performancë më të mirë
        configuration.useVsync(true);
        
        // Ikona e aplikacionit
        // configuration.setWindowIcon("icon.ico"); // TODO: Convert to PNG format
        
        // FPS target
        configuration.setForegroundFPS(144);
        configuration.setIdleFPS(60);
        
        return configuration;
    }
}
