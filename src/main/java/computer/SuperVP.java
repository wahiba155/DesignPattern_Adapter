package computer;

public class SuperVP implements Vga,Hdmi{

    @Override
    public void print(String message) {
        System.out.println("+++++++++++++ SUPER VP Vga +++++++++++++");
        System.out.println(message);
        System.out.println("+++++++++++++ SUPER VP Vga +++++++++++++");
    }


    @Override
    public void view(byte[] data) {
            String message=new String(data);
            System.out.println("+++++++++ Super VP HDMI ++++++++");
            System.out.println(message);
            System.out.println("+++++++++ Super VP HDMI ++++++++");

    }
}
