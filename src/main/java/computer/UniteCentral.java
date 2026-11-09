package computer;

public class UniteCentral {

    private Vga vga;

    public void setVGA(Vga vga) {
        this.vga = vga;
    }
    public void print(String message) {
        System.out.println("++++++++++++++++++++++++++");
        vga.print(message);
        System.out.println("++++++++++++++++++++++++++");
    }
}
