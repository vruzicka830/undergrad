Some numerical methods from homework assignments for a numerical analysis course (Math 514 Fall 2017) in Madison. Translated to Python 3 (was Python 2) and cleaned up (fixed some bugs, made some new internal methods like the ODE step functions, got rid of the "homework" portion of the code) in 2026. 

For root finding, original homework asked about convergence rates; the code confirmed the theory, i.e., Newton (quadratic) is fastest, then Secant, then Illinois, then Bisection (linear).

For quadrature, the original homework asked about error in the Simpson and Trapezoid rules; the code confirmed, by considering ratios (i.e., (I_N − I_2N) / (I_2N − I_4N), where I_M is the value of the approximation for M subintervals), that Simpson is 4th order and Trapezoid is 2nd. 

For Forward Euler, Improved Euler, and Runge-Kutta 4th order, the number e was computed by solving y'=y, y(0) = 1; to get within five decimal places, it took ~250000, ~250, and ~10 steps, respectively (which is the order the theory predicts).  
