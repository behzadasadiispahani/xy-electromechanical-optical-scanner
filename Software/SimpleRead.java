package scanner;
/*
 * @(#)SimpleRead.java	1.12 98/06/25 SMI
 * 
 * 
 * Copyright 2003 Sun Microsystems, Inc. All rights reserved.
 * SUN PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 * 
 * Sun grants you ("Licensee") a non-exclusive, royalty free, license
 * to use, modify and redistribute this software in source and binary
 * code form, provided that i) this copyright notice and license appear
 * on all copies of the software; and ii) Licensee does not utilize the
 * software in a manner which is disparaging to Sun.
 * 
 * This software is provided "AS IS," without a warranty of any kind.
 * ALL EXPRESS OR IMPLIED CONDITIONS, REPRESENTATIONS AND WARRANTIES,
 * INCLUDING ANY IMPLIED WARRANTY OF MERCHANTABILITY, FITNESS FOR A
 * PARTICULAR PURPOSE OR NON-INFRINGEMENT, ARE HEREBY EXCLUDED. SUN AND
 * ITS LICENSORS SHALL NOT BE LIABLE FOR ANY DAMAGES SUFFERED BY
 * LICENSEE AS A RESULT OF USING, MODIFYING OR DISTRIBUTING THE
 * SOFTWARE OR ITS DERIVATIVES. IN NO EVENT WILL SUN OR ITS LICENSORS
 * BE LIABLE FOR ANY LOST REVENUE, PROFIT OR DATA, OR FOR DIRECT,
 * INDIRECT, SPECIAL, CONSEQUENTIAL, INCIDENTAL OR PUNITIVE DAMAGES,
 * HOWEVER CAUSED AND REGARDLESS OF THE THEORY OF LIABILITY, ARISING
 * OUT OF THE USE OF OR INABILITY TO USE SOFTWARE, EVEN IF SUN HAS BEEN
 * ADVISED OF THE POSSIBILITY OF SUCH DAMAGES.
 * 
 * This software is not designed or intended for use in on-line control
 * of aircraft, air traffic, aircraft navigation or aircraft
 * communications; or in the design, construction, operation or
 * maintenance of any nuclear facility. Licensee represents and
 * warrants that it will not use or redistribute the Software for such
 * purposes.
 */

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.io.*;
import java.util.*;
import javax.comm.*;
import javax.swing.JFrame;

/**
 * Class declaration
 *
 *
 * @author
 * @version 1.8, 08/03/00
 */
public class SimpleRead extends JFrame implements Runnable, SerialPortEventListener {

    static CommPortIdentifier portId;
    static Enumeration portList;
    InputStream inputStream;
    SerialPort serialPort;
    Thread readThread;
    byte Buff[] = new byte[524288];
    int counter = 0;
    boolean flag = false;

    /**
     * Method declaration
     *
     *
     * @param args
     *
     * @see
     */
    public static void main(String[] args) {
        boolean portFound = false;
        String defaultPort = "COM5";



// 	if (args.length > 0) {
//	    defaultPort = args[0];
//	}

        portList = CommPortIdentifier.getPortIdentifiers();

        while (portList.hasMoreElements()) {
            portId = (CommPortIdentifier) portList.nextElement();
            if (portId.getPortType() == CommPortIdentifier.PORT_SERIAL) {
                if (portId.getName().equals(defaultPort)) {
                    System.out.println("Found port: " + defaultPort);
                    portFound = true;
                    SimpleRead reader = new SimpleRead();
                    reader.setBounds(10, 10, 500, 500);
                    reader.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
                    reader.setVisible(true);
                }
            }
        }
        if (!portFound) {
            System.out.println("port " + defaultPort + " not found.");
        }

    }

    /**
     * Constructor declaration
     *
     *
     * @see
     */
    public SimpleRead() {
        try {
            serialPort = (SerialPort) portId.open("SimpleReadApp", 5000);
        } catch (PortInUseException e) {
        }

        try {
            inputStream = serialPort.getInputStream();
        } catch (IOException e) {
        }

        try {
            serialPort.addEventListener(this);
        } catch (TooManyListenersException e) {
        }

        serialPort.notifyOnDataAvailable(true);

        try {
            serialPort.setSerialPortParams(9600, SerialPort.DATABITS_8,
                    SerialPort.STOPBITS_1,
                    SerialPort.PARITY_NONE);
        } catch (UnsupportedCommOperationException e) {
        }

        readThread = new Thread(this);

        readThread.start();
    }

