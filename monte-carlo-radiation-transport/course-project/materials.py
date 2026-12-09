"""Material definitions for the MCNP inputs.

Fuel 3.1% enriched, helium, stainless steel 304 and Zircaloy 4 atom densities (atoms per
barn-cm) are from BEAVRS benchmark
specification (MIT, release 3.0.2), Tables 6, 13, 15 and 16, respectively. ENDF/B-VII.1 has no O-18 table, so O-18 is counted as O-16.

Zirconium hydride (ZrH2) and beryllium oxide (BeO) are not in BEAVRS. They are built from their
chemical formulas at the densities of PNNL-15870 Rev. 1, Compendium of Material Composition Data
for Radiation Transport Modeling (2011), materials 372 and 26. Natural zirconium is split into
isotopes in the proportions BEAVRS uses for Zircaloy-4.

Each material is a dict with
  "nuclides": list of (ZZZAAA, amount)
  "density":  cell density for MCNP (positive: atoms per barn-cm; negative: g/cc)
  "sab":      thermal scattering tables for an MT card, or None
"""

# BEAVRS Table 6, fuel enriched to 3.1% U-235 (10.30166 g/cc), O-18 added to O-16.
FUEL = [
    ("8016", 4.5853e-02 + 9.1942e-05),
    ("8017", 1.7420e-05),
    ("92234", 5.7987e-06),
    ("92235", 7.2175e-04),
    ("92238", 2.2253e-02),
]

# BEAVRS Table 13, helium in the gap between fuel and cladding.
HELIUM = [("2003", 4.8089e-10), ("2004", 2.4044e-04)]

# BEAVRS Table 16, Zircaloy-4 (6.55 g/cc), O-18 added to O-16.
ZIRCALOY4 = [
    ("24050", 3.2962e-06), ("24052", 6.3564e-05), ("24053", 7.2076e-06), ("24054", 1.7941e-06),
    ("26054", 8.6698e-06), ("26056", 1.3610e-04), ("26057", 3.1431e-06), ("26058", 4.1829e-07),
    ("8016", 3.0744e-04 + 6.1648e-07), ("8017", 1.1680e-07),
    ("50112", 4.6735e-06), ("50114", 3.1799e-06), ("50115", 1.6381e-06), ("50116", 7.0055e-05),
    ("50117", 3.7003e-05), ("50118", 1.1669e-04), ("50119", 4.1387e-05), ("50120", 1.5697e-04),
    ("50122", 2.2308e-05), ("50124", 2.7897e-05),
    ("40090", 2.1828e-02), ("40091", 4.7601e-03), ("40092", 7.2759e-03), ("40094", 7.3734e-03),
    ("40096", 1.1879e-03),
]

# BEAVRS Table 15, stainless steel 304 (8.03 g/cc).
SS304 = [
    ("24050", 7.6778e-04), ("24052", 1.4806e-02), ("24053", 1.6789e-03), ("24054", 4.1791e-04),
    ("26054", 3.4620e-03), ("26056", 5.4345e-02), ("26057", 1.2551e-03), ("26058", 1.6703e-04),
    ("25055", 1.7604e-03),
    ("28058", 5.6089e-03), ("28060", 2.1605e-03), ("28061", 9.3917e-05), ("28062", 2.9945e-04),
    ("28064", 7.6261e-05),
    ("14028", 9.5281e-04), ("14029", 4.8381e-05), ("14030", 3.1893e-05),
]

# Isotopic shares of natural zirconium, from the Zircaloy-4 atom densities above.
_ZR = {z: n for z, n in ZIRCALOY4 if z.startswith("40")}
ZR_SHARES = {z: n / sum(_ZR.values()) for z, n in _ZR.items()}


def total(nuclides):
    return sum(n for _, n in nuclides)


MATERIALS = {
    "water": {
        "nuclides": [("1001", 2.0), ("8016", 1.0)],
        "density": -0.998,  # liquid water at 293 K
        "sab": "lwtr.20t",
    },
    "fuel": {"nuclides": FUEL, "density": total(FUEL), "sab": None},
    "helium": {"nuclides": HELIUM, "density": total(HELIUM), "sab": None},
    "zircaloy": {"nuclides": ZIRCALOY4, "density": total(ZIRCALOY4), "sab": None},
    "stainless-steel": {"nuclides": SS304, "density": total(SS304), "sab": None},
    "zirconium-hydride": {
        "nuclides": [("1001", 2.0)] + [(z, s) for z, s in ZR_SHARES.items()],
        "density": -5.61,
        "sab": "h-zr.20t zr-h.20t",
    },
    "beryllium-oxide": {
        "nuclides": [("4009", 1.0), ("8016", 1.0)],
        "density": -3.01,
        "sab": "be-o.20t o-be.20t",
    },
}
