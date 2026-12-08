# This program controsl the RGB LED ligtht [Adafruit's Diffused RGB (tri-color) LED - Common Anode]  based on user input

import RPi.GPIO as GPIO
import time
import sys

lights_on = False

# Setting the lights up
# Note: 1 = off, 0 = on
#GPIO.cleanup()
GPIO.setwarnings(False)

GPIO.setmode(GPIO.BOARD)
GPIO.setup(11, GPIO.OUT)  # Red
GPIO.output(11, 1)
GPIO.setup(13, GPIO.OUT)  # Green
GPIO.output(13, 1)
GPIO.setup(15, GPIO.OUT)  # Blue
GPIO.output(15, 1)

# the turn function changes the color of the LED light or turn on the LED light
def turn(color):
    # Turn Red
    if color == "r" or color == "R" or color == "red" or color == "Red" or color == "RED":
        GPIO.output(11, 0)
        GPIO.output(13, 1)
        GPIO.output(15, 1)
    # Turn Green
    elif color == "g" or color == "G" or color == "green" or color == "Green" or color == "GREEN":
        GPIO.output(11, 1)
        GPIO.output(13, 0)
        GPIO.output(15, 1)

    # Turn Blue
    elif color == "b" or color == "B" or color == "blue" or color == "Blue" or color == "BLUE":
        GPIO.output(11, 1)
        GPIO.output(13, 1)
        GPIO.output(15, 0)

    # Turn Yellow
    elif color == "y" or color == "Y" or color == "yellow" or color == "Yellow" or color == "YELLOW":
        GPIO.output(11, 0)
        GPIO.output(13, 0)
        GPIO.output(15, 1)

    # Turn Cyan
    elif color == "c" or color == "C" or color == "cyan" or color == "Cyan" or color == "CYAN":
        GPIO.output(11, 1)
        GPIO.output(13, 0)
        GPIO.output(15, 0)

    # Turn Magenta (NOT PURPLE!!! lol)
    elif color == "m" or color == "M" or color == "magenta" or color == "Magenta" or color == "MAGENTA":
        GPIO.output(11, 0)
        GPIO.output(13, 1)
        GPIO.output(15, 0)

    # Turn White
    elif color == "w" or color == "W" or color == "white" or color == "White" or color == "WHITE":
        GPIO.output(11, 0)
        GPIO.output(13, 0)
        GPIO.output(15, 0)

    # Turn Off
    elif color == "o" or color == "O" or color == "off" or color == "Off" or color == "OFF":
        GPIO.output(11, 1)
        GPIO.output(13, 1)
        GPIO.output(15, 1)

    # Invalid input
    else:
        print "Invalid Input!"


# This part probably need to be altered in the future....
def blink(color, light_time, off_time):
    global lights_on
    lights_on = True
    while lights_on:  # same as as lights_on == True. For Python, nothing == default True
        turn(color)
        time.sleep(light_time)
        turn("off")
        time.sleep(off_time)
