"""Read the MCNP outputs, write results.csv and the figures.

For each run:
  p      thermal absorptions / all absorptions, summed over tallies 14, 24, 34 and 44
  p_err  upper limit of its standard deviation: the tally errors are added linearly,
         since MCNP does not report the correlations between tallies
  k      k-infinity and its standard deviation (combined KCODE estimate)
  share_ region's share of all absorptions

Usage: python3 analyze.py
"""
import csv
import math
import os
import re

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt

from make_inputs import CONFIGS, R_CLAD_OUT, R_FUEL, TEMPERATURES, pitch

HERE = os.path.dirname(os.path.abspath(__file__))
TALLIES = {14: "fuel", 24: "moderator", 34: "cladding", 44: "gap"}
CLADDING_NAMES = {
    "zircaloy": "Zircaloy-4",
    "stainless-steel": "Stainless steel 304",
    "zirconium-hydride": "ZrH$_2$",
    "beryllium-oxide": "BeO",
}

TEXT = "#191919"
TEXT_2 = "#666666"
GRID = "#e6e6e6"
BLUES = ["#84b9f3", "#519ced", "#2370cd", "#1757ac", "#0e3d7e"]  # ordinal ramp, light to dark
CATEGORICAL = ["#257de0", "#f47230", "#00b894", "#f2a600"]
MARKERS = ["o", "s", "^", "D"]


def tally(text, number):
    """(thermal, thermal rel. error, total, total rel. error) from the last print of a tally."""
    start = [m.end() for m in re.finditer(rf"^1tally +{number} +nps", text, re.M)][-1]
    block = text[start:]
    block = block[: block.find("\n1")]
    th = re.search(r"^\s+6\.2500E-07\s+(\S+)\s+(\S+)", block, re.M)
    tot = re.search(r"^\s+total\s+(\S+)\s+(\S+)", block, re.M)
    return float(th[1]), float(th[2]), float(tot[1]), float(tot[2])


def read_run(path):
    text = open(path, errors="replace").read()
    rows = {name: tally(text, n) for n, name in TALLIES.items()}
    th = sum(r[0] for r in rows.values())
    th_err = sum(r[0] * r[1] for r in rows.values())
    tot = sum(r[2] for r in rows.values())
    tot_err = sum(r[2] * r[3] for r in rows.values())
    p = th / tot
    p_err = p * math.hypot(th_err / th, tot_err / tot)
    k = re.search(r"final result\s+(\S+)\s+(\S+)", text)
    out = {
        "p": p,
        "p_err": p_err,
        "k": float(k[1]),
        "k_err": float(k[2]),
        "entropy_ok": "Source entropy convergence check passed" in text,
    }
    for name, r in rows.items():
        out[f"share_{name}"] = r[2] / tot
    return out


def collect():
    results = []
    for ptd, cladding in CONFIGS:
        p_cm = pitch(ptd)
        ratio = (p_cm**2 - math.pi * R_CLAD_OUT**2) / (math.pi * R_FUEL**2)
        for t in TEMPERATURES:
            path = os.path.join(HERE, "inputs", f"pd-{ptd}-{cladding}", f"{t}K.o")
            if not os.path.exists(path) or "final result" not in open(path, errors="replace").read():
                continue  # not run yet, or still running
            row = {
                "ptd": ptd,
                "pitch_cm": round(p_cm, 5),
                "cladding": cladding,
                "moderator_to_fuel": round(ratio, 4),
                "temperature_K": float(t),
            }
            row.update(read_run(path))
            results.append(row)
    return results


def write_csv(results):
    with open(os.path.join(HERE, "results.csv"), "w", newline="") as f:
        w = csv.DictWriter(f, fieldnames=list(results[0]))
        w.writeheader()
        for r in results:
            w.writerow({k: (f"{v:.6g}" if isinstance(v, float) else v) for k, v in r.items()})


def style(ax, xlabel, ylabel):
    ax.set_xlabel(xlabel, color=TEXT)
    ax.set_ylabel(ylabel, color=TEXT)
    ax.grid(True, color=GRID, linewidth=0.6)
    ax.set_axisbelow(True)
    for side in ("top", "right"):
        ax.spines[side].set_visible(False)
    for side in ("left", "bottom"):
        ax.spines[side].set_color(TEXT_2)
    ax.tick_params(colors=TEXT_2, labelcolor=TEXT)


def series_plot(ax, xs, ys, errs, color, marker, label, end_label=True, dy=0):
    ax.errorbar(xs, ys, yerr=errs, color=color, marker=marker, markersize=5,
                linewidth=1.5, capsize=2, markeredgecolor="white", markeredgewidth=0.8,
                label=label)
    if end_label:
        ax.annotate(label, (xs[-1], ys[-1]), xytext=(6, dy), textcoords="offset points",
                    va="center", fontsize=8, color=TEXT)


def figure_temperature(results, select, colors, markers, label, name):
    fig, ax = plt.subplots(figsize=(6.2, 3.8))
    groups = select(results)
    for (key, rows), color, marker in zip(groups, colors, markers):
        xs = [r["temperature_K"] for r in rows]
        # direct labels only for up to four series, as the legend carries the rest
        series_plot(ax, xs, [r["p"] for r in rows], [r["p_err"] for r in rows],
                    color, marker, label(key), end_label=len(groups) <= 4)
    style(ax, "Fuel temperature (K)", "Resonance escape probability $p$")
    # room on the right only when the series carry end labels
    ax.set_xlim(0, 3100 if len(groups) <= 4 else 2700)
    ax.margins(y=0.06)
    # legend entries in the same top to bottom order as the curves
    handles, labels = ax.get_legend_handles_labels()
    order = sorted(range(len(groups)), key=lambda i: -groups[i][1][0]["p"])
    ax.legend([handles[i] for i in order], [labels[i] for i in order],
              frameon=False, fontsize=8, loc="upper left", bbox_to_anchor=(1.12, 1))
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "figures", name))
    plt.close(fig)


