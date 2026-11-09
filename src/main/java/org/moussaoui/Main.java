package org.moussaoui;

import computer.Ecran;
import computer.TV;
import computer.UniteCentral;
import computer.VideoProjecteur;
import computer.adapter.HdmiVgaAdapter;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        UniteCentral uniteCentral = new UniteCentral();
        uniteCentral.setVGA(new Ecran());
        uniteCentral.print("Bonjour");
        uniteCentral.setVGA(new VideoProjecteur());
        uniteCentral.print("Bonjour");


        HdmiVgaAdapter hdmiVgaAdapter = new HdmiVgaAdapter();
        hdmiVgaAdapter.setHdmi(new TV());
        uniteCentral.setVGA(hdmiVgaAdapter);
        hdmiVgaAdapter.print("bonjour GLSID");



    }
}