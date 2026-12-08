#Authors: Howie, Tim Bertram, Vince Ruzicka

#Step 1: Turn on 2 fans inside device (CO2, alphasensors, Make sure fans are spinning)
#Step 2: Turn on pump
#Step 3: Initiate socket for GPS on USB0 (sudo gpsd /dev/ttyUSB0 -F /var/run/gpsd.sock)
#Step 4: Run the program

#NOTE: A single data collection takes ? seconds

#IF IT DOESN'T WORK:
#1. Use cat to check USB, serial terminals
#2. Also use cgps -s to see if GPS is working
#3. Check imported modules if this program is behaving funny (wifi_geolocation_original, test_internet)
#4. Make sure battery is powering pump (make sure it is not out of charge)

#Import required modules
import os
import time
import serial
import Adafruit_ADS1x15
import wifi_geolocation_original
import internet1
import gps
import math
import test_light
import subprocess

#Print time and ticks
localtime = time.localtime(time.time())
print "Local current time:", localtime
ticks = time.time()
print "Number of ticks since 12:00AM, 01/01/70:", ticks, "\n"

#Initiate serial ports
ser = serial.Serial('/dev/ttyUSB1', 9600, timeout=2)
ser2 = serial.Serial('/dev/ttyS0', timeout=0.1)
ser2.flushInput()

#Initiate I2C ports
BUSNUM = 1
ADDRESS = 0x48
ADDRESS1 = 0x49
adc = Adafruit_ADS1x15.ADS1115(address=ADDRESS, busnum=BUSNUM)
adc2 = Adafruit_ADS1x15.ADS1115(address=ADDRESS1, busnum=BUSNUM)
GAIN = 1
DATA_RATE = 8

#Initiate GPS 
session = gps.gps("localhost", "2947")
session.stream(gps.WATCH_ENABLE | gps.WATCH_NEWSTYLE)

#Create file to save data- fix this once ready to take device out
file = os.path.abspath('/home/pi/Desktop/alphasense+fly+gps_data.txt')

#Wait
time.sleep(1)

#This is sending some commands to OPC, not sure if they work
ser.write('\e' + 'SO 0' + '\r')
ser.write('\e' + 'ST 10' + '\r')
ser.write('\e' + 'SR 0' + '\r')
ser.write('\e' + 'SO 1' + '\r')

#Wait
time.sleep(1)