def by_config(results, configs):
    out = []
    for c in configs:
        rows = sorted([r for r in results if (r["ptd"], r["cladding"]) == c],
                      key=lambda r: r["temperature_K"])
        if rows:
            out.append((c, rows))
    return out


def figure_ratio(results):
    fig, ax = plt.subplots(figsize=(6.2, 3.8))
    zirc = [r for r in results if r["cladding"] == "zircaloy"]
    # the end labels are moved apart, since the two curves meet at the right
    for t, color, marker, dy in zip([293.6, 2500.0], CATEGORICAL[:2], MARKERS[:2], [5, -5]):
        rows = sorted([r for r in zirc if r["temperature_K"] == t],
                      key=lambda r: r["moderator_to_fuel"])
        if rows:
            series_plot(ax, [r["moderator_to_fuel"] for r in rows], [r["p"] for r in rows],
                        [r["p_err"] for r in rows], color, marker, f"{t:g} K", dy=dy)
    style(ax, "Moderator-to-fuel volume ratio", "Resonance escape probability $p$")
    ax.set_xlim(0, 11)
    ax.margins(y=0.06)
    ax.legend(frameon=False, fontsize=8, loc="upper left", bbox_to_anchor=(1.12, 1))
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "figures", "p-vs-moderator-ratio.pdf"))
    plt.close(fig)


def fmt(value, err):
    """Value with its error in the last digits, e.g. 0.7219(8)."""
    digits = max(1, -math.floor(math.log10(err)))
    e = round(err * 10**digits)
    if e >= 10:
        digits -= 1
        e = round(err * 10**digits)
    return f"{value:.{digits}f}({e})"


def write_tables(results):
    """LaTeX tables for the report: p and k for every run, and absorption shares."""
    temps = list(TEMPERATURES)
    names = {**CLADDING_NAMES, "zirconium-hydride": "ZrH$_2$"}
    def row_label(ptd, cladding):
        return f"{ptd} & {names[cladding]}"
    for key, label, fname in [("p", "p", "table-p.tex"), ("k", "k", "table-k.tex")]:
        lines = []
        for ptd, cladding in CONFIGS:
            cells = []
            for t in temps:
                r = [x for x in results if (x["ptd"], x["cladding"], x["temperature_K"]) == (ptd, cladding, float(t))]
                cells.append(fmt(r[0][key], r[0][key + "_err"]) if r else "--")
            lines.append(row_label(ptd, cladding) + " & " + " & ".join(cells) + r" \\")
        open(os.path.join(HERE, "report", fname), "w").write("\n".join(lines) + "\n")
    lines = []
    for ptd, cladding in CONFIGS:
        if ptd != "1.38":
            continue
        r = [x for x in results if (x["ptd"], x["cladding"], x["temperature_K"]) == (ptd, cladding, 293.6)]
        if r:
            r = r[0]
            lines.append(f"{names[cladding]} & " + " & ".join(
                f"{100 * r['share_' + n]:.2f}" for n in ["fuel", "moderator", "cladding"]) + r" \\")
    open(os.path.join(HERE, "report", "table-shares.tex"), "w").write("\n".join(lines) + "\n")
    lines = []
    for ptd, cladding in CONFIGS:
        if cladding == "zircaloy":
            p_cm = pitch(ptd)
            ratio = (p_cm**2 - math.pi * R_CLAD_OUT**2) / (math.pi * R_FUEL**2)
            lines.append(f"{ptd} & {p_cm:.5f} & {ratio:.2f}" + r" \\")
    open(os.path.join(HERE, "report", "table-pitch.tex"), "w").write("\n".join(lines) + "\n")


def main():
    results = collect()
    if not results:
        print("no outputs found")
        return
    write_csv(results)
    os.makedirs(os.path.join(HERE, "report"), exist_ok=True)
    write_tables(results)
    os.makedirs(os.path.join(HERE, "figures"), exist_ok=True)
    plt.rcParams.update({"font.size": 9, "font.family": "serif"})
    pitch_configs = [c for c in CONFIGS if c[1] == "zircaloy"]
    clad_configs = [c for c in CONFIGS if c[0] == "1.38"]
    figure_temperature(results, lambda r: by_config(r, pitch_configs), BLUES, ["o"] * 5,
                       lambda c: f"P/D {c[0]}", "p-vs-temperature-pitch.pdf")
    figure_temperature(results, lambda r: by_config(r, clad_configs), CATEGORICAL, MARKERS,
                       lambda c: CLADDING_NAMES[c[1]], "p-vs-temperature-cladding.pdf")
    figure_ratio(results)
    bad = [r for r in results if not r["entropy_ok"]]
    print(f"{len(results)} runs read; source entropy check failed in {len(bad)}")
    for r in bad:
        print("  ", r["ptd"], r["cladding"], r["temperature_K"])


if __name__ == "__main__":
    main()
