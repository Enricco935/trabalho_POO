package com.andre_enricco;

import com.andre_enricco.application.Application;

public class Main {

    public static void main(String[] args) {

        Application app = new Application();
        app.iniciar(args.length > 0 && args[0].equals("--cmd"));
    }
}