/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package scanner;

import javax.swing.JFrame;

/**
 *
 * @author BehzadAsadiIsfahani
 */
public class Main extends JFrame {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        byte[] buff = {11, 12, 23, 34, 56, 5};
        //System.out.printf("%d", (buff[0] * 256 + buff[1]));
        int a = 41060;
        short b = (short) ((long) (0xA064 * 255) / 65535);
        System.out.printf("%d %d", a, b);

        float red = (float)0x1/0x329;
        System.out.printf("\n   red %14.7f",   red);

//        m.setBounds(200, 200, 300, 300);
//        m.setVisible(true);
    }
}
