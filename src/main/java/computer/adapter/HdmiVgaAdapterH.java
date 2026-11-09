package computer.adapter;

import computer.TV;
import computer.Vga;

import javax.swing.text.TableView;

public class HdmiVgaAdapterH extends TV implements Vga {

    @Override
    public void print(String message) {
            System.out.println(" ====== Adapter ======= ");
            byte[] data=message.getBytes();
            super.view(data);
            System.out.println(" ====== / Adapter ======= ");
    }
}