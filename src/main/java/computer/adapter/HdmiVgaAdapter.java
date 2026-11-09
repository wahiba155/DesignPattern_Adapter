package computer.adapter;

import computer.Hdmi;
import computer.Vga;

public class HdmiVgaAdapter implements Vga {
    private Hdmi hdmi;

    @Override
    public void print(String message) {
        System.out.println("/////////////// ADAPTER ///////////////");
        byte[] data = message.getBytes();
        hdmi.view(data);
        System.out.println("/////////////// ADAPTER ///////////////");

    }

    public void setHdmi(Hdmi hdmi) {
        this.hdmi = hdmi;
    }
}