#Variable for turning light yellow in clase OPC not collecting data
t4=1 
t6 = 0
cor_conc_NO2 = 0
cor_conc_CO = 0
#This while loop is where all data is collected
while True:

        try:
                #Turn on green light, if light turns red at all, data collection has stopped
                if t4<2 and t6<.1 and not(cor_conc_NO2 == 99999) and not(cor_conc_CO == 99999):
                        test_light.turn("g")

                #Variable used to determined time length of calculations
                #t1 = time.time()

                #Try statement for GPS data
                #try:

                #Initialize variable
                report = session.next()  
                #Wait for a 'TPV' report, then create time, latitude, and longitude variables if GPS info is available
                if report['class'] == 'TPV' and hasattr(report, 'lat') and hasattr(report, 'lon'):
                        latitude = report.lat
                        longitude = report.lon
                elif not(hasattr(report, 'lat')) and (internet1.internet1()==False):
                        gct_time = 99999
                        latitude = 99999
                        longitude = 99999
                #Otherwise use WIFI if it is available
                try:
                        if not(hasattr(report, 'lat')) and (internet1.internet1() == True):
                                x = wifi_geolocation_original.get_geolocation()
                                latitude = x [0]
                                longitude = x [1]
                except:
                        gct_time = 99999
                        latitude = 99999
                        longitude = 99999
                                        
                #Otherwise, we don't get GPS data
                

                #Handle exceptions                
                #except KeyError:
                #       pass
                #except KeyboardInterrupt:
                #       quit()
                # except StopIteration:
                #       session = None
                #       print "GPSD has terminated"
                
                #Now collect OPC data
                ser.read(ser.inWaiting())
                t3=time.time()
                #Timeout set to 2 seconds, after that no OPC data is collected
                #light turn yellow
                #Additionally there is data formating for opc for later use
                tmp = ser.readline().splitlines() [0]
                opcdata = tmp.split(',')
                t4=time.time()-t3
                if t4>2:
                        opcdata = ['99999', '99999']
                
                # Now collect CO2 data
                ser2.write("\xFE\x44\x00\x08\x02\x9F\x25")
                time.sleep(.01)
                t5 = time.time()
                # Timeout set to .1 seconds, after that no CO2 data is collected
                resp = ser2.read(7)
                t6 = time.time()-t5

                high = ord(resp[3])
                low = ord(resp[4])
                co2 = (high*256) + low

               # if t6 > 0.1 :
               #         co2 = 99999
               # else:
               #         high = ord(resp[3])
               #         low = ord(resp[4])
               #         co2 = (high*256) + low

                # If either OPC or CO2 data collection is timed out
                # turn light yellow
                #if t6>0.1 or t4>2:
                #        test_light.turn('y')
               
                #Now collect Alphasensor data, catch IOError
                # Values of NO2 and O# are connected for calculations
                # CO is in own try statement
                                        
                try:  
                        WE_res_NO2 = float(adc.read_adc(2, gain=GAIN, data_rate=DATA_RATE))
                        Aux_res_NO2 = float(adc.read_adc(3, gain=GAIN, data_rate=DATA_RATE))
                        WE_res_O3 = float(adc.read_adc(0, gain=GAIN, data_rate=DATA_RATE))
                        Aux_res_O3 = float(adc.read_adc(1, gain=GAIN, data_rate=DATA_RATE))
                except IOError:
                        WE_res_NO2 = 0
                        Aux_res_NO2 = 0
                        WE_res_O3 = 0
                        Aux_res_O3 = 0
                try:
                        WE_res_CO = float(adc2.read_adc(0, gain=GAIN, data_rate=DATA_RATE))
                        Aux_res_CO = float(adc2.read_adc(1, gain=GAIN, data_rate=DATA_RATE))
                except IOError:
                        WE_res_CO = 0
                        Aux_res_CO = 0

                        
                
                #ADC resolution
                adc_res = float(32768)
                #ADC gain voltage
                gain_voltage = 4.096

                #Zero voltages for electrodes
                WE_zero_O3 = 0.238
                WE_zero_NO2 = 0.237
                Aux_zero_O3 = 0.223
                Aux_zero_NO2 = 0.244
                WE_zero_CO = 0.432
                Aux_zero_CO = 0.351

                #Calculations begin here
                #Electrode resolution rations

                try:
                        
                        WE_res_ratio_NO2 = adc_res/WE_res_NO2	
                        Aux_res_ratio_NO2 = adc_res/Aux_res_NO2
                        WE_res_ratio_O3 = adc_res/WE_res_O3
                        Aux_res_ratio_O3 = adc_res/Aux_res_O3
                except ZeroDivisionError:
                        We_res_ratio_NO2 = 0
                        Aux_res_ratio_NO2 = 0
                        WE_res_ratio_O3 = 0
                        Aux_res_ratio_O3 = 0
                try:
                        WE_res_ratio_CO = adc_res/WE_res_CO
                        Aux_res_ratio_CO = adc_res/Aux_res_CO
                except ZeroDivisionError:
                        WE_res_ratio_CO = 0
                        Aux_res_ratio_CO = 0                             
                        
                
                #Voltage (V)

                try:
                        
                        WE_volts_NO2 = gain_voltage/WE_res_ratio_NO2
                        Aux_volts_NO2 = gain_voltage/Aux_res_ratio_NO2
                        WE_volts_O3 = gain_voltage/WE_res_ratio_O3	
                        Aux_volts_O3 = gain_voltage/Aux_res_ratio_O3
                except ZeroDivisionError:
                        WE_volts_NO2 = 0
                        Aux_volts_NO2 = 0
                        WE_volts_O3 = 0
                        Aux_volts_O3 = 0
                try:
                        Aux_volts_CO = gain_voltage/Aux_res_ratio_CO
                        WE_volts_CO = gain_voltage/WE_res_ratio_CO
                except ZeroDivisionError:
                        WE_volts_CO = 0
                        Aux_volts_CO = 0
                        
                
                #Subtract offset voltage from voltage
                NO2_x = WE_volts_NO2-WE_zero_NO2
                O3_x = WE_volts_O3-WE_zero_O3        
                NO2_y = Aux_volts_NO2-Aux_zero_NO2
                O3_y = Aux_volts_O3-Aux_zero_O3
                CO_x = WE_volts_CO-WE_zero_CO        
                CO_y = Aux_volts_CO-Aux_zero_CO

                #Convert V to mV
                NO2_a = NO2_x*1000	
                O3_a = O3_x*1000
                NO2_b = NO2_y*1000
                O3_b = O3_y*1000
                CO_a = CO_x*1000
                CO_b = CO_y*1000

                # If data collection for either NO2 or O3 failed
                # Set both values to 99999 and turn light 
                if (NO2_a==-WE_zero_NO2*1000) and (NO2_b==-Aux_zero_NO2*1000) and (O3_a==-WE_zero_O3*1000) and (O3_b==-Aux_zero_O3*1000):
                        cor_conc_NO2 = 99999
                        cor_conc_O3 = 99999
                        test_light.turn('y')
                        
                else:
                
                        #Working electrode sensitivities on bag label (mV/ppb)
                        sens_NO2 = 0.283
                        sens_O3 = 0.369
                
                        #Concentration (ppb)
                        conc_NO2 = NO2_a/sens_NO2
                        conc_O3 = O3_a/sens_O3

                        #Correction for drift in Aux (mV)
                        cor_NO2 = NO2_a - NO2_b
                        cor_O3 = O3_a - O3_b
                
                        #Corrected concentration (ppb)
                        cor_conc_NO2 = cor_NO2/sens_NO2
                        cor_conc_O3 = (cor_O3/sens_O3)-cor_conc_NO2

                # If CO data collection fails set value to 99999
                # and turn the light yellow
                if (CO_a==-WE_zero_CO*1000) and (CO_b==-Aux_zero_CO*1000):
                        cor_conc_CO = 99999
                        test_light.turn('y')

                else:
                
                        #Working electrode sensitivities on bag label (mV/ppb)
                        sens_CO = 0.447
                
                        #Concentration (ppb)
                        conc_CO = CO_a/sens_CO

                        #Correction for drift in Aux (mV)
                        cor_CO = CO_a - CO_b
                
                        #Corrected concentration (ppb)
                        cor_conc_CO = cor_CO/sens_CO


                #Put all data into a string and print it
                localtime1 = time.localtime(time.time())
                ticks1 = str(time.time()) + " ticks"
                time_array3 = str(localtime1[3]) + " hour"
                time_array4 = str(localtime1[4]) + " min"
                time_array5 = str(localtime1[5]) + " sec"
                #str(co2)
                #str(co2)
                lin = ["Time of measurement: " + time_array3, " " + time_array4, " " + time_array5, " " + ticks1,
                       "\n" + "Conc. O3: " + str(cor_conc_O3) + " ppb", "\n" + "Conc. NO2: " + str(cor_conc_NO2) + " ppb",
                       "\n" + "Conc. CO: " + str(cor_conc_CO) + " ppb", "\n" + "CO2: " + str(co2), '\n' + "Large OPC: " + opcdata[0],
                       '\n' + 'Small OPC: ' + opcdata[1], '\n' + "Latitude: " + str(latitude), "\n" + "Longitude: " + str(longitude), "\n"]
                line = ",".join(lin) + '\n\n'
                print line
                
                #Save data in file created above
                g = open(file, 'a')
                g.write(str(line))
                g.close()

                #Wait
                time.sleep(0.5)

        except:
                
                #Light turns red if any unhandled exception occurs
                test_light.turn("r")
                raise
                
