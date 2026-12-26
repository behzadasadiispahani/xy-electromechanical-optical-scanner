
#define ccp_every_falling_edge                                  4
//ccp_mode 4== every falling edge
#define ccp_every_rising_edge                                   5
//ccp_mode 5== every rising edge
#define ccp_every_4th_rising_edge                               6
//ccp_mode 6== every 4th rising edge
#define ccp_every_16th_rising_edge                              7
//ccp_mode 7== every 16th rising edge
#define wait_before_run_ms                                     10000

const char xstart=1,xend=64,ystart=1,yend=64;
const unsigned long dly=100;
const char y_motor=1;
const char x_motor=2;
char xcount=1,ycount=1;

//********************************
void init();
char cw(char motor);
char ccw(char motor);
//read TCS3200 Sensor
unsigned int read_tcs230(char s2,char s3);

void main(){
     //Soft_UART_Write(ret>>8); sending high byte of an intiger
     unsigned int ret,x=1,y=1;
     init();

     while(y<64*4+1){
         while(x<64*4+1){
               //Soft_UART_Write (x);
               ret=read_tcs230(0,0);// red
               Soft_UART_Write (ret);
               Soft_UART_Write(ret>>8);
               ret=read_tcs230(0,1);//blue
               Soft_UART_Write(ret);
               Soft_UART_Write(ret>>8);
               ret=read_tcs230(1,0);//clear
               Soft_UART_Write (ret);
               Soft_UART_Write(ret>>8);
               ret=read_tcs230(1,1);//green
               Soft_UART_Write (ret);
               Soft_UART_Write(ret>>8);
               cw(x_motor);
               x++;
         }
         cw(y_motor);
         x=1;y++;
         while(x<64*4+1){
               ret=read_tcs230(0,0);// red
               Soft_UART_Write (ret);
               Soft_UART_Write(ret>>8);
               ret=read_tcs230(0,1);//blue
               Soft_UART_Write (ret);
               Soft_UART_Write(ret>>8);
               ret=read_tcs230(1,0);//clear
               Soft_UART_Write (ret);
               Soft_UART_Write(ret>>8);
               ret=read_tcs230(1,1);//green
               Soft_UART_Write (ret);
               Soft_UART_Write(ret>>8);
               ccw(x_motor);
               x++;
         }
         cw(y_motor);
         x=1;y++;
     }
     while(y>1){
         ccw(y_motor);
         y--;
     }
     while(1){
        PORTC.F0=0;// Turn On LED
        Delay_ms(2000);
        PORTC.F0=1;// Turn On LED
        Delay_ms(100);
     }
}

char cw(char motor){
//     Delay_ms(1);
     switch(motor){
           case y_motor:
             switch(ycount)
             {
                 case 1:
                      PORTB=0x04;
                      ycount++;
                      return 0;
                 case 2:
                      PORTB=0x01;
                      ycount++;
                      return 0;
                 case 3:
                      PORTB=0x08;
                      ycount++;
                      return 0;
                 case 4:
                      PORTB=0x02;
                      ycount=1;
                      return 0;
             }
           case x_motor:
             switch(xcount)
             {
                 case 1:
                      PORTB=0x40;
                      xcount++;
                      return 0;
                 case 2:
                      PORTB=0x10;
                      xcount++;
                      return 0;
                 case 3:
                      PORTB=0x80;
                      xcount++;
                      return 0;
                 case 4:
                      PORTB=0x20;
                      xcount=1;
                      return 0;
             }
           default:
           return -1;
     }
}

char ccw(char motor){
//     Delay_ms(1);
     switch(motor){
           case y_motor:
             switch(ycount)
             {
                     case 1:
                        PORTB=0x02;
                        ycount++;
                        return 0;
                     case 2:
                        PORTB=0x08;
                        ycount++;
                        return 0;
                     case 3:
                        PORTB=0x01;
                        ycount++;
                        return 0;
                     case 4:
                        PORTB=0x04;
                        ycount=1;
                        return 0;
                 }
           case x_motor:
                switch(xcount)
                 {
                     case 1:
                        PORTB=0x20;
                        xcount++;
                        return 0;
                     case 2:
                        PORTB=0x80;
                        xcount++;
                        return 0;
                     case 3:
                        PORTB=0x10;
                        xcount++;
                        return 0;
                     case 4:
                        PORTB=0x40;
                        xcount=1;
                        return 0;
                 }
           default:
           return -1;
     }
}