    /**
     * Method declaration
     *
     *
     * @see
     */
    public void run() {
        try {
            Thread.sleep(20000);
        } catch (InterruptedException e) {
        }
    }

    /**
     * Method declaration
     *
     *
     * @param event
     *
     * @see
     */
    public void serialEvent(SerialPortEvent event) {
        switch (event.getEventType()) {

            case SerialPortEvent.BI:

            case SerialPortEvent.OE:

            case SerialPortEvent.FE:

            case SerialPortEvent.PE:

            case SerialPortEvent.CD:

            case SerialPortEvent.CTS:

            case SerialPortEvent.DSR:

            case SerialPortEvent.RI:

            case SerialPortEvent.OUTPUT_BUFFER_EMPTY:
                break;

            case SerialPortEvent.DATA_AVAILABLE:
                try {
                    int numBytes = 0;
//                    System.out.printf("\nab=%2X  ", inputStream.available());
                    while (inputStream.available() > 0) {
                        numBytes = inputStream.read(Buff, counter, 1024);
                        if (numBytes == 0 || numBytes == -1) {
                            continue;
                        }
                        counter += numBytes;
                    }
//                    System.out.printf("  aa=%2X ", inputStream.available());
//                    for (int i = 0; i < Buff.length; i++) {
//                        System.out.printf("%2X ", Buff[i]);
//                        if ((i + 1) % 64 == 0) {
//                            System.out.printf("\n ");
//                        }
//                    }

//                    repaint();
                } catch (IOException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }


                break;
        }
    }

    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setBackground(Color.white);

        int x1 = 100, y1 = 100;
        int last = counter;
        int w = 3;
        boolean f = false;

//        System.out.printf("\nEntering paint()\n************************\n");
        for (int j = 0; j < last / (64 * 4 * 8); j++) {
            f = !f;
            for (int i = j * (64 * 4 * 8); i < (j + 1) * (64 * 4 * 8); i += 8) {

                int red = 1000000 / ((short) (0x000000FF & (int) Buff[i + 1]) * 256 + (short) (0x000000FF & (int) Buff[i]));
                int blue = 1000000 / ((short) (0x000000FF & (int) Buff[i + 3]) * 256 + (short) (0x000000FF & (int) Buff[i + 2]));
                int clear = 1000000 / ((short) (0x000000FF & (int) Buff[i + 5]) * 256 + (short) (0x000000FF & (int) Buff[i + 4]));
                int green = 1000000 / ((short) (0x000000FF & (int) Buff[i + 7]) * 256 + (short) (0x000000FF & (int) Buff[i + 6]));
                if (flag) {
                    break;
                }
//                    System.out.printf("\nred %4X, blue %4X, clear %4X, green %4X", red, blue, clear, green);
                    System.out.printf("\nred  %3d, blue  %3d, clear  %3d, green  %3d", red, blue, clear, green);

//                min result of black and max result of RGB
//
//                r:  0xf0--0x18d
//                b:  0x77--0x9c
//                g:  0x80--0x9c

                if (red < 0xda) {
                    red = 0xda;
                }
                if (red > 0x15f) {
                    red = 0x15f;
                }
                red = (red - 0xda) * 255 / (0x15f - 0xda);
                if (blue < 0x60) {
                    blue = 0x60;
                }
                if (blue > 0x80) {
                    blue = 0x80;
                }
                blue = (blue - 0x60) * 255 / (0x80 - 0x60);
                if (green < 0x80) {
                    green = 0x80;
                }
                if (green > 0xa3) {
                    green = 0xa3;
                }
                green = (green - 0x80) * 255 / (0xa3 - 0x80);
//                if (clear < 488) {
//                    clear = 488;
//                }
//                if (clear > 1689) {
//                    clear = 1689;
//                }
//                clear = (clear - 488) * 255 / 1201;


                g2.setColor(new Color(red, green, blue));

                if (!f) {
                    x1 -= w;
                }
                g.fillRect(x1, y1, w, w);
                if (f) {
                    x1 += w;
                }
//                System.out.printf("\nx1: %d, i: %d, j: %d", x1, i, j);

            }
            y1 += w;
            flag=true;
        //x1 = 100;
        }
    }
}
