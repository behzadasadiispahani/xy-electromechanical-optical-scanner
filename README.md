X-Y Electromechanical Optical Image Scanner (PIC18F452 & TCS230)
Archived Academic Hardware/Firmware R&D Project (2012–2014) — Preserved in its original form.

An end-to-end electromechanical optical scanner built from scratch without a camera—leveraging repurposed CD-ROM precision linear mechanisms for X-Y motion, a custom PIC18F452 controller PCB, bare-metal Embedded C firmware (mikroC) utilizing hardware CCP1 period capture, a TCS230 programmable light-to-frequency color sensor, and a Java desktop suite for calibration and bidirectional raster image reconstruction.

🏗 System Architecture

The scanner operates as a single-pixel 256 × 256 imaging system across three integrated layers:
1. Electromechanical X-Y Stage (CD-ROM Linear Actuators):
	• Repurposed dual CD-ROM optical sled mechanisms providing high-precision lead-screw linear motion for the X (horizontal scan) and Y (vertical line-feed) axes.
	• Driven via PORTB (RB0–RB3 for Y-axis, RB4–RB7 for X-axis) with full-step clockwise (cw) and counter-clockwise (ccw) commutation sequences, including automatic home-return homing after frame completion.
2. Embedded Controller & Bare-Metal Firmware (PIC18F452 / mikroC):
	• Hardware Capture Timing: Uses Timer1 (1:1 prescaler at 4 MHz, yielding 1 µs resolution) paired with the hardware CCP1 module (RC2/CCP1, rising-edge capture mode) to measure the exact output pulse period of the TCS230 sensor without CPU polling jitter.
	• Color Filter & Scaling Control: Configures TCS230 output frequency scaling to 20% (S0=0, S1=1 on RD4/RD5) and cycles through Red (0,0), Blue (0,1), Clear (1,0), and Green (1,1) photodiode banks via RC4/RC5.
	• Serpentine Raster Scan & Telemetry: Scans a 256 × 256 grid (64 × 4 steps per axis) in a bidirectional (zigzag) raster pattern, streaming 8 bytes per pixel (16-bit period values for R, B, C, G) over Soft_UART (RC6, 9600 bps) via an FT232 USB-to-TTL interface.
3. Desktop Image Reconstruction Suite (Java):
	• Communicates with the microcontroller via javax.comm serial interface (9600 bps, 8N1).
	• Converts raw 16-bit period measurements (µs) per RGBC channel into frequency values (f = 1,000,000 / T), applies empirical min/max calibration bounds, and renders pixels in a bidirectional raster pattern using Graphics2D.

🔌 Hardware, Simulation & PCB Design

The circuit was simulated in Proteus ISIS (Scanner.DSN) and laid out in Altium Designer, consisting of a main control/driver board and a modular sensor head PCB:
| Main Controller PCB (Top) | TCS230 Sensor Breakout PCB |
| :---: | :---: |
| ![Main Controller PCB (Top / Bottom)](https://github.com/behzadasadiispahani/xy-electromechanical-optical-scanner/blob/main/Hardware/Top.png) |	![TCS230 Sensor Breakout PCB](https://github.com/behzadasadiispahani/xy-electromechanical-optical-scanner/blob/main/Hardware/Top%20TCL230.png) |

📸 Physical Prototype & Custom Optical Aperture Head

The physical prototype was built using two orthogonally mounted CD-ROM linear stepper assemblies housed under a glass scan platen. To solve ambient light leakage and pixel-to-pixel optical cross-talk without expensive optics, a custom optical collimator/baffle was fabricated around the TCS230 sensor using a precision-cut elastomer light shield and a narrow aperture tube flanked by dual white illumination LEDs:

| Complete X-Y Scanner & Controller | TCS230 Sensor & Optical Baffle Head | PIC18F452 Controller & USB Interface |
| :---: | :---: | :---: |
| ![Scanner Assembly](https://github.com/behzadasadiispahani/xy-electromechanical-optical-scanner/blob/main/Hardware/Scanner_Assembly.JPG) | ![TCS230 Optical Head](https://github.com/behzadasadiispahani/xy-electromechanical-optical-scanner/blob/main/Hardware/TCS230_Optical_Head.JPG) | ![Controller Board](https://github.com/behzadasadiispahani/xy-electromechanical-optical-scanner/blob/main/Hardware/Controller_Board.JPG) |

🎯 Optical Sensor Characterization & Calibration

Before scanning full images, the TCS230 sensor response was characterized against a 15-color printed RGB reference target (ranging from pure black 0,0,0 to pure white 255,255,255 and primary/secondary combinations).
• Stability & Repeatability Testing: Over 250 consecutive samples were logged per color block across all four channels (Red, Green, Blue, Clear) to verify signal stability, integration consistency, and spectral cross-talk.
• Empirical Calibration Mapping: Based on the black-level floor and saturated primary color peaks extracted from the dataset, the Java reconstruction engine normalizes raw frequency readings into standard 8-bit RGB (0–255) space:
	• Red Channel: 0xDA – 0x15F → 0 – 255
	• Green Channel: 0x80 – 0xA3 → 0 – 255
	• Blue Channel: 0x60 – 0x80 → 0 – 255

💻 Repository Structure

Show Code
Download diagram SVG

🛠 Key Technologies & Skills Demonstrated

• Microcontrollers & Firmware: Microchip PIC18F452, Embedded C (mikroC), Hardware CCP1 Rising-Edge Period Capture (1 µs Timer1 resolution), Stepper Motor Commutation, Software UART (9600 bps)
• Hardware, Simulation & PCB Design: Altium Designer, Proteus ISIS Simulation, Stepper Driver Interfacing, Custom Sensor Breakout Design
• Sensors & Mechatronics: TAOS TCS230 Color Sensor, Repurposed CD-ROM Lead-Screw X-Y Actuators, Optical Calibration
• Desktop Software: Java (javax.comm, Graphics2D), Real-Time Data Acquisition, Bidirectional Raster Image Reconstruction