unsigned int read_tcs230(char s2, char s3){
      int ret = 0;
      PORTC.F4 = s2;
      PORTC.F5 = s3;
      PIR1.CCP1IF=0;
      while(!PIR1.CCP1IF);
      TMR1H = 0;
      TMR1L = 0;
      PIR1.CCP1IF=0;
      while(!PIR1.CCP1IF);
      ret=CCPR1H*256+CCPR1L;
      //ret = (((CCPR1H*256+CCPR1L)-10000)*255)/2000;
      //PIR1.CCP1IF = 0;
      return ret;
}


void init(){
     Delay_ms(wait_before_run_ms);
     TRISC.F2=1;// input from tcs230
     TRISC.F0=0;// output to LED
     TRISC.F4=0;// output to seting s2 of tcs230
     TRISC.F5=0;// output to seting s3 of tcs230
     TRISD.F4=0;// output to seting s0 of tcs230
     TRISD.F5=0;// output to seting s1 of tcs230
     TRISD.F6=0;// output to seting oe not of tcs230
     TRISB=0;// output to control step motor and send to serial port
     CCP1CON = ccp_every_rising_edge;
     //set 16bits  (1bit),ccp1  (1bit),set prescale 1:1  (2bit),timer1  (1)  ,sync not useable  (1)  ,internal clk (Fos/4)  (1)  ,timer1 on  (1)
     T1CON = 0x81;//0b10000001;
     //seting output frequency scaling to 2% by s0=0 , s1=1
     PORTD.F4=0;
     PORTD.F5=1;
     //seting OE not to zero to enable output
     PORTD.F6=0;
     Soft_UART_Init(&PORTC, 7, 6, 9600, 0); // Initialize Soft UART at 9600 bps
     PORTC.F0=1;// Turn On LED
}

/*
  char ccw(char step,char motor)
  step is number of movement
  motor is the motor should be run
  return 0 for successful
  return -1 for error
*/
/*char ccw(char step,char motor){
char i;
     switch(motor){
           case 1:
                 for(i=0;i<step;i++){
                     PORTB=0x02;
                     Delay_ms(dly);
                     PORTB=0x08;
                     Delay_ms(dly);
                     PORTB=0x01;
                     Delay_ms(dly);
                     PORTB=0x04;
                     Delay_ms(dly);
                 }
                 return 0;
           case 2:
                 for(i=0;i<step;i++){
                     PORTB=0x20;
                     Delay_ms(dly);
                     PORTB=0x80;
                     Delay_ms(dly);
                     PORTB=0x10;
                     Delay_ms(dly);
                     PORTB=0x40;
                     Delay_ms(dly);
                 }
                 return 0;
           default:
           return -1;
     }
}
*/
/*
  char cw(char step,char motor)
  step is number of movement
  motor is the motor should be run
  return 0 for successful
  return -1 for error
*/
/*char cw(char step,char motor){
char i;
     switch(motor){
           case 1:
                 for(i=0;i<step;i++){
                     PORTB=0x04;
                     Delay_ms(dly);
                     PORTB=0x01;
                     Delay_ms(dly);
                     PORTB=0x08;
                     Delay_ms(dly);
                     PORTB=0x02;
                     Delay_ms(dly);
                 }
                 return 0;
           case 2:
                 for(i=0;i<step;i++){
                     PORTB=0x40;
                     Delay_ms(dly);
                     PORTB=0x10;
                     Delay_ms(dly);
                     PORTB=0x80;
                     Delay_ms(dly);
                     PORTB=0x20;
                     Delay_ms(dly);
                 }
                 return 0;
           default:
           return -1;
     }

}*/
 /*
                abcdabcd
        PORTB=0b01000100;
        Delay_ms(100);
        PORTB=0b00010001;
        Delay_ms(100);
        PORTB=0b10001000;
        Delay_ms(100);
        PORTB=0b00100010;
        Delay_ms(100);
        i++;
        */