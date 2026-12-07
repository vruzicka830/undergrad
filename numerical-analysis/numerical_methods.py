"""Numerical methods- root finding, integration, and ODEs.

Root finding (newton, secant, bisection, illinois): find roots of a
(real-valued) function. Each function returns (root, iterates), where
iterates lists the successive estimates of the root, and raises an error if
the method fails (i.e., no convergence, value of derivative is zero, etc.).

Integration (trapezoid, simpson, gauss_legendre): approximate the integral
of f over [a, b]. Each function returns a number.

ODEs (forward_euler, improved_euler, rk4): solve y' = F(x, y) with
y(x0) = y0. Each function returns (xs, ys), the grid points and the
solution at each; y0 may be an array, for a system of equations.
"""
import math

import numpy as np


def newton(f, x0, fprime=None, tol=1e-12, max_iter=50):
    """Return (root, iterates) for f(x) = 0, starting from the guess x0.

    If fprime is omitted, the derivative is estimated by a central difference.
    """
    if fprime is None:
        def fprime(x):
            h = 6e-6 * max(1.0, abs(x))  # about the cube root of machine epsilon
            return (f(x + h) - f(x - h)) / (2 * h)

    xs = [float(x0)]
    for _ in range(max_iter):
        x = xs[-1]
        fx = f(x)
        if abs(fx) <= tol:
            return x, xs
        step = fx / fprime(x)  # ZeroDivisionError if f'(x) == 0
        if not math.isfinite(step):
            raise ArithmeticError(f"Newton step is not finite at x = {x}")
        xs.append(x - step)
        if abs(step) <= tol * max(1.0, abs(x)):
            return xs[-1], xs
    raise RuntimeError(f"no convergence after {max_iter} iterations")


def secant(f, x0, x1, tol=1e-12, max_iter=50):
    """Return (root, iterates) for f(x) = 0, starting from the guesses x0, x1.
    """
    xs = [float(x0), float(x1)]
    f_prev = f(xs[0])
    for _ in range(max_iter):
        x_prev, x = xs[-2], xs[-1]
        fx = f(x)
        if abs(fx) <= tol:
            return x, xs
        step = fx * (x - x_prev) / (fx - f_prev)  # ZeroDivisionError if equal
        if not math.isfinite(step):
            raise ArithmeticError(f"secant step is not finite at x = {x}")
        xs.append(x - step)
        f_prev = fx
        if abs(step) <= tol * max(1.0, abs(x)):
            return xs[-1], xs
    raise RuntimeError(f"no convergence after {max_iter} iterations")


def _check_bracket(f, a, b):
    """Return f(a), f(b), raising ValueError unless their signs differ."""
    fa, fb = f(a), f(b)
    if not (fa < 0 < fb or fb < 0 < fa):
        raise ValueError("f(a) and f(b) must be nonzero with opposite signs")
    return fa, fb


def bisection(f, a, b, tol=1e-12, max_iter=100):
    """Return (root, midpoints) for f(x) = 0 on the interval [a, b].

    f(a) and f(b) must have opposite signs, so a root lies between them.
    Each step halves the interval, keeping the half where the sign changes.
    """
    a, b = float(a), float(b)
    fa, _ = _check_bracket(f, a, b)
    xs = []
    for _ in range(max_iter):
        m = (a + b) / 2
        fm = f(m)
        if not math.isfinite(fm):
            raise ArithmeticError(f"f is not finite at x = {m}")
        xs.append(m)
        if abs(fm) <= tol or abs(b - a) / 2 <= tol * max(1.0, abs(m)):
            return m, xs
        if (fm > 0) == (fa > 0):
            a, fa = m, fm
        else:
            b = m
    raise RuntimeError(f"no convergence after {max_iter} iterations")


def illinois(f, a, b, tol=1e-12, max_iter=100):
    """Return (root, iterates) for f(x) = 0 on the interval [a, b].

    "Bracketed" secant method with additional feature that
    when the same endpoint is kept twice in a row,
    its stored f value is halved.
    """
    a, b = float(a), float(b)
    fa, fb = _check_bracket(f, a, b)
    xs = []
    side = 0  # which endpoint was replaced last: -1 for b, +1 for a
    for _ in range(max_iter):
        c = b - fb * (b - a) / (fb - fa)
        fc = f(c)
        if not math.isfinite(fc):
            raise ArithmeticError(f"f is not finite at x = {c}")
        xs.append(c)
        if abs(fc) <= tol:
            return c, xs
        if (fc > 0) == (fb > 0):
            b, fb = c, fc
            if side == -1:
                fa /= 2
            side = -1
        else:
            a, fa = c, fc
            if side == +1:
                fb /= 2
            side = +1
        if abs(b - a) <= tol * max(1.0, abs(c)):
            return c, xs
    raise RuntimeError(f"no convergence after {max_iter} iterations")


