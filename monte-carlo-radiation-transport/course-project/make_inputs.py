"""Write the MCNP inputs: 8 unit cell configurations x 5 fuel temperatures.

Usage: python3 make_inputs.py    (writes inputs/<configuration>/<temperature>K.i)
"""
import math
import os

from materials import MATERIALS

HERE = os.path.dirname(os.path.abspath(__file__))

# Fuel rod of the BEAVRS benchmark (rev. 3.0.2, Figure 2 and Table 2), in cm.
R_FUEL = 0.39218
R_CLAD_IN = 0.40005
R_CLAD_OUT = 0.45720
PITCH_STANDARD = 1.25984
D_ROD = 2 * R_CLAD_OUT  # 0.9144 cm
HALF_HEIGHT = 183.0

# Fuel temperature in K -> ENDF/B-VII.1 library evaluated at that temperature.
TEMPERATURES = {"293.6": "80c", "600": "81c", "900": "82c", "1200": "83c", "2500": "84c"}
BOLTZMANN = 8.617333262e-11  # MeV per K

# (pitch-to-diameter ratio, cladding). P/D 1.38 is the standard pitch of 1.25984 cm.
CONFIGS = [
    ("1.20", "zircaloy"),
    ("1.38", "zircaloy"),
    ("1.50", "zircaloy"),
    ("2.00", "zircaloy"),
    ("2.50", "zircaloy"),
    ("1.38", "stainless-steel"),
    ("1.38", "zirconium-hydride"),
    ("1.38", "beryllium-oxide"),
]

KCODE = "KCODE  5000 1.3 50 350"


def pitch(ptd):
    return PITCH_STANDARD if ptd == "1.38" else float(ptd) * D_ROD


def material_card(number, name, lib):
    """Return the M card (and MT card) for a material, wrapped to 80 columns."""
    m = MATERIALS[name]
    pairs = [f"{z} {n:.6e}" for z, n in m["nuclides"]]
    lines, line = [], f"M{number}"
    for p in pairs:
        if len(line) + len(p) + 2 > 76:
            lines.append(line)
            line = "     "
        line += "  " + p
    line += f"  nlib={lib}"
    lines.append(line)
    if m["sab"]:
        lines.append(f"MT{number}  {m['sab']}")
    return lines


def make(ptd, cladding, temperature):
    lib = TEMPERATURES[temperature]
    half = pitch(ptd) / 2
    kt_fuel = BOLTZMANN * float(temperature)
    kt_room = BOLTZMANN * 293.6
    dens = {k: MATERIALS[k]["density"] for k in MATERIALS}
    title = f"Unit cell, P/D {ptd}, {cladding.replace('-', ' ')} cladding, fuel at {temperature} K"
    lines = [
        title,
        "c Cells: number, material, density, region",
        "c   density above 0 is atoms per barn-cm, below 0 is g/cc",
        f"1  1  {dens['water']:<11.6g}  -1  3        $ moderator",
        "2  0               1            $ graveyard",
        f"3  2  {dens['fuel']:<11.6g}  -1 -2        $ fuel",
        f"4  4  {dens[cladding]:<11.6g}  -1 -3  5     $ cladding",
        f"5  5  {dens['helium']:<11.6g}  -1 -5  2     $ helium gap",
        "",
        "c Surfaces: the box reflects on all six sides, so the cell repeats without end",
        f"*1  rpp  {-half:.5f} {half:.5f}  {-half:.5f} {half:.5f}  {-HALF_HEIGHT:g} {HALF_HEIGHT:g}",
        f" 2  cz   {R_FUEL}                       $ fuel pellet",
        f" 5  cz   {R_CLAD_IN}                       $ inside of the cladding",
        f" 3  cz   {R_CLAD_OUT}                        $ outside of the cladding",
        "",
        "MODE  N",
        "c Materials: fuel at its temperature's library, everything else at 293.6 K",
    ]
    lines += material_card(1, "water", "80c")
    lines += material_card(2, "fuel", lib)
    lines += material_card(4, cladding, "80c")
    lines += material_card(5, "helium", "80c")
    lines += [
        "c Importances and temperatures (MeV) of cells 1 to 5",
        "IMP:N  1 0 1 1 1",
        f"TMP    {kt_room:.5e} 0 {kt_fuel:.5e} {kt_room:.5e} {kt_room:.5e}",
        "c Absorptions per source neutron in each region: track length in the cell",
        "c (SD 1: not divided by volume) x atom density x (absorption + fission)",
        "c cross sections of the cell's own material",
        "F14:N  3                                            $ fuel",
        "SD14   1",
        "FM14   (-1 2 (-2:-6))",
        "F24:N  1                                            $ moderator",
        "SD24   1",
        "FM24   (-1 1 (-2:-6))",
        "F34:N  4                                            $ cladding",
        "SD34   1",
        "FM34   (-1 4 (-2:-6))",
        "F44:N  5                                            $ helium gap",
        "SD44   1",
        "FM44   (-1 5 (-2:-6))",
        "c Energy bins (MeV) for every tally: thermal (below 0.625 eV) and above",
        "E0     6.25e-7 1000",
        "c Criticality run: neutrons per cycle, first guess of k, cycles skipped, cycles",
        KCODE,
        "c First cycle's source: points along the axis of the fuel rod",
        "SDEF   pos=0 0 0  axs=0 0 1  rad=0  ext=d1",
        f"SI1    {-HALF_HEIGHT:g} {HALF_HEIGHT:g}",
        "",
    ]
    for l in lines:
        assert len(l) <= 80, l
    return "\n".join(lines) + "\n"


def main():
    count = 0
    for ptd, cladding in CONFIGS:
        folder = os.path.join(HERE, "inputs", f"pd-{ptd}-{cladding}")
        os.makedirs(folder, exist_ok=True)
        for t in TEMPERATURES:
            with open(os.path.join(folder, f"{t}K.i"), "w") as f:
                f.write(make(ptd, cladding, t))
            count += 1
    print(f"wrote {count} inputs")


if __name__ == "__main__":
    main()