def _samples(f, a, b, n):
    """Return h and the values of f at the n + 1 equally spaced points."""
    if n < 1:
        raise ValueError("n must be at least 1")
    return (b - a) / n, np.array([f(x) for x in np.linspace(a, b, n + 1)])


def trapezoid(f, a, b, n):
    """Return the composite trapezoid approximation to the integral of f.

    [a, b] is split into n equal pieces, and f is replaced by a straight line
    on each piece.
    """
    h, y = _samples(f, a, b, n)
    return float(h * (y[0] / 2 + y[1:-1].sum() + y[-1] / 2))


def simpson(f, a, b, n):
    """Return the composite Simpson approximation to the integral of f.

    [a, b] is split into n equal pieces (n must be even), and f is replaced
    by a parabola on each pair of pieces.
    """
    if n % 2:
        raise ValueError("Simpson's rule needs an even n")
    h, y = _samples(f, a, b, n)
    return float(h / 3 * (y[0] + 4 * y[1:-1:2].sum() + 2 * y[2:-1:2].sum() + y[-1]))


def gauss_legendre(f, a, b, n):
    """Return the n-point Gauss-Legendre approximation to the integral of f.

    f is sampled at n specially chosen points with matching weights, which
    integrates every polynomial of degree up to 2n - 1 exactly.
    """
    t, w = np.polynomial.legendre.leggauss(n)  # points and weights on [-1, 1]
    x = (b - a) / 2 * t + (a + b) / 2          # the same points moved to [a, b]
    return float((b - a) / 2 * sum(wi * f(xi) for wi, xi in zip(w, x)))


def _solve_ode(step, F, x0, y0, x_end, n):
    """Take n equal steps of the given method; return (xs, ys)."""
    xs = np.linspace(x0, x_end, n + 1)
    h = (x_end - x0) / n
    ys = np.empty((n + 1,) + np.shape(y0))
    ys[0] = y0
    for i in range(n):  # exactly n steps, so the last point is x_end
        ys[i + 1] = step(F, xs[i], ys[i], h)
    return xs, ys


def _euler_step(F, x, y, h):
    return y + h * F(x, y)


def _improved_euler_step(F, x, y, h):
    k1 = F(x, y)
    k2 = F(x + h, y + h * k1)
    return y + h / 2 * (k1 + k2)


def _rk4_step(F, x, y, h):
    k1 = F(x, y)
    k2 = F(x + h / 2, y + h / 2 * k1)
    k3 = F(x + h / 2, y + h / 2 * k2)
    k4 = F(x + h, y + h * k3)
    return y + h / 6 * (k1 + 2 * k2 + 2 * k3 + k4)


def forward_euler(F, x0, y0, x_end, n):
    """Solve y' = F(x, y), y(x0) = y0, from x0 to x_end in n equal steps.

    Each step follows the slope at its start.
    """
    return _solve_ode(_euler_step, F, x0, y0, x_end, n)


def improved_euler(F, x0, y0, x_end, n):
    """Solve y' = F(x, y), y(x0) = y0, from x0 to x_end in n equal steps.

    Each step averages the slope at its start with
    an estimate of the slope at its end.
    """
    return _solve_ode(_improved_euler_step, F, x0, y0, x_end, n)


def rk4(F, x0, y0, x_end, n):
    """Solve y' = F(x, y), y(x0) = y0, from x0 to x_end in n equal steps.

    Each step takes a weighted average of four slopes.
    """
    return _solve_ode(_rk4_step, F, x0, y0, x_end, n)


if __name__ == "__main__":
    def f(x):
        return 2 * x**3 + 3 * x - 10

    for name, (root, xs) in [
        ("Newton", newton(f, 2.0)),
        ("Secant", secant(f, 2.0, 3.0)),
        ("Bisection", bisection(f, 1.0, 3.0)),
        ("Illinois", illinois(f, 1.0, 3.0)),
    ]:
        print(f"{name:<10} root = {root:.15f}  ({len(xs)} iterates)")

    def g(x):
        return math.exp(-x) * math.sin(10 * x)

    def G(x):  # an antiderivative of g
        return -math.exp(-x) * (math.sin(10 * x) + 10 * math.cos(10 * x)) / 101

    exact = G(1) - G(-1)
    for name, method, n in [("Trapezoid", trapezoid, 100),
                            ("Simpson", simpson, 100),
                            ("Gauss", gauss_legendre, 20)]:
        error = abs(method(g, -1, 1, n) - exact) / abs(exact)
        print(f"{name:<10} n = {n:<4} relative error = {error:.1e}")

    # ODEs: y' = y, y(0) = 1, whose exact value at x = 1 is e.
    for name, method in [("Euler", forward_euler),
                         ("Improved", improved_euler),
                         ("RK4", rk4)]:
        xs, ys = method(lambda x, y: y, 0.0, 1.0, 1.0, 100)
        print(f"{name:<10} n = 100  error at x = 1: {abs(ys[-1] - math.e):.1e}")
